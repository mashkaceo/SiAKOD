public class JobQueue {
    private final BinaryHeap<Job> heap;
    private long nextArrivalOrder;

    public JobQueue() {
        heap = new BinaryHeap<Job>(Job.PRIORITY, Job::getId);
        nextArrivalOrder = 0;
    }

    public void add(String id, int urgency, long work) {
        Job job = new Job(id, urgency, work, nextArrivalOrder);
        heap.push(job);
        nextArrivalOrder++;
    }

    public void change(String id, int urgency, long work) {
        Job oldJob = heap.getById(id);

        if (oldJob == null) {
            return;
        }

        Job newJob = new Job(
                id,
                urgency,
                work,
                oldJob.getArrivalOrder()
        );

        heap.update(id, newJob);
    }

    public String take() {
        Job job = heap.pop();

        if (job == null) {
            return null;
        }

        return job.getId();
    }

    public int size() {
        return heap.size();
    }
}