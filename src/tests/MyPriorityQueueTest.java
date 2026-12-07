package tests;

import model.Request;
import model.ServiceCategory;
import structures.MyPriorityQueue;
import structures.RequestPriorityComparator;

public class MyPriorityQueueTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== MyPriorityQueueTest ===");

        runNormalTests();
        runBoundaryTests();
        runInvalidInputTests();

        System.out.println("----------------------------------------");
        System.out.println("MyPriorityQueueTest Summary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runNormalTests() {
        System.out.println("----- NORMAL TESTS -----");

        MyPriorityQueue<Request> pq = new MyPriorityQueue<Request>(new RequestPriorityComparator());
        Request u4 = new Request(101, "Road flooding", ServiceCategory.ROAD, "Z1", 4, 200L);
        Request u5Late = new Request(102, "Transformer fire", ServiceCategory.ELECTRICAL, "Z2", 5, 300L);
        Request u3 = new Request(103, "Fence repair", ServiceCategory.PARKS, "Z3", 3, 100L);
        Request u5Early = new Request(104, "Main pipe burst", ServiceCategory.WATER, "Z1", 5, 150L);

        pq.insert(u4);
        pq.insert(u5Late);
        pq.insert(u3);
        pq.insert(u5Early);

        check(pq.size() == 4 && !pq.isEmpty(),
                "Insert 4 requests into heap (expects size 4, isEmpty false)");
        check(pq.peek().getRequestId() == 104 && pq.size() == 4,
                "Peek top urgent request (expects ID 104, size unchanged 4)");

        Request first = pq.extractTop();
        Request second = pq.extractTop();
        Request third = pq.extractTop();
        Request fourth = pq.extractTop();
        check(first.getRequestId() == 104
                && second.getRequestId() == 102
                && third.getRequestId() == 101
                && fourth.getRequestId() == 103
                && pq.isEmpty(),
                "Extract all by urgency then timestamp (expects IDs 104, 102, 101, 103)");

        // Verify timestamp tie-breaking across same urgencyLevel = 5
        MyPriorityQueue<Request> tieHeap = new MyPriorityQueue<Request>();
        tieHeap.insert(new Request(201, "Emergency C", ServiceCategory.WATER, "Z1", 5, 500L));
        tieHeap.insert(new Request(202, "Emergency A", ServiceCategory.WATER, "Z1", 5, 100L));
        tieHeap.insert(new Request(203, "Emergency B", ServiceCategory.WATER, "Z1", 5, 300L));

        check(tieHeap.extractTop().getRequestId() == 202
                && tieHeap.extractTop().getRequestId() == 203
                && tieHeap.extractTop().getRequestId() == 201,
                "Same urgency tie-breaker (expects earlier createdAt first 202, 203, 201)");

        // Interleaved insert when a critical request arrives mid-dispatch
        pq.insert(new Request(301, "Urgency 4 job", ServiceCategory.ROAD, "Z1", 4, 100L));
        pq.insert(new Request(302, "Urgency 4 later", ServiceCategory.ROAD, "Z2", 4, 200L));
        Request out1 = pq.extractTop();
        pq.insert(new Request(303, "New Urgency 5 arrival", ServiceCategory.ELECTRICAL, "Z1", 5, 250L));
        Request out2 = pq.extractTop();
        Request out3 = pq.extractTop();
        check(out1.getRequestId() == 301
                && out2.getRequestId() == 303
                && out3.getRequestId() == 302,
                "Interleaved insert and extractTop (expects IDs 301, 303, 302)");
    }

    private static void runBoundaryTests() {
        System.out.println("----- BOUNDARY TESTS -----");

        MyPriorityQueue<Request> emptyHeap = new MyPriorityQueue<Request>();
        check(emptyHeap.isEmpty() && emptyHeap.size() == 0,
                "New priority queue state (expects isEmpty true, size 0)");

        Request solo = new Request(1, "Solo urgent", ServiceCategory.WATER, "Z1", 5, 10L);
        emptyHeap.insert(solo);
        check(emptyHeap.size() == 1 && emptyHeap.peek().getRequestId() == 1,
                "Single-element insert and peek (expects ID 1, size 1)");
        check(emptyHeap.extractTop().getRequestId() == 1 && emptyHeap.isEmpty(),
                "Extract sole element (expects ID 1, isEmpty true)");

        // Dynamic resize past initialCapacity = 2 across multiple doublings
        MyPriorityQueue<Request> smallHeap = new MyPriorityQueue<Request>(2, new RequestPriorityComparator());
        for (int i = 20; i >= 1; i--) {
            int urgency;
            if (i % 2 == 0) {
                urgency = 5;
            } else {
                urgency = 4;
            }
            smallHeap.insert(new Request(i, "Job " + i, ServiceCategory.ROAD, "Z1", urgency, i * 10L));
        }
        check(smallHeap.size() == 20,
                "Dynamic array resize from capacity 2 to 20 items (expects size 20)");

        boolean validOrder = true;
        Request prev = smallHeap.extractTop();
        RequestPriorityComparator comp = new RequestPriorityComparator();
        while (!smallHeap.isEmpty()) {
            Request curr = smallHeap.extractTop();
            if (comp.compare(prev, curr) > 0) {
                validOrder = false;
                break;
            }
            prev = curr;
        }
        check(validOrder && smallHeap.isEmpty(),
                "All 20 resized items extract in priority order (expects validOrder true)");

        // Exact urgency and timestamp tie falls back to requestId ascending
        MyPriorityQueue<Request> exactTie = new MyPriorityQueue<Request>(new RequestPriorityComparator());
        exactTie.insert(new Request(55, "Same time B", ServiceCategory.WATER, "Z1", 5, 999L));
        exactTie.insert(new Request(12, "Same time A", ServiceCategory.WATER, "Z1", 5, 999L));
        check(exactTie.extractTop().getRequestId() == 12
                && exactTie.extractTop().getRequestId() == 55,
                "Identical urgency and timestamp tie (expects smaller ID 12 then 55)");
    }

    private static void runInvalidInputTests() {
        System.out.println("----- INVALID INPUT TESTS -----");

        MyPriorityQueue<Request> pq = new MyPriorityQueue<Request>();

        boolean caught = false;
        try {
            pq.extractTop();
        } catch (IllegalStateException e) {
            caught = true;
        }
        check(caught, "extractTop on empty heap (expects IllegalStateException)");

        caught = false;
        try {
            pq.peek();
        } catch (IllegalStateException e) {
            caught = true;
        }
        check(caught, "peek on empty heap (expects IllegalStateException)");

        pq.insert(new Request(10, "Temp", ServiceCategory.PARKS, "Z1", 4, 100L));
        pq.extractTop();

        caught = false;
        try {
            pq.extractTop();
        } catch (IllegalStateException e) {
            caught = true;
        }
        check(caught, "extractTop after draining heap (expects IllegalStateException)");

        caught = false;
        try {
            pq.insert(null);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "insert(null) check (expects IllegalArgumentException)");

        caught = false;
        try {
            new MyPriorityQueue<Request>(0);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Zero initialCapacity check (expects IllegalArgumentException)");

        caught = false;
        try {
            new MyPriorityQueue<Request>(-5);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Negative initialCapacity check (expects IllegalArgumentException)");

        caught = false;
        try {
            new MyPriorityQueue<Request>(null);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Null Comparator constructor check (expects IllegalArgumentException)");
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
