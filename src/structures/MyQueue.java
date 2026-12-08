package structures;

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

    public void enqueue(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Element must not be null.");
        }
        if (size == data.length) {
            resize(data.length * 2);
        }
        data[rear] = item;
        // Wrap around to index 0 when reaching array end
        rear = (rear + 1) % data.length;
        size++;
    }

    public T dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty.");
        }
        T item = (T) data[front];
        data[front] = null;
        // Move front forward with wrap-around instead of shifting all remaining elements
        front = (front + 1) % data.length;
        size--;
        return item;
    }

    public T peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty.");
        }
        return (T) data[front];
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    // Copy wrapped elements back into a flat array starting at index 0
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
