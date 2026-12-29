package lmax;

/**
 * One slot of the ring buffer. It is mutable on purpose: slots are created once and reused, so no garbage is made per
 * order.
 */
public class OrderEvent {
    String instrument;
    long quantity; // positive is a buy, negative is a sell

    void set(String instrument, long quantity) {
        this.instrument = instrument;
        this.quantity = quantity;
    }
}
