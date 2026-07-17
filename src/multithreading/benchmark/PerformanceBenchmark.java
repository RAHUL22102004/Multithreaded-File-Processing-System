package multithreading.benchmark;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import multithreading.manager.FileProcessingManager;

public class PerformanceBenchmark {

    public static void runBenchmark(String directoryPath) throws Exception {
        System.out.println("\n🚀 Running Performance Benchmark...\n");

        int[] threadCounts = {1, 2, 4, 8};
        Map<Integer, Long> results = new LinkedHashMap<>();

        for (int threads : threadCounts) {
            System.out.println("Testing with " + threads + " threads...");
            long startTime = System.currentTimeMillis();

            FileProcessingManager manager = new FileProcessingManager(threads);
            manager.processDirectory(directoryPath);
            manager.shutdown();

            long duration = System.currentTimeMillis() - startTime;
            results.put(threads, duration);

            System.out.println("Completed with " + threads + " threads in " + duration + " ms\n");
            Thread.sleep(1000);
        }

        printBenchmarkResults(results);
    }

    private static void printBenchmarkResults(Map<Integer, Long> results) {
        System.out.println("=".repeat(60));
        System.out.println("📊 PERFORMANCE BENCHMARK RESULTS");
        System.out.println("=".repeat(60));
        System.out.printf("%-8s | %-12s | %-10s | %-10s%n", 
                         "Threads", "Time (ms)", "Speedup", "Efficiency");

        long singleThreadTime = results.get(1);

        for (Map.Entry<Integer, Long> entry : results.entrySet()) {
            int threads = entry.getKey();
            long time = entry.getValue();
            double speedup = (double) singleThreadTime / time;
            double efficiency = (speedup / threads) * 100;

            System.out.printf("%-8d | %-12d | %-9.2fx | %-9.1f%%%n", 
                            threads, time, speedup, efficiency);
        }

        System.out.println("\n🎯 RECOMMENDATION:");
        System.out.println("→ Best Performance : " + getBestPerformance(results));
        System.out.println("→ Optimal Threads  : 4 - 8 (depending on CPU cores)");
    }

    private static String getBestPerformance(Map<Integer, Long> results) {
        int bestThreads = 1;
        long bestTime = Long.MAX_VALUE;
        for (Map.Entry<Integer, Long> e : results.entrySet()) {
            if (e.getValue() < bestTime) {
                bestTime = e.getValue();
                bestThreads = e.getKey();
            }
        }
        return bestThreads + " threads (" + bestTime + " ms)";
    }
}