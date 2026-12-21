package algorithm;

import model.Pipe;
import model.Vershina;
import model.WaterNetwork;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class MinRazrez {

    public List<Pipe> findMinCut(
            WaterNetwork network,
            OstatSet ostatSet
    ) {
        Set<Integer> reachable = findReachable(
                network.getSource().getId(),
                ostatSet,
                network.getVertices().size()
        );

        List<Pipe> cutPipes = new ArrayList<>();

        for (Pipe pipe : network.getPipes()) {
            int from = pipe.getFrom().getId();
            int to = pipe.getTo().getId();

            if (reachable.contains(from)
                    && !reachable.contains(to)
                    && pipe.getEffectiveCapacity() > 0) {

                cutPipes.add(pipe);
            }
        }

        return cutPipes;
    }

    private Set<Integer> findReachable(
            int source,
            OstatSet ostatSet,
            int count
    ) {
        Set<Integer> visited = new HashSet<>();
        Queue<Integer> queue = new ArrayDeque<>();

        queue.add(source);
        visited.add(source);

        while (!queue.isEmpty()) {
            int current = queue.poll();

            for (OstatRebro edge :
                    ostatSet.getAdjacency().get(current)) {

                int next = edge.getTo();

                if (edge.getCapacity() > 0 && !visited.contains(next)) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }

        return visited;
    }
}