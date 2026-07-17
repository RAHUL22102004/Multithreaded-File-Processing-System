package multithreading;

import java.io.*;
import java.lang.management.*;
import java.util.*;
import java.util.concurrent.*;
import multithreading.manager.FileProcessingManager;
import multithreading.patterns.ProducerConsumerExample;

public class MultithreadedFileProcessor {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== MULTITHREADED FILE PROCESSING SYSTEM ===\n");

        while (true) {
            System.out.println("1. Process Directory (Thread Pool)");
            System.out.println("2. Producer-Consumer Example");
            System.out.println("3. Real Thread Monitoring");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = scanner.nextInt();
                scanner.nextLine();
            } catch (Exception e) {
                scanner.nextLine();
                System.out.println("Invalid input!");
                continue;
            }

            try {
                switch (choice) {
                    case 1:
                        processDirectory(scanner);
                        break;
                    case 2:
                        runProducerConsumer();
                        break;
                    case 3:
                        showRealThreadMonitoring();
                        break;
                    case 4:
                        System.out.println("Exiting... Thank you!");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid choice!");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println("=====================================\n");
        }
    }

    private static void processDirectory(Scanner scanner) throws Exception {
        System.out.print("Enter directory path: ");
        String dirPath = scanner.nextLine().trim();
        
        if (dirPath.startsWith("\"") && dirPath.endsWith("\"")) {
            dirPath = dirPath.substring(1, dirPath.length() - 1).trim();
        }
        if (dirPath.isEmpty()) {
            dirPath = "test_files";
        }

        System.out.print("Enter thread pool size (4-8 recommended): ");
        String sizeStr = scanner.nextLine().trim();
        int poolSize = sizeStr.isEmpty() ? 4 : Integer.parseInt(sizeStr);

        System.out.println("Starting processing: " + dirPath);

        FileProcessingManager manager = new FileProcessingManager(poolSize);
        manager.processDirectory(dirPath);
        manager.shutdown();
    }

    private static void runProducerConsumer() throws InterruptedException {
        System.out.println("\n=== Starting Producer-Consumer Example ===\n");
        ProducerConsumerExample example = new ProducerConsumerExample();
        example.runExample();
    }

    private static void showRealThreadMonitoring() {
        System.out.println("\n=== REAL THREAD MONITORING ===\n");

        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        ThreadInfo[] threadInfos = threadMXBean.getThreadInfo(threadMXBean.getAllThreadIds());

        System.out.println("Total Threads: " + threadInfos.length);
        System.out.println("Active Threads: " + Thread.activeCount());
        System.out.println("Peak Threads   : " + threadMXBean.getPeakThreadCount());
        System.out.println("------------------------------------------------");

        int count = 0;
        for (ThreadInfo info : threadInfos) {
            if (count >= 8) break; // Show only first 8 threads
            if (info != null) {
                System.out.printf("%-25s | %-12s | %s%n", 
                    info.getThreadName(), 
                    info.getThreadState(), 
                    info.getLockName() != null ? "Waiting" : "Running");
            }
            count++;
        }

        System.out.println("\nCPU & Memory Info:");
        Runtime runtime = Runtime.getRuntime();
        System.out.println("Used Memory : " + (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024) + " MB");
        System.out.println("Total Memory: " + runtime.totalMemory() / (1024 * 1024) + " MB");
    }
}