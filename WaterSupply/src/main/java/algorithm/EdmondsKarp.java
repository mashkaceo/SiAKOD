package algorithm;

import model.Vershina;
import model.WaterNetwork;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

public class EdmondsKarp {

    public RezultatPotoka findMaxFlow(WaterNetwork network) {
        network.resetFlows();

        OstatSet ostatSet = new OstatSet(network);

        Vershina source = network.getSource();
        Vershina sink = network.getSink();

        if (source == null || sink == null || source == sink) {
            throw new IllegalArgumentException(
                    "Не заданы корректные исток и сток"
            );
        }

        int maxFlow = 0;
        int count = network.getVertices().size();

        while (true) {
            OstatRebro[] parent = new OstatRebro[count];

            if (!bfs(ostatSet, source.getId(), sink.getId(), parent)) {
                break;
            }

            int pathFlow = Integer.MAX_VALUE;

            int current = sink.getId();

            while (current != source.getId()) {
                OstatRebro edge = parent[current];

                pathFlow = Math.min(
                        pathFlow,
                        edge.getCapacity()
                );

                current = edge.getFrom();
            }

            current = sink.getId();

            while (current != source.getId()) {
                OstatRebro edge = parent[current];

                edge.pushFlow(pathFlow);

                current = edge.getFrom();
            }

            maxFlow += pathFlow;
        }

        return new RezultatPotoka(maxFlow, ostatSet);
    }

    private boolean bfs(
            OstatSet ostatSet,
            int source,
            int sink,
            OstatRebro[] parent
    ) {
        Queue<Integer> queue = new ArrayDeque<>();
        boolean[] visited = new boolean[parent.length];

        queue.add(source);
        visited[source] = true;

        while (!queue.isEmpty()) {
            int current = queue.poll();

            for (OstatRebro edge :
                    ostatSet.getAdjacency().get(current)) {

                int next = edge.getTo();

                if (!visited[next] && edge.getCapacity() > 0) {
                    visited[next] = true;
                    parent[next] = edge;

                    if (next == sink) {
                        return true;
                    }

                    queue.add(next);
                }
            }
        }

        return false;
    }
}