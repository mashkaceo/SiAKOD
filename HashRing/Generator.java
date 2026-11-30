
import java.io.PrintWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

public class Generator {

    public static void main(String[] args) throws IOException {

        int rooms = 1000;
        int servers = 100;
        int points = 10;
        int operations = 5000;

        Random random = new Random(42);

        ArrayList<String> activeServers = new ArrayList<>();

        int nextServer = servers;

        try (PrintWriter writer = new PrintWriter("HashRing/benchmark.csv")) {

            for (int i = 0; i < rooms; i++) {
                writer.println("ADD_ROOM,room" + i);
            }

            for (int i = 0; i < servers; i++) {
                String server = "server" + i;

                activeServers.add(server);

                writer.println("ADD_SERVER," + server + "," + points);
            }

            for (int i = 0; i < operations; i++) {

                double operation = random.nextDouble();

                if (operation < 0.8) {

                    int room = random.nextInt(rooms);

                    writer.println("FIND,room" + room);

                } else if (operation < 0.9 || activeServers.isEmpty()) {

                    String server = "server" + nextServer;
                    nextServer++;

                    activeServers.add(server);

                    writer.println("ADD_SERVER," + server + "," + points);

                } else {

                    int index = random.nextInt(activeServers.size());

                    String server = activeServers.remove(index);

                    writer.println("REMOVE_SERVER," + server);
                }
            }

            writer.println("SIZE");
        }

        System.out.println("Данные успешно сгенерированы");
    }
}
