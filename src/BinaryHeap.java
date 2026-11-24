import java.util.ArrayList;
import java.util.Comparator;

public class BinaryHeap<T> {
    private final ArrayList<T> elements;
    private final Comparator<T> comparator;

    public BinaryHeap(Comparator<T> comparator) {
        this.elements = new ArrayList<>();
        this.comparator = comparator;
    }

    public BinaryHeap(ArrayList<T> elements, Comparator<T> comparator) {
        this.elements = elements;
        this.comparator = comparator;
        heapify();
    }

    public int size() {
        return elements.size();
    }

    public T peek() {
        if (elements.isEmpty()) {
            return null;
        }

        return elements.get(0);
    }

    public void push(T value) {
        elements.add(value);
        siftUp(elements.size() - 1);
    }

    public T pop() {
        if (elements.isEmpty()) {
            return null;
        }

        T result = elements.get(0);
        T last = elements.remove(elements.size() - 1);

        if (!elements.isEmpty()) {
            elements.set(0, last);
            siftDown(0);
        }

        return result;
    }

    public T replaceTop(T value) {
        if (elements.isEmpty()) {
            push(value);
            return null;
        }

        T result = elements.set(0, value);
        siftDown(0);

        return result;
    }

    public void heapify() {
        for (int i = elements.size() / 2 - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;

            if (!hasHigherPriority(index, parent)) {
                break;
            }

            swap(index, parent);
            index = parent;
        }
    }

    private void siftDown(int index) {
        while (index < elements.size() / 2) {
            int left = 2 * index + 1;
            int right = left + 1;
            int bestChild = left;

            if (right < elements.size()
                    && hasHigherPriority(right, left)) {
                bestChild = right;
            }

            if (!hasHigherPriority(bestChild, index)) {
                break;
            }

            swap(index, bestChild);
            index = bestChild;
        }
    }

    private boolean hasHigherPriority(int first, int second) {
        return comparator.compare(
                elements.get(first),
                elements.get(second)
        ) < 0;
    }

    private void swap(int first, int second) {
        T temp = elements.get(first);
        elements.set(first, elements.get(second));
        elements.set(second, temp);
    }
}