package model;

public class Pipe {
    private final Vershina from;
    private final Vershina to;

    private int capacity;
    private int flow;
    private boolean closed;

    public Pipe(Vershina from, Vershina to, int capacity) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Вершины не могут быть null");
        }

        if (capacity < 0) {
            throw new IllegalArgumentException("Отрицательная пропускная способность");
        }

        this.from = from;
        this.to = to;
        this.capacity = capacity;
        this.flow = 0;
        this.closed = false;
    }

    public Vershina getFrom() {
        return from;
    }

    public Vershina getTo() {
        return to;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Пропускная способность не может быть отрицательной");
        }

        this.capacity = capacity;
    }

    public int getEffectiveCapacity() {
        return closed ? 0 : capacity;
    }

    public int getFlow() {
        return flow;
    }

    public void setFlow(int flow) {
        this.flow = flow;
    }

    public boolean isClosed() {
        return closed;
    }

    public void setClosed(boolean closed) {
        this.closed = closed;
    }

    public void resetFlow() {
        flow = 0;
    }
}