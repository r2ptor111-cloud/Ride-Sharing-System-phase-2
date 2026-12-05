/**
 * The List ADT developed in class. A list keeps a "current" position that
 * the operations below move and act on.
 */
public interface List<T> {
    void findFirst();      // Moves current to the first element.
    void findNext();       // Moves current to the next element.
    T retrieve();          // Returns the element at current.
    void update(T e);      // Replaces the element at current.
    void insert(T e);      // Inserts after current; the new element becomes current.
    void remove();         // Removes the element at current.
    boolean full();        // True if no more elements can be inserted.
    boolean empty();       // True if the list has no elements.
    boolean last();        // True if current is the last element.
}
