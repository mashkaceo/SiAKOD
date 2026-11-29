
import java.util.Comparator;

public class AVLTree<T> {

    private static class Node<T> {
        T value;
        Node<T> left;
        Node<T> right;
        int height = 1;

        Node(T value) {
            this.value = value;
        }
    }

    private Node<T> root;
    private int size;
    private final Comparator<T> comparator;

    public AVLTree(Comparator<T> comparator) {
        this.comparator = comparator;
    }

    public int size() {
        return size;
    }

    private int height(Node<T> node) {
        return node == null ? 0 : node.height;
    }

    private void updateHeight(Node<T> node) {
        node.height = 1 + Math.max(
                height(node.left), height(node.right)
        );
    }

    private int balanceFactor(Node<T> node) {
        return height(node.left) - height(node.right);
    }

    private Node<T> rotateRight(Node<T> node) {
        Node<T> left = node.left;

        node.left = left.right;
        left.right = node;

        updateHeight(node);
        updateHeight(left);

        return left;
    }

    private Node<T> rotateLeft(Node<T> node) {
        Node<T> right = node.right;

        node.right = right.left;
        right.left = node;

        updateHeight(node);
        updateHeight(right);

        return right;
    }

    private Node<T> balance(Node<T> node) {
        updateHeight(node);

        if (balanceFactor(node) > 1) {
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }

        if (balanceFactor(node) < -1) {
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }

        return node;
    }

    public void put(T value) {
        root = insert(root, value);
    }

    private Node<T> insert(Node<T> node, T value) {
        if (node == null) {
            size++;
            return new Node<>(value);
        }

        int cmp = comparator.compare(value, node.value);

        if (cmp < 0) {
            node.left = insert(node.left, value);
        } else if (cmp > 0) {
            node.right = insert(node.right, value);
        } else {
            node.value = value;
            return node;
        }

        return balance(node);
    }

    public T find(T value) {
        Node<T> current = root;

        while (current != null) {
            int cmp = comparator.compare(value, current.value);

            if (cmp == 0) {
                return current.value;
            }

            current = cmp < 0
                    ? current.left
                    : current.right;
        }

        return null;
    }

    private Node<T> minNode(Node<T> node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    public T first() {
        return root == null ? null : minNode(root).value;
    }

    public T ceiling(T value) {
        Node<T> current = root;
        T result = null;

        while (current != null) {
            int cmp = comparator.compare(value, current.value);

            if (cmp == 0) {
                return current.value;
            }

            if (cmp < 0) {
                result = current.value;
                current = current.left;
            } else {
                current = current.right;
            }
        }

        return result;
    }

    public void remove(T value) {
        if (find(value) != null) {
            root = delete(root, value);
            size--;
        }
    }

    private Node<T> delete(Node<T> node, T value) {
        if (node == null) {
            return null;
        }

        int cmp = comparator.compare(value, node.value);

        if (cmp < 0) {
            node.left = delete(node.left, value);
        } else if (cmp > 0) {
            node.right = delete(node.right, value);
        } else {
            if (node.left == null) {
                return node.right;
            }

            if (node.right == null) {
                return node.left;
            }

            Node<T> successor = minNode(node.right);
            node.value = successor.value;
            node.right = delete(node.right, successor.value);
        }

        return balance(node);
    }
}
