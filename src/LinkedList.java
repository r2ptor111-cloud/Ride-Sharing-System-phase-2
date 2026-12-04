// Singly linked list from the lectures (head and current).
public class LinkedList<T> implements List<T> {
    private Node<T> head;
    private Node<T> current;

    public LinkedList() {
        head = current = null;
    }

    public boolean empty() {
        return head == null;
    }

    public boolean last() {
        return current.next == null;
    }

    // A linked list is never full.
    public boolean full() {
        return false;
    }

    public void findFirst() {
        current = head;
    }

    public void findNext() {
        current = current.next;
    }

    public T retrieve() {
        return current.data;
    }

    public void update(T val) {
        current.data = val;
    }

    // Adds the new element after current, then current moves to it.
    public void insert(T val) {
        Node<T> tmp;
        if (empty()) {
            current = head = new Node<T>(val);
        } else {
            tmp = current.next;
            current.next = new Node<T>(val);
            current = current.next;
            current.next = tmp;
        }
    }

    // Removes current. To find the node before it we walk from head.
    public void remove() {
        if (current == head) {
            head = head.next;
        } else {
            Node<T> tmp = head;

            while (tmp.next != current)
                tmp = tmp.next;

            tmp.next = current.next;
        }

        // current goes to the next node, or back to head if we removed the last one.
        if (current.next == null)
            current = head;
        else
            current = current.next;
    }
}
