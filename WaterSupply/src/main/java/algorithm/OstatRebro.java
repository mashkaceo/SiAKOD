package algorithm;

import model.Pipe;

public class OstatRebro {
    private final int from;
    private final int to;
    private int capacity;

    private OstatRebro reverse;
    private final Pipe originalPipe;
    private final boolean forward;

    public OstatRebro(int from, int to, int capacity,
                        Pipe originalPipe, boolean forward) {
        this.from = from;
        this.to = to;
        this.capacity = capacity;
        this.originalPipe = originalPipe;
        this.forward = forward;
    }

    public int getFrom() {
        return from;
    }

    public int getTo() {
        return to;
    }

    public int getCapacity() {
        return capacity;
    }

    public OstatRebro getReverse() {
        return reverse;
    }

    public void setReverse(OstatRebro reverse) {
        this.reverse = reverse;
    }

    public boolean isAvailable() {
        return capacity > 0;
    }

    public void pushFlow(int amount) {
        if (amount <= 0 || amount > capacity) {
            throw new IllegalArgumentException("Некорректная величина потока");
        }

        capacity -= amount;
        reverse.capacity += amount;

        if (forward) {
            originalPipe.setFlow(originalPipe.getFlow() + amount);
        } else {
            originalPipe.setFlow(originalPipe.getFlow() - amount);
        }
    }
}