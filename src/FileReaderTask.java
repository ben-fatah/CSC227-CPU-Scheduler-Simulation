import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

public class FileReaderTask implements Runnable {

    private String fileName;
    private List<PCB> jobQueue; // مرجع للقائمة المشتركة

    // Constructor: نمرر له اسم الملف والقائمة التي سيخزن فيها
    public FileReaderTask(String fileName, List<PCB> jobQueue) {
        this.fileName = fileName;
        this.jobQueue = jobQueue;
    }

    @Override
    public void run() {
        System.out.println("--> Start reading file: " + fileName);
        
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                // تجاهل الأسطر الفارغة أو التي لا تبدأ برقم (لتجنب الأخطاء)
                line = line.trim();
                if (line.isEmpty() || !Character.isDigit(line.charAt(0))) {
                    continue;
                }

                // تحليل السطر حسب الصيغة: ID:Burst:Priority;Memory
                // مثال: 1:25:4;500
                
                // الخطوة 1: فصل الذاكرة عن باقي البيانات باستخدام الفاصلة المنقوطة ";"
                // النتيجة: part1 = "1:25:4" و part2 = "500"
                String[] parts = line.split(";");
                
                if (parts.length == 2) {
                    int memory = Integer.parseInt(parts[1].trim());

                    // الخطوة 2: فصل البيانات المتبقية باستخدام النقطتين ":"
                    // النتيجة: subParts = ["1", "25", "4"]
                    String[] subParts = parts[0].split(":");

                    if (subParts.length == 3) {
                        int id = Integer.parseInt(subParts[0].trim());
                        int burst = Integer.parseInt(subParts[1].trim());
                        int priority = Integer.parseInt(subParts[2].trim());

                        // إنشاء كائن PCB جديد
                        PCB newJob = new PCB(id, burst, priority, memory);

                        // إضافة العملية إلى طابور العمليات (Job Queue)
                        // يفضل استخدام synchronized لضمان الأمان عند استخدام Threads متعددة
                        synchronized (jobQueue) {
                            jobQueue.add(newJob);
                        }
                        
                        // طباعة للتأكد (اختياري)
                        System.out.println("Read Job: " + newJob);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
        
        System.out.println("--> Finished reading file. Total jobs: " + jobQueue.size());
    }
}