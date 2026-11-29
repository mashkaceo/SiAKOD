
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.function.ToLongFunction;

public class LinearHashRing {

    private final ArrayList<VirtualPoint> points =
            new ArrayList<>();

    private final HashMap<String, Integer> servers =
            new HashMap<>();

    private final ArrayList<String> rooms =
            new ArrayList<>();

    private final ToLongFunction<String> hashFunction;

    public LinearHashRing() {
        this(HashFunction::hash);
    }

    public LinearHashRing(ToLongFunction<String> hashFunction) {
        this.hashFunction = hashFunction;
    }

    private VirtualPoint createPoint(String serverId, int number) {
        long hash = hashFunction.applyAsLong(
                serverId + ":" + number
        );

        return new VirtualPoint(hash, serverId, number);
    }

    public int size() {
        return points.size();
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
        if (points.isEmpty()) {
            return null;
        }

        for (VirtualPoint point : points) {
            if (point.hash() >= hash) {
                return point.serverId();
            }
        }

        return points.get(0).serverId();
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
            points.add(createPoint(serverId, i));
        }

        points.sort(VirtualPoint.COMPARATOR);

        return getChangedRooms(before);
    }

    public ArrayList<String> removeServer(String serverId) {
        if (!servers.containsKey(serverId)) {
            return new ArrayList<>();
        }

        HashMap<String, String> before = getAssignments();

        points.removeIf(
                point -> point.serverId().equals(serverId)
        );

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
