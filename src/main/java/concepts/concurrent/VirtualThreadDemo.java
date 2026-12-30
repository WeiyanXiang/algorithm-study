package concepts.concurrent;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Java 21: virtual threads. They are cheap, so each task gets its own and there is no pool to size, unlike in
 * {@link ExecutorDemo}. While one waits, the platform thread under it runs another.
 * <p>
 * They help with work that waits (network, database), not with heavy calculation. In Java 21 to 23, waiting inside a
 * synchronized block kept the platform thread busy (pinning). Since Java 24 it does not.
 */
public class VirtualThreadDemo {

    public static int runWaitingTasks(int tasks, Duration wait) {
        AtomicInteger done = new AtomicInteger();
        // ExecutorService is AutoCloseable since 19: close() waits for all the tasks
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < tasks; i++) {
                executor.submit(() -> {
                    Thread.sleep(wait);
                    return done.incrementAndGet();
                });
            }
        }
        return done.get();
    }

    public static void main(String[] args) {
        long start = System.nanoTime();
        int done = runWaitingTasks(10_000, Duration.ofMillis(200));
        // one after another, this would take over 30 minutes
        System.out.println(done + " tasks took " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }
}
