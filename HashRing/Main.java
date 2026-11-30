
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class Main {

    public static void main(String[] args) throws IOException {

        HashRing ring = new HashRing();

        String file = args.length > 0
                ? args[0]
                : "HashRing/input.csv";

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] parts = line.split(",");

                switch (parts[0]) {

                    case "ADD_ROOM" -> {
                        String roomId = parts[1];

                        ring.addRoom(roomId);

                        System.out.println(
                                "Добавлена комната: " + roomId
                        );
                    }

                    case "ADD_SERVER" -> {
                        String serverId = parts[1];
                        int v = Integer.parseInt(parts[2]);

                        ArrayList<String> changed =
                                ring.addServer(serverId, v);

                        System.out.println(
                                "Добавлен сервер: " + serverId
                                        + ", виртуальных точек: " + v
                        );

                        printChanges(ring, changed);
                    }

                    case "REMOVE_SERVER" -> {
                        String serverId = parts[1];

                        ArrayList<String> changed =
                                ring.removeServer(serverId);

                        System.out.println(
                                "Команда удаления сервера: " + serverId
                        );

                        printChanges(ring, changed);
                    }

                    case "FIND" -> {
                        String roomId = parts[1];

                        System.out.println(
                                roomId + " -> "
                                        + serverName(ring.findServer(roomId))
                        );
                    }

                    case "SIZE" -> {
                        System.out.println(
                                "Количество виртуальных точек: "
                                        + ring.size()
                        );
                    }

                    default -> System.out.println(
                            "Неизвестная команда: " + parts[0]
                    );
                }
            }
        }
    }

    private static void printChanges(
            HashRing ring, ArrayList<String> changed) {

        System.out.println(
                "Количество изменившихся назначений: "
                        + changed.size()
        );

        for (String roomId : changed) {
            System.out.println(
                    "  " + roomId + " -> "
                            + serverName(ring.findServer(roomId))
            );
        }

        System.out.println();
    }

    private static String serverName(String serverId) {
        return serverId == null
                ? "нет сервера"
                : serverId;
    }
}