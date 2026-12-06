package structures;

// Package-private singly linked node shared by MyLinkedList and MyStack.
class ListNode<T> {
    T data;
    ListNode<T> next;

    ListNode(T data) {
        this.data = data;
        this.next = null;
    }

    ListNode(T data, ListNode<T> next) {
        this.data = data;
        this.next = next;
    }
}
