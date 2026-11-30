
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.io.IOException;

public class Benchmark {

    private static final int REPEATS = 3;

    private static volatile Object storage;

    public static void main(String[] args) throws IOException {

        List<String> commands = Files.readAllLines(
                Path.of("HashRing/benchmark.csv")
        );

        double[] avlTimes = new double[REPEATS];
        double[] linearTimes = new double[REPEATS];

        double[] avlMemory = new double[REPEATS];
        double[] linearMemory = new double[REPEATS];

        runAVL(commands);
        runLinear(commands);

        for (int i = 0; i < REPEATS; i++) {

            Result avl = measure(commands, true);
            Result linear = measure(commands, false);

            avlTimes[i] = avl.time();
            linearTimes[i] = linear.time();

            avlMemory[i] = avl.memory();
            linearMemory[i] = linear.memory();

            System.out.println("Замер " + (i + 1));

            System.out.printf(
                    "АВЛ: %.2f мс, %.3f МиБ%n",
                    avl.time(), avl.memory()
            );

            System.out.printf(
                    "Эталон: %.2f мс, %.3f МиБ%n%n",
                    linear.time(), linear.memory()
            );
        }

        double avlTime = median(avlTimes);
        double linearTime = median(linearTimes);

        System.out.println("Медианы:");

        System.out.printf(
                "АВЛ: %.2f мс, %.3f МиБ%n",
                avlTime, median(avlMemory)
        );

        System.out.printf(
                "Эталон: %.2f мс, %.3f МиБ%n",
                linearTime, median(linearMemory)
        );

        System.out.printf(
                "Отношение времени эталона к АВЛ: %.2f%n",
                linearTime / avlTime
        );
    }

    private static Result measure(
            List<String> commands, boolean avl) {

        storage = null;
        System.gc();

        long memoryBefore = usedMemory();
        long start = System.nanoTime();

        if (avl) {
            storage = runAVL(commands);
        } else {
            storage = runLinear(commands);
        }

        long end = System.nanoTime();

        System.gc();

        long memoryAfter = usedMemory();

        double time = (end - start) / 1_000_000.0;

        double memory =
                (memoryAfter - memoryBefore)
                        / (1024.0 * 1024.0);

        return new Result(time, memory);
    }

    private static HashRing runAVL(List<String> commands) {

        HashRing ring = new HashRing();

        for (String command : commands) {

            String[] parts = command.split(",");

            switch (parts[0]) {

                case "ADD_ROOM" ->
                        ring.addRoom(parts[1]);

                case "ADD_SERVER" ->
                        ring.addServer(
                                parts[1],
                                Integer.parseInt(parts[2])
                        );

                case "REMOVE_SERVER" ->
                        ring.removeServer(parts[1]);

                case "FIND" ->
                        ring.findServer(parts[1]);

                case "SIZE" ->
                        ring.size();
            }
        }

        return ring;
    }

    private static LinearHashRing runLinear(
            List<String> commands) {

        LinearHashRing ring = new LinearHashRing();

        for (String command : commands) {

            String[] parts = command.split(",");

            switch (parts[0]) {

                case "ADD_ROOM" ->
                        ring.addRoom(parts[1]);

                case "ADD_SERVER" ->
                        ring.addServer(
                                parts[1],
                                Integer.parseInt(parts[2])
                        );

                case "REMOVE_SERVER" ->
                        ring.removeServer(parts[1]);

                case "FIND" ->
                        ring.findServer(parts[1]);

                case "SIZE" ->
                        ring.size();
            }
        }

        return ring;
    }

    private static long usedMemory() {

        Runtime runtime = Runtime.getRuntime();

        return runtime.totalMemory()
                - runtime.freeMemory();
    }

    private static double median(double[] values) {

        Arrays.sort(values);

        return values[values.length / 2];
    }

    private record Result(double time, double memory) {
    }
}
