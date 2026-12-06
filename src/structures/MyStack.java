package structures;

/**
 * Custom generic node-based LIFO stack for undo history.
 * Does not use java.util.Stack, Deque, or inner classes.
 */
public class MyStack<T> {
    private ListNode<T> top;
    private int size;

    public MyStack() {
        this.top = null;
        this.size = 0;
    }

    // Time: O(1), Auxiliary Space: O(1)
    public void push(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Element must not be null.");
        }
        top = new ListNode<T>(item, top);
        size++;
    }

    // Time: O(1), Auxiliary Space: O(1)
    public T pop() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack is empty.");
        }
        T item = top.data;
        top = top.next;
        size--;
        return item;
    }

    // Time: O(1), Auxiliary Space: O(1)
    public T peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack is empty.");
        }
        return top.data;
    }

    // Time: O(1), Auxiliary Space: O(1)
    public int size() {
        return size;
    }

    // Time: O(1), Auxiliary Space: O(1)
    public boolean isEmpty() {
        return size == 0;
    }
}
