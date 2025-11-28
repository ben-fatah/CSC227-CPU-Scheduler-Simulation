import java.util.ArrayList;
import java.util.List;

public class Scheduler {
    private List<PCB> readyQueue;
    private List<PCB> terminatedQueue; // لحفظ العمليات المنتهية وطباعة التقرير لاحقاً
    private MemoryManager memoryManager;
    
    // متغير لتتبع الوقت الحالي في المحاكاة
    private int currentTime = 0;

    public Scheduler(List<PCB> readyQueue, MemoryManager memoryManager) {
        this.readyQueue = readyQueue;
        this.memoryManager = memoryManager;
        this.terminatedQueue = new ArrayList<>();
    }
// --- خوارزمية Round Robin (Quantum = 6ms) ---
    public void runRR() {
        System.out.println("\n*** Starting Round Robin Scheduler (Q=6) ***");
        int quantum = 6; // 

        // نستمر طالما هناك عمليات لم تنتهِ بعد
        while (true) {
            PCB currentJob = null;

            // 1. سحب العملية الأولى من الطابور (First In First Out)
            synchronized (readyQueue) {
                if (readyQueue.isEmpty()) {
                    // إذا لم يكن هناك عمليات، ننتظر قليلاً (Idle)
                    // (يجب إضافة شرط كسر الحلقة هنا مثل ما فعلنا سابقاً للتأكد من انتهاء البرنامج)
                    try { Thread.sleep(100); } catch (InterruptedException e) { }
                    continue; 
                }
                // نأخذ العملية الأولى ونحذفها مؤقتاً من القائمة
                currentJob = readyQueue.remove(0); 
            }

            // 2. المحاكاة (Simulation)
            if (currentJob != null) {
                
                // إذا كانت هذه أول مرة تعمل فيها العملية، نسجل وقت البداية (اختياري للإحصائيات)
                // if (currentJob.getRemainingTime() == currentJob.getBurstTime()) { ... }

                int timeSlice = 0;

                // الحالة أ: العملية تحتاج وقتاً أكثر من الـ Quantum
                if (currentJob.getRemainingTime() > quantum) {
                    timeSlice = quantum;
                    System.out.println("Time " + currentTime + ": CPU Running Process " + currentJob.getProcessID() + " for 6ms");
                } 
                // الحالة ب: العملية ستنتهي في هذا الدور (أقل من أو تساوي الـ Quantum)
                else {
                    timeSlice = currentJob.getRemainingTime();
                    System.out.println("Time " + currentTime + ": CPU Running Process " + currentJob.getProcessID() + " for " + timeSlice + "ms (Finishing)");
                }

                // تحديث الوقت والزمن المتبقي للعملية
                try {
                    // محاكاة وقت التنفيذ الحقيقي (اختياري ليكون البرنامج أبطأ ويحاكي الواقع)
                    // Thread.sleep(timeSlice * 10); 
                } catch (Exception e) {}

                currentTime += timeSlice;
                currentJob.setRemainingTime(currentJob.getRemainingTime() - timeSlice);

                // 3. التحقق بعد التنفيذ
                if (currentJob.getRemainingTime() > 0) {
                    // العملية لم تنتهِ -> نعيدها إلى آخر الطابور
                    synchronized (readyQueue) {
                        readyQueue.add(currentJob);
                        System.out.println("   -> Process " + currentJob.getProcessID() + " re-queued (Remaining: " + currentJob.getRemainingTime() + ")");
                    }
                } else {
                    // العملية انتهت -> نحسب الإحصائيات ونحرر الذاكرة
                    currentJob.setState("TERMINATED");
                    
                    // Turnaround Time = وقت الانتهاء الحالي - وقت الوصول (0)
                    int turnaround = currentTime - 0; 
                    currentJob.setTurnaroundTime(turnaround);
                    
                    // Waiting Time = Turnaround - Burst Time
                    // هذه أسهل طريقة لحساب الانتظار في RR
                    int waiting = turnaround - currentJob.getBurstTime();
                    currentJob.setWaitingTime(waiting);

                    // تحرير الذاكرة
                    memoryManager.deallocateMemory(currentJob.getMemoryRequired()); // [cite: 19]

                    // إضافة للقائمة المنتهية
                    terminatedQueue.add(currentJob);
                    System.out.println("Time " + currentTime + ": Process " + currentJob.getProcessID() + " Finished.");
                }
            }
        }
    }
    // --- خوارزمية Priority Scheduling (مع Aging) ---
    public void runPriority() {
        System.out.println("\n*** Starting Priority Scheduler (Aging Enabled) ***");

        while (true) {
            PCB highestPriorityJob = null;

            synchronized (readyQueue) {
                if (readyQueue.isEmpty()) {
                     try { Thread.sleep(100); } catch (InterruptedException e) { }
                     continue; 
                }

                // 1. البحث عن الأعلى أولوية (الأكبر رقماً)
                highestPriorityJob = readyQueue.get(0);
                for (PCB job : readyQueue) {
                    // مقارنة الأولوية: الأكبر هو الأهم
                    if (job.getPriority() > highestPriorityJob.getPriority()) {
                        highestPriorityJob = job;
                    }
                }
                
                // حذفها من القائمة لكي يبدأ تنفيذها
                readyQueue.remove(highestPriorityJob);

                // 2. تطبيق Aging على العمليات المتبقية في الطابور
                // (لأن المعالج اختار غيرها، فهي الآن انتظرت دورة إضافية)
                for (PCB waitingJob : readyQueue) {
                    waitingJob.incrementSkippedCount();
                    
                    // التحقق من شرط المجاعة: هل انتظرنا أكثر مما ينبغي؟
                    if (waitingJob.getSkippedCount() > waitingJob.getStarvationThreshold()) {
                        
                        // تسجيل أن العملية عانت من المجاعة (للتقرير)
                        waitingJob.setStarved(true);
                        
                        // تطبيق Aging: زيادة الأولوية
                        if (waitingJob.getPriority() < 128) {
                            int oldPrio = waitingJob.getPriority();
                            waitingJob.setPriority(waitingJob.getPriority() + 1);
                            System.out.println("   [AGING] Process " + waitingJob.getProcessID() + " Priority increased " + oldPrio + " -> " + waitingJob.getPriority() + " (Starvation Detected)");
                        }
                    }
                }
            }

            // 3. تنفيذ العملية (Non-Preemptive كما هو شائع مع Priority ما لم يذكر العكس)
            if (highestPriorityJob != null) {
                System.out.println("Time " + currentTime + ": CPU Start Process " + highestPriorityJob.getProcessID() + " (Priority: " + highestPriorityJob.getPriority() + ")");
                
                int waitTime = currentTime - 0; // Arrival assumed 0
                highestPriorityJob.setWaitingTime(waitTime);

                // تنفيذ كامل
                currentTime += highestPriorityJob.getBurstTime();
                
                int turnaroundTime = currentTime - 0;
                highestPriorityJob.setTurnaroundTime(turnaroundTime);
                highestPriorityJob.setState("TERMINATED");

                // تحرير الذاكرة
                memoryManager.deallocateMemory(highestPriorityJob.getMemoryRequired());

                terminatedQueue.add(highestPriorityJob);
                
                System.out.println("Time " + currentTime + ": CPU Finished Process " + highestPriorityJob.getProcessID());
            }
        }
    }
    // --- خوارزمية SJF (Non-Preemptive) ---
    public void runSJF() {
        System.out.println("\n*** Starting SJF Scheduler ***");
        
        // نستمر في العمل طالما هناك عمليات في الذاكرة (Ready) أو عمليات لم تكتمل بعد
        // ملاحظة: قد تكون القائمة فارغة مؤقتاً بانتظار الـ Loader، لذا نستخدم شرطاً مرناً
        // هنا سنفترض أننا سنشغل الدالة حتى إنهاء عدد معين من العمليات أو يمكن التحكم بها من الـ Main
        // للتبسيط: سنقوم بحلقة لا نهائية وتتوقف عندما تكون كل القوائم فارغة (سنضبط الشرط في الـ Main لاحقاً)
        
        while (true) {
            PCB shortestJob = null;
            
            // 1. الوصول للـ Ready Queue بشكل آمن (Synchronized)
            synchronized (readyQueue) {
                if (readyQueue.isEmpty()) {
                    // إذا لم تكن هناك عمليات جاهزة، ننتظر قليلاً (CPU Idle)
                    // لكن يجب التأكد هل انتهى البرنامج تماماً أم ننتظر الـ Loader؟
                    // سنترك كسر الحلقة (break) للـ Main أو نضيف شرطاً هنا لاحقاً.
                     try {
                        Thread.sleep(100); 
                    } catch (InterruptedException e) { }
                    
                    // زيادة الوقت لأن الـ CPU عاطل
                    // currentTime++; 
                    continue; 
                }

                // 2. البحث عن أقصر عملية (Logic of SJF)
                // نفترض أن الأولى هي الأقصر ثم نقارن
                shortestJob = readyQueue.get(0);
                for (PCB job : readyQueue) {
                    if (job.getBurstTime() < shortestJob.getBurstTime()) {
                        shortestJob = job;
                    }
                }
                
                // حذف العملية المختارة من القائمة لكي لا يختارها المعالج مرة أخرى
                readyQueue.remove(shortestJob);
            }

            // 3. تنفيذ العملية (Simulation)
            if (shortestJob != null) {
                System.out.println("Time " + currentTime + ": CPU Start Process " + shortestJob.getProcessID() + " (Burst: " + shortestJob.getBurstTime() + ")");
                
                // حساب أوقات الانتظار
                // Waiting Time = Start Time - Arrival Time (0) - (أي وقت سابق للتنفيذ إذا كان Preemptive)
                // في حالتنا: Waiting Time = Current Time - Arrival Time (0)
                int waitTime = currentTime - 0; 
                shortestJob.setWaitingTime(waitTime);

                // تقدم الوقت بمقدار الـ Burst Time (لأنها Non-Preemptive)
                currentTime += shortestJob.getBurstTime();
                
                // تسجيل وقت الانتهاء
                int turnaroundTime = currentTime - 0; // Finish - Arrival
                shortestJob.setTurnaroundTime(turnaroundTime);
                shortestJob.setState("TERMINATED");

                // 4. تحرير الذاكرة (System Call)
                memoryManager.deallocateMemory(shortestJob.getMemoryRequired());

                // إضافة للقائمة المنتهية
                terminatedQueue.add(shortestJob);
                
                System.out.println("Time " + currentTime + ": CPU Finished Process " + shortestJob.getProcessID());
            }
        }
    }
    
public void printStatistics() {
        System.out.println("\n--- Final Statistics ---");
        double totalWait = 0;
        double totalTurnaround = 0;
        
        System.out.println("ID\tBurst\tPrio\tWait\tTurn\tStarved?");
        System.out.println("---------------------------------------------------------");
        
        for (PCB job : terminatedQueue) {
            String starvedMsg = job.isStarved() ? "YES" : "NO"; // هل عانت من المجاعة؟
            
            System.out.println(job.getProcessID() + "\t" + 
                               job.getBurstTime() + "\t" + 
                               job.getPriority() + "\t" + 
                               job.getWaitingTime() + "\t" + 
                               job.getTurnaroundTime() + "\t" + 
                               starvedMsg);
                               
            totalWait += job.getWaitingTime();
            totalTurnaround += job.getTurnaroundTime();
        }
        
         // حساب المتوسط
        if (terminatedQueue.size() > 0) {
            double avgWait = totalWait / terminatedQueue.size();
            double avgTurnaround = totalTurnaround / terminatedQueue.size();
            System.out.println("---------------------------------------------------------");
            System.out.println("Average Waiting Time: " + String.format("%.2f", avgWait));
            System.out.println("Average Turnaround Time: " + String.format("%.2f", avgTurnaround));
        }
    }// ... (باقي الكود لحساب المتوسط) ...
    
    
    // دالة مساعدة لمعرفة هل انتهينا أم لا (تستخدم لكسر الحلقة)
    public int getTerminatedCount() {
        return terminatedQueue.size();
    }
}
