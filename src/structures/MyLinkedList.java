package structures;

import java.util.ArrayList;

/**
 * Custom generic singly linked list used to store request status history.
 * Does not use java.util.LinkedList or inner classes.
 */
public class MyLinkedList<T> {
    private ListNode<T> head;
    private ListNode<T> tail;
    private int size;

    public MyLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    // Time: O(1), Auxiliary Space: O(1)
    public void addFirst(T data) {
        if (data == null) {
            throw new IllegalArgumentException("Element must not be null.");
        }
        ListNode<T> newNode = new ListNode<T>(data);
        if (isEmpty()) {
            head = newNode;
            tail = newNode;
        } else {
            newNode.next = head;
            head = newNode;
        }
        size++;
    }

    // Time: O(1), Auxiliary Space: O(1)
    public void addLast(T data) {
        if (data == null) {
            throw new IllegalArgumentException("Element must not be null.");
        }
        ListNode<T> newNode = new ListNode<T>(data);
        if (isEmpty()) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    // Time: O(n), Auxiliary Space: O(1)
    public T get(int index) {
        checkIndex(index);
        ListNode<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.data;
    }

    // Time: O(n), Auxiliary Space: O(1)
    public T removeAt(int index) {
        checkIndex(index);
        T removedData;

        if (index == 0) {
            removedData = head.data;
            head = head.next;
            if (head == null) {
                tail = null;
            }
        } else {
            ListNode<T> prev = head;
            for (int i = 0; i < index - 1; i++) {
                prev = prev.next;
            }
            ListNode<T> target = prev.next;
            removedData = target.data;
            prev.next = target.next;
            if (target == tail) {
                tail = prev;
            }
        }

        size--;
        return removedData;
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
    public ArrayList<T> toArrayList() {
        ArrayList<T> result = new ArrayList<T>(size);
        ListNode<T> current = head;
        while (current != null) {
            result.add(current.data);
            current = current.next;
        }
        return result;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
    }
}
