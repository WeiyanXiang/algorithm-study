package lmax;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.LockSupport;

/**
 * Runs one handler on one thread. It only handles events that the stage before it (upstream) has finished, and it takes
 * everything that is waiting as one batch, so a slow stage can catch up.
 */
public class EventProcessor implements Runnable {
    private final RingBuffer ring;
    private final AtomicLong upstream;
    private final AtomicLong done;
    private final EventHandler handler;
    private volatile Exception failure;

    public EventProcessor(RingBuffer ring, AtomicLong upstream, AtomicLong done, EventHandler handler) {
        this.ring = ring;
        this.upstream = upstream;
        this.done = done;
        this.handler = handler;
    }

    @Override
    public void run() {
        long next = 0;
        try {
            while (!ring.isHalted()) {
                long available = upstream.get();
                if (next > available) {
                    LockSupport.parkNanos(1);
                    continue;
                }
                for (; next <= available; next++) handler.onEvent(ring.get(next), next == available);
                done.set(available);
            }
        } catch (Exception e) {
            // "done" does not move, so later stages never see the failed batch
            failure = e;
            ring.halt();
        }
    }

    Exception failure() {
        return failure;
    }
}
