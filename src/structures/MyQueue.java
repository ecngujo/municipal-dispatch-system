package structures;

/**
 * Custom generic circular-array FIFO queue for routine service requests.
 * Does not use java.util.Queue, Deque, or LinkedList.
 */
public class MyQueue<T> {
    private static final int DEFAULT_CAPACITY = 16;

    private Object[] data;
    private int front;
    private int rear;
    private int size;

    public MyQueue() {
        this(DEFAULT_CAPACITY);
    }

    public MyQueue(int initialCapacity) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("initialCapacity must be greater than 0.");
        }
        this.data = new Object[initialCapacity];
        this.front = 0;
        this.rear = 0;
        this.size = 0;
    }

    // Time: O(1) amortized, O(n) worst-case when resizing; Auxiliary Space: O(1) amortized, O(n) on resize
    public void enqueue(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Element must not be null.");
        }
        if (size == data.length) {
            resize(data.length * 2);
        }
        data[rear] = item;
        rear = (rear + 1) % data.length;
        size++;
    }

    // Time: O(1), Auxiliary Space: O(1)
    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty.");
        }
        T item = (T) data[front];
        data[front] = null;
        front = (front + 1) % data.length;
        size--;
        return item;
    }

    // Time: O(1), Auxiliary Space: O(1)
    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty.");
        }
        return (T) data[front];
    }

    // Time: O(1), Auxiliary Space: O(1)
    public int size() {
        return size;
    }

    // Time: O(1), Auxiliary Space: O(1)
    public boolean isEmpty() {
        return size == 0;
    }

    // Time: O(n), Auxiliary Space: O(n)
    private void resize(int newCapacity) {
        Object[] newData = new Object[newCapacity];
        for (int i = 0; i < size; i++) {
            newData[i] = data[(front + i) % data.length];
        }
        data = newData;
        front = 0;
        rear = size;
    }
}
