package tests;

import algorithms.SortResult;
import algorithms.Sorters;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;

public class SortersTest {

    static int passed = 0;
    static int failed = 0;

    static String[] sorterNames = {
        "bubbleSort",
        "selectionSort",
        "insertionSort",
        "mergeSort",
        "quickSort"
    };

    static Comparator<Integer> intAscending = Comparator.naturalOrder();
    static Comparator<String> stringDescending = Comparator.reverseOrder();
    static Comparator<String> stringByLength = new LengthThenAlphaComparator();

    public static void main(String[] args) {
        System.out.println("----- NORMAL TESTS -----");
        testRandomInput();
        testCustomComparators();
        testIsSorted();
        testCompareAll();

        System.out.println();
        System.out.println("----- BOUNDARY TESTS -----");
        testAlreadySorted();
        testReverseSorted();
        testDuplicates();
        testSingleElement();
        testTwoElements();
        testEmptyArray();
        testCompareAllEmpty();

        System.out.println();
        System.out.println("----- INVALID INPUT TESTS -----");
        testNullArray();
        testNullComparator();

        System.out.println();
        System.out.println("SortersTest: " + passed + " passed, " + failed + " failed");
    }

    static void testRandomInput() {
        Random random = new Random(42);

        Integer[] small = new Integer[50];
        for (int i = 0; i < small.length; i++) {
            small[i] = random.nextInt(200) - 50;
        }
        checkAllSorters("random 50 ints", small, intAscending);

        Integer[] large = new Integer[1000];
        for (int i = 0; i < large.length; i++) {
            large[i] = random.nextInt(10000) - 5000;
        }
        checkAllSorters("random 1000 ints", large, intAscending);
    }

    static void testCustomComparators() {
        String[] input = {"delta", "alpha", "charlie", "bravo", "echo"};
        checkAllSorters("strings descending", input, stringDescending);
        checkAllSorters("strings by length", input, stringByLength);
    }

    static void testIsSorted() {
        Integer[] sorted = {1, 2, 3, 4, 5};
        checkIsSorted("ascending", sorted, intAscending, true);

        Integer[] unsorted = {3, 1, 4, 5, 2};
        checkIsSorted("shuffled", unsorted, intAscending, false);

        Integer[] firstPairWrong = {2, 1, 3, 4, 5};
        checkIsSorted("first pair swapped", firstPairWrong, intAscending, false);

        Integer[] lastPairWrong = {1, 2, 3, 5, 4};
        checkIsSorted("last pair swapped", lastPairWrong, intAscending, false);

        Integer[] withDuplicates = {1, 2, 2, 3, 3};
        checkIsSorted("ascending with duplicates", withDuplicates, intAscending, true);

        Integer[] twoUnsorted = {2, 1};
        checkIsSorted("two swapped", twoUnsorted, intAscending, false);

        // An empty or single-element array has no pair out of order
        Integer[] empty = {};
        checkIsSorted("empty", empty, intAscending, true);

        Integer[] single = {7};
        checkIsSorted("single", single, intAscending, true);

        String[] descending = {"elijah", "delta", "core"};
        checkIsSorted("descending strings, desc comparator", descending, stringDescending, true);

        String[] ascending = {"core", "delta", "elijah"};
        checkIsSorted("ascending strings, desc comparator", ascending, stringDescending, false);
    }

    static void testCompareAll() {
        Integer[] input = {9, 3, 7, 1, 5, 3, 8, 2};
        Integer[] original = {9, 3, 7, 1, 5, 3, 8, 2};
        Integer[] expected = {1, 2, 3, 3, 5, 7, 8, 9};
        String[] expectedNames = {"Bubble Sort", "Selection Sort", "Insertion Sort", "Merge Sort", "Quick Sort"};

        ArrayList<SortResult<Integer>> results = Sorters.compareAll(input, intAscending);

        String countLabel = "compareAll: result count (expects 5)";
        if (results.size() == 5) {
            pass(countLabel);
        } else {
            fail(countLabel + " got " + results.size());
        }
        check(Arrays.equals(input, original), "compareAll: input untouched (expects original order)");

        if (results.size() != 5) {
            return;
        }

        for (int i = 0; i < results.size(); i++) {
            SortResult<Integer> result = results.get(i);
            String name = result.algorithmName;

            String nameLabel = "compareAll: result " + i + " name (expects " + expectedNames[i] + ")";
            if (name.equals(expectedNames[i])) {
                pass(nameLabel);
            } else {
                fail(nameLabel + " got " + name);
            }
            check(Arrays.equals(result.sortedArray, expected), "compareAll: " + name + " output (expects " + Arrays.toString(expected) + ")");
            check(result.sortedCorrectly, "compareAll: " + name + " sortedCorrectly (expects true)");
            check(result.elapsedNanos >= 0, "compareAll: " + name + " time (expects >= 0)");
            check(result.sortedArray != input, "compareAll: " + name + " uses a copy (expects not the input)");
        }

        // Each algorithm must get its own copy, not a shared array
        boolean allSeparate = true;
        for (int i = 0; i < results.size(); i++) {
            for (int j = i + 1; j < results.size(); j++) {
                if (results.get(i).sortedArray == results.get(j).sortedArray) {
                    allSeparate = false;
                }
            }
        }
        check(allSeparate, "compareAll: copies are separate (expects 5 distinct arrays)");
    }

    static void testAlreadySorted() {
        Integer[] input = {1, 2, 3, 4, 5, 6};
        checkAllSorters("already sorted", input, intAscending);
    }

    static void testReverseSorted() {
        Integer[] input = {6, 5, 4, 3, 2, 1};
        checkAllSorters("reverse sorted", input, intAscending);
    }

    static void testDuplicates() {
        Integer[] input = {4, 2, 4, 1, 2, 4, 1, 3};
        checkAllSorters("duplicates", input, intAscending);

        Integer[] allSame = {7, 7, 7, 7, 7};
        checkAllSorters("all same", allSame, intAscending);
    }

    static void testSingleElement() {
        Integer[] input = {42};
        checkAllSorters("single element", input, intAscending);
    }

    static void testTwoElements() {
        Integer[] input = {2, 1};
        checkAllSorters("two elements", input, intAscending);
    }

    static void testEmptyArray() {
        Integer[] input = {};
        checkAllSorters("empty", input, intAscending);
    }

    static void testCompareAllEmpty() {
        Integer[] input = {};
        ArrayList<SortResult<Integer>> results = Sorters.compareAll(input, intAscending);

        boolean allEmptyAndSorted = results.size() == 5;
        for (int i = 0; i < results.size(); i++) {
            SortResult<Integer> result = results.get(i);
            if (result.sortedArray.length != 0 || !result.sortedCorrectly) {
                allEmptyAndSorted = false;
            }
        }
        check(allEmptyAndSorted, "compareAll: empty input (expects 5 empty sorted results)");
    }

    static void testNullArray() {
        for (int i = 0; i < sorterNames.length; i++) {
            String name = sorterNames[i];
            try {
                runSorter(name, null, intAscending);
                fail(name + ": null array (expects exception)");
            } catch (IllegalArgumentException e) {
                pass(name + ": null array (expects exception)");
            }
        }

        try {
            Sorters.compareAll(null, intAscending);
            fail("compareAll: null array (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("compareAll: null array (expects exception)");
        }

        try {
            Sorters.isSorted(null, intAscending);
            fail("isSorted: null array (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("isSorted: null array (expects exception)");
        }
    }

    static void testNullComparator() {
        for (int i = 0; i < sorterNames.length; i++) {
            String name = sorterNames[i];
            Integer[] array = {3, 1, 2};
            try {
                runSorter(name, array, null);
                fail(name + ": null comparator (expects exception)");
            } catch (IllegalArgumentException e) {
                pass(name + ": null comparator (expects exception)");
            }
        }

        Integer[] array = {3, 1, 2};

        try {
            Sorters.compareAll(array, null);
            fail("compareAll: null comparator (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("compareAll: null comparator (expects exception)");
        }

        try {
            Sorters.isSorted(array, null);
            fail("isSorted: null comparator (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("isSorted: null comparator (expects exception)");
        }
    }

    static <T> void runSorter(String name, T[] array, Comparator<T> comparator) {
        if (name.equals("bubbleSort")) {
            Sorters.bubbleSort(array, comparator);
        } else if (name.equals("selectionSort")) {
            Sorters.selectionSort(array, comparator);
        } else if (name.equals("insertionSort")) {
            Sorters.insertionSort(array, comparator);
        } else if (name.equals("mergeSort")) {
            Sorters.mergeSort(array, comparator);
        } else if (name.equals("quickSort")) {
            Sorters.quickSort(array, comparator);
        }
    }

    static <T> void checkIsSorted(String label, T[] array, Comparator<T> comparator, boolean expected) {
        boolean actual = Sorters.isSorted(array, comparator);
        String message = "isSorted: " + label + " (expects " + expected + ")";
        if (actual == expected) {
            pass(message);
        } else {
            fail(message + " got " + actual);
        }
    }

    // Sorts a copy with each algorithm and compares it to Arrays.sort
    static <T> void checkAllSorters(String label, T[] input, Comparator<T> comparator) {
        T[] expected = Arrays.copyOf(input, input.length);
        Arrays.sort(expected, comparator);

        for (int i = 0; i < sorterNames.length; i++) {
            String name = sorterNames[i];
            T[] copy = Arrays.copyOf(input, input.length);
            runSorter(name, copy, comparator);

            String message = name + ": " + label + " (matches Arrays.sort)";
            if (Arrays.equals(copy, expected)) {
                pass(message);
            } else {
                fail(message + " got " + Arrays.toString(copy));
            }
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

// Shorter strings first, and equal lengths are ordered alphabetically
class LengthThenAlphaComparator implements Comparator<String> {
    public int compare(String a, String b) {
        if (a.length() != b.length()) {
            return a.length() - b.length();
        }
        return a.compareTo(b);
    }
}
