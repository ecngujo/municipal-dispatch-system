package tests;

import model.Request;
import model.ServiceCategory;
import structures.MyQueue;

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

        check(routineQueue.size() == 3 && !routineQueue.isEmpty(),
                "Enqueue 3 routine requests (expects size 3)");
        check(routineQueue.peek().equals(r1) && routineQueue.size() == 3,
                "Peek front request (expects r1, size unchanged 3)");
        check(routineQueue.dequeue().equals(r1)
                && routineQueue.dequeue().equals(r2)
                && routineQueue.dequeue().equals(r3)
                && routineQueue.isEmpty(),
                "Dequeue all requests (expects FIFO order r1, r2, r3)");

        MyQueue<String> q = new MyQueue<String>();
        q.enqueue("Req-A");
        q.enqueue("Req-B");
        String first = q.dequeue();
        q.enqueue("Req-C");
        check("Req-A".equals(first)
                && "Req-B".equals(q.dequeue())
                && "Req-C".equals(q.dequeue())
                && q.isEmpty(),
                "Interleaved enqueue and dequeue (expects Req-A, Req-B, Req-C)");
    }

    private static void runBoundaryTests() {
        System.out.println("----- BOUNDARY TESTS -----");

        MyQueue<Integer> empty = new MyQueue<Integer>();
        check(empty.isEmpty() && empty.size() == 0,
                "New queue state (expects isEmpty true, size 0)");

        MyQueue<Integer> circular = new MyQueue<Integer>(4);
        circular.enqueue(10);
        circular.enqueue(20);
        circular.enqueue(30);
        circular.enqueue(40);
        int d1 = circular.dequeue();
        int d2 = circular.dequeue();
        circular.enqueue(50);
        circular.enqueue(60);

        check(d1 == 10 && d2 == 20
                && circular.size() == 4
                && circular.dequeue() == 30
                && circular.dequeue() == 40
                && circular.dequeue() == 50
                && circular.dequeue() == 60
                && circular.isEmpty(),
                "Circular wrap-around without resize (expects 30, 40, 50, 60)");

        MyQueue<Integer> resizingQueue = new MyQueue<Integer>(3);
        resizingQueue.enqueue(1);
        resizingQueue.enqueue(2);
        resizingQueue.enqueue(3);
        resizingQueue.dequeue();
        resizingQueue.dequeue();

        for (int val = 4; val <= 15; val++) {
            resizingQueue.enqueue(val);
        }

        boolean orderPreserved = (resizingQueue.size() == 13);
        for (int expected = 3; expected <= 15; expected++) {
            if (resizingQueue.dequeue() != expected) {
                orderPreserved = false;
                break;
            }
        }
        check(orderPreserved && resizingQueue.isEmpty(),
                "Capacity resize while wrapped around (expects 3 through 15 in FIFO order)");

        MyQueue<String> capOne = new MyQueue<String>(1);
        capOne.enqueue("One");
        capOne.enqueue("Two");
        check("One".equals(capOne.dequeue()) && "Two".equals(capOne.dequeue()) && capOne.isEmpty(),
                "Initial capacity 1 resize (expects One, Two)");
    }

    private static void runInvalidInputTests() {
        System.out.println("----- INVALID INPUT TESTS -----");

        MyQueue<String> q = new MyQueue<String>();

        boolean caught = false;
        try {
            q.dequeue();
        } catch (IllegalStateException e) {
            caught = true;
        }
        check(caught, "Dequeue on empty queue (expects IllegalStateException)");

        caught = false;
        try {
            q.peek();
        } catch (IllegalStateException e) {
            caught = true;
        }
        check(caught, "Peek on empty queue (expects IllegalStateException)");

        q.enqueue("Temp");
        q.dequeue();

        caught = false;
        try {
            q.dequeue();
        } catch (IllegalStateException e) {
            caught = true;
        }
        check(caught, "Dequeue after draining queue (expects IllegalStateException)");

        caught = false;
        try {
            q.enqueue(null);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Enqueue null item (expects IllegalArgumentException)");

        caught = false;
        try {
            new MyQueue<String>(0);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Zero initialCapacity (expects IllegalArgumentException)");

        caught = false;
        try {
            new MyQueue<String>(-4);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Negative initialCapacity (expects IllegalArgumentException)");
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
