public class MemoryManager {
    private int maxMemory;
    private int currentAvailableMemory;

    public MemoryManager(int maxMemory) {
        this.maxMemory = maxMemory;
        this.currentAvailableMemory = maxMemory;
    }

    // محاكاة System Call لحجز الذاكرة
    // تعيد true إذا نجح الحجز، و false إذا لم تتوفر مساحة
    public synchronized boolean allocateMemory(int size) {
        if (currentAvailableMemory >= size) {
            currentAvailableMemory -= size;
            System.out.println("[System Call] Memory Allocated: " + size + "MB. Available: " + currentAvailableMemory + "MB");
            return true;
        }
        return false;
    }

    // محاكاة System Call لتحرير الذاكرة (عند انتهاء العملية)
    public synchronized void deallocateMemory(int size) {
        currentAvailableMemory += size;
        System.out.println("[System Call] Memory Deallocated: " + size + "MB. Available: " + currentAvailableMemory + "MB");
    }
    
    public int getAvailableMemory() {
        return currentAvailableMemory;
    }
}