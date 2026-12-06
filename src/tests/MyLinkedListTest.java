package tests;

import java.util.ArrayList;
import model.Status;
import model.StatusRecord;
import structures.MyLinkedList;

/**
 * Unit tests for custom singly linked list (MyLinkedList).
 */
public class MyLinkedListTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== MyLinkedListTest ===");

        runNormalTests();
        runBoundaryTests();
        runInvalidInputTests();

        System.out.println("----------------------------------------");
        System.out.println("MyLinkedListTest Summary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runNormalTests() {
        System.out.println("----- NORMAL TESTS -----");

        MyLinkedList<StatusRecord> history = new MyLinkedList<StatusRecord>();
        StatusRecord s1 = new StatusRecord(Status.SUBMITTED, 100L, "Submitted");
        StatusRecord s2 = new StatusRecord(Status.QUEUED, 200L, "Queued");
        StatusRecord s3 = new StatusRecord(Status.ASSIGNED, 300L, "Assigned");
        StatusRecord s4 = new StatusRecord(Status.IN_PROGRESS, 400L, "In progress");
        StatusRecord s5 = new StatusRecord(Status.RESOLVED, 500L, "Resolved");

        history.addLast(s1);
        history.addLast(s2);
        history.addLast(s3);
        history.addLast(s4);
        history.addLast(s5);

        check(history.size() == 5 && !history.isEmpty(), "addLast adds 5 StatusRecord entries");
        check(history.get(0).equals(s1)
                && history.get(2).equals(s3)
                && history.get(4).equals(s5),
                "get(index) reads head, middle, and tail entries in insertion order");

        ArrayList<StatusRecord> snapshot = history.toArrayList();
        check(snapshot.size() == 5 && snapshot.get(1).equals(s2) && snapshot.get(3).equals(s4),
                "toArrayList exports elements in order");

        // Remove middle (index 2 -> s3)
        StatusRecord removedMiddle = history.removeAt(2);
        check(removedMiddle.equals(s3) && history.size() == 4 && history.get(2).equals(s4),
                "removeAt removes middle node and shifts subsequent indices");

        // Remove head (index 0 -> s1)
        StatusRecord removedHead = history.removeAt(0);
        check(removedHead.equals(s1) && history.size() == 3 && history.get(0).equals(s2),
                "removeAt(0) removes head node and updates head");

        // Remove tail (index size - 1 -> s5) and append again to verify tail pointer integrity
        StatusRecord removedTail = history.removeAt(history.size() - 1);
        StatusRecord s6 = new StatusRecord(Status.RESOLVED, 600L, "Re-verified");
        history.addLast(s6);
        check(removedTail.equals(s5)
                && history.size() == 3
                && history.get(0).equals(s2)
                && history.get(1).equals(s4)
                && history.get(2).equals(s6),
                "removeAt(size - 1) updates tail properly so subsequent addLast works");

        // Verify addFirst prepends properly
        history.addFirst(s1);
        check(history.size() == 4 && history.get(0).equals(s1) && history.get(3).equals(s6),
                "addFirst prepends element at index 0 while preserving tail");
    }

    private static void runBoundaryTests() {
        System.out.println("----- BOUNDARY TESTS -----");

        MyLinkedList<String> list = new MyLinkedList<String>();
        check(list.isEmpty() && list.size() == 0 && list.toArrayList().isEmpty(),
                "Newly created MyLinkedList is empty with size 0");

        // Single-element addLast -> removeAt(0) -> re-add
        list.addLast("OnlyItem");
        check(!list.isEmpty() && list.size() == 1 && "OnlyItem".equals(list.get(0)),
                "Single-element addLast sets both head and tail");

        String removed = list.removeAt(0);
        check("OnlyItem".equals(removed) && list.isEmpty() && list.size() == 0,
                "Removing sole element empties list cleanly");

        list.addFirst("FirstAgain");
        list.addLast("SecondAgain");
        check(list.size() == 2
                && "FirstAgain".equals(list.get(0))
                && "SecondAgain".equals(list.get(1)),
                "Re-inserting via addFirst and addLast after emptying works properly");

        // Single-element via addFirst -> removeAt(0) -> addLast
        MyLinkedList<String> singleFirst = new MyLinkedList<String>();
        singleFirst.addFirst("SoloHead");
        check("SoloHead".equals(singleFirst.removeAt(0)) && singleFirst.isEmpty(),
                "Single-element addFirst followed by removeAt(0) resets list to empty");
        singleFirst.addLast("AfterReset");
        check(singleFirst.size() == 1 && "AfterReset".equals(singleFirst.get(0)),
                "addLast works cleanly after removing sole addFirst element");
    }

    private static void runInvalidInputTests() {
        System.out.println("----- INVALID INPUT TESTS -----");

        MyLinkedList<StatusRecord> emptyList = new MyLinkedList<StatusRecord>();
        expectIndexOutOfBounds(() -> emptyList.get(0), "get(0) on empty list throws IndexOutOfBoundsException");
        expectIndexOutOfBounds(() -> emptyList.removeAt(0),
                "removeAt(0) on empty list throws IndexOutOfBoundsException");

        MyLinkedList<String> list = new MyLinkedList<String>();
        list.addLast("A");
        list.addLast("B");

        expectIndexOutOfBounds(() -> list.get(-1), "get(-1) throws IndexOutOfBoundsException");
        expectIndexOutOfBounds(() -> list.get(2), "get(size) throws IndexOutOfBoundsException");
        expectIndexOutOfBounds(() -> list.removeAt(-1), "removeAt(-1) throws IndexOutOfBoundsException");
        expectIndexOutOfBounds(() -> list.removeAt(2), "removeAt(size) throws IndexOutOfBoundsException");

        expectIllegalArgument(() -> list.addFirst(null), "addFirst(null) throws IllegalArgumentException");
        expectIllegalArgument(() -> list.addLast(null), "addLast(null) throws IllegalArgumentException");
    }

    private static void expectIndexOutOfBounds(Runnable action, String description) {
        try {
            action.run();
            check(false, description + " (expected IndexOutOfBoundsException, but none thrown)");
        } catch (IndexOutOfBoundsException expected) {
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
