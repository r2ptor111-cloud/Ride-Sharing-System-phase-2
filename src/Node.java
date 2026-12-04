// One node of the linked list: the data and a link to the next node.
public class Node<T> {
    public T data;
    public Node<T> next;

    public Node() {
        data = null;
        next = null;
    }

    public Node(T val) {
        data = val;
        next = null;
    }
}
