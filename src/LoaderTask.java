import java.util.List;

public class LoaderTask implements Runnable {
    private List<PCB> jobQueue;
    private List<PCB> readyQueue;
    private MemoryManager memoryManager;

    public LoaderTask(List<PCB> jobQueue, List<PCB> readyQueue, MemoryManager memoryManager) {
        this.jobQueue = jobQueue;
        this.readyQueue = readyQueue;
        this.memoryManager = memoryManager;
    }

    @Override
    public void run() {
        System.out.println("--> Loader Thread Started...");

        while (true) {
            PCB nextJob = null;

            // 1. Check Job Queue safely
            synchronized (jobQueue) {
                if (jobQueue.isEmpty()) {
                    break; // Stop loop if no more jobs
                }
                nextJob = jobQueue.get(0); // Peek at the job
            }

            if (nextJob != null) {
                // 2. Try to allocate memory
                boolean allocated = memoryManager.allocateMemory(nextJob.getMemoryRequired());

                if (allocated) {
                    // 3. Remove from Job Queue and Add to Ready Queue
                    synchronized (jobQueue) {
                        // Double check to safely remove
                        if (!jobQueue.isEmpty() && jobQueue.get(0) == nextJob) {
                            jobQueue.remove(0);
                        }
                    }
                    
                    synchronized (readyQueue) {
                        nextJob.setState("READY"); // Now safe
                        
                        // Set Starvation Threshold logic
                        int currentDegree = readyQueue.size();
                        nextJob.setStarvationThreshold(currentDegree == 0 ? 1 : currentDegree);
                        nextJob.resetSkippedCount();
                        
                        readyQueue.add(nextJob);
                        System.out.println("Loader: Moved Process " + nextJob.getProcessID() + " to Ready Queue.");
                    }
                } else {
                    // Not enough memory, wait a bit
                    try {
                        Thread.sleep(100); 
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            } else {
                break; // Safety break
            }
        }
        System.out.println("--> Loader Thread Finished: Job Queue is empty.");
    }
}