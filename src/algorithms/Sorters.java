package algorithms;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

// Bubble, Selection, Insertion, Merge, and Quick Sort, plus a helper to compare all five on separate copies
public class Sorters {

    private static <T> void validateInputs(T[] array, Comparator<T> comparator) {
        if (array == null) {
            throw new IllegalArgumentException("Array cannot be null");
        }
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null");
        }
    }

    private static <T> void swap(T[] array, int i, int j) {
        T temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }

    public static <T> boolean isSorted(T[] array, Comparator<T> comparator) {
        validateInputs(array, comparator);
        for (int i = 1; i < array.length; i++) {
            if (comparator.compare(array[i - 1], array[i]) > 0) {
                return false;
            }
        }
        return true;
    }

    public static <T> void bubbleSort(T[] array, Comparator<T> comparator) {
        validateInputs(array, comparator);
        int n = array.length;

        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (comparator.compare(array[j], array[j + 1]) > 0) {
                    swap(array, j, j + 1);
                    swapped = true;
                }
            }
            // Stop early if a full pass makes zero swaps
            if (!swapped) {
                break;
            }
        }
    }

    public static <T> void selectionSort(T[] array, Comparator<T> comparator) {
        validateInputs(array, comparator);
        int n = array.length;

        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < n; j++) {
                if (comparator.compare(array[j], array[minIndex]) < 0) {
                    minIndex = j;
                }
            }
            if (minIndex != i) {
                swap(array, i, minIndex);
            }
        }
    }

    public static <T> void insertionSort(T[] array, Comparator<T> comparator) {
        validateInputs(array, comparator);
        int n = array.length;

        for (int i = 1; i < n; i++) {
            T key = array[i];
            int j = i - 1;
            while (j >= 0 && comparator.compare(array[j], key) > 0) {
                array[j + 1] = array[j];
                j--;
            }
            array[j + 1] = key;
        }
    }

    public static <T> void mergeSort(T[] array, Comparator<T> comparator) {
        validateInputs(array, comparator);
        if (array.length <= 1) {
            return;
        }

        T[] buffer = Arrays.copyOf(array, array.length);
        mergeSortHelper(array, buffer, 0, array.length - 1, comparator);
    }

    private static <T> void mergeSortHelper(T[] array, T[] buffer, int left, int right, Comparator<T> comparator) {
        if (left >= right) {
            return;
        }

        int mid = left + (right - left) / 2;
        mergeSortHelper(array, buffer, left, mid, comparator);
        mergeSortHelper(array, buffer, mid + 1, right, comparator);
        merge(array, buffer, left, mid, right, comparator);
    }

    private static <T> void merge(T[] array, T[] buffer, int left, int mid, int right, Comparator<T> comparator) {
        for (int index = left; index <= right; index++) {
            buffer[index] = array[index];
        }

        int i = left;
        int j = mid + 1;
        int k = left;

        // Keep equal elements in original order
        while (i <= mid && j <= right) {
            if (comparator.compare(buffer[i], buffer[j]) <= 0) {
                array[k] = buffer[i];
                i++;
            } else {
                array[k] = buffer[j];
                j++;
            }
            k++;
        }

        while (i <= mid) {
            array[k] = buffer[i];
            i++;
            k++;
        }

        while (j <= right) {
            array[k] = buffer[j];
            j++;
            k++;
        }
    }

    public static <T> void quickSort(T[] array, Comparator<T> comparator) {
        validateInputs(array, comparator);
        if (array.length <= 1) {
            return;
        }

        quickSortHelper(array, 0, array.length - 1, comparator);
    }

    private static <T> void quickSortHelper(T[] array, int low, int high, Comparator<T> comparator) {
        if (low >= high) {
            return;
        }

        int pivotIndex = partition(array, low, high, comparator);
        quickSortHelper(array, low, pivotIndex - 1, comparator);
        quickSortHelper(array, pivotIndex + 1, high, comparator);
    }

    private static <T> int partition(T[] array, int low, int high, Comparator<T> comparator) {
        // Pick median of low, mid, high as pivot so sorted arrays do not degrade Quick Sort
        int mid = low + (high - low) / 2;
        if (comparator.compare(array[low], array[mid]) > 0) {
            swap(array, low, mid);
        }
        if (comparator.compare(array[low], array[high]) > 0) {
            swap(array, low, high);
        }
        if (comparator.compare(array[mid], array[high]) > 0) {
            swap(array, mid, high);
        }

        // Move the median to the end and use it as the pivot
        swap(array, mid, high);
        T pivot = array[high];

        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (comparator.compare(array[j], pivot) <= 0) {
                i++;
                swap(array, i, j);
            }
        }

        swap(array, i + 1, high);
        return i + 1;
    }

    private static <T> void runAlgorithm(String name, T[] array, Comparator<T> comparator) {
        if (name.equals("Bubble Sort")) {
            bubbleSort(array, comparator);
        } else if (name.equals("Selection Sort")) {
            selectionSort(array, comparator);
        } else if (name.equals("Insertion Sort")) {
            insertionSort(array, comparator);
        } else if (name.equals("Merge Sort")) {
            mergeSort(array, comparator);
        } else if (name.equals("Quick Sort")) {
            quickSort(array, comparator);
        }
    }

    // Runs all five sorts on identical copies of input
    public static <T> ArrayList<SortResult<T>> compareAll(T[] input, Comparator<T> comparator) {
        validateInputs(input, comparator);

        String[] names = {
            "Bubble Sort",
            "Selection Sort",
            "Insertion Sort",
            "Merge Sort",
            "Quick Sort"
        };

        ArrayList<SortResult<T>> results = new ArrayList<SortResult<T>>();
        for (int i = 0; i < names.length; i++) {
            T[] copy = Arrays.copyOf(input, input.length);

            long start = System.nanoTime();
            runAlgorithm(names[i], copy, comparator);
            long elapsed = System.nanoTime() - start;

            boolean correct = isSorted(copy, comparator);
            results.add(new SortResult<T>(names[i], elapsed, copy, correct));
        }
        return results;
    }
}
