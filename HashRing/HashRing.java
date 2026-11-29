
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.function.ToLongFunction;

public class HashRing {

    private final AVLTree<VirtualPoint> tree =
            new AVLTree<>(VirtualPoint.COMPARATOR);

    private final HashMap<String, Integer> servers =
            new HashMap<>();

    private final ArrayList<String> rooms =
            new ArrayList<>();

    private final ToLongFunction<String> hashFunction;

    public HashRing() {
        this(HashFunction::hash);
    }

    public HashRing(ToLongFunction<String> hashFunction) {
        this.hashFunction = hashFunction;
    }

    private VirtualPoint createPoint(String serverId, int number) {
        long hash = hashFunction.applyAsLong(
                serverId + ":" + number
        );

        return new VirtualPoint(hash, serverId, number);
    }

    public int size() {
        return tree.size();
    }

    public void addRoom(String roomId) {
        if (!rooms.contains(roomId)) {
            rooms.add(roomId);
        }
    }

    public String findServer(String roomId) {
        long hash = hashFunction.applyAsLong(roomId);
        return findServerByHash(hash);
    }

    public String findServerByHash(long hash) {
        VirtualPoint key =
                new VirtualPoint(hash, "", Integer.MIN_VALUE);

        VirtualPoint point = tree.ceiling(key);

        if (point == null) {
            point = tree.first();
        }

        return point == null ? null : point.serverId();
    }

    public ArrayList<String> addServer(String serverId, int v) {
        if (v < 1) {
            throw new IllegalArgumentException(
                    "Количество виртуальных точек должно быть >= 1"
            );
        }

        if (servers.containsKey(serverId)) {
            return new ArrayList<>();
        }

        HashMap<String, String> before = getAssignments();

        servers.put(serverId, v);

        for (int i = 0; i < v; i++) {
            tree.put(createPoint(serverId, i));
        }

        return getChangedRooms(before);
    }

    public ArrayList<String> removeServer(String serverId) {
        Integer v = servers.get(serverId);

        if (v == null) {
            return new ArrayList<>();
        }

        HashMap<String, String> before = getAssignments();

        for (int i = 0; i < v; i++) {
            tree.remove(createPoint(serverId, i));
        }

        servers.remove(serverId);

        return getChangedRooms(before);
    }

    public HashMap<String, String> getAssignments() {
        HashMap<String, String> assignments = new HashMap<>();

        for (String roomId : rooms) {
            assignments.put(roomId, findServer(roomId));
        }

        return assignments;
    }

    private ArrayList<String> getChangedRooms(
            HashMap<String, String> before) {

        ArrayList<String> changed = new ArrayList<>();

        for (String roomId : rooms) {
            String oldServer = before.get(roomId);
            String newServer = findServer(roomId);

            if (!Objects.equals(oldServer, newServer)) {
                changed.add(roomId);
            }
        }

        return changed;
    }
}
