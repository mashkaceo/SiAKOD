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
        testUpdate();
        testIndexedHeapifyAndReplace();
        testJobQueue();
        testArrivalOrderAndWork();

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
    private static void testUpdate() {
        BinaryHeap<Job> heap =
                new BinaryHeap<Job>(Job.PRIORITY, Job::getId);

        heap.push(new Job("A", 10, 20, 0));
        heap.push(new Job("B", 8, 20, 1));
        heap.push(new Job("C", 6, 20, 2));
        heap.push(new Job("D", 4, 20, 3));
        heap.push(new Job("E", 2, 20, 4));


        check(true, heap.update("A", new Job("A", 1, 20, 0)),
                "Изменение корня");

        check("B", heap.peek().getId(),
                "Корень после понижения срочности");

        check(true, heap.update("D", new Job("D", 15, 20, 3)),
                "Изменение внутреннего элемента");

        check("D", heap.peek().getId(),
                "Повышение срочности внутреннего элемента");

        check("D", heap.pop().getId(), "Извлечение изменённой работы");
        check(null, heap.getById("D"), "Удаление ID из индекса");

        check(false, heap.update("D", new Job("D", 100, 1, 3)),
                "Изменение уже извлечённой работы");

        check(false, heap.update("missing", new Job("missing", 1, 1, 5)),
                "Изменение отсутствующей работы");

        check(1, heap.getById("A").getUrgency(),
                "Поиск после перемещений");

        check("B", heap.pop().getId(), "Порядок после изменений: B");
        check("C", heap.pop().getId(), "Порядок после изменений: C");
        check("E", heap.pop().getId(), "Порядок после изменений: E");
        check("A", heap.pop().getId(), "Порядок после изменений: A");
    }

    private static void testIndexedHeapifyAndReplace() {
        ArrayList<Job> jobs = new ArrayList<>(Arrays.asList(
                new Job("A", 1, 10, 0),
                new Job("B", 5, 10, 1),
                new Job("C", 3, 10, 2)
        ));

        BinaryHeap<Job> heap =
                new BinaryHeap<Job>(jobs, Job.PRIORITY, Job::getId);

        check("B", heap.peek().getId(), "heapify с индексом");
        check(1, heap.getById("A").getUrgency(), "Индекс после heapify");

        Job oldTop = heap.replaceTop(new Job("D", 2, 10, 3));

        check("B", oldTop.getId(), "Замена вершины с индексом");
        check(null, heap.getById("B"), "Старый ID удалён");
        check("D", heap.getById("D").getId(), "Новый ID добавлен");

        heap.update("A", new Job("A", 10, 10, 0));
        heap.update("D", new Job("D", 8, 10, 3));

        check("A", heap.pop().getId(), "Индекс работает после heapify");
        check("D", heap.pop().getId(), "Индекс работает после replaceTop");
        check("C", heap.pop().getId(), "Оставшаяся работа");
    }
    private static void testJobQueue() {
        JobQueue queue = new JobQueue();

        check(null, queue.take(), "Извлечение из пустой очереди");

        queue.add("A", 5, 20);
        queue.add("B", 9, 30);
        queue.add("C", 9, 10);

        check(3, queue.size(), "Размер очереди");
        check("C", queue.take(), "Выбор по срочности и объёму");

        queue.change("A", 12, 20);

        check("A", queue.take(), "Повышение срочности работы");

        queue.change("A", 100, 1);
        queue.change("missing", 100, 1);

        check(1, queue.size(), "Изменение отсутствующих работ");
        check("B", queue.take(), "Оставшаяся работа");
        check(null, queue.take(), "Очередь опустела");

        queue.add("D", 10, 5);
        queue.add("E", 8, 5);

        queue.change("D", 1, 5);

        check("E", queue.take(), "Понижение срочности работы");
        check("D", queue.take(), "Работа после понижения");
    }

    private static void testArrivalOrderAndWork() {
        JobQueue queue = new JobQueue();

        queue.add("A", 5, 30);
        queue.add("B", 5, 20);
        queue.add("C", 5, 20);

        queue.change("A", 5, 20);

        check("A", queue.take(), "CHANGE сохраняет номер поступления");

        queue.change("B", 5, 40);

        check("C", queue.take(), "Увеличение объёма снижает приоритет");
        check("B", queue.take(), "Работа с большим объёмом");

        JobQueue secondQueue = new JobQueue();

        secondQueue.add("X", 1, 10);
        secondQueue.add("Y", 9, 10);

        secondQueue.change("X", 9, 10);

        check("X", secondQueue.take(),
                "Изменение срочности сохраняет порядок поступления");

        check("Y", secondQueue.take(), "Позже поступившая работа");
    }
}