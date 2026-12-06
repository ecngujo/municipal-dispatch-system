package tests;

import model.Request;
import model.ServiceCategory;
import structures.MyQueue;

/**
 * Unit tests for custom circular-array FIFO queue (MyQueue).
 */
public class MyQueueTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== MyQueueTest ===");

        runNormalTests();
        runBoundaryTests();
        runInvalidInputTests();

        System.out.println("----------------------------------------");
        System.out.println("MyQueueTest Summary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runNormalTests() {
        System.out.println("----- NORMAL TESTS -----");

        MyQueue<Request> routineQueue = new MyQueue<Request>();
        Request r1 = new Request(101, "Sidewalk crack", ServiceCategory.ROAD, "Z1", 2, 1000L);
        Request r2 = new Request(102, "Park litter", ServiceCategory.PARKS, "Z2", 1, 1010L);
        Request r3 = new Request(103, "Bin replacement", ServiceCategory.SANITATION, "Z3", 3, 1020L);

        routineQueue.enqueue(r1);
        routineQueue.enqueue(r2);
        routineQueue.enqueue(r3);

        check(routineQueue.size() == 3 && !routineQueue.isEmpty(), "enqueue adds 3 routine requests");
        check(routineQueue.peek().equals(r1) && routineQueue.size() == 3,
                "peek returns front item without removing it");
        check(routineQueue.dequeue().equals(r1)
                && routineQueue.dequeue().equals(r2)
                && routineQueue.dequeue().equals(r3)
                && routineQueue.isEmpty(),
                "dequeue returns all items in strict FIFO order");

        // Interleaved enqueue and dequeue
        MyQueue<String> q = new MyQueue<String>();
        q.enqueue("Req-A");
        q.enqueue("Req-B");
        String first = q.dequeue();
        q.enqueue("Req-C");
        check("Req-A".equals(first)
                && "Req-B".equals(q.dequeue())
                && "Req-C".equals(q.dequeue())
                && q.isEmpty(),
                "Interleaved enqueue and dequeue preserves FIFO order");
    }

    private static void runBoundaryTests() {
        System.out.println("----- BOUNDARY TESTS -----");

        MyQueue<Integer> empty = new MyQueue<Integer>();
        check(empty.isEmpty() && empty.size() == 0, "Newly created queue is empty with size 0");

        // Circular wrap-around within fixed capacity (no resize)
        MyQueue<Integer> circular = new MyQueue<Integer>(4);
        circular.enqueue(10);
        circular.enqueue(20);
        circular.enqueue(30);
        circular.enqueue(40);
        check(circular.dequeue() == 10 && circular.dequeue() == 20,
                "Dequeue first 2 items from full capacity-4 queue");

        // Rear now wraps around to indices 0 and 1 while front is at index 2
        circular.enqueue(50);
        circular.enqueue(60);
        check(circular.size() == 4
                && circular.dequeue() == 30
                && circular.dequeue() == 40
                && circular.dequeue() == 50
                && circular.dequeue() == 60
                && circular.isEmpty(),
                "Circular wrap-around preserves exact FIFO order without resizing");

        // Capacity resize while front > rear (wrapped state)
        MyQueue<Integer> resizingQueue = new MyQueue<Integer>(3);
        resizingQueue.enqueue(1);
        resizingQueue.enqueue(2);
        resizingQueue.enqueue(3);
        check(resizingQueue.dequeue() == 1 && resizingQueue.dequeue() == 2,
                "Advance front index before triggering resize");

        // Now front = 2, size = 1 (item 3). Enqueue 2..15 to force wrap-around + multiple capacity doublings
        for (int val = 4; val <= 15; val++) {
            resizingQueue.enqueue(val);
        }
        check(resizingQueue.size() == 13, "Queue expands capacity accurately from 3 across multiple doublings");

        boolean orderPreserved = true;
        for (int expected = 3; expected <= 15; expected++) {
            if (resizingQueue.dequeue() != expected) {
                orderPreserved = false;
                break;
            }
        }
        check(orderPreserved && resizingQueue.isEmpty(),
                "Capacity resize from wrapped circular state preserves FIFO order for all elements");

        // Minimum initialCapacity = 1
        MyQueue<String> capOne = new MyQueue<String>(1);
        capOne.enqueue("One");
        capOne.enqueue("Two");
        check("One".equals(capOne.dequeue()) && "Two".equals(capOne.dequeue()) && capOne.isEmpty(),
                "Queue with initialCapacity = 1 resizes and dequeues properly");
    }

    private static void runInvalidInputTests() {
        System.out.println("----- INVALID INPUT TESTS -----");

        MyQueue<String> q = new MyQueue<String>();
        expectIllegalState(() -> q.dequeue(), "dequeue on empty queue throws IllegalStateException");
        expectIllegalState(() -> q.peek(), "peek on empty queue throws IllegalStateException");

        q.enqueue("Temp");
        q.dequeue();
        expectIllegalState(() -> q.dequeue(), "dequeue after draining queue throws IllegalStateException");
        expectIllegalState(() -> q.peek(), "peek after draining queue throws IllegalStateException");

        expectIllegalArgument(() -> q.enqueue(null), "enqueue(null) throws IllegalArgumentException");
        expectIllegalArgument(() -> new MyQueue<String>(0),
                "MyQueue(0) throws IllegalArgumentException");
        expectIllegalArgument(() -> new MyQueue<String>(-4),
                "MyQueue(-4) throws IllegalArgumentException");
    }

    private static void expectIllegalState(Runnable action, String description) {
        try {
            action.run();
            check(false, description + " (expected IllegalStateException, but none thrown)");
        } catch (IllegalStateException expected) {
            check(true, description);
        } catch (Throwable unexpected) {
            check(false, description + " (unexpected exception: " + unexpected + ")");
        }
    }

    private static void expectIllegalArgument(Runnable action, String description) {
        try {
            action.run();
            check(false, description + " (expected IllegalArgumentException, but none thrown)");
        } catch (IllegalArgumentException expected) {
            check(true, description);
        } catch (Throwable unexpected) {
            check(false, description + " (unexpected exception: " + unexpected + ")");
        }
    }

    private static void check(boolean condition, String description) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + description);
        } else {
            failed++;
            System.out.println("[FAIL] " + description);
        }
    }
}
