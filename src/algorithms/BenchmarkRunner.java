package algorithms;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import model.Request;
import model.ServiceCategory;
import structures.MyBST;
import structures.MyLinkedList;
import structures.MyPriorityQueue;
import structures.MyQueue;
import structures.MyStack;
import structures.RequestPriorityComparator;

// Benchmarks sorts, searches, custom structures, and graph traversals across input sizes and orders
public class BenchmarkRunner {

    public static final int[] DEFAULT_SIZES = new int[]{100, 1000, 10000};
    public static final String CONDITION_RANDOM = "RANDOM";
    public static final String CONDITION_SORTED = "SORTED";
    public static final String CONDITION_REVERSE = "REVERSE_SORTED";
    public static final String[] CONDITIONS = new String[]{
        CONDITION_RANDOM,
        CONDITION_SORTED,
        CONDITION_REVERSE
    };
    public static final long DEFAULT_SEED = 20261208L;
    public static final int SEARCH_QUERY_COUNT = 100;
    // 16 MB stack size for the worker thread so 10k sorted BST inserts do not crash
    private static final long BST_WORKER_STACK_BYTES = 16777216L;

    public static Comparator<Request> getRequestIdComparator() {
        return new BenchmarkRequestIdComparator();
    }

    public static Comparator<Request> getRequestDescIdComparator() {
        return new BenchmarkRequestDescIdComparator();
    }

    private static void validateCondition(String condition) {
        if (condition == null) {
            throw new IllegalArgumentException("Condition cannot be null");
        }
        if (condition.equals(CONDITION_RANDOM)) {
            return;
        }
        if (condition.equals(CONDITION_SORTED)) {
            return;
        }
        if (condition.equals(CONDITION_REVERSE)) {
            return;
        }
        throw new IllegalArgumentException("Unsupported benchmark condition: " + condition);
    }

    public static Request[] generateRequests(int size, String condition, long seed) {
        if (size <= 0) {
            throw new IllegalArgumentException("Benchmark size must be greater than 0");
        }
        validateCondition(condition);

        ServiceCategory[] categories = new ServiceCategory[]{
            ServiceCategory.WATER,
            ServiceCategory.ROAD,
            ServiceCategory.ELECTRICAL,
            ServiceCategory.SANITATION,
            ServiceCategory.PARKS
        };

        Request[] requests = new Request[size];
        Random random = new Random(seed);

        for (int i = 0; i < size; i++) {
            int requestId = i + 1;
            int urgency = (i % 5) + 1;
            long createdAt = 1000000L + i;

            if (condition.equals(CONDITION_REVERSE)) {
                requestId = size - i;
                urgency = ((size - 1 - i) % 5) + 1;
            } else if (condition.equals(CONDITION_RANDOM)) {
                urgency = random.nextInt(5) + 1;
                createdAt = 1000000L + random.nextInt(size * 10);
            }

            ServiceCategory category = categories[i % categories.length];
            String zoneId = "Z" + (i % 10);
            requests[i] = new Request(
                requestId,
                "Benchmark request " + requestId,
                category,
                zoneId,
                urgency,
                createdAt
            );
        }

        if (condition.equals(CONDITION_RANDOM)) {
            // Shuffle backwards with a fixed seed so random datasets stay repeatable
            for (int i = size - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                Request temp = requests[i];
                requests[i] = requests[j];
                requests[j] = temp;
            }
        }

        return requests;
    }

    public static Graph generateZoneGraph(int zoneCount, String condition, long seed) {
        if (zoneCount <= 0) {
            throw new IllegalArgumentException("Zone count must be greater than 0");
        }
        validateCondition(condition);

        Graph graph = new Graph(false);
        for (int i = 0; i < zoneCount; i++) {
            graph.addZone("Z" + i);
        }

        int[] perm = new int[zoneCount];
        for (int i = 0; i < zoneCount; i++) {
            perm[i] = i;
        }

        Random random = new Random(seed);
        if (condition.equals(CONDITION_RANDOM)) {
            // Keep Z0 at index 0 so BFS and DFS can always start at Z0
            for (int i = zoneCount - 1; i > 1; i--) {
                int j = 1 + random.nextInt(i);
                int temp = perm[i];
                perm[i] = perm[j];
                perm[j] = temp;
            }
        }

        if (condition.equals(CONDITION_REVERSE)) {
            // Connect zones in reverse order so adjacency lists run from high IDs to low IDs
            for (int i = zoneCount - 1; i >= 0; i--) {
                if (i + 5 < zoneCount) {
                    int shortcutWeight = ((i + 3) % 9) + 2;
                    graph.addRoute("Z" + perm[i], "Z" + perm[i + 5], shortcutWeight);
                }
            }
            for (int i = zoneCount - 2; i >= 0; i--) {
                int weight = (i % 9) + 1;
                graph.addRoute("Z" + perm[i], "Z" + perm[i + 1], weight);
            }
        } else {
            // Connect adjacent zones in one line first, then add shortcut roads every 5 zones
            for (int i = 0; i < zoneCount - 1; i++) {
                int weight = (i % 9) + 1;
                if (condition.equals(CONDITION_RANDOM)) {
                    weight = random.nextInt(9) + 1;
                }
                graph.addRoute("Z" + perm[i], "Z" + perm[i + 1], weight);
            }
            for (int i = 0; i + 5 < zoneCount; i += 5) {
                int shortcutWeight = ((i + 3) % 9) + 2;
                if (condition.equals(CONDITION_RANDOM)) {
                    shortcutWeight = random.nextInt(9) + 2;
                }
                graph.addRoute("Z" + perm[i], "Z" + perm[i + 5], shortcutWeight);
            }
        }

        return graph;
    }

    public static ArrayList<SortResult<Request>> benchmarkSorts(Request[] seedArray, Comparator<Request> comparator) {
        if (seedArray == null) {
            throw new IllegalArgumentException("Seed array cannot be null");
        }
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null");
        }
        return Sorters.compareAll(seedArray, comparator);
    }

    // Build 80 existing targets and 20 missing IDs to test both found and missing cases
    private static Request[] buildSearchTargets(Request[] dataset, int queryCount) {
        Request[] targets = new Request[queryCount];
        int n = dataset.length;
        for (int q = 0; q < queryCount; q++) {
            if (q % 5 == 4) {
                int missingId = n + 500 + q;
                targets[q] = new Request(
                    missingId,
                    "Missing target " + missingId,
                    ServiceCategory.WATER,
                    "Z0",
                    3,
                    1000000L
                );
            } else {
                int index = 0;
                if (q == 0) {
                    index = 0;
                } else if (q == 1) {
                    index = n / 2;
                } else if (q == 2) {
                    index = n - 1;
                } else if (n > 1) {
                    index = (int) (((long) q * (n - 1)) / queryCount);
                }
                Request sample = dataset[index];
                targets[q] = new Request(
                    sample.getRequestId(),
                    "Target " + sample.getRequestId(),
                    sample.getCategory(),
                    sample.getZoneId(),
                    sample.getUrgencyLevel(),
                    sample.getCreatedAt()
                );
            }
        }
        return targets;
    }

    public static long[] benchmarkSearches(Request[] dataset, String condition, Comparator<Request> ascComparator) {
        if (dataset == null || dataset.length == 0) {
            throw new IllegalArgumentException("Dataset cannot be null or empty");
        }
        if (ascComparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null");
        }
        validateCondition(condition);

        Request[] targets = buildSearchTargets(dataset, SEARCH_QUERY_COUNT);

        long seqStart = System.nanoTime();
        for (int q = 0; q < targets.length; q++) {
            Searchers.sequentialSearch(dataset, targets[q], ascComparator);
        }
        long seqNanos = System.nanoTime() - seqStart;

        long binIterNanos = -1L;
        long binRecNanos = -1L;

        // Binary search requires sorted data, so skip RANDOM and use reverse comparator on REVERSE_SORTED
        if (condition.equals(CONDITION_SORTED) || condition.equals(CONDITION_REVERSE)) {
            Comparator<Request> binaryComparator = ascComparator;
            if (condition.equals(CONDITION_REVERSE)) {
                binaryComparator = getRequestDescIdComparator();
            }

            long iterStart = System.nanoTime();
            for (int q = 0; q < targets.length; q++) {
                Searchers.binarySearchIterative(dataset, targets[q], binaryComparator);
            }
            binIterNanos = System.nanoTime() - iterStart;

            long recStart = System.nanoTime();
            for (int q = 0; q < targets.length; q++) {
                Searchers.binarySearchRecursive(dataset, targets[q], binaryComparator);
            }
            binRecNanos = System.nanoTime() - recStart;
        }

        return new long[]{seqNanos, binIterNanos, binRecNanos};
    }

    public static long[] benchmarkCustomStructures(Request[] dataset) {
        if (dataset == null || dataset.length == 0) {
            throw new IllegalArgumentException("Dataset cannot be null or empty");
        }
        for (int i = 0; i < dataset.length; i++) {
            if (dataset[i] == null) {
                throw new IllegalArgumentException("Dataset cannot contain null elements");
            }
        }

        MyLinkedList<Request> linkedList = new MyLinkedList<Request>();
        long listStart = System.nanoTime();
        for (int i = 0; i < dataset.length; i++) {
            linkedList.addLast(dataset[i]);
        }
        linkedList.toArrayList();
        while (!linkedList.isEmpty()) {
            linkedList.removeAt(0);
        }
        long listNanos = System.nanoTime() - listStart;

        MyQueue<Request> queue = new MyQueue<Request>();
        long queueStart = System.nanoTime();
        for (int i = 0; i < dataset.length; i++) {
            queue.enqueue(dataset[i]);
        }
        while (!queue.isEmpty()) {
            queue.dequeue();
        }
        long queueNanos = System.nanoTime() - queueStart;

        MyStack<Request> stack = new MyStack<Request>();
        long stackStart = System.nanoTime();
        for (int i = 0; i < dataset.length; i++) {
            stack.push(dataset[i]);
        }
        while (!stack.isEmpty()) {
            stack.pop();
        }
        long stackNanos = System.nanoTime() - stackStart;

        MyPriorityQueue<Request> priorityQueue = new MyPriorityQueue<Request>(new RequestPriorityComparator());
        long pqStart = System.nanoTime();
        for (int i = 0; i < dataset.length; i++) {
            priorityQueue.insert(dataset[i]);
        }
        while (!priorityQueue.isEmpty()) {
            priorityQueue.extractTop();
        }
        long pqNanos = System.nanoTime() - pqStart;

        int[] queryIds = new int[SEARCH_QUERY_COUNT];
        for (int q = 0; q < SEARCH_QUERY_COUNT; q++) {
            if (q % 5 == 4) {
                queryIds[q] = dataset.length + 500 + q;
            } else {
                int index = 0;
                if (dataset.length > 1) {
                    index = (int) (((long) q * (dataset.length - 1)) / SEARCH_QUERY_COUNT);
                }
                queryIds[q] = dataset[index].getRequestId();
            }
        }

        // Runs on a separate thread with more stack memory (16 MB) to prevent StackOverflowError on 10k sorted items
        BstBenchmarkWorker worker = new BstBenchmarkWorker(dataset, queryIds);
        Thread bstThread = new Thread(null, worker, "bst-bench-worker", BST_WORKER_STACK_BYTES);
        bstThread.start();
        try {
            bstThread.join();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("BST benchmark thread interrupted", ex);
        }
        if (worker.failure != null) {
            throw worker.failure;
        }
        long bstNanos = worker.elapsedNanos;

        return new long[]{listNanos, queueNanos, stackNanos, pqNanos, bstNanos};
    }

    public static long[] benchmarkGraphTraversals(Graph graph, String startZoneId) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null");
        }
        if (startZoneId == null || !graph.containsZone(startZoneId)) {
            throw new IllegalArgumentException("Unknown start zone: " + startZoneId);
        }

        long bfsStart = System.nanoTime();
        graph.bfs(startZoneId);
        long bfsNanos = System.nanoTime() - bfsStart;

        long dfsStart = System.nanoTime();
        graph.dfs(startZoneId);
        long dfsNanos = System.nanoTime() - dfsStart;

        return new long[]{bfsNanos, dfsNanos};
    }

    public static String formatMillis(long nanos) {
        if (nanos < 0) {
            return "N/A (unsorted)";
        }
        return String.format("%.3f ms", nanos / 1000000.0);
    }

    // Small Java warm-up run so early timings are not artificially slow
    private static void warmup() {
        Request[] warmRequests = generateRequests(200, CONDITION_RANDOM, DEFAULT_SEED);
        Comparator<Request> asc = getRequestIdComparator();
        benchmarkSorts(warmRequests, asc);
        benchmarkSearches(warmRequests, CONDITION_RANDOM, asc);
        benchmarkCustomStructures(warmRequests);
        Graph warmGraph = generateZoneGraph(200, CONDITION_RANDOM, DEFAULT_SEED);
        benchmarkGraphTraversals(warmGraph, "Z0");
    }

    public static void runBenchmarksForSizes(int[] sizes) {
        if (sizes == null || sizes.length == 0) {
            throw new IllegalArgumentException("Sizes array cannot be null or empty");
        }
        for (int i = 0; i < sizes.length; i++) {
            if (sizes[i] <= 0) {
                throw new IllegalArgumentException("Each benchmark size must be greater than 0");
            }
        }

        warmup();

        Comparator<Request> ascComparator = getRequestIdComparator();
        System.out.println("=================================================================");
        System.out.println(" MUNICIPAL DISPATCH SYSTEM BENCHMARK SUITE");
        System.out.println(" Conditions: RANDOM, SORTED, REVERSE_SORTED | Search Queries: " + SEARCH_QUERY_COUNT);
        System.out.println("=================================================================");

        for (int s = 0; s < sizes.length; s++) {
            int n = sizes[s];
            for (int c = 0; c < CONDITIONS.length; c++) {
                String condition = CONDITIONS[c];
                Request[] seedDataset = generateRequests(n, condition, DEFAULT_SEED + s);
                Graph zoneGraph = generateZoneGraph(n, condition, DEFAULT_SEED + s);

                System.out.println();
                System.out.println("=== N = " + n + " | Condition = " + condition + " ===");

                ArrayList<SortResult<Request>> sortResults = benchmarkSorts(seedDataset, ascComparator);
                System.out.println("1. Sorting Algorithms (5 identical Arrays.copyOf clones):");
                for (int r = 0; r < sortResults.size(); r++) {
                    SortResult<Request> result = sortResults.get(r);
                    System.out.println(String.format(
                        "   %-24s : %12s (verified=%s)",
                        result.algorithmName,
                        formatMillis(result.elapsedNanos),
                        Boolean.toString(result.sortedCorrectly)
                    ));
                }

                long[] searchTimes = benchmarkSearches(seedDataset, condition, ascComparator);
                System.out.println("2. Searching Algorithms (" + SEARCH_QUERY_COUNT + " queries total):");
                System.out.println(String.format("   %-24s : %12s", "Sequential Search", formatMillis(searchTimes[0])));
                System.out.println(String.format("   %-24s : %12s", "Binary Search Iterative", formatMillis(searchTimes[1])));
                System.out.println(String.format("   %-24s : %12s", "Binary Search Recursive", formatMillis(searchTimes[2])));

                long[] structureTimes = benchmarkCustomStructures(seedDataset);
                System.out.println("3. Custom Data Structures (full insert and drain/query workload):");
                System.out.println(String.format("   %-24s : %12s", "MyLinkedList", formatMillis(structureTimes[0])));
                System.out.println(String.format("   %-24s : %12s", "MyQueue", formatMillis(structureTimes[1])));
                System.out.println(String.format("   %-24s : %12s", "MyStack", formatMillis(structureTimes[2])));
                System.out.println(String.format("   %-24s : %12s", "MyPriorityQueue", formatMillis(structureTimes[3])));
                System.out.println(String.format("   %-24s : %12s", "MyBST", formatMillis(structureTimes[4])));

                long[] graphTimes = benchmarkGraphTraversals(zoneGraph, "Z0");
                System.out.println("4. Graph Traversals (V = " + zoneGraph.size() + " zones from Z0):");
                System.out.println(String.format("   %-24s : %12s", "Graph BFS", formatMillis(graphTimes[0])));
                System.out.println(String.format("   %-24s : %12s", "Graph DFS", formatMillis(graphTimes[1])));
            }
        }
    }

    public static void runAllBenchmarks() {
        runBenchmarksForSizes(Arrays.copyOf(DEFAULT_SIZES, DEFAULT_SIZES.length));
    }

    public static void main(String[] args) {
        runAllBenchmarks();
    }
}

class BenchmarkRequestIdComparator implements Comparator<Request> {

    public int compare(Request a, Request b) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        return Integer.compare(a.getRequestId(), b.getRequestId());
    }
}

class BenchmarkRequestDescIdComparator implements Comparator<Request> {

    public int compare(Request a, Request b) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        return Integer.compare(b.getRequestId(), a.getRequestId());
    }
}

// Runs the MyBST benchmark inside the larger-stack worker thread
class BstBenchmarkWorker implements Runnable {

    private Request[] dataset;
    private int[] queryIds;
    long elapsedNanos;
    RuntimeException failure;

    BstBenchmarkWorker(Request[] dataset, int[] queryIds) {
        this.dataset = dataset;
        this.queryIds = queryIds;
        this.elapsedNanos = 0L;
        this.failure = null;
    }

    public void run() {
        try {
            MyBST bst = new MyBST();
            long start = System.nanoTime();
            for (int i = 0; i < dataset.length; i++) {
                bst.insert(dataset[i]);
            }
            for (int q = 0; q < queryIds.length; q++) {
                bst.search(queryIds[q]);
            }
            bst.inOrder();
            elapsedNanos = System.nanoTime() - start;
        } catch (RuntimeException ex) {
            failure = ex;
        }
    }
}
