package lmax;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.LockSupport;

/**
 * Connects the stages: producer, then journal, then business logic. All of them share one ring buffer, so an event is
 * never copied from queue to queue.
 */
public class LmaxPipeline implements AutoCloseable {
    private final AtomicLong journaled = new AtomicLong(-1);
    private final AtomicLong processed = new AtomicLong(-1);
    private final RingBuffer ring;
    private final Journal journal;
    private final EventProcessor journalStage;
    private final EventProcessor logicStage;
    private final Thread journalThread;
    private final Thread logicThread;

    public LmaxPipeline(int ringSize, Journal journal, EventHandler businessLogic) {
        this.journal = journal;
        ring = new RingBuffer(ringSize, processed);
        journalStage = new EventProcessor(ring, ring.published(), journaled, journal);
        logicStage = new EventProcessor(ring, journaled, processed, businessLogic);
        journalThread = new Thread(journalStage, "journal");
        logicThread = new Thread(logicStage, "business-logic");
        journalThread.start();
        logicThread.start();
    }

    /**
     * Call it from one thread only.
     */
    public void submit(String instrument, long quantity) {
        ring.publish(instrument, quantity);
    }

    /**
     * Finishes all submitted events, then stops. Throws if a stage failed.
     */
    @Override
    public void close() throws IOException, InterruptedException {
        while (!ring.isHalted() && processed.get() < ring.published().get()) LockSupport.parkNanos(1000);
        ring.halt();
        journalThread.join();
        logicThread.join();
        journal.close();
        Exception failure = journalStage.failure() != null ? journalStage.failure() : logicStage.failure();
        if (failure != null) throw new IllegalStateException("a stage failed", failure);
    }
}
