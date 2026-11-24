import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

public class QueueBenchmark {
    public static void main(String[] args) {
        System.out.println("n;heap_ms;linear_ms");

        for (int n : new int[]{1_000, 2_000, 5_000, 10_000, 20_000}) {
            Job[] initial = new Job[n];
            Job[] changes = new Job[n];
            Random random = new Random(42);

            for (int i = 0; i < n; i++) {
                initial[i] = new Job("job-" + i, random.nextInt(100),
                        1 + random.nextInt(1_000), i);
            }

            for (int i = 0; i < n; i++) {
                Job job = initial[random.nextInt(n)];
                changes[i] = new Job(job.getId(), random.nextInt(100),
                        1 + random.nextInt(1_000), job.getArrivalOrder());
            }

            String[] heapOutput = new String[n];
            String[] linearOutput = new String[n];

            for (int i = 0; i < 2; i++) {
                runHeap(initial, changes, heapOutput);
                runLinear(initial, changes, linearOutput);
            }

            long[] heapTimes = new long[5];
            long[] linearTimes = new long[5];

            for (int i = 0; i < heapTimes.length; i++) {
                if (i % 2 == 0) {
                    heapTimes[i] = runHeap(initial, changes, heapOutput);
                    linearTimes[i] = runLinear(initial, changes, linearOutput);
                } else {
                    linearTimes[i] = runLinear(initial, changes, linearOutput);
                    heapTimes[i] = runHeap(initial, changes, heapOutput);
                }

                if (!Arrays.equals(heapOutput, linearOutput)) {
                    throw new AssertionError("Порядок TAKE различается при n = " + n);
                }
            }

            Arrays.sort(heapTimes);
            Arrays.sort(linearTimes);

            System.out.printf(Locale.ROOT, "%d;%.3f;%.3f%n",
                    n, heapTimes[2] / 1_000_000.0,
                    linearTimes[2] / 1_000_000.0);
        }
    }

    private static long runHeap(Job[] initial, Job[] changes, String[] output) {
        long start = System.nanoTime();
        JobQueue queue = new JobQueue();

        for (Job job : initial) {
            queue.add(job.getId(), job.getUrgency(), job.getWork());
        }

        for (Job job : changes) {
            queue.change(job.getId(), job.getUrgency(), job.getWork());
        }

        for (int i = 0; i < output.length; i++) {
            output[i] = queue.take();
        }

        return System.nanoTime() - start;
    }

    private static long runLinear(Job[] initial, Job[] changes, String[] output) {
        long start = System.nanoTime();
        ArrayList<Job> jobs = new ArrayList<>();

        for (Job job : initial) {
            jobs.add(new Job(job.getId(), job.getUrgency(),
                    job.getWork(), job.getArrivalOrder()));
        }

        for (Job change : changes) {
            for (int i = 0; i < jobs.size(); i++) {
                Job oldJob = jobs.get(i);
                if (oldJob.getId().equals(change.getId())) {
                    jobs.set(i, new Job(oldJob.getId(), change.getUrgency(),
                            change.getWork(), oldJob.getArrivalOrder()));
                    break;
                }
            }
        }

        for (int i = 0; i < output.length; i++) {
            int best = 0;
            for (int j = 1; j < jobs.size(); j++) {
                if (Job.PRIORITY.compare(jobs.get(j), jobs.get(best)) < 0) {
                    best = j;
                }
            }

            output[i] = jobs.get(best).getId();

            int last = jobs.size() - 1;
            jobs.set(best, jobs.get(last));
            jobs.remove(last);
        }

        return System.nanoTime() - start;
    }
}