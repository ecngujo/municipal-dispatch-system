package algorithms;

// Timing and check result for one sort run by Sorters.compareAll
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
