package tests;

import algorithms.Searchers;
import java.util.Comparator;
import model.Request;
import model.ServiceCategory;

public class SearchersTest {

    static int passed = 0;
    static int failed = 0;

    static String[] searcherNames = {
        "sequentialSearch",
        "binarySearchIterative",
        "binarySearchRecursive"
    };

    static Comparator<Integer> intAscending = Comparator.naturalOrder();
    static Comparator<String> stringDescending = Comparator.reverseOrder();
    static Comparator<Request> requestById = new RequestIdSearchComparator();

    public static void main(String[] args) {
        System.out.println("----- NORMAL TESTS -----");
        testSortedPositions();
        testMissingTargets();
        testSequentialOnUnsorted();
        testCustomComparators();
        testIsSorted();

        System.out.println();
        System.out.println("----- BOUNDARY TESTS -----");
        testDuplicates();
        testEmptyArray();
        testSingleElementArray();
        testTwoElementArray();

        System.out.println();
        System.out.println("----- INVALID INPUT TESTS -----");
        testUnsortedInputOnBinarySearch();
        testNullInputs();

        System.out.println();
        System.out.println("SearchersTest: " + passed + " passed, " + failed + " failed");
    }

    static void testSortedPositions() {
        Integer[] odd = {10, 20, 30, 40, 50};
        checkAllSearchers("odd array first", odd, 10, intAscending, 0);
        checkAllSearchers("odd array lower interior", odd, 20, intAscending, 1);
        checkAllSearchers("odd array middle", odd, 30, intAscending, 2);
        checkAllSearchers("odd array upper interior", odd, 40, intAscending, 3);
        checkAllSearchers("odd array last", odd, 50, intAscending, 4);

        Integer[] even = {10, 20, 30, 40};
        checkAllSearchers("even array first", even, 10, intAscending, 0);
        checkAllSearchers("even array lower middle", even, 20, intAscending, 1);
        checkAllSearchers("even array upper middle", even, 30, intAscending, 2);
        checkAllSearchers("even array last", even, 40, intAscending, 3);
    }

    static void testMissingTargets() {
        Integer[] data = {10, 20, 30, 40, 50};
        checkAllSearchers("missing below minimum", data, 5, intAscending, -1);
        checkAllSearchers("missing lower gap", data, 25, intAscending, -1);
        checkAllSearchers("missing upper gap", data, 45, intAscending, -1);
        checkAllSearchers("missing above maximum", data, 60, intAscending, -1);
    }

    static void testSequentialOnUnsorted() {
        Integer[] unsorted = {40, 10, 50, 20, 30};
        checkInt("sequentialSearch: unsorted first", Searchers.sequentialSearch(unsorted, 40, intAscending), 0);
        checkInt("sequentialSearch: unsorted middle", Searchers.sequentialSearch(unsorted, 50, intAscending), 2);
        checkInt("sequentialSearch: unsorted last", Searchers.sequentialSearch(unsorted, 30, intAscending), 4);
        checkInt("sequentialSearch: unsorted missing", Searchers.sequentialSearch(unsorted, 99, intAscending), -1);
    }

    static void testCustomComparators() {
        String[] words = {"echo", "delta", "charlie", "bravo", "alpha"};
        checkAllSearchers("descending strings first", words, "echo", stringDescending, 0);
        checkAllSearchers("descending strings middle", words, "charlie", stringDescending, 2);
        checkAllSearchers("descending strings last", words, "alpha", stringDescending, 4);
        checkAllSearchers("descending strings missing", words, "foxtrot", stringDescending, -1);

        Request[] requests = {
            new Request(101, "Main leak", ServiceCategory.WATER, "Z1", 5, 1000L),
            new Request(105, "Pothole repair", ServiceCategory.ROAD, "Z2", 3, 1100L),
            new Request(110, "Outage check", ServiceCategory.ELECTRICAL, "Z3", 4, 1200L),
            new Request(120, "Tree trimming", ServiceCategory.PARKS, "Z4", 1, 1300L)
        };
        Request probeFirst = new Request(101, "Probe", ServiceCategory.WATER, "Z1", 1, 0L);
        Request probeMid = new Request(110, "Probe", ServiceCategory.WATER, "Z1", 1, 0L);
        Request probeLast = new Request(120, "Probe", ServiceCategory.WATER, "Z1", 1, 0L);
        Request probeMissing = new Request(115, "Probe", ServiceCategory.WATER, "Z1", 1, 0L);

        checkAllSearchers("requests by ID first", requests, probeFirst, requestById, 0);
        checkAllSearchers("requests by ID middle", requests, probeMid, requestById, 2);
        checkAllSearchers("requests by ID last", requests, probeLast, requestById, 3);
        checkAllSearchers("requests by ID missing", requests, probeMissing, requestById, -1);
    }

    static void testIsSorted() {
        check(Searchers.isSorted(new Integer[]{1, 2, 3, 4, 5}, intAscending), "isSorted: ascending ints (expects true)");
        check(!Searchers.isSorted(new Integer[]{3, 1, 4, 2}, intAscending), "isSorted: shuffled ints (expects false)");
        check(!Searchers.isSorted(new Integer[]{2, 1, 3, 4}, intAscending), "isSorted: first pair unsorted (expects false)");
        check(!Searchers.isSorted(new Integer[]{1, 2, 4, 3}, intAscending), "isSorted: last pair unsorted (expects false)");
        check(Searchers.isSorted(new Integer[]{1, 2, 2, 3}, intAscending), "isSorted: ascending duplicates (expects true)");
        check(Searchers.isSorted(new String[]{"echo", "delta", "alpha"}, stringDescending), "isSorted: descending strings (expects true)");
        check(!Searchers.isSorted(new String[]{"alpha", "delta", "echo"}, stringDescending), "isSorted: ascending strings with desc comparator (expects false)");
    }

    static void testDuplicates() {
        Integer[] dupes = {10, 20, 20, 20, 30};

        // Sequential search must return the earliest matching index
        int seqIndex = Searchers.sequentialSearch(dupes, 20, intAscending);
        checkInt("sequentialSearch: duplicate returns first match", seqIndex, 1);

        int iterIndex = Searchers.binarySearchIterative(dupes, 20, intAscending);
        check(iterIndex >= 1 && iterIndex <= 3 && dupes[iterIndex].equals(20),
                "binarySearchIterative: duplicate target in range 1..3 (expects matching index)");

        int recIndex = Searchers.binarySearchRecursive(dupes, 20, intAscending);
        check(recIndex >= 1 && recIndex <= 3 && dupes[recIndex].equals(20),
                "binarySearchRecursive: duplicate target in range 1..3 (expects matching index)");

        Integer[] allSame = {7, 7, 7, 7};
        checkInt("sequentialSearch: all same elements", Searchers.sequentialSearch(allSame, 7, intAscending), 0);

        int iterSame = Searchers.binarySearchIterative(allSame, 7, intAscending);
        check(iterSame >= 0 && iterSame < allSame.length && allSame[iterSame].equals(7),
                "binarySearchIterative: all same elements (expects valid index)");

        int recSame = Searchers.binarySearchRecursive(allSame, 7, intAscending);
        check(recSame >= 0 && recSame < allSame.length && allSame[recSame].equals(7),
                "binarySearchRecursive: all same elements (expects valid index)");

        checkAllSearchers("all same elements missing", allSame, 8, intAscending, -1);
    }

    static void testEmptyArray() {
        Integer[] empty = {};
        check(Searchers.isSorted(empty, intAscending), "isSorted: empty array (expects true)");
        checkAllSearchers("empty array", empty, 10, intAscending, -1);
    }

    static void testSingleElementArray() {
        Integer[] single = {42};
        check(Searchers.isSorted(single, intAscending), "isSorted: single element (expects true)");
        checkAllSearchers("single element found", single, 42, intAscending, 0);
        checkAllSearchers("single element smaller missing", single, 10, intAscending, -1);
        checkAllSearchers("single element larger missing", single, 99, intAscending, -1);
    }

    static void testTwoElementArray() {
        Integer[] two = {15, 25};
        checkAllSearchers("two elements first", two, 15, intAscending, 0);
        checkAllSearchers("two elements second", two, 25, intAscending, 1);
        checkAllSearchers("two elements below", two, 5, intAscending, -1);
        checkAllSearchers("two elements between", two, 20, intAscending, -1);
        checkAllSearchers("two elements above", two, 35, intAscending, -1);
    }

    static void testUnsortedInputOnBinarySearch() {
        checkBinaryRejectsUnsorted("shuffled ints", new Integer[]{30, 10, 20}, 10, intAscending);
        checkBinaryRejectsUnsorted("reverse sorted ints", new Integer[]{50, 40, 30, 20, 10}, 30, intAscending);
        checkBinaryRejectsUnsorted("first pair swapped", new Integer[]{20, 10, 30, 40}, 30, intAscending);
        checkBinaryRejectsUnsorted("last pair swapped", new Integer[]{10, 20, 40, 30}, 10, intAscending);
        checkBinaryRejectsUnsorted("two elements swapped", new Integer[]{20, 10}, 20, intAscending);
        checkBinaryRejectsUnsorted("ascending strings with desc comparator",
                new String[]{"alpha", "bravo", "charlie"}, "bravo", stringDescending);
    }

    static void testNullInputs() {
        Integer[] validArray = {10, 20, 30};

        for (int i = 0; i < searcherNames.length; i++) {
            String name = searcherNames[i];
            try {
                runSearcher(name, null, 10, intAscending);
                fail(name + ": null array (expects exception)");
            } catch (IllegalArgumentException e) {
                pass(name + ": null array (expects exception)");
            }
        }

        try {
            Searchers.isSorted(null, intAscending);
            fail("isSorted: null array (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("isSorted: null array (expects exception)");
        }

        for (int i = 0; i < searcherNames.length; i++) {
            String name = searcherNames[i];
            try {
                runSearcher(name, validArray, null, intAscending);
                fail(name + ": null target (expects exception)");
            } catch (IllegalArgumentException e) {
                pass(name + ": null target (expects exception)");
            }
        }

        for (int i = 0; i < searcherNames.length; i++) {
            String name = searcherNames[i];
            try {
                runSearcher(name, validArray, 10, null);
                fail(name + ": null comparator (expects exception)");
            } catch (IllegalArgumentException e) {
                pass(name + ": null comparator (expects exception)");
            }
        }

        try {
            Searchers.isSorted(validArray, null);
            fail("isSorted: null comparator (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("isSorted: null comparator (expects exception)");
        }

        Integer[] withNullElement = {10, null, 30};

        try {
            Searchers.isSorted(withNullElement, intAscending);
            fail("isSorted: null array element (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("isSorted: null array element (expects exception)");
        }

        // Target 30 forces sequentialSearch past the null at index 1
        try {
            Searchers.sequentialSearch(withNullElement, 30, intAscending);
            fail("sequentialSearch: null array element (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("sequentialSearch: null array element (expects exception)");
        }

        try {
            Searchers.binarySearchIterative(withNullElement, 10, intAscending);
            fail("binarySearchIterative: null array element (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("binarySearchIterative: null array element (expects exception)");
        }

        try {
            Searchers.binarySearchRecursive(withNullElement, 10, intAscending);
            fail("binarySearchRecursive: null array element (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("binarySearchRecursive: null array element (expects exception)");
        }
    }

    static <T> int runSearcher(String name, T[] array, T target, Comparator<T> comparator) {
        if (name.equals("sequentialSearch")) {
            return Searchers.sequentialSearch(array, target, comparator);
        } else if (name.equals("binarySearchIterative")) {
            return Searchers.binarySearchIterative(array, target, comparator);
        } else {
            return Searchers.binarySearchRecursive(array, target, comparator);
        }
    }

    static <T> void checkAllSearchers(String label, T[] array, T target, Comparator<T> comparator, int expected) {
        for (int i = 0; i < searcherNames.length; i++) {
            String name = searcherNames[i];
            int actual = runSearcher(name, array, target, comparator);
            checkInt(name + ": " + label, actual, expected);
        }
    }

    static <T> void checkBinaryRejectsUnsorted(String label, T[] array, T target, Comparator<T> comparator) {
        try {
            Searchers.binarySearchIterative(array, target, comparator);
            fail("binarySearchIterative: " + label + " unsorted (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("binarySearchIterative: " + label + " unsorted (expects exception)");
        }

        try {
            Searchers.binarySearchRecursive(array, target, comparator);
            fail("binarySearchRecursive: " + label + " unsorted (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("binarySearchRecursive: " + label + " unsorted (expects exception)");
        }
    }

    static void checkInt(String label, int actual, int expected) {
        String message = label + " (expects " + expected + ")";
        if (actual == expected) {
            pass(message);
        } else {
            fail(message + " got " + actual);
        }
    }

    static void check(boolean condition, String label) {
        if (condition) {
            pass(label);
        } else {
            fail(label);
        }
    }

    static void pass(String label) {
        passed++;
        System.out.println("PASS: " + label);
    }

    static void fail(String label) {
        failed++;
        System.out.println("FAIL: " + label);
    }
}

class RequestIdSearchComparator implements Comparator<Request> {

    public int compare(Request a, Request b) {
        return Integer.compare(a.getRequestId(), b.getRequestId());
    }
}
