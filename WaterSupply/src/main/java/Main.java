import model.Vershina;
import model.WaterNetwork;
import algorithm.EdmondsKarp;
import algorithm.RezultatPotoka;
import algorithm.MinRazrez;
import model.Pipe;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        WaterNetwork network = new WaterNetwork();

        Vershina source = network.addVertex("Резервуар", 80, 250);
        Vershina a = network.addVertex("Станция A", 280, 100);
        Vershina b = network.addVertex("Станция B", 280, 400);
        Vershina c = network.addVertex("Станция C", 500, 100);
        Vershina d = network.addVertex("Станция D", 500, 400);
        Vershina sink = network.addVertex("Посёлок", 700, 250);

        network.setSource(source);
        network.setSink(sink);

        network.addPipe(source, a, 16);
        network.addPipe(source, b, 13);
        network.addPipe(a, b, 10);
        network.addPipe(a, c, 12);
        network.addPipe(b, d, 14);
        network.addPipe(c, b, 9);
        network.addPipe(d, c, 7);
        network.addPipe(c, sink, 20);
        network.addPipe(d, sink, 4);

        System.out.println("Количество вершин: "
                + network.getVertices().size());

        System.out.println("Количество труб: "
                + network.getPipes().size());
        EdmondsKarp algorithm = new EdmondsKarp();

        RezultatPotoka result = algorithm.findMaxFlow(network);

        System.out.println("Максимальный поток: "
                + result.getMaxFlow());
        MinRazrez minRazrez = new MinRazrez();

        List<Pipe> cutPipes = minRazrez.findMinCut(
                network,
                result.getOstatSet()
        );

        System.out.println("Минимальный разрез:");

        for (Pipe pipe : cutPipes) {
            System.out.println(
                    pipe.getFrom().getName()
                            + " -> "
                            + pipe.getTo().getName()
                            + " (" + pipe.getCapacity() + ")"
            );
        }
    }

}