import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        List<PCB> jobQueue = Collections.synchronizedList(new ArrayList<>());
        List<PCB> readyQueue = Collections.synchronizedList(new ArrayList<>());
        MemoryManager memManager = new MemoryManager(2048);

        // 1. قراءة الملف
        FileReaderTask fileReader = new FileReaderTask("job.txt", jobQueue);
        Thread readerThread = new Thread(fileReader);
        readerThread.start();
        
        try { readerThread.join(); } catch (InterruptedException e) { }
        int totalJobs = jobQueue.size(); // نحفظ العدد الكلي للعمليات
        System.out.println("Total Jobs Loaded: " + totalJobs);

        // 2. تشغيل الـ Loader
        LoaderTask loader = new LoaderTask(jobQueue, readyQueue, memManager);
        Thread loaderThread = new Thread(loader);
        loaderThread.start();

        // 3. إعداد المجدول واختيار الخوارزمية
        Scheduler scheduler = new Scheduler(readyQueue, memManager);
        
        Scanner scanner = new Scanner(System.in);
        System.out.println("Choose Algorithm: 1) SJF  2) Round Robin  3) Priority");
        int choice = scanner.nextInt();

        if (choice == 1) {
            // تشغيل SJF في Thread منفصل أو في الـ Main (المشروع يقول Main performs scheduling) 
            // لكن بما أن الـ SJF لدينا لديه حلقة while(true)، سنحتاج لشرط توقف
            
            // سنقوم بتعديل بسيط في Scheduler لنتحقق من العدد
            new Thread(() -> {
                scheduler.runSJF();
            }).start();
         } else if (choice == 2) {
             new Thread(() -> {
                scheduler.runRR();
            }).start();
        } else if (choice == 3) {
            new Thread(() -> {
                scheduler.runPriority();
            }).start();
        } else {
            System.out.println("Invalid choice. Exiting...");
            System.exit(1);
        }


        // مراقبة لإنهاء البرنامج (Optional Monitor Loop)
        while (scheduler.getTerminatedCount() < totalJobs) {
            try { Thread.sleep(1000); } catch (InterruptedException e) { }
        }
        
        // إيقاف الـ Loader (اختياري، لأنه سيتوقف عندما تفرغ الـ JobQueue)
        // طباعة النتائج
        scheduler.printStatistics();
        System.exit(0);
    }
}