package multithreading.monitor;

import java.lang.management.*;
import java.util.concurrent.TimeUnit;

public class ThreadMonitor {

    public static void showMonitoring() {
        ThreadMXBean tb = ManagementFactory.getThreadMXBean();
        Runtime runtime = Runtime.getRuntime();

        System.out.println("Total Threads     : " + tb.getThreadCount());
        System.out.println("Peak Threads      : " + tb.getPeakThreadCount());
        System.out.println("Daemon Threads    : " + tb.getDaemonThreadCount());
        System.out.println("Active Threads    : " + Thread.activeCount());

        System.out.println("\n--- Memory Usage ---");
        long used = runtime.totalMemory() - runtime.freeMemory();
        System.out.println("Used Memory       : " + used / (1024 * 1024) + " MB");
        System.out.println("Total Memory      : " + runtime.totalMemory() / (1024 * 1024) + " MB");
        System.out.println("Max Memory        : " + runtime.maxMemory() / (1024 * 1024) + " MB");

        System.out.println("\nTop Threads:");
        ThreadInfo[] threads = tb.getThreadInfo(tb.getAllThreadIds(), 5);
        for (ThreadInfo ti : threads) {
            if (ti != null) {
                System.out.printf("→ %-25s | State: %-12s | CPU Time: %d ms%n",
                        ti.getThreadName(),
                        ti.getThreadState(),
                        TimeUnit.NANOSECONDS.toMillis(tb.getThreadCpuTime(ti.getThreadId())));
            }
        }
    }
}