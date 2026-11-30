
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class HashRingTest {

    public static void main(String[] args) {

        testEmptyRing();
        testSingleServer();
        testFindServer();
        testWrapAround();
        testExactHash();
        testCollision();
        testAddServer();
        testRemoveServer();
        testVirtualPoints();
        testRemoveLastServer();
        testDuplicateServer();
        testMissingServer();
        testBaseline();

        System.out.println("Все тесты хеш-кольца пройдены");
    }

    private static long testHash(String value) {
        return switch (value) {
            case "A:0" -> 20;
            case "B:0" -> 70;
            case "C:0" -> 40;

            case "room1" -> 10;
            case "room2" -> 30;
            case "room3" -> 90;
            case "room4" -> 70;

            default -> HashFunction.hash(value);
        };
    }

    private static HashRing createRing() {
        return new HashRing(HashRingTest::testHash);
    }

    private static void check(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(
                    "Ожидалось: " + expected
                            + ", получено: " + actual
            );
        }
    }

    private static void testEmptyRing() {
        HashRing ring = createRing();

        check(0, ring.size());
        check(null, ring.findServer("room1"));
    }

    private static void testSingleServer() {
        HashRing ring = createRing();

        ring.addServer("A", 1);

        check("A", ring.findServer("room1"));
        check("A", ring.findServer("room2"));
        check("A", ring.findServer("room3"));
    }

    private static void testFindServer() {
        HashRing ring = createRing();

        ring.addServer("A", 1);
        ring.addServer("B", 1);

        check("A", ring.findServer("room1"));
        check("B", ring.findServer("room2"));
    }

    private static void testWrapAround() {
        HashRing ring = createRing();

        ring.addServer("A", 1);
        ring.addServer("B", 1);

        check("A", ring.findServer("room3"));
    }

    private static void testExactHash() {
        HashRing ring = createRing();

        ring.addServer("A", 1);
        ring.addServer("B", 1);

        check("A", ring.findServerByHash(20));
        check("B", ring.findServerByHash(70));
        check("B", ring.findServer("room4"));
    }

    private static void testCollision() {
        HashRing ring = new HashRing(value -> 50L);

        ring.addServer("B", 2);
        ring.addServer("A", 3);

        check(5, ring.size());
        check("A", ring.findServer("room1"));

        ring.removeServer("A");

        check(2, ring.size());
        check("B", ring.findServer("room1"));

        ring.removeServer("B");

        check(0, ring.size());
        check(null, ring.findServer("room1"));
    }

    private static void testAddServer() {
        HashRing ring = createRing();

        ring.addRoom("room1");
        ring.addRoom("room2");
        ring.addRoom("room3");

        ring.addServer("A", 1);
        ring.addServer("B", 1);

        check(List.of("room2"), ring.addServer("C", 1));

        check("A", ring.findServer("room1"));
        check("C", ring.findServer("room2"));
        check("A", ring.findServer("room3"));
    }

    private static void testRemoveServer() {
        HashRing ring = createRing();

        ring.addRoom("room1");
        ring.addRoom("room2");
        ring.addRoom("room3");

        ring.addServer("A", 1);
        ring.addServer("B", 1);
        ring.addServer("C", 1);

        check(List.of("room2"), ring.removeServer("C"));

        check("A", ring.findServer("room1"));
        check("B", ring.findServer("room2"));
        check("A", ring.findServer("room3"));
    }

    private static void testVirtualPoints() {
        HashRing ring = createRing();

        ring.addServer("A", 10);
        ring.addServer("B", 5);

        check(15, ring.size());

        ring.removeServer("A");

        check(5, ring.size());

        for (int i = 0; i < 100; i++) {
            check("B", ring.findServer("room" + i));
        }

        ring.removeServer("B");

        check(0, ring.size());
    }

    private static void testRemoveLastServer() {
        HashRing ring = createRing();

        ring.addRoom("room1");
        ring.addRoom("room2");

        check(
                List.of("room1", "room2"),
                ring.addServer("A", 3)
        );

        check(
                List.of("room1", "room2"),
                ring.removeServer("A")
        );

        check(null, ring.findServer("room1"));
        check(null, ring.findServer("room2"));
        check(0, ring.size());
    }

    private static void testDuplicateServer() {
        HashRing ring = createRing();

        ring.addServer("A", 3);

        check(List.of(), ring.addServer("A", 5));
        check(3, ring.size());
    }

    private static void testMissingServer() {
        HashRing ring = createRing();

        ring.addServer("A", 3);

        check(List.of(), ring.removeServer("B"));
        check(3, ring.size());
    }

    private static void testBaseline() {
        HashRing ring = new HashRing();
        LinearHashRing baseline = new LinearHashRing();

        Random random = new Random(42);

        for (int i = 0; i < 100; i++) {
            String roomId = "room" + i;

            ring.addRoom(roomId);
            baseline.addRoom(roomId);
        }

        for (int i = 0; i < 200; i++) {

            String serverId = "server" + random.nextInt(20);

            if (random.nextBoolean()) {
                int v = 1 + random.nextInt(10);

                check(
                        baseline.addServer(serverId, v),
                        ring.addServer(serverId, v)
                );

            } else {
                check(
                        baseline.removeServer(serverId),
                        ring.removeServer(serverId)
                );
            }

            check(baseline.size(), ring.size());

            check(
                    baseline.getAssignments(),
                    ring.getAssignments()
            );
        }
    }
}
