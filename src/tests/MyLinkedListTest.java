package tests;

import java.util.ArrayList;
import model.Status;
import model.StatusRecord;
import structures.MyLinkedList;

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

        check(history.size() == 5 && !history.isEmpty(),
                "Append 5 status records (expects size 5, isEmpty false)");
        check(history.get(0).equals(s1)
                && history.get(2).equals(s3)
                && history.get(4).equals(s5),
                "Read head, middle, and tail (expects s1, s3, s5)");

        ArrayList<StatusRecord> snapshot = history.toArrayList();
        check(snapshot.size() == 5 && snapshot.get(1).equals(s2) && snapshot.get(3).equals(s4),
                "Export via toArrayList (expects 5 ordered elements)");

        StatusRecord removedMiddle = history.removeAt(2);
        check(removedMiddle.equals(s3) && history.size() == 4 && history.get(2).equals(s4),
                "Remove middle at index 2 (expects s3 removed, size 4)");

        StatusRecord removedHead = history.removeAt(0);
        check(removedHead.equals(s1) && history.size() == 3 && history.get(0).equals(s2),
                "Remove head at index 0 (expects s1 removed, new head s2)");

        StatusRecord removedTail = history.removeAt(history.size() - 1);
        StatusRecord s6 = new StatusRecord(Status.RESOLVED, 600L, "Re-verified");
        history.addLast(s6);
        check(removedTail.equals(s5)
                && history.size() == 3
                && history.get(0).equals(s2)
                && history.get(1).equals(s4)
                && history.get(2).equals(s6),
                "Remove tail then addLast (expects tail updated to s6)");

        history.addFirst(s1);
        check(history.size() == 4 && history.get(0).equals(s1) && history.get(3).equals(s6),
                "Prepend via addFirst (expects head s1, tail s6)");
    }

    private static void runBoundaryTests() {
        System.out.println("----- BOUNDARY TESTS -----");

        MyLinkedList<String> list = new MyLinkedList<String>();
        check(list.isEmpty() && list.size() == 0 && list.toArrayList().isEmpty(),
                "New list state (expects isEmpty true, size 0)");

        list.addLast("OnlyItem");
        check(!list.isEmpty() && list.size() == 1 && "OnlyItem".equals(list.get(0)),
                "Single-element addLast (expects size 1, OnlyItem)");

        String removed = list.removeAt(0);
        check("OnlyItem".equals(removed) && list.isEmpty() && list.size() == 0,
                "Remove sole element (expects isEmpty true, size 0)");

        list.addFirst("FirstAgain");
        list.addLast("SecondAgain");
        check(list.size() == 2
                && "FirstAgain".equals(list.get(0))
                && "SecondAgain".equals(list.get(1)),
                "Re-insert after emptying list (expects FirstAgain, SecondAgain)");

        MyLinkedList<String> singleFirst = new MyLinkedList<String>();
        singleFirst.addFirst("SoloHead");
        String removedSolo = singleFirst.removeAt(0);
        singleFirst.addLast("AfterReset");
        check("SoloHead".equals(removedSolo)
                && singleFirst.size() == 1
                && "AfterReset".equals(singleFirst.get(0)),
                "Single-element addFirst remove and addLast (expects AfterReset)");
    }

    private static void runInvalidInputTests() {
        System.out.println("----- INVALID INPUT TESTS -----");

        MyLinkedList<StatusRecord> emptyList = new MyLinkedList<StatusRecord>();

        boolean caught = false;
        try {
            emptyList.get(0);
        } catch (IndexOutOfBoundsException e) {
            caught = true;
        }
        check(caught, "get(0) on empty list (expects IndexOutOfBoundsException)");

        caught = false;
        try {
            emptyList.removeAt(0);
        } catch (IndexOutOfBoundsException e) {
            caught = true;
        }
        check(caught, "removeAt(0) on empty list (expects IndexOutOfBoundsException)");

        MyLinkedList<String> list = new MyLinkedList<String>();
        list.addLast("A");
        list.addLast("B");

        caught = false;
        try {
            list.get(-1);
        } catch (IndexOutOfBoundsException e) {
            caught = true;
        }
        check(caught, "get(-1) negative index (expects IndexOutOfBoundsException)");

        caught = false;
        try {
            list.get(2);
        } catch (IndexOutOfBoundsException e) {
            caught = true;
        }
        check(caught, "get(size) upper index (expects IndexOutOfBoundsException)");

        caught = false;
        try {
            list.removeAt(-1);
        } catch (IndexOutOfBoundsException e) {
            caught = true;
        }
        check(caught, "removeAt(-1) negative index (expects IndexOutOfBoundsException)");

        caught = false;
        try {
            list.removeAt(2);
        } catch (IndexOutOfBoundsException e) {
            caught = true;
        }
        check(caught, "removeAt(size) upper index (expects IndexOutOfBoundsException)");

        caught = false;
        try {
            list.addFirst(null);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "addFirst(null) check (expects IllegalArgumentException)");

        caught = false;
        try {
            list.addLast(null);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "addLast(null) check (expects IllegalArgumentException)");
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
