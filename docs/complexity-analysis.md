# Big-O Time and Auxiliary Space Complexity Analysis

This document summarizes the theoretical Big-O time complexity (best, average, and worst case) and auxiliary space complexity for every custom data structure, algorithm, and key service operation in the Municipal Service Request and Field Crew Dispatch System.

Let:
- $n$ = number of elements / requests in a structure or array
- $V$ = number of municipal service zones (vertices) in `Graph`
- $E$ = number of road connections (edges) in `Graph`
- $C$ = number of field crews
- $K$ = number of unique target stops in a multi-stop route ($K \le T$, $K < V$)
- $L$ = number of zones in a computed route
- $h$ = height of `MyBST` ($\approx \log_2 n$ balanced, $n - 1$ degenerate)

---

## 1. Custom Data Structures (`src/structures/`)

| Structure | Operation | Best Time | Average Time | Worst Time | Auxiliary Space | Implementation Notes |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **`MyLinkedList<T>`** | `addFirst(data)` | $O(1)$ | $O(1)$ | $O(1)$ | $O(1)$ | Updates `head` (and `tail` if empty) in constant time |
| **`MyLinkedList<T>`** | `addLast(data)` | $O(1)$ | $O(1)$ | $O(1)$ | $O(1)$ | Maintains a `tail` pointer, so appending status records needs no traversal |
| **`MyLinkedList<T>`** | `get(index)` | $O(1)$ | $O(n)$ | $O(n)$ | $O(1)$ | Walks forward from `head`; $O(1)$ only at index `0` |
| **`MyLinkedList<T>`** | `removeAt(index)` | $O(1)$ | $O(n)$ | $O(n)$ | $O(1)$ | $O(1)$ at index `0`; traverses to `index - 1` otherwise |
| **`MyLinkedList<T>`** | `toArrayList()` | $O(n)$ | $O(n)$ | $O(n)$ | $O(n)$ | Single linear pass copying nodes into a new `ArrayList<T>` |
| **`MyQueue<T>`** | `enqueue(item)` | $O(1)$ | $O(1)$ amortized | $O(n)$ | $O(1)$ ($O(n)$ on resize) | Circular array (`DEFAULT_CAPACITY = 16`) doubles capacity when full |
| **`MyQueue<T>`** | `dequeue()` | $O(1)$ | $O(1)$ | $O(1)$ | $O(1)$ | Advances `front = (front + 1) % data.length` and nulls slot |
| **`MyQueue<T>`** | `peek()` | $O(1)$ | $O(1)$ | $O(1)$ | $O(1)$ | Direct array index read at `data[front]` |
| **`MyStack<T>`** | `push(item)` | $O(1)$ | $O(1)$ | $O(1)$ | $O(1)$ | Prepends a `ListNode<T>` onto `top`; never resizes |
| **`MyStack<T>`** | `pop()` / `peek()` | $O(1)$ | $O(1)$ | $O(1)$ | $O(1)$ | Reads or unlinks `top` pointer directly |
| **`MyPriorityQueue<T>`** | `insert(item)` | $O(1)$ | $O(\log n)$ | $O(\log n)$ ($O(n)$ on resize) | $O(1)$ ($O(n)$ on resize) | Appends to array binary heap and calls `siftUp`; doubles backing array when full |
| **`MyPriorityQueue<T>`** | `extractTop()` | $O(\log n)$ | $O(\log n)$ | $O(\log n)$ | $O(1)$ | Swaps root with last element and calls `siftDown` |
| **`MyPriorityQueue<T>`** | `peek()` | $O(1)$ | $O(1)$ | $O(1)$ | $O(1)$ | Direct read at `heap[0]` |
| **`MyBST`** | `insert(request)` | $O(1)$ | $O(\log n)$ | $O(n)$ | $O(h)$ call stack | Recursive insert; duplicate IDs append to `node.entries` bucket in $O(1)$ once found |
| **`MyBST`** | `search(id)` / `contains(id)` | $O(1)$ | $O(\log n)$ | $O(n)$ | $O(1)$ | Iterative `findNode` loop; degrades to $O(n)$ on sorted/reverse-sorted inserts |
| **`MyBST`** | `getDuplicates(id)` | $O(1)$ | $O(\log n + d)$ | $O(n)$ | $O(d)$ | Finds node in $O(h)$ and copies $d$ matching entries |
| **`MyBST`** | `delete(id)` | $O(1)$ | $O(\log n)$ | $O(n)$ | $O(h)$ call stack | Removes last bucket entry if duplicates exist, else standard 0/1/2-child successor delete |
| **`MyBST`** | `inOrder()` | $O(n)$ | $O(n)$ | $O(n)$ | $O(n)$ | Visits every node once into a sorted `ArrayList<Request>` ($O(h)$ recursion + $O(n)$ output) |

> **Total Space Owned by Each Structure:** `MyLinkedList`, `MyQueue`, `MyStack`, `MyPriorityQueue`, and `MyBST` each store $O(n)$ total memory for $n$ items.

---

## 2. Sorting Algorithms (`src/algorithms/Sorters.java`)

All five algorithms run on separate identical array copies inside `Sorters.compareAll(...)` ($O(n)$ copy cost per algorithm).

| Algorithm | Best Time | Average Time | Worst Time | Auxiliary Space | Implementation Notes |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Bubble Sort** | $O(n)$ | $O(n^2)$ | $O(n^2)$ | $O(1)$ | Uses a `swapped` early-exit flag, stopping after one pass on already-sorted input |
| **Selection Sort** | $O(n^2)$ | $O(n^2)$ | $O(n^2)$ | $O(1)$ | Always scans the unsorted suffix to find the minimum regardless of input order |
| **Insertion Sort** | $O(n)$ | $O(n^2)$ | $O(n^2)$ | $O(1)$ | Shifts only when out of order; linear on already-sorted arrays, quadratic on reverse-sorted |
| **Merge Sort** | $O(n \log n)$ | $O(n \log n)$ | $O(n \log n)$ | $O(n)$ | Allocates one reusable helper `buffer` of size $n$ plus $O(\log n)$ recursion stack; stable |
| **Quick Sort** | $O(n \log n)$ | $O(n \log n)$ | $O(n^2)$ | $O(\log n)$ avg / $O(n)$ worst | Uses median-of-three pivot selection so sorted and reverse-sorted arrays stay near $O(n \log n)$ |
| **`Sorters.isSorted`** | $O(1)$ | $O(n)$ | $O(n)$ | $O(1)$ | Stops at the first inversion; full scan when sorted |

---

## 3. Searching Algorithms (`src/algorithms/Searchers.java`)

| Algorithm | Best Time | Average Time | Worst Time | Auxiliary Space | Implementation Notes |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`sequentialSearch`** | $O(1)$ | $O(n)$ | $O(n)$ | $O(1)$ | Linear scan; works on unsorted or sorted arrays |
| **`binarySearchIterative`** | $O(1)$ core ($O(n)$ guard) | $O(\log n)$ core ($O(n)$ guard) | $O(\log n)$ core ($O(n)$ guard) | $O(1)$ | Halves search interval in a loop; enforces `isSorted()` check ($O(n)$) before searching |
| **`binarySearchRecursive`** | $O(1)$ core ($O(n)$ guard) | $O(\log n)$ core ($O(n)$ guard) | $O(\log n)$ core ($O(n)$ guard) | $O(\log n)$ | Recursive halving uses $O(\log n)$ call stack frames plus the $O(n)$ `isSorted()` guard |

> **Why Binary Search Guard Matters:** In `BenchmarkRunner`, `Searchers` intentionally calls `isSorted()` on every binary search invocation to guarantee `IllegalArgumentException` on unsorted arrays. That safety check adds $O(n)$ overhead per call, which explains why 100 repeated guarded binary searches were slower than early-exit sequential search in [`docs/benchmark-report.md`](benchmark-report.md).

---

## 4. Graph, Ranking, and Greedy Dispatch Algorithms (`src/algorithms/`)

| Class & Method | Best Time | Average Time | Worst Time | Auxiliary Space | Implementation Notes |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`Graph.addZone`** | $O(V)$ | $O(V)$ | $O(V)$ | $O(1)$ | Checks duplicate zone via `indexOf` linear scan on `zoneNames` |
| **`Graph.addRoute`** | $O(V)$ | $O(V)$ | $O(V)$ | $O(1)$ | Resolves both endpoint indices via `indexOf`, then appends adjacency entries |
| **`Graph.bfs` / `Graph.dfs`** | $O(V + E)$ | $O(V + E)$ | $O(V + E)$ | $O(V)$ | Uses primitive `int[]` queue/stack and `boolean[] visited` array |
| **`Graph.shortestDistance`** | $O((V + E) \log V)$ | $O((V + E) \log V)$ | $O((V + E) \log V)$ | $O(V + E)$ | Dijkstra's algorithm with `java.util.PriorityQueue<int[]>` on adjacency lists |
| **`CrewRanker.rankCrews`** | $O(C \log C)$ | $O(C \log C)$ | $O(C \log C)$ | $O(C)$ | Inserts all $C$ crews into `java.util.PriorityQueue<Crew>` and polls them in readiness order |
| **`GreedyDispatcher.computeScore`** | $O(1)$ | $O(1)$ | $O(1)$ | $O(1)$ | Evaluates `distance + activeWorkload * workloadWeight` |
| **`GreedyDispatcher.selectBestCrew`** | $O(V + C \cdot V)$ | $O(C \cdot (V + E) \log V)$ | $O(C \cdot (V + E) \log V)$ | $O(V + E)$ | Runs Dijkstra for each available specialty-matching crew; breaks ties by score, distance, workload, and numeric-aware `crewId` |
| **`GreedyDispatcher.buildGreedyRoute`** | $O(T(V + K))$ | $O(T(V + K) + K^2(V + E)\log V)$ | $O(T(V + K) + K^2(V + E)\log V)$ | $O(K + V + E)$ | Nearest-neighbor loop across $K$ unique target zones |
| **`GreedyDispatcher.calculateRouteDistance`** | $O(L(V + E)\log V)$ | $O(L(V + E)\log V)$ | $O(L(V + E)\log V)$ | $O(V + E)$ | Sums `shortestDistance` across $L - 1$ consecutive legs |

---

## 5. Key `DispatchService` Operations (`src/service/DispatchService.java`)

| Service Operation | Typical Time | Worst Time | Auxiliary Space | Structures & Algorithms Used |
| :--- | :--- | :--- | :--- | :--- |
| **`submitRequest`** | $O(\log n + V)$ | $O(n + V)$ | $O(h)$ | Validates zone in `Graph`, appends to `MyLinkedList`, inserts into `MyBST`, enqueues into `MyPriorityQueue` ($O(\log n)$) or `MyQueue` ($O(1)$), pushes `UndoAction` onto `MyStack` |
| **`dispatchNext`** | $O(\log n + C(V+E)\log V)$ | $O(n \log n + n \cdot C(V+E)\log V)$ | $O(n + V + E)$ | Checks `MyPriorityQueue` first, then `MyQueue`; skips unmatched specialties safely and restores them; assigns via `GreedyDispatcher` and pushes `UndoAction` |
| **`updateRequestStatus`** | $O(n + C)$ | $O(n \log n + C)$ | $O(n)$ | Looks up request in `MyBST`, updates `MyLinkedList` history, adjusts crew workload, removes from pending queues if needed, and pushes `UndoAction` |
| **`undoLastAction`** | $O(\log n + C)$ | $O(n \log n + C)$ | $O(n)$ | Pops `MyStack`; for `DISPATCH`, restores crew zone/workload/availability and re-queues into `MyPriorityQueue` or `MyQueue` |
| **`findRequestByIdBst`** | $O(\log n)$ | $O(n)$ | $O(1)$ | Delegates directly to `MyBST.search(requestId)` |
| **`searchByIdBinaryIterative/Recursive`** | $O(n)$ | $O(n)$ | $O(n)$ | Exports sorted snapshot via `MyBST.inOrder()` ($O(n)$), then runs `Searchers` binary search |

---

## 6. Theoretical vs. Measured Behavior Summary

Our empirical timings at $N = 100$, $1,000$, and $10,000$ in [`docs/benchmark-report.md`](benchmark-report.md) align with these bounds:
- **Quadratic vs. $O(n \log n)$ Sorts:** At $N = 10,000$ (`RANDOM`), Bubble (`222.882 ms`), Selection (`175.707 ms`), and Insertion (`100.335 ms`) scaled quadratically, whereas Merge (`4.720 ms`) and Quick Sort (`1.152 ms`) stayed in single-digit milliseconds. On `SORTED` data, Bubble (`0.066 ms`) and Insertion (`0.278 ms`) dropped to $O(n)$.
- **Unbalanced `MyBST`:** Random IDs stayed near $O(\log n)$ per op (`10.212 ms` total at $N = 10,000$), while sorted (`172.607 ms`) and reverse-sorted (`246.343 ms`) inputs degraded to $O(n^2)$ total because the unbalanced tree became a single chain.
- **Linear Structures & Graph Traversals:** `MyLinkedList`, `MyQueue`, and `MyStack` stayed under `2.0 ms` at $N = 10,000$, and `Graph.bfs` / `Graph.dfs` scaled linearly at $O(V + E)$ (`1.97–6.96 ms` at $V = 10,000$).
