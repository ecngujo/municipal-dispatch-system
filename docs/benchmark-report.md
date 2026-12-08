# Municipal Dispatch System Benchmark Report

## 1. Machine and Java Setup

| Component | Details |
| :--- | :--- |
| **Processor (CPU)** | `AMD Ryzen 5 5500U with Radeon Graphics` (~2.10 GHz, 12 logical processors, `AMD64`) |
| **Operating System** | `Windows 11` (`Microsoft Windows NT 10.0.26200.0`, `AMD64`) |
| **Java Version** | `OpenJDK 25.0.2 LTS` (`Temurin-25.0.2+10`, OpenJDK 64-Bit Server VM) |
| **Compile Command** | `javac -d out src/model/*.java src/structures/*.java src/algorithms/*.java src/tests/BenchmarkTest.java` |
| **Run Command** | `java -cp out algorithms.BenchmarkRunner` |

---

## 2. Test Conditions and What Was Measured

All timings were collected using `System.nanoTime()` in [`BenchmarkRunner`](../src/algorithms/BenchmarkRunner.java) after running a small warmup pass of `200` items so the Java virtual machine warms up before real measurements start.

### Input Sizes and Orders
- **Input Sizes:** `100`, `1,000`, and `10,000` records (or zones for graph tests).
- **`RANDOM`:** `requestId` values `1` to `N` shuffled using a fixed seed (`20261208L + sizeIndex`) so tests are repeatable, with random urgency levels (`1` to `5`).
- **`SORTED`:** `requestId` values already in ascending order from `1` to `N`.
- **`REVERSE_SORTED`:** `requestId` values in descending order from `N` down to `1`.

### Features Measured
- **Sorting Algorithms (`Sorters.compareAll`):** Clones the input `Request[]` array into five identical copies (`Arrays.copyOf`) and times `Bubble Sort`, `Selection Sort`, `Insertion Sort`, `Merge Sort`, and `Quick Sort` (median-of-three pivot) side by side. Every sorted result is verified with `isSorted`.
- **Searching Algorithms (`benchmarkSearches`):** Runs `100` lookup queries (`80` existing IDs spread across the array plus `20` missing IDs). `Sequential Search` runs on all three input orders. `Binary Search Iterative` and `Binary Search Recursive` run on `SORTED` and `REVERSE_SORTED` data, and show `N/A (unsorted)` on `RANDOM` data because [`Searchers`](../src/algorithms/Searchers.java) rejects unsorted arrays.
- **Custom Data Structures (`benchmarkCustomStructures`):**
  - `MyLinkedList`: Adds `N` items with `addLast`, converts once with `toArrayList()`, and removes all `N` items from the front with `removeAt(0)`.
  - `MyQueue`: Enqueues `N` items and dequeues all `N` items.
  - `MyStack`: Pushes `N` items and pops all `N` items.
  - `MyPriorityQueue`: Inserts `N` items and removes all `N` items with `extractTop` using `RequestPriorityComparator`.
  - `MyBST`: Inserts `N` items, searches for `100` request IDs, and runs one full `inOrder()` traversal. For large sorted and reverse-sorted inputs where the tree forms one long chain, this runs on a thread with a `16 MB` stack so `10,000` recursive calls do not crash with `StackOverflowError`.
- **Graph Traversals (`benchmarkGraphTraversals`):** Builds a connected undirected `Graph` with `V = N` zones (`Z0` through `Z{N-1}`) connected in a line plus extra routes every 5 zones (`E` is about `1.2 * V` edges), then times `bfs("Z0")` and `dfs("Z0")`.

---

## 3. Measured Benchmark Results

### 3.1 Sorting Algorithms (5 Identical Array Copies)

All `45` sorting runs passed the `isSorted` verification check (`verified=true`).

| Size (`N`) | Condition | Bubble Sort | Selection Sort | Insertion Sort | Merge Sort | Quick Sort |
| ---: | :--- | ---: | ---: | ---: | ---: | ---: |
| `100` | `RANDOM` | `0.432 ms` | `0.187 ms` | `0.115 ms` | `0.044 ms` | `0.065 ms` |
| `100` | `SORTED` | `0.007 ms` | `0.204 ms` | `0.006 ms` | `0.010 ms` | `0.054 ms` |
| `100` | `REVERSE_SORTED` | `0.365 ms` | `0.190 ms` | `0.235 ms` | `0.010 ms` | `0.057 ms` |
| `1,000` | `RANDOM` | `7.784 ms` | `5.034 ms` | `4.389 ms` | `0.224 ms` | `0.212 ms` |
| `1,000` | `SORTED` | `0.026 ms` | `13.758 ms` | `0.041 ms` | `0.638 ms` | `0.097 ms` |
| `1,000` | `REVERSE_SORTED` | `4.554 ms` | `2.042 ms` | `23.702 ms` | `0.612 ms` | `0.074 ms` |
| `10,000` | `RANDOM` | `222.882 ms` | `175.707 ms` | `100.335 ms` | `4.720 ms` | `1.152 ms` |
| `10,000` | `SORTED` | `0.066 ms` | `167.589 ms` | `0.278 ms` | `3.072 ms` | `0.396 ms` |
| `10,000` | `REVERSE_SORTED` | `205.891 ms` | `184.497 ms` | `185.309 ms` | `6.496 ms` | `0.741 ms` |

### 3.2 Searching Algorithms (`100` Searches per Run)

| Size (`N`) | Condition | Sequential Search | Binary Search Iterative | Binary Search Recursive |
| ---: | :--- | ---: | ---: | ---: |
| `100` | `RANDOM` | `0.259 ms` | `N/A (unsorted)` | `N/A (unsorted)` |
| `100` | `SORTED` | `0.056 ms` | `0.606 ms` | `0.335 ms` |
| `100` | `REVERSE_SORTED` | `0.049 ms` | `0.741 ms` | `0.157 ms` |
| `1,000` | `RANDOM` | `0.428 ms` | `N/A (unsorted)` | `N/A (unsorted)` |
| `1,000` | `SORTED` | `0.621 ms` | `0.784 ms` | `0.774 ms` |
| `1,000` | `REVERSE_SORTED` | `0.057 ms` | `1.282 ms` | `1.201 ms` |
| `10,000` | `RANDOM` | `1.665 ms` | `N/A (unsorted)` | `N/A (unsorted)` |
| `10,000` | `SORTED` | `0.513 ms` | `34.183 ms` | `4.619 ms` |
| `10,000` | `REVERSE_SORTED` | `0.607 ms` | `2.001 ms` | `2.140 ms` |

### 3.3 Custom Data Structures (`N` Items per Run)

| Size (`N`) | Condition | `MyLinkedList` | `MyQueue` | `MyStack` | `MyPriorityQueue` | `MyBST` |
| ---: | :--- | ---: | ---: | ---: | ---: | ---: |
| `100` | `RANDOM` | `0.032 ms` | `0.029 ms` | `0.019 ms` | `0.138 ms` | `0.138 ms` |
| `100` | `SORTED` | `0.017 ms` | `0.033 ms` | `0.022 ms` | `0.119 ms` | `0.263 ms` |
| `100` | `REVERSE_SORTED` | `0.018 ms` | `0.017 ms` | `0.015 ms` | `0.130 ms` | `0.138 ms` |
| `1,000` | `RANDOM` | `0.152 ms` | `0.121 ms` | `0.096 ms` | `0.741 ms` | `0.283 ms` |
| `1,000` | `SORTED` | `0.174 ms` | `0.123 ms` | `0.097 ms` | `0.389 ms` | `2.157 ms` |
| `1,000` | `REVERSE_SORTED` | `0.123 ms` | `0.121 ms` | `0.095 ms` | `0.369 ms` | `2.582 ms` |
| `10,000` | `RANDOM` | `1.144 ms` | `1.964 ms` | `0.859 ms` | `6.975 ms` | `10.212 ms` |
| `10,000` | `SORTED` | `0.502 ms` | `0.555 ms` | `0.151 ms` | `2.122 ms` | `172.607 ms` |
| `10,000` | `REVERSE_SORTED` | `0.131 ms` | `0.758 ms` | `0.076 ms` | `2.549 ms` | `246.343 ms` |

### 3.4 Graph Traversals (`V = N` Connected Zones from `Z0`)

| Zones (`V`) | Condition | `Graph.bfs("Z0")` | `Graph.dfs("Z0")` |
| ---: | :--- | ---: | ---: |
| `100` | `RANDOM` | `0.053 ms` | `0.031 ms` |
| `100` | `SORTED` | `0.066 ms` | `0.030 ms` |
| `100` | `REVERSE_SORTED` | `0.071 ms` | `0.035 ms` |
| `1,000` | `RANDOM` | `0.502 ms` | `0.330 ms` |
| `1,000` | `SORTED` | `0.873 ms` | `0.378 ms` |
| `1,000` | `REVERSE_SORTED` | `0.686 ms` | `0.580 ms` |
| `10,000` | `RANDOM` | `6.959 ms` | `5.682 ms` |
| `10,000` | `SORTED` | `3.021 ms` | `2.328 ms` |
| `10,000` | `REVERSE_SORTED` | `1.972 ms` | `2.471 ms` |

---

## 4. Big-O Time and Space Complexity Analysis

### 4.1 Sorting Algorithms

| Algorithm | Average Time | Worst-Case Time | Space Complexity | Simple Note |
| :--- | :--- | :--- | :--- | :--- |
| **Bubble Sort** | `O(n^2)` | `O(n^2)` | `O(1)` space | `O(n)` best-case on `SORTED` because the `swapped` flag stops after 1 pass |
| **Selection Sort** | `O(n^2)` | `O(n^2)` | `O(1)` space | Always scans the remaining array even when already sorted |
| **Insertion Sort** | `O(n^2)` | `O(n^2)` | `O(1)` space | `O(n)` best-case on `SORTED` because no shifting is needed |
| **Merge Sort** | `O(n log n)` | `O(n log n)` | `O(n)` space | Always splits in half; uses a temporary buffer array of size `n` |
| **Quick Sort** | `O(n log n)` | `O(n^2)` | `O(log n)` average space (`O(n)` worst) | Median-of-three pivot keeps `SORTED` and `REVERSE_SORTED` fast instead of hitting `O(n^2)` |

### 4.2 Searching Algorithms (Per Single Call)

| Algorithm | Average Time | Worst-Case Time | Space Complexity | Simple Note |
| :--- | :--- | :--- | :--- | :--- |
| **Sequential Search** | `O(n)` | `O(n)` | `O(1)` space | Checks items one by one; stops early as soon as a match is found |
| **Binary Search Iterative** | `O(log n)` search (`O(n)` with `isSorted`) | `O(log n)` search (`O(n)` with `isSorted`) | `O(1)` space | Core loop uses `O(1)` space; `Searchers` runs `isSorted()` first (`O(n)`) to block unsorted arrays |
| **Binary Search Recursive** | `O(log n)` search (`O(n)` with `isSorted`) | `O(log n)` search (`O(n)` with `isSorted`) | `O(log n)` space | Uses `O(log n)` call-stack space for recursion plus the `isSorted()` check |

### 4.3 Custom Data Structures

| Structure | Key Operations | Average Time | Worst-Case Time | Space Complexity |
| :--- | :--- | :--- | :--- | :--- |
| **`MyLinkedList`** | `addFirst` / `addLast` / `removeAt(0)` | `O(1)` per op (`O(n)` for `n` items) | `O(1)` at ends, `O(n)` at middle index | `O(n)` space |
| **`MyQueue`** | `enqueue` / `dequeue` / `peek` | `O(1)` on average (`O(n)` for `n` items) | `O(n)` only on array resize | `O(n)` space |
| **`MyStack`** | `push` / `pop` / `peek` | `O(1)` per op (`O(n)` for `n` items) | `O(1)` per op (`O(n)` for `n` items) | `O(n)` space |
| **`MyPriorityQueue`** | `insert` / `extractTop` | `O(log n)` per op (`O(n log n)` for `n` items) | `O(log n)` per op, `O(n)` on resize | `O(n)` space |
| **`MyBST`** | `insert` / `search` / `delete` | `O(log n)` per op (`O(n log n)` for `n` items) | `O(n)` per op (`O(n^2)` for `n` sorted items) | `O(n)` space (`O(n)` stack in worst case) |

*(Note: `MyPriorityQueue.peek()` and `MyBST.inOrder()` also run in `O(1)` and `O(n)` time respectively.)*

### 4.4 Graph Traversals

| Algorithm | Average Time | Worst-Case Time | Space Complexity | Simple Note |
| :--- | :--- | :--- | :--- | :--- |
| **`Graph.bfs`** | `O(V + E)` | `O(V + E)` | `O(V)` space | Uses an integer array queue and `visited` array |
| **`Graph.dfs`** | `O(V + E)` | `O(V + E)` | `O(V)` space | Uses an integer array stack and `visited` array |

### Key Growth Takeaways
- **Sorts at `10,000`:** On `RANDOM` and `REVERSE_SORTED`, `Bubble`, `Selection`, and `Insertion Sort` grew to `100–223 ms` (`O(n^2)`), while `Merge Sort` (`3.07–6.50 ms`) and `Quick Sort` (`0.40–1.15 ms`) stayed fast (`O(n log n)`). On `SORTED` at `10,000`, `Bubble` (`0.066 ms`) and `Insertion` (`0.278 ms`) dropped straight to linear `O(n)` time.
- **Queues/Stack/List vs. Heap vs. BST:** `MyLinkedList`, `MyQueue`, and `MyStack` scaled linearly and stayed under `2.0 ms` at `10,000` items. `MyPriorityQueue` grew smoothly at `O(n log n)` (`2.12–6.98 ms` at `10,000`). `MyBST` stayed fast on `RANDOM` (`10.212 ms`) but turned quadratic on `SORTED` and `REVERSE_SORTED`.
- **Graph `BFS` and `DFS`:** Both grew linearly (`~10x` from `1,000` to `10,000` zones) and finished in `1.97–6.96 ms` at `10,000` zones.

---

## 5. Explaining Unusual Results (Defense Notes)

### 5.1 Why Binary Search Was Slower Than Sequential Search at `N = 10,000`
At `N = 10,000` on `SORTED` data, `Sequential Search` finished `100` lookups in `0.513 ms`, while `Binary Search Iterative` took `34.183 ms` and `Binary Search Recursive` took `4.619 ms`. Even though binary search itself only takes at most `14` steps (`O(log n)`) on `10,000` items, our [`Searchers`](../src/algorithms/Searchers.java) class enforces the safety rule that binary search must reject unsorted arrays. Every single call to `binarySearchIterative` and `binarySearchRecursive` first runs `isSorted()`, which scans up to all `10,000` items (`O(n)` time). Across `100` separate calls, `isSorted()` ran `100` full passes (`1,000,000` comparisons), whereas `Sequential Search` stops as soon as it finds a match (usually halfway through the array). In addition, `binarySearchIterative` ran first at `N = 10,000` before the Java virtual machine finished optimizing the loop (`34.183 ms`), and by the `REVERSE_SORTED` run right afterward, the exact same iterative method dropped to `2.001 ms`. On `RANDOM` arrays, both binary search columns show `N/A (unsorted)` because calling binary search on unsorted data throws `IllegalArgumentException`.

### 5.2 Why `MyBST` Jumped from `10.212 ms` to `172–246 ms` on `SORTED` and `REVERSE_SORTED`
At `N = 10,000`, `MyBST` finished in `10.212 ms` on `RANDOM` IDs, but jumped to `172.607 ms` on `SORTED` and `246.343 ms` on `REVERSE_SORTED`. That happens because `MyBST` is a standard binary search tree without automatic rebalancing. Random IDs branch evenly left and right, keeping tree height close to `log n` (`O(log n)` per operation). Sorted IDs attach every new node to the right child only (and reverse-sorted IDs to the left child only), turning the tree into a one-sided chain (like a linked list) of height `n - 1`. Each insert and search then walks down `O(n)` nodes, making `N` inserts take `O(n^2)` total time.

### 5.3 Why `RANDOM` Was Slightly Slower Than `SORTED` / `REVERSE_SORTED` on Linear Structures and `Graph`
On `MyLinkedList`, `MyQueue`, `MyStack`, `MyPriorityQueue`, and `Graph` at `N = 10,000`, the `RANDOM` row (for example `MyPriorityQueue` at `6.975 ms` vs. `2.122 ms` `SORTED`, or `Graph.bfs` at `6.959 ms` vs. `3.021 ms` `SORTED`) is a bit higher for two simple reasons. First, `RANDOM` always runs first at each size, so the Java virtual machine is still optimizing those methods during `RANDOM` before `SORTED` and `REVERSE_SORTED` run. Second, random urgency levels and shuffled zone connections cause more heap swaps in `MyPriorityQueue` and scattered memory reads in `Graph` compared to sequential order.
