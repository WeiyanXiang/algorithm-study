package lmax;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.LockSupport;

/**
 * A fixed array reused in a circle, for one producer thread. There are no locks: each thread writes only its own
 * sequence number and reads the others.
 * <p>
 * Writing the sequence is a volatile write, made after the slot is filled. A thread that sees the new sequence therefore
 * also sees the full contents of the slot.
 */
public class RingBuffer {
    private final OrderEvent[] slots;
    private final int mask;
    private final AtomicLong published = new AtomicLong(-1);
    private final AtomicLong lastConsumer;
    private volatile boolean halted;

    /**
     * @param lastConsumer sequence of the slowest consumer, which the producer must not overtake
     */
    public RingBuffer(int size, AtomicLong lastConsumer) {
        if (Integer.bitCount(size) != 1) throw new IllegalArgumentException("size must be a power of 2");
        this.slots = new OrderEvent[size];
        for (int i = 0; i < size; i++) slots[i] = new OrderEvent();
        this.mask = size - 1;
        this.lastConsumer = lastConsumer;
    }

    public void publish(String instrument, long quantity) {
        long sequence = published.get() + 1;
        // back pressure: wait while the slot still holds an event that has not been consumed
        while (!halted && sequence - slots.length > lastConsumer.get()) LockSupport.parkNanos(1);
        if (halted) throw new IllegalStateException("pipeline has stopped");
        get(sequence).set(instrument, quantity);
        published.set(sequence);
    }

    OrderEvent get(long sequence) {
        // same as sequence % size, but cheaper, because size is a power of 2
        return slots[(int) (sequence & mask)];
    }

    AtomicLong published() {
        return published;
    }

    void halt() {
        halted = true;
    }

    boolean isHalted() {
        return halted;
    }
}
