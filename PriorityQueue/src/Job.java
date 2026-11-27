import java.util.Comparator;

public class Job {
    private final String id;
    private final int urgency;
    private final long work;
    private final long arrivalOrder;

    public Job(String id, int urgency, long work, long arrivalOrder) {
        this.id = id;
        this.urgency = urgency;
        this.work = work;
        this.arrivalOrder = arrivalOrder;
    }

    public String getId() {
        return id;
    }

    public int getUrgency() {
        return urgency;
    }

    public long getWork() {
        return work;
    }

    public long getArrivalOrder() {
        return arrivalOrder;
    }

    public static final Comparator<Job> PRIORITY = new Comparator<Job>() {
        @Override
        public int compare(Job first, Job second) {
            int result = Integer.compare(second.urgency, first.urgency);

            if (result != 0) {
                return result;
            }

            result = Long.compare(first.work, second.work);

            if (result != 0) {
                return result;
            }

            return Long.compare(first.arrivalOrder, second.arrivalOrder);
        }
    };
}