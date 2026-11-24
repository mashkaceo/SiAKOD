import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.function.Function;

public class BinaryHeap<T> {
    private final ArrayList<T> elements;
    private final Comparator<T> comparator;

    private final Function<T, String> getId;
    private final HashMap<String, Integer> positions;

    public BinaryHeap(Comparator<T> comparator) {
        this(new ArrayList<T>(), comparator, null);
    }

    public BinaryHeap(ArrayList<T> elements, Comparator<T> comparator) {
        this(elements, comparator, null);
    }

    public BinaryHeap(Comparator<T> comparator, Function<T, String> getId) {
        this(new ArrayList<T>(), comparator, getId);
    }

    // Массив передаётся куче без копирования.
    // После передачи снаружи его изменять нельзя.
    public BinaryHeap(ArrayList<T> elements,
                      Comparator<T> comparator,
                      Function<T, String> getId) {
        this.elements = elements;
        this.comparator = comparator;
        this.getId = getId;
        this.positions = new HashMap<>();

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
        if (getId != null && positions.containsKey(getId.apply(value))) {
            throw new IllegalArgumentException("Такой ID уже есть в куче");
        }

        elements.add(value);
        int index = elements.size() - 1;
        updatePosition(index);
        siftUp(index);
    }

    public T pop() {
        if (elements.isEmpty()) {
            return null;
        }

        T result = elements.get(0);
        T last = elements.remove(elements.size() - 1);

        if (getId != null) {
            positions.remove(getId.apply(result));
        }

        if (!elements.isEmpty()) {
            elements.set(0, last);
            updatePosition(0);
            siftDown(0);
        }

        return result;
    }

    public T replaceTop(T value) {
        if (elements.isEmpty()) {
            push(value);
            return null;
        }

        if (getId != null) {
            Integer index = positions.get(getId.apply(value));

            if (index != null && index != 0) {
                throw new IllegalArgumentException("Такой ID уже есть в куче");
            }
        }

        T result = elements.set(0, value);

        if (getId != null) {
            positions.remove(getId.apply(result));
        }

        updatePosition(0);
        siftDown(0);

        return result;
    }

    public T getById(String id) {
        requireIndex();

        Integer index = positions.get(id);

        if (index == null) {
            return null;
        }

        return elements.get(index);
    }

    public boolean update(String id, T value) {
        requireIndex();

        Integer index = positions.get(id);

        if (index == null) {
            return false;
        }

        if (!id.equals(getId.apply(value))) {
            throw new IllegalArgumentException("Нельзя менять ID элемента");
        }

        elements.set(index, value);

        int parent = (index - 1) / 2;

        if (index > 0 && hasHigherPriority(index, parent)) {
            siftUp(index);
        } else {
            siftDown(index);
        }

        return true;
    }

    public void heapify() {
        positions.clear();

        if (getId != null) {
            for (int i = 0; i < elements.size(); i++) {
                String id = getId.apply(elements.get(i));

                if (positions.containsKey(id)) {
                    throw new IllegalArgumentException(
                            "Повторяющийся ID: " + id
                    );
                }

                positions.put(id, i);
            }
        }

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

        updatePosition(first);
        updatePosition(second);
    }

    private void updatePosition(int index) {
        if (getId != null) {
            String id = getId.apply(elements.get(index));
            positions.put(id, index);
        }
    }

    private void requireIndex() {
        if (getId == null) {
            throw new IllegalStateException(
                    "Для поиска по ID нужно передать функцию получения ID"
            );
        }
    }
}