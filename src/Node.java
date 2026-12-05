// one node of the linked list, it has the data and a link to the next node
public class Node<T> {
    public T data;
    public Node<T> next;

    // O(1)
    public Node() {
        data = null;
        next = null;
    }

    // O(1)
    public Node(T val) {
        data = val;
        next = null;
    }

    // O(1)
    public T getData() {
        return data;
    }

    // O(1)
    public void setData(T data) {
        this.data = data;
    }

    // O(1)
    public Node<T> getNext() {
        return next;
    }

    // O(1)
    public void setNext(Node<T> next) {
        this.next = next;
    }
}
