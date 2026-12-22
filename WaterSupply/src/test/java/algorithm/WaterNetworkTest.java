
package algorithm;

import model.Pipe;
import model.Vershina;
import model.WaterNetwork;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WaterNetworkTest {

    private WaterNetwork createNetwork() {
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

        return network;
    }

    @Test
    void testMaxFlow() {
        WaterNetwork network = createNetwork();

        EdmondsKarp algorithm = new EdmondsKarp();

        RezultatPotoka result = algorithm.findMaxFlow(network);

        assertEquals(23, result.getMaxFlow());
    }

    @Test
    void testMinCut() {
        WaterNetwork network = createNetwork();

        EdmondsKarp algorithm = new EdmondsKarp();
        RezultatPotoka result = algorithm.findMaxFlow(network);

        MinRazrez minRazrez = new MinRazrez();

        List<Pipe> cut = minRazrez.findMinCut(
                network,
                result.getOstatSet()
        );

        int cutCapacity = cut.stream()
                .mapToInt(Pipe::getCapacity)
                .sum();

        assertEquals(23, cutCapacity);
    }

    @Test
    void testClosedPipe() {
        WaterNetwork network = createNetwork();

        network.getPipes().get(0).setClosed(true);

        EdmondsKarp algorithm = new EdmondsKarp();

        RezultatPotoka result = algorithm.findMaxFlow(network);

        assertEquals(11, result.getMaxFlow());
    }

    @Test
    void testChangedCapacity() {
        WaterNetwork network = createNetwork();

        network.getPipes().get(0).setCapacity(5);

        EdmondsKarp algorithm = new EdmondsKarp();

        RezultatPotoka result = algorithm.findMaxFlow(network);

        assertEquals(16, result.getMaxFlow());
    }

    @Test
    void testNoAvailablePath() {
        WaterNetwork network = createNetwork();

        network.getPipes().get(0).setClosed(true);
        network.getPipes().get(1).setClosed(true);

        EdmondsKarp algorithm = new EdmondsKarp();

        RezultatPotoka result = algorithm.findMaxFlow(network);

        assertEquals(0, result.getMaxFlow());
    }

    @Test
    void testNegativeCapacity() {
        WaterNetwork network = createNetwork();

        Pipe pipe = network.getPipes().get(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> pipe.setCapacity(-5)
        );
    }
}
