package model;

import java.util.ArrayList;
import java.util.List;

public class WaterNetwork {
    private final List<Vershina> vertices = new ArrayList<>();
    private final List<Pipe> pipes = new ArrayList<>();

    private Vershina source;
    private Vershina sink;

    public Vershina addVertex(String name, int x, int y) {
        Vershina vertex = new Vershina(vertices.size(), name, x, y);
        vertices.add(vertex);
        return vertex;
    }

    public void addPipe(Vershina from, Vershina to, int capacity) {
        if (!vertices.contains(from) || !vertices.contains(to)) {
            throw new IllegalArgumentException("Вершины отсутствуют в сети");
        }

        pipes.add(new Pipe(from, to, capacity));
    }

    public List<Vershina> getVertices() {
        return List.copyOf(vertices);
    }

    public List<Pipe> getPipes() {
        return List.copyOf(pipes);
    }

    public Vershina getSource() {
        return source;
    }

    public void setSource(Vershina source) {
        this.source = source;
    }

    public Vershina getSink() {
        return sink;
    }

    public void setSink(Vershina sink) {
        this.sink = sink;
    }

    public void resetFlows() {
        for (Pipe pipe : pipes) {
            pipe.resetFlow();
        }
    }
}