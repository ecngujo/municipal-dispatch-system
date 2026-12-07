package algorithms;

// Timing and verification result for one sorting algorithm run by Sorters.compareAll.
public class SortResult<T> {
    public String algorithmName;
    public long elapsedNanos;
    public T[] sortedArray;
    public boolean sortedCorrectly;

    public SortResult(String algorithmName, long elapsedNanos, T[] sortedArray, boolean sortedCorrectly) {
        this.algorithmName = algorithmName;
        this.elapsedNanos = elapsedNanos;
        this.sortedArray = sortedArray;
        this.sortedCorrectly = sortedCorrectly;
    }
}
