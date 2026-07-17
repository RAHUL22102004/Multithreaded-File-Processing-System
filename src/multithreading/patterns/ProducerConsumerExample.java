package multithreading.patterns;

import java.util.*;
import java.util.concurrent.*;

public class ProducerConsumerExample {
    private final BlockingQueue<String> queue = new LinkedBlockingQueue<>(10);
    private volatile boolean running = true;

    class FileProducer implements Runnable {
        private final List<String> files;
        public FileProducer(List<String> files) { this.files = files; }

        public void run() {
            try {
                for (String file : files) {
                    queue.put(file);
                    System.out.println("Producer added: " + file);
                    Thread.sleep(100);
                }
                queue.put("END");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    class FileConsumer implements Runnable {
        private final String name;
        private int count = 0;

        public FileConsumer(String name) { this.name = name; }

        public void run() {
            try {
                while (running) {
                    String file = queue.take();
                    if ("END".equals(file)) {
                        queue.put("END");
                        break;
                    }
                    System.out.println(name + " processing: " + file);
                    Thread.sleep(200);
                    count++;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println(name + " processed " + count + " files");
        }
    }

    public void runExample() throws InterruptedException {
        List<String> files = Arrays.asList("file1.txt", "file2.txt", "file3.txt", "file4.txt", 
                                          "file5.txt", "file6.txt", "file7.txt", "file8.txt");

        Thread producer = new Thread(new FileProducer(files), "Producer");
        Thread c1 = new Thread(new FileConsumer("Consumer-1"));
        Thread c2 = new Thread(new FileConsumer("Consumer-2"));
        Thread c3 = new Thread(new FileConsumer("Consumer-3"));

        producer.start();
        c1.start(); c2.start(); c3.start();

        producer.join();
        c1.join(); c2.join(); c3.join();

        System.out.println("\nProducer-Consumer example completed!");
    }
}