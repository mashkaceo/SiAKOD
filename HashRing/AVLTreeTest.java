
import java.util.Objects;

public class AVLTreeTest {

    public static void main(String[] args) {

        testEmpty();
        testInsert();
        testReplace();
        testRotations();
        testRemoveLeaf();
        testRemoveOneChild();
        testRemoveTwoChildren();
        testRemoveMissing();
        testCeiling();
        testRemoveAll();
        testComparator();

        System.out.println("Все тесты АВЛ-дерева пройдены");
    }

    private static AVLTree<Integer> createTree(int... values) {
        AVLTree<Integer> tree =
                new AVLTree<>(Integer::compare);

        for (int value : values) {
            tree.put(value);
        }

        return tree;
    }

    private static void check(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(
                    "Ожидалось: " + expected
                            + ", получено: " + actual
            );
        }
    }

    private static void testEmpty() {
        AVLTree<Integer> tree = createTree();

        check(0, tree.size());
        check(null, tree.find(10));
        check(null, tree.first());
        check(null, tree.ceiling(10));
    }

    private static void testInsert() {
        AVLTree<Integer> tree = createTree(20, 10, 30);

        check(3, tree.size());
        check(10, tree.find(10));
        check(20, tree.find(20));
        check(30, tree.find(30));
        check(null, tree.find(40));
    }

    private static void testReplace() {
        AVLTree<String> tree =
                new AVLTree<>(String.CASE_INSENSITIVE_ORDER);

        tree.put("hello");
        tree.put("HELLO");

        check(1, tree.size());
        check("HELLO", tree.find("hello"));
    }

    private static void testRotations() {
        int[][] variants = {
                {30, 20, 10},
                {10, 20, 30},
                {30, 10, 20},
                {10, 30, 20}
        };

        for (int[] values : variants) {
            AVLTree<Integer> tree = createTree(values);

            check(3, tree.size());
            check(10, tree.first());
            check(10, tree.find(10));
            check(20, tree.find(20));
            check(30, tree.find(30));
        }
    }

    private static void testRemoveLeaf() {
        AVLTree<Integer> tree = createTree(20, 10, 30);

        tree.remove(10);

        check(2, tree.size());
        check(null, tree.find(10));
        check(20, tree.first());
    }

    private static void testRemoveOneChild() {
        AVLTree<Integer> tree = createTree(20, 10, 30, 40);

        tree.remove(30);

        check(3, tree.size());
        check(null, tree.find(30));
        check(40, tree.find(40));
    }

    private static void testRemoveTwoChildren() {
        AVLTree<Integer> tree =
                createTree(40, 20, 60, 10, 30, 50, 70);

        tree.remove(40);

        check(6, tree.size());
        check(null, tree.find(40));

        for (int value : new int[]{10, 20, 30, 50, 60, 70}) {
            check(value, tree.find(value));
        }
    }

    private static void testRemoveMissing() {
        AVLTree<Integer> tree = createTree(10, 20, 30);

        tree.remove(100);

        check(3, tree.size());
    }

    private static void testCeiling() {
        AVLTree<Integer> tree = createTree(20, 40, 70);

        check(20, tree.ceiling(10));
        check(20, tree.ceiling(20));
        check(40, tree.ceiling(30));
        check(70, tree.ceiling(70));
        check(null, tree.ceiling(90));
    }

    private static void testRemoveAll() {
        AVLTree<Integer> tree = createTree();

        for (int i = 0; i < 1000; i++) {
            tree.put(i);
        }

        check(1000, tree.size());

        for (int i = 0; i < 1000; i++) {
            tree.remove(i);
            check(null, tree.find(i));
            check(999 - i, tree.size());
        }

        check(null, tree.first());
        check(null, tree.ceiling(10));
    }

    private static void testComparator() {
        AVLTree<Integer> tree =
                new AVLTree<>((a, b) -> Integer.compare(b, a));

        tree.put(10);
        tree.put(20);
        tree.put(30);

        check(30, tree.first());
        check(20, tree.find(20));
        check(20, tree.ceiling(25));
    }
}
