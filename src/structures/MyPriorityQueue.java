package structures;

import java.util.Comparator;
import model.Request;

public class MyPriorityQueue<T> {
    private static final int DEFAULT_CAPACITY = 16;

    private Object[] heap;
    private int size;
    private Comparator<T> comparator;

    public MyPriorityQueue() {
        this.heap = new Object[DEFAULT_CAPACITY];
        this.size = 0;
        this.comparator = null;
    }

    public MyPriorityQueue(int initialCapacity) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("initialCapacity must be greater than 0.");
        }
        this.heap = new Object[initialCapacity];
        this.size = 0;
        this.comparator = null;
    }

    public MyPriorityQueue(Comparator<T> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("comparator must not be null.");
        }
        this.heap = new Object[DEFAULT_CAPACITY];
        this.size = 0;
        this.comparator = comparator;
    }

    public MyPriorityQueue(int initialCapacity, Comparator<T> comparator) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("initialCapacity must be greater than 0.");
        }
        if (comparator == null) {
            throw new IllegalArgumentException("comparator must not be null.");
        }
        this.heap = new Object[initialCapacity];
        this.size = 0;
        this.comparator = comparator;
    }

    public void insert(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Element must not be null.");
        }
        if (size == heap.length) {
            resize(heap.length * 2);
        }
        heap[size] = item;
        siftUp(size);
        size++;
    }

    public T extractTop() {
        if (isEmpty()) {
            throw new IllegalStateException("Priority queue is empty.");
        }
        // Move last item to root and sift down so the heap stays valid
        T top = (T) heap[0];
        size--;
        if (size > 0) {
            heap[0] = heap[size];
            heap[size] = null;
            siftDown(0);
        } else {
            heap[0] = null;
        }
        return top;
    }

    public T peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Priority queue is empty.");
        }
        return (T) heap[0];
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private void siftUp(int index) {
        // Swap with parent while new item has higher priority
        int current = index;
        while (current > 0) {
            int parent = (current - 1) / 2;
            T currentItem = (T) heap[current];
            T parentItem = (T) heap[parent];
            if (compareItems(currentItem, parentItem) < 0) {
                swap(current, parent);
                current = parent;
            } else {
                break;
            }
        }
    }

    private void siftDown(int index) {
        // Pick the higher-priority child and swap downward until heap order is restored
        int current = index;
        while (2 * current + 1 < size) {
            int left = 2 * current + 1;
            int right = 2 * current + 2;
            int best = current;

            if (compareItems((T) heap[left], (T) heap[best]) < 0) {
                best = left;
            }
            if (right < size && compareItems((T) heap[right], (T) heap[best]) < 0) {
                best = right;
            }
            if (best == current) {
                break;
            }
            swap(current, best);
            current = best;
        }
    }

    private int compareItems(T a, T b) {
        if (comparator != null) {
            return comparator.compare(a, b);
        }
        // Higher urgency comes first, then earlier timestamp, then smaller requestId
        if (a instanceof Request && b instanceof Request) {
            Request reqA = (Request) a;
            Request reqB = (Request) b;
            if (reqA.getUrgencyLevel() != reqB.getUrgencyLevel()) {
                return Integer.compare(reqB.getUrgencyLevel(), reqA.getUrgencyLevel());
            }
            if (reqA.getCreatedAt() != reqB.getCreatedAt()) {
                return Long.compare(reqA.getCreatedAt(), reqB.getCreatedAt());
            }
            return Integer.compare(reqA.getRequestId(), reqB.getRequestId());
        }
        if (a instanceof Comparable) {
            Comparable<T> comparable = (Comparable<T>) a;
            return comparable.compareTo(b);
        }
        throw new IllegalStateException("Elements require a Comparator.");
    }

    private void swap(int i, int j) {
        Object temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    private void resize(int newCapacity) {
        Object[] newHeap = new Object[newCapacity];
        for (int i = 0; i < size; i++) {
            newHeap[i] = heap[i];
        }
        heap = newHeap;
    }
}
