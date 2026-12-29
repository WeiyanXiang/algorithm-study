package lmax;

import java.util.HashMap;
import java.util.Map;

/**
 * The business logic: net position per instrument, all in memory. Only one thread ever calls it, so a plain HashMap is
 * enough and there are no locks.
 * <p>
 * It must be deterministic (no clock, no random numbers, no I/O), or a replay would not give the same state.
 */
public class PositionService implements EventHandler {
    private final Map<String, Long> positions = new HashMap<>();

    @Override
    public void onEvent(OrderEvent event, boolean endOfBatch) {
        positions.merge(event.instrument, event.quantity, Long::sum);
    }

    /**
     * Call it only when the pipeline is closed, since the map belongs to the business logic thread.
     */
    public Map<String, Long> positions() {
        return positions;
    }
}
