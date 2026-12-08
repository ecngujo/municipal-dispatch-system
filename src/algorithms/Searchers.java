package algorithms;

import java.util.Comparator;

public class Searchers {

    private static <T> void validateSearchInputs(T[] array, T target, Comparator<T> comparator) {
        if (array == null) {
            throw new IllegalArgumentException("Array cannot be null");
        }
        if (target == null) {
            throw new IllegalArgumentException("Target cannot be null");
        }
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null");
        }
    }

    public static <T> boolean isSorted(T[] array, Comparator<T> comparator) {
        if (array == null) {
            throw new IllegalArgumentException("Array cannot be null");
        }
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null");
        }

        for (int i = 0; i < array.length; i++) {
            if (array[i] == null) {
                throw new IllegalArgumentException("Array cannot contain null elements");
            }
            if (i > 0 && comparator.compare(array[i - 1], array[i]) > 0) {
                return false;
            }
        }
        return true;
    }

    public static <T> int sequentialSearch(T[] array, T target, Comparator<T> comparator) {
        validateSearchInputs(array, target, comparator);

        for (int i = 0; i < array.length; i++) {
            if (array[i] == null) {
                throw new IllegalArgumentException("Array cannot contain null elements");
            }
            if (comparator.compare(array[i], target) == 0) {
                return i;
            }
        }
        return -1;
    }

    public static <T> int binarySearchIterative(T[] array, T target, Comparator<T> comparator) {
        // Check that array is sorted first, then narrow low and high around the middle element
        validateSearchInputs(array, target, comparator);
        if (!isSorted(array, comparator)) {
            throw new IllegalArgumentException("Binary search requires a sorted array");
        }

        int low = 0;
        int high = array.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int cmp = comparator.compare(array[mid], target);

            if (cmp == 0) {
                return mid;
            } else if (cmp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    public static <T> int binarySearchRecursive(T[] array, T target, Comparator<T> comparator) {
        // Check sorted order first before running the recursive halving helper
        validateSearchInputs(array, target, comparator);
        if (!isSorted(array, comparator)) {
            throw new IllegalArgumentException("Binary search requires a sorted array");
        }

        return binarySearchRecursiveHelper(array, target, 0, array.length - 1, comparator);
    }

    private static <T> int binarySearchRecursiveHelper(T[] array, T target, int low, int high, Comparator<T> comparator) {
        if (low > high) {
            return -1;
        }

        int mid = low + (high - low) / 2;
        int cmp = comparator.compare(array[mid], target);

        if (cmp == 0) {
            return mid;
        } else if (cmp < 0) {
            return binarySearchRecursiveHelper(array, target, mid + 1, high, comparator);
        } else {
            return binarySearchRecursiveHelper(array, target, low, mid - 1, comparator);
        }
    }
}
