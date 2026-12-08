# Municipal Service Request and Field Crew Dispatch System

A Java console-based municipal service simulator for managing citizen service requests, priority and routine dispatch queues, field crew readiness, road-network routing, sorting/searching comparisons, undo history, and automated performance benchmarking—built with custom data structures from scratch.

**Team Members:**

* **Gabato** (`feat/gabato-structures-service`) — Domain models, custom data structures, CSV sample datasets & loader, `DispatchService`, `ConsoleApp`, `TestRunner`, UML & Big-O documentation

* **Ngujo** (`feat/ngujo-algorithms-routing`) — Weighted `Graph` (`BFS`/`DFS`/Dijkstra), 5 sorting algorithms, 3 searching algorithms, `CrewRanker`, `GreedyDispatcher`, `BenchmarkRunner`, benchmark & heuristic reports

## 1. Key Features

* **Dual Dispatch Queues:** Routes urgent citizen requests (urgency `4–5`) through a custom array binary heap (`MyPriorityQueue`) ordered by urgency, timestamp, and ID, and routine requests (urgency `1–3`) through a circular-array FIFO queue (`MyQueue`).

* **Fast ID Lookup & Comparison:** Indexes all requests in a custom duplicate-safe Binary Search Tree (`MyBST`) and compares `MyBST.search`, `Sequential Search`, `Binary Search (Iterative)`, and `Binary Search (Recursive)` side by side.

* **Per-Request Status Audit Log:** Tracks every status transition (`SUBMITTED -> QUEUED -> ASSIGNED -> IN_PROGRESS -> RESOLVED / CANCELLED`) inside a custom singly linked list (`MyLinkedList<StatusRecord>`).

* **Greedy Crew Assignment & Multi-Stop Routing:** Evaluates available specialty-matching crews on an undirected weighted road `Graph` using Dijkstra shortest distance + active workload with numeric-aware `crewId` tie-breaking (`GreedyDispatcher`), and ranks standby crews with `CrewRanker` (`java.util.PriorityQueue` + custom `Comparator`).

* **Full Stack Undo:** Reverts `SUBMIT`, `DISPATCH`, and `STATUS_CHANGE` actions using a custom LIFO `MyStack<UndoAction>`, restoring crew zone, workload, availability, status, and queue placement.

* **5-Algorithm Service Report & Benchmarks:** Compares `Bubble`, `Selection`, `Insertion`, `Merge`, and `Quick Sort` on identical array copies, and benchmarks sorts, searches, custom structures, and `BFS`/`DFS` at `N = 100`, `1,000`, and `10,000`.

## 2. Project Structure

```
municipal-dispatch-system/
├── README.md
├── sample-data/
│   ├── zones.csv              # 10 municipal service zones
│   ├── routes.csv             # 16+ weighted road connections
│   ├── crews.csv              # 8 field crews across all 5 ServiceCategory types
│   └── requests.csv           # 20 sample urgent & routine citizen requests
├── src/
│   ├── model/                 # Zone, Crew, Request, StatusRecord, ServiceCategory, Status
│   ├── structures/            # MyLinkedList, ListNode, MyQueue, MyStack, MyPriorityQueue,
│   │                          # RequestPriorityComparator, MyBST, BSTNode
│   ├── algorithms/            # Graph, Sorters, SortResult, Searchers, CrewRanker,
│   │                          # GreedyDispatcher, BenchmarkRunner
│   ├── service/               # DispatchService, UndoAction, RequestIdComparator,
│   │                          # SampleDataLoader, ConsoleApp
│   └── tests/                 # 12 unit/integration suites + master TestRunner (13 suites total)
└── docs/
    ├── class-diagram.md       # Full Mermaid UML class diagram
    ├── complexity-analysis.md # Big-O time & auxiliary space analysis
    ├── benchmark-report.md    # Measured timings at 100 / 1,000 / 10,000
    ├── heuristic-limitations.md # GreedyDispatcher design & 3 non-optimal counterexamples
    ├── contribution-log-gabato.md
    └── contribution-log-ngujo.md

```

## 3. How to Compile and Run

### Prerequisites

* Java JDK 17+ (tested on OpenJDK 25.0.2 LTS)

* Run all commands from the repository root (`municipal-dispatch-system/`).

### Clean Compile (All Packages)

**Windows PowerShell:**

```
if (Test-Path out) { Remove-Item -Recurse -Force out }
mkdir out
javac -d out src/model/*.java src/structures/*.java src/algorithms/*.java src/service/*.java src/tests/*.java

```

**macOS / Linux:**

```
rm -rf out && mkdir -p out
javac -d out src/model/*.java src/structures/*.java src/algorithms/*.java src/service/*.java src/tests/*.java

```

### Run the Interactive Console App

```
java -cp out service.ConsoleApp

```

`ConsoleApp` automatically loads `sample-data/*.csv` on startup and provides a 10-option menu:

 1. View Zone Network & Run `BFS` / `DFS` Traversal

 2. Submit Citizen Service Request

 3. View Urgent Heap (`MyPriorityQueue`) & Routine FIFO Queue (`MyQueue`)

 4. View Standby Crews Ranked by Readiness (`CrewRanker`)

 5. Dispatch Next Request (`GreedyDispatcher`) & Plan Crew Route

 6. Search Request by ID (`MyBST` + 3 Search Algorithms)

 7. Update Request Status & View `MyLinkedList` History

 8. Service Report & Compare All 5 Sorting Algorithms

 9. Undo Last Action (`MyStack`)

10. Run Benchmarks (`100` / `1,000` / `10,000`)

### Run All Tests (`TestRunner`)

```
java -cp out tests.TestRunner

```

### Run Standalone Benchmarks (`BenchmarkRunner`)

```
java -cp out algorithms.BenchmarkRunner

```

## 4. Test Verification & Sample Output

Running `java -cp out tests.TestRunner` executes all **13 test suites** (`7` model/structure/integration suites + `6` algorithm/benchmark suites):

```
============================================================
                 MASTER TEST SUITE SUMMARY
============================================================
 [SUITE PASS] ModelValidationTest
 [SUITE PASS] MyLinkedListTest
 [SUITE PASS] MyQueueTest
 [SUITE PASS] MyStackTest
 [SUITE PASS] MyPriorityQueueTest
 [SUITE PASS] MyBSTTest
 [SUITE PASS] GraphTest (58 passed, 0 failed)
 [SUITE PASS] SortersTest (108 passed, 0 failed)
 [SUITE PASS] SearchersTest (139 passed, 0 failed)
 [SUITE PASS] CrewRankerTest (28 passed, 0 failed)
 [SUITE PASS] GreedyDispatcherTest (62 passed, 0 failed)
 [SUITE PASS] BenchmarkTest (82 passed, 0 failed)
 [SUITE PASS] DispatchServiceTest (27 passed, 0 failed)
------------------------------------------------------------
TestRunner Total: 13/13 test suites passed, 0 failed.
============================================================

```

### Forbidden `java.util` Import Verification

All custom structures (`MyLinkedList`, `MyQueue`, `MyStack`, `MyPriorityQueue`, `MyBST`) are implemented from scratch. Zero files import `java.util.LinkedList`, `Stack`, `Queue`, `TreeMap`, `TreeSet`, or `ArrayDeque`. `java.util.PriorityQueue` is used exclusively in `CrewRanker.java` (as required) and `Graph.java` (Dijkstra's shortest path).

## 5. System Architecture (Class Diagram)

See the full detailed UML diagram with all fields and methods in [docs/class-diagram.md](https://www.google.com/search?q=docs/class-diagram.md).

```
classDiagram
    direction LR
    class ConsoleApp
    class SampleDataLoader
    class DispatchService
    class UndoAction
    class Request
    class Crew
    class Zone
    class MyPriorityQueue
    class MyQueue
    class MyBST
    class MyStack
    class MyLinkedList
    class Graph
    class GreedyDispatcher
    class CrewRanker
    class Sorters
    class Searchers
    class BenchmarkRunner

    ConsoleApp --> DispatchService
    ConsoleApp ..> SampleDataLoader
    ConsoleApp ..> BenchmarkRunner
    SampleDataLoader ..> DispatchService
    DispatchService *-- MyPriorityQueue : urgentQueue
    DispatchService *-- MyQueue : routineQueue
    DispatchService *-- MyBST : requestBst
    DispatchService *-- MyStack : undoStack
    DispatchService *-- Graph : zoneGraph
    DispatchService *-- Zone
    DispatchService *-- Crew
    MyStack o-- UndoAction
    Request *-- MyLinkedList : statusHistory
    DispatchService ..> GreedyDispatcher
    DispatchService ..> CrewRanker
    DispatchService ..> Sorters
    DispatchService ..> Searchers
    GreedyDispatcher ..> Graph

```

## 6. Big-O Complexity Summary

Full operation-by-operation analysis (best, average, worst time, and auxiliary space) is in [docs/complexity-analysis.md](https://www.google.com/search?q=docs/complexity-analysis.md).

| Component | Key Operations | Average Time | Worst-Case Time | Auxiliary Space | 
| ----- | ----- | ----- | ----- | ----- | 
| **`MyLinkedList<T>`** | `addFirst` / `addLast` / `get` / `removeAt` | `O(1)` ends, `O(n)` index | `O(1)` ends, `O(n)` index | `O(n)` total (`O(1)` per op) | 
| **`MyQueue<T>`** | `enqueue` / `dequeue` / `peek` | `O(1)` amortized | `O(n)` on resize | `O(n)` total | 
| **`MyStack<T>`** | `push` / `pop` / `peek` | `O(1)` | `O(1)` | `O(n)` total | 
| **`MyPriorityQueue<T>`** | `insert` / `extractTop` / `peek` | `O(log n)` / `O(1)` | `O(log n)` (`O(n)` resize) | `O(n)` total | 
| **`MyBST`** | `insert` / `search` / `delete` / `inOrder` | `O(log n)` / `O(n)` | `O(n)` per op | `O(n)` total (`O(h)` stack) | 
| **`Sorters`** | Bubble / Selection / Insertion | `O(n^2)` | `O(n^2)` | `O(1)` | 
| **`Sorters`** | Merge / Quick (median-of-three) | `O(n log n)` | `O(n log n)` / `O(n^2)` | `O(n)` / `O(log n)` avg | 
| **`Searchers`** | Sequential / Binary (Iter & Rec) | `O(n)` / `O(log n)` core\* | `O(n)` / `O(log n)` core\* | `O(1)` / `O(1)` & `O(log n)` | 
| **`Graph`** | `bfs` / `dfs` / `shortestDistance` | `O(V + E)` / `O((V+E) log V)` | `O(V + E)` / `O((V+E) log V)` | `O(V)` / `O(V + E)` | 
| **`CrewRanker`** | `rankCrews` | `O(C log C)` | `O(C log C)` | `O(C)` | 
| **`GreedyDispatcher`** | `selectBestCrew` / `buildGreedyRoute` | `O(C(V+E) log V)` / `O(K^2(V+E) log V)` | Same | `O(V + E)` / `O(K + V + E)` | 

*\*`Searchers` binary search methods run an `O(n)` `isSorted()` guard before searching so unsorted arrays are rejected with `IllegalArgumentException`.*

## 7. Benchmark Highlights (`N = 10,000`)

Measured on AMD Ryzen 5 5500U, Windows 11, OpenJDK 25.0.2 LTS. Full tables for `N = 100`, `1,000`, and `10,000` across `RANDOM`, `SORTED`, and `REVERSE_SORTED` inputs are in [docs/benchmark-report.md](https://www.google.com/search?q=docs/benchmark-report.md).

| Category | `RANDOM` (`N = 10,000`) | `SORTED` (`N = 10,000`) | `REVERSE_SORTED` (`N = 10,000`) | 
| ----- | ----- | ----- | ----- | 
| **Bubble / Selection / Insertion Sort** | `222.88` / `175.71` / `100.34 ms` | `0.07` / `167.59` / `0.28 ms` | `205.89` / `184.50` / `185.31 ms` | 
| **Merge / Quick Sort** | `4.72` / `1.15 ms` | `3.07` / `0.40 ms` | `6.50` / `0.74 ms` | 
| **`MyLinkedList` / `MyQueue` / `MyStack`** | `1.14` / `1.96` / `0.86 ms` | `0.50` / `0.56` / `0.15 ms` | `0.13` / `0.76` / `0.08 ms` | 
| **`MyPriorityQueue` / `MyBST`** | `6.98` / `10.21 ms` | `2.12` / `172.61 ms` | `2.55` / `246.34 ms` | 
| **`Graph.bfs` / `Graph.dfs` (`V = 10,000`)** | `6.96` / `5.68 ms` | `3.02` / `2.33 ms` | `1.97` / `2.47 ms` | 

## 8. Greedy Heuristic Limitations

`GreedyDispatcher` picks the locally best crew (`distance + activeWorkload * workloadWeight`) and builds nearest-neighbor routes for fast real-time response, but greedy decisions are not always globally optimal:

1. **Short-Sighted Crew Pairing:** Assigning the closest crew to an urgency-4 request can leave a faraway crew as the only option for the next urgency-5 emergency (`10 km` total vs. `8 km` optimal).

2. **Nearest-Neighbor Backtracking:** Picking the closest stop first can force a long return leg across the map (`16 km` vs. `14 km` optimal).

3. **Distance-Only Multi-Stop Order:** `buildRequestRoute` orders stops by road distance without weighting urgency or estimated repair duration.

See all worked counterexamples and proposed improvements in [docs/heuristic-limitations.md](https://www.google.com/search?q=docs/heuristic-limitations.md).

## 9. Documentation & Contribution Logs

* [UML Class Diagram](https://www.google.com/search?q=docs/class-diagram.md)

* [Big-O Complexity Analysis](https://www.google.com/search?q=docs/complexity-analysis.md)

* [Benchmark Report](https://www.google.com/search?q=docs/benchmark-report.md)

* [Greedy Heuristic Limitations](https://www.google.com/search?q=docs/heuristic-limitations.md)

* [Contribution Log — Gabato](https://www.google.com/search?q=docs/contribution-log-gabato.md)

* [Contribution Log — Ngujo](https://www.google.com/search?q=docs/contribution-log-ngujo.md)