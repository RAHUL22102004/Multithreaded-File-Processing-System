package multithreading.manager;

import multithreading.tasks.FileProcessorTask;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;

public class FileProcessingManager {
    private final ExecutorService threadPool;
    private final BlockingQueue<Path> fileQueue = new LinkedBlockingQueue<>();
    private final List<Future<Map<String, Object>>> futures = new CopyOnWriteArrayList<>();
    private final AtomicInteger processedFiles = new AtomicInteger(0);
    private final AtomicInteger failedFiles = new AtomicInteger(0);
    private long totalProcessingTime = 0;
    private long totalFileSize = 0;

    public FileProcessingManager(int threadPoolSize) {
        this.threadPool = Executors.newFixedThreadPool(threadPoolSize,
                r -> new Thread(r, "FileProcessor-" + System.currentTimeMillis()));
    }

    public void processDirectory(String directoryPath) throws IOException, InterruptedException {
        System.out.println("Scanning directory: " + directoryPath);

        List<Path> files = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(Paths.get(directoryPath))) {
            paths.filter(Files::isRegularFile)
                 .filter(p -> p.toString().matches(".*\\.(txt|csv|log)$"))
                 .forEach(files::add);
        }

        System.out.println("✅ Found " + files.size() + " files to process.");

        if (files.isEmpty()) return;

        fileQueue.addAll(files);
        startProcessing();

        awaitCompletion();
        generateReport();
    }

    private void startProcessing() {
        while (!fileQueue.isEmpty()) {
            Path file = fileQueue.poll();
            if (file != null) {
                Future<Map<String, Object>> future = threadPool.submit(
                    new FileProcessorTask(file, processedFiles));
                futures.add(future);
            }
        }
    }

    private void awaitCompletion() throws InterruptedException {
        int total = futures.size();
        while (processedFiles.get() + failedFiles.get() < total) {
            System.out.printf("Progress: %d/%d (%.1f%%)%n", 
                processedFiles.get(), total, (double) processedFiles.get() / total * 100);
            Thread.sleep(600);
        }
    }

    private void generateReport() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("📊 FINAL PROCESSING REPORT");
        System.out.println("=".repeat(40));
        System.out.println("Total Files Processed : " + processedFiles.get());
        System.out.println("Failed Files          : " + failedFiles.get());
        System.out.println("Total Processing Time : " + totalProcessingTime + " ms");
        System.out.println("Total Data Processed  : " + formatSize(totalFileSize));
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        return String.format("%.2f KB", bytes / 1024.0);
    }

    public void shutdown() {
        threadPool.shutdown();
        try {
            if (!threadPool.awaitTermination(30, TimeUnit.SECONDS)) {
                threadPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            threadPool.shutdownNow();
        }
        System.out.println("✅ Thread Pool Shutdown Complete.");
    }
}