// our linked list from class (we don't use java.util)
public class LinkedList<T> implements List<T> {
    private Node<T> head;
    private Node<T> current;

    // O(1)
    public LinkedList() {
        head = current = null;
    }

    // O(1)
    public boolean empty() {
        return head == null;
    }

    // O(1)
    public boolean last() {
        return current.next == null;
    }

    // O(1) - a linked list is never full
    public boolean full() {
        return false;
    }

    // O(1)
    public void findFirst() {
        current = head;
    }

    // O(1)
    public void findNext() {
        current = current.next;
    }

    // O(1)
    public T retrieve() {
        return current.data;
    }

    // O(1)
    public void update(T e) {
        current.data = e;
    }

    // O(1) - adds the new node after current and current moves to it
    public void insert(T val) {
        Node<T> tmp;
        if (empty()) {
            head = current = new Node<T>(val);
        } else {
            tmp = current.next;
            current.next = new Node<T>(val);
            current = current.next;
            current.next = tmp;
        }
    }

    // O(n) - we walk from head to find the node before current, worst case till the end
    public void remove() {
        if (current == head) {
            head = head.next;
        } else {
            Node<T> tmp = head;
            while (tmp.next != current) {
                tmp = tmp.next;
            }
            tmp.next = current.next;
        }

        if (current.next == null) {
            current = head;
        } else {
            current = current.next;
        }
    }
}
