package lmax;

public interface EventHandler {
    /**
     * @param endOfBatch true when no more events are waiting, a good moment for slow work such as a disk sync
     */
    void onEvent(OrderEvent event, boolean endOfBatch) throws Exception;
}
