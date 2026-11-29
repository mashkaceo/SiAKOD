import java.util.Comparator;

public record VirtualPoint(long hash, String serverId, int number) {

    public static final Comparator<VirtualPoint> COMPARATOR =
            Comparator.comparingLong(VirtualPoint::hash)
                    .thenComparing(VirtualPoint::serverId)
                    .thenComparingInt(VirtualPoint::number);
}
