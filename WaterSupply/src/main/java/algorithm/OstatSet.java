package algorithm;

import model.Pipe;
import model.Vershina;
import model.WaterNetwork;

import java.util.ArrayList;
import java.util.List;

public class OstatSet {
    private final List<List<OstatRebro>> adjacency;

    public OstatSet(WaterNetwork network) {
        int count = network.getVertices().size();

        adjacency = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            adjacency.add(new ArrayList<>());
        }

        for (Pipe pipe : network.getPipes()) {
            addEdge(
                    pipe.getFrom().getId(),
                    pipe.getTo().getId(),
                    pipe.getEffectiveCapacity(),
                    pipe
            );
        }
    }

    private void addEdge(int from, int to, int capacity, Pipe pipe) {
        OstatRebro forward = new OstatRebro(
                from, to, capacity, pipe, true
        );

        OstatRebro backward = new OstatRebro(
                to, from, 0, pipe, false
        );

        forward.setReverse(backward);
        backward.setReverse(forward);

        adjacency.get(from).add(forward);
        adjacency.get(to).add(backward);
    }

    public List<OstatRebro> getEdgesFrom(Vershina vertex) {
        return adjacency.get(vertex.getId());
    }

    public List<List<OstatRebro>> getAdjacency() {
        return adjacency;
    }
}