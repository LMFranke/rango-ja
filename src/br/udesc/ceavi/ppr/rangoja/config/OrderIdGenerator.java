package br.udesc.ceavi.ppr.rangoja.config;

public final class OrderIdGenerator {

    private static final String PREFIX = "PED-";

    private static OrderIdGenerator instance;

    private long sequence;

    private OrderIdGenerator() {
        this.sequence = 0L;
    }

    public static synchronized OrderIdGenerator getInstance() {
        if (instance == null) {
            instance = new OrderIdGenerator();
        }
        return instance;
    }

    public synchronized String nextId() {
        sequence++;
        return String.format("%s%06d", PREFIX, sequence);
    }

    public synchronized long getCurrentSequence() {
        return sequence;
    }

    public synchronized void reset() {
        this.sequence = 0L;
    }
}