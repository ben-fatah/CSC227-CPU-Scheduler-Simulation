public class PCB {
    // --- المعلومات الأساسية المطلوبة في المشروع  ---
    private int processID;
    private int burstTime;       // وقت التنفيذ الكلي المطلوب
    private int priority;        // الأولوية (1 إلى 128)
    private int memoryRequired;  // الذاكرة المطلوبة بالميجابايت
    
    // --- حقول لإدارة الحالة والإحصائيات  ---
    private String state;        // "NEW", "READY", "RUNNING", "TERMINATED"
    private int waitingTime;     // إجمالي وقت الانتظار
    private int turnaroundTime;  // وقت الدوران (وقت الانتهاء - وقت الوصول)
    
    // --- حقول إضافية مساعدة  ---
    private int remainingTime;   // كم تبقى من الوقت للانتهاء (مهم جداً للمحاكاة)
    private int arrivalTime;     // وقت الوصول (في هذا المشروع كلهم يصلون عند 0)
    private int startTime;       // متى بدأت العملية التنفيذ لأول مرة
    private int finishTime;      // متى انتهت العملية تماماً

    // --- Constructor ---
    public PCB(int processID, int burstTime, int priority, int memoryRequired) {
        this.processID = processID;
        this.burstTime = burstTime;
        this.priority = priority;
        this.memoryRequired = memoryRequired;
        
        // القيم الافتراضية عند الإنشاء
        this.state = "NEW";
        this.remainingTime = burstTime; // في البداية، الوقت المتبقي هو نفس وقت التنفيذ
        this.arrivalTime = 0; // حسب نص المشروع كلهم يصلون في الوقت 0 [cite: 8]
        this.waitingTime = 0;
        this.turnaroundTime = 0;

    }
    // --- إضافات لخوارزمية Priority ---
    private int starvationThreshold; // الحد المسموح للانتظار (يساوي عدد العمليات وقت الوصول)
    private int skippedCount;        // كم مرة تخطى المعالج هذه العملية واختار غيرها؟
    private boolean isStarved;       // هل تعرضت للمجاعة؟

    // Setters and Getters
    public void setStarvationThreshold(int count) { this.starvationThreshold = count; }
    public int getStarvationThreshold() { return starvationThreshold; }

    public int getSkippedCount() { return skippedCount; }
    public void incrementSkippedCount() { this.skippedCount++; }
    public void resetSkippedCount() { this.skippedCount = 0; }

    public boolean isStarved() { return isStarved; }
    public void setStarved(boolean starved) { this.isStarved = starved; }

    // --- Getters and Setters (أمثلة لبعض الدوال المهمة) ---

    public int getProcessID() { return processID; }
    
    public int getBurstTime() { return burstTime; }
    
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; } // نحتاجها للـ Aging

    public int getMemoryRequired() { return memoryRequired; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public int getRemainingTime() { return remainingTime; }
    public void setRemainingTime(int remainingTime) { this.remainingTime = remainingTime; }
    
    public int getWaitingTime() { return waitingTime; }
    public void setWaitingTime(int waitingTime) { this.waitingTime = waitingTime; }
    
    public int getTurnaroundTime() { return turnaroundTime; }
    public void setTurnaroundTime(int turnaroundTime) { this.turnaroundTime = turnaroundTime; }

    // دالة مفيدة لطباعة معلومات العملية
    @Override
    public String toString() {
        return "Process " + processID + " [State: " + state + ", Rem: " + remainingTime + "]";
    }
}