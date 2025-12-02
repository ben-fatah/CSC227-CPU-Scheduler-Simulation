import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

public class FileReaderTask implements Runnable {
    
    private String fileName;
    private List<PCB> jobQueue;
    
    public FileReaderTask(String fileName, List<PCB> jobQueue) {
        this.fileName = fileName;
        this.jobQueue = jobQueue;
    }
    

    public void run() {
        System.out.println("--> Start reading file: " + fileName);
        
        int lineNumber = 0;
        int validJobs = 0;
        int skippedLines = 0;
        
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            
            while ((line = br.readLine()) != null) {
                lineNumber++;
                
                // Skip empty lines
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                
                // Skip comment lines
                if (line.startsWith("#") || line.startsWith("//")) {
                    continue;
                }
                
                // Skip lines not starting with digit
                if (!Character.isDigit(line.charAt(0))) {
                    System.err.println("⚠️ Line " + lineNumber + " skipped: Doesn't start with digit");
                    skippedLines++;
                    continue;
                }
                
                // Try to parse this line
                try {
                    // Split by semicolon
                    String[] parts = line.split(";");
                    if (parts.length != 2) {
                        System.err.println("⚠️ Line " + lineNumber + " skipped: Wrong format (expected ID:Burst:Priority;Memory)");
                        System.err.println("   Raw line: " + line);
                        skippedLines++;
                        continue;
                    }
                    
                    // Parse memory
                    int memory = Integer.parseInt(parts[1].trim());
                    
                    // Split by colon
                    String[] subParts = parts[0].split(":");
                    if (subParts.length != 3) {
                        System.err.println("⚠️ Line " + lineNumber + " skipped: Wrong format (expected ID:Burst:Priority)");
                        System.err.println("   Raw line: " + line);
                        skippedLines++;
                        continue;
                    }
                    
                    // Parse ID, Burst, Priority (with trim to handle spaces)
                    int id = Integer.parseInt(subParts[0].trim());
                    int burst = Integer.parseInt(subParts[1].trim());
                    int priority = Integer.parseInt(subParts[2].trim());
                    
                    // Validate values
                    if (id <= 0) {
                        System.err.println("⚠️ Line " + lineNumber + " skipped: ID must be positive, got " + id);
                        System.err.println("   Raw line: " + line);
                        skippedLines++;
                        continue;
                    }
                    
                    if (burst <= 0) {
                        System.err.println("⚠️ Line " + lineNumber + " skipped: Burst time must be positive, got " + burst);
                        System.err.println("   Raw line: " + line);
                        skippedLines++;
                        continue;
                    }
                    
                    if (priority < 1 || priority > 128) {
                        System.err.println("⚠️ Line " + lineNumber + " skipped: Priority must be 1-128, got " + priority);
                        System.err.println("   Raw line: " + line);
                        skippedLines++;
                        continue;
                    }
                    
                    if (memory <= 0) {
                        System.err.println("⚠️ Line " + lineNumber + " skipped: Memory must be positive, got " + memory);
                        System.err.println("   Raw line: " + line);
                        skippedLines++;
                        continue;
                    }
                    
                    if (memory > 2048) {
                        System.err.println("   ⚠️ WARNING: Process " + id + " requires " + memory + "MB but total memory is only 2048MB!");
                    }
                    
                    // Everything is valid - create PCB
                    PCB newJob = new PCB(id, burst, priority, memory);
                    synchronized (jobQueue) {
                        jobQueue.add(newJob);
                    }
                    
                    System.out.println("✅ Line " + lineNumber + ": " + newJob);
                    validJobs++;
                    
                } catch (NumberFormatException e) {
                    // Catch when parsing numbers fails
                    System.err.println("⚠️ Line " + lineNumber + " skipped: Invalid number format");
                    System.err.println("   Raw line: " + line);
                    System.err.println("   Error: " + e.getMessage());
                    skippedLines++;
                } catch (Exception e) {
                    // Catch any other unexpected errors
                    System.err.println("⚠️ Line " + lineNumber + " skipped: Unexpected error");
                    System.err.println("   Raw line: " + line);
                    e.printStackTrace();
                    skippedLines++;
                }
            }
            
        } catch (IOException e) {
            System.err.println("❌ FATAL: Cannot read file '" + fileName + "': " + e.getMessage());
            return;
        }
        
        System.out.println("\n=== FILE READING SUMMARY ===");
        System.out.println("Total lines read: " + lineNumber);
        System.out.println("Valid jobs loaded: " + validJobs);
        System.out.println("Lines skipped: " + skippedLines);
        System.out.println("--> Finished reading file.");
    }
}
