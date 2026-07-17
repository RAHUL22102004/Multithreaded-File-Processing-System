package multithreading.queue;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Thread-safe file queue for Producer-Consumer pattern
 */
public class ConcurrentFileQueue {

    private final BlockingQueue<Path> queue;
    private final int capacity;

    public ConcurrentFileQueue(int capacity) {
        this.capacity = Math.max(capacity, 1);
        this.queue = new LinkedBlockingQueue<>(this.capacity);
    }

    /**
     * Add a single file to the queue (blocking if full)
     */
    public void add(Path file) throws InterruptedException {
        if (file != null) {
            queue.put(file);
        }
    }

    /**
     * Add multiple files to the queue
     */
    public void addAll(List<Path> files) throws InterruptedException {
        if (files == null) return;
        
        for (Path file : files) {
            add(file);  // Uses blocking put
        }
    }

    /**
     * Take a file from the queue (blocks if empty)
     */
    public Path take() throws InterruptedException {
        return queue.take();
    }

    /**
     * Non-blocking poll
     */
    public Path poll() {
        return queue.poll();
    }

    public int size() {
        return queue.size();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public int remainingCapacity() {
        return queue.remainingCapacity();
    }

    public void clear() {
        queue.clear();
    }

    @Override
    public String toString() {
        return String.format("ConcurrentFileQueue[size=%d, capacity=%d, remaining=%d]", 
                size(), capacity, remainingCapacity());
    }
}