import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

public class HeapTest {
    public static void main(String[] args) {
        testEmptyHeap();
        testMinHeap();
        testMaxHeap();
        testReplaceTop();
        testHeapify();
        testJobPriority();

        System.out.println("Все тесты пройдены");
    }

    private static void testEmptyHeap() {
        BinaryHeap<Integer> heap =
                new BinaryHeap<Integer>(Comparator.naturalOrder());

        check(0, heap.size(), "Размер пустой кучи");
        check(null, heap.peek(), "Просмотр пустой кучи");
        check(null, heap.pop(), "Извлечение из пустой кучи");
    }

    private static void testMinHeap() {
        BinaryHeap<Integer> heap =
                new BinaryHeap<Integer>(Comparator.naturalOrder());

        heap.push(7);
        heap.push(2);
        heap.push(9);
        heap.push(2);
        heap.push(-1);

        check(5, heap.size(), "Размер после добавлений");
        check(-1, heap.peek(), "Вершина min-heap");
        check(5, heap.size(), "peek не удаляет элемент");

        int[] expected = {-1, 2, 2, 7, 9};

        for (int value : expected) {
            check(value, heap.pop(), "Порядок извлечения min-heap");
        }

        check(0, heap.size(), "Размер после извлечения всех элементов");

        heap.push(10);
        check(10, heap.pop(), "Повторное использование пустой кучи");
    }

    private static void testMaxHeap() {
        BinaryHeap<Integer> heap =
                new BinaryHeap<Integer>(Comparator.reverseOrder());

        heap.push(4);
        heap.push(10);
        heap.push(1);
        heap.push(7);

        check(10, heap.peek(), "Вершина max-heap");

        int[] expected = {10, 7, 4, 1};

        for (int value : expected) {
            check(value, heap.pop(), "Порядок извлечения max-heap");
        }
    }

    private static void testReplaceTop() {
        BinaryHeap<Integer> heap =
                new BinaryHeap<Integer>(Comparator.naturalOrder());

        check(null, heap.replaceTop(5), "Замена в пустой куче");
        check(1, heap.size(), "Размер после замены в пустой куче");
        check(5, heap.peek(), "Добавленная вершина");

        heap.push(8);
        heap.push(10);

        check(5, heap.replaceTop(12), "Возврат старой вершины");
        check(8, heap.peek(), "Восстановление кучи после замены");
        check(3, heap.size(), "Замена не меняет размер");

        check(8, heap.replaceTop(1), "Замена более приоритетным");
        check(1, heap.peek(), "Новая приоритетная вершина");

        check(1, heap.pop(), "Первый элемент после замен");
        check(10, heap.pop(), "Второй элемент после замен");
        check(12, heap.pop(), "Третий элемент после замен");
    }

    private static void testHeapify() {
        ArrayList<Integer> values =
                new ArrayList<>(Arrays.asList(9, 4, 7, 1, 6, 2));

        BinaryHeap<Integer> heap =
                new BinaryHeap<Integer>(
                        values, Comparator.naturalOrder()
                );

        check(6, heap.size(), "Размер после heapify");

        int[] expected = {1, 2, 4, 6, 7, 9};

        for (int value : expected) {
            check(value, heap.pop(), "Порядок после heapify");
        }

        BinaryHeap<Integer> empty =
                new BinaryHeap<Integer>(
                        new ArrayList<Integer>(),
                        Comparator.naturalOrder()
                );

        check(null, empty.pop(), "heapify пустого массива");

        ArrayList<Integer> single =
                new ArrayList<>(Arrays.asList(42));

        BinaryHeap<Integer> one =
                new BinaryHeap<Integer>(
                        single, Comparator.naturalOrder()
                );

        check(42, one.pop(), "heapify одного элемента");
        check(null, one.pop(), "Куча опустела");
    }

    private static void check(Object expected, Object actual,
                              String testName) {
        boolean equal = expected == null
                ? actual == null
                : expected.equals(actual);

        if (!equal) {
            throw new AssertionError(
                    testName
                            + ": ожидалось " + expected
                            + ", получено " + actual
            );
        }
    }
    private static void testJobPriority() {
        BinaryHeap<Job> heap = new BinaryHeap<Job>(Job.PRIORITY);

        heap.push(new Job("A", 5, 20, 0));
        heap.push(new Job("B", 9, 30, 1));
        heap.push(new Job("C", 9, 10, 2));
        heap.push(new Job("D", 9, 10, 3));

        check("C", heap.pop().getId(),
                "При одинаковой срочности выбирается меньший объём");

        check("D", heap.pop().getId(),
                "При равенстве параметров сохраняется порядок поступления");

        check("B", heap.pop().getId(),
                "Большая срочность важнее меньшего объёма");

        check("A", heap.pop().getId(),
                "Последняя работа");

        check(null, heap.pop(), "Очередь работ опустела");
    }
}