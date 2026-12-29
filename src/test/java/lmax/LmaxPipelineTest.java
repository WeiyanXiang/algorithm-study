package lmax;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class LmaxPipelineTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test(timeout = 20_000)
    public void keepsOrderAndLosesNothingWhenTheRingWraps() throws Exception {
        List<Long> seen = new ArrayList<>();
        List<Long> expected = new ArrayList<>();
        // 8 slots for 5000 events, so the producer has to wait for free slots
        try (LmaxPipeline pipeline = new LmaxPipeline(8, new Journal(folder.newFile()), (e, end) -> seen.add(e.quantity))) {
            for (long i = 0; i < 5000; i++) {
                pipeline.submit("AAA", i);
                expected.add(i);
            }
        }
        assertEquals(expected, seen);
    }

    @Test(timeout = 20_000)
    public void replayRebuildsTheSameState() throws Exception {
        File file = folder.newFile();
        PositionService live = new PositionService();
        try (LmaxPipeline pipeline = new LmaxPipeline(64, new Journal(file), live)) {
            pipeline.submit("AAA", 100);
            pipeline.submit("BBB", 50);
            pipeline.submit("AAA", -30);
        }
        PositionService recovered = new PositionService();
        Journal.replay(file, recovered);

        assertEquals(Long.valueOf(70), live.positions().get("AAA"));
        assertEquals(live.positions(), recovered.positions());
    }

    @Test(timeout = 20_000)
    public void businessLogicNeverSeesAnEventThatWasNotJournaled() throws Exception {
        Journal broken = new Journal(folder.newFile()) {
            @Override
            public void onEvent(OrderEvent event, boolean endOfBatch) throws IOException {
                throw new IOException("disk full");
            }
        };
        PositionService service = new PositionService();
        LmaxPipeline pipeline = new LmaxPipeline(8, broken, service);
        pipeline.submit("AAA", 100);
        try {
            pipeline.close();
            fail("the failure must be reported");
        } catch (IllegalStateException e) {
            assertEquals("disk full", e.getCause().getMessage());
        }
        assertTrue(service.positions().isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void sizeMustBeAPowerOfTwo() {
        new RingBuffer(6, null);
    }
}
