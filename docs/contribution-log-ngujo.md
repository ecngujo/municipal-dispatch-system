# Contribution Log — Eil Crisher Ngujo

## 1. Member and Branch Summary

- **Team Member:** `NGUJO, EIL CRISHER`
- **Feature Branch:** `feat/ngujo-algorithms-routing`
- **GitHub Account Used:** `ecngujo`
- **Primary Responsibilities:**
  - Service-zone road network `Graph` (`BFS`, `DFS`, and shortest-path distance)
  - All five sorting algorithms (`Sorters` and `SortResult`) tested on identical array copies
  - All three searching algorithms (`Searchers`) with sorted-array checks
  - Standby crew ranking (`CrewRanker` using Java `PriorityQueue` with custom `Comparator<Crew>`)
  - Greedy crew selection and multi-stop routing (`GreedyDispatcher` and [`heuristic-limitations.md`](heuristic-limitations.md))
  - Automated benchmark runner at sizes `100`, `1,000`, and `10,000` (`BenchmarkRunner` and [`benchmark-report.md`](benchmark-report.md))
  - Menu integration (`ConsoleApp`), master suite wiring (`TestRunner`), `crewId` tie-breaker fix, and full `java.util` import audit

---

## 2. Meaningful Commits on `feat/ngujo-algorithms-routing`

| Commit Hash | Date         | Summary                                                                                                                                      |
| :---------- | :----------- | :------------------------------------------------------------------------------------------------------------------------------------------- |
| `931d256`   | `2026-12-06` | Cleaned up initial test placeholder (`Delete testing.java`)                                                                                  |
| `c89f18a`   | `2026-12-06` | `Implement Graph with BFS, DFS, and shortestDistance`                                                                                        |
| `6d9f00e`   | `2026-12-06` | `Implement all five sorting algorithms with identical-copy comparison`                                                                       |
| `349ccc7`   | `2026-12-06` | `Add GraphTest: BFS/DFS order, cycle, Dijkstra paths, null and unknown-zone cases`                                                           |
| `c140662`   | `2026-12-06` | `Add SortersTest: 5 sorts vs Arrays.sort, 10 isSorted cases, empty and two-element boundaries, null inputs, separate-copy check`             |
| `a5b82fb`   | `2026-12-07` | `Implement sequential and binary search algorithms with sorted check and tests`                                                              |
| `640ca8e`   | `2026-12-07` | `Implement CrewRanker using Java PriorityQueue and Comparator with tests`                                                                    |
| `3a41607`   | `2026-12-07` | `Implement GreedyDispatcher heuristic, unit tests, and limitations doc`                                                                      |
| `46a68f4`   | `2026-12-08` | `Implement BenchmarkRunner at sizes 100, 1000, and 10000 with BenchmarkTest`                                                                 |
| `3608286`   | `2026-12-08` | `Add benchmark report with input conditions and measured results`                                                                            |
| `92dee6c`   | `2026-12-08` | Wire `BenchmarkRunner` into `ConsoleApp` (option 10) and `BenchmarkTest` into `TestRunner`, and fix `GreedyDispatcher` `crewId` tie-breaking |
| `...`       | `2026-12-08` | Add `docs/contribution-log-ngujo.md`                              										   									|

---

## 3. Pull Requests Opened and Reviewed

### Pull Requests Opened (`feat/ngujo-algorithms-routing` -> `main`)
| PR #    | Title / Scope                                                                                          | Status                          |
| :------ | :----------------------------------------------------------------------------------------------------- | :------------------------------ |
| **#11** | Service zone `Graph` (`BFS`, `DFS`, `shortestDistance`) and five sorting algorithms (`#4`, `#5`, `#6`) | Merged by Gabato (`904e903`)    |
| **#19** | `Searchers` sorted guard, `CrewRanker` `Comparator`, `GreedyDispatcher`, and heuristic limitations doc | Merged by Gabato (`3dd3225`)    |
| **#28** | `BenchmarkRunner` (`100` / `1,000` / `10,000`), `BenchmarkTest`, and `docs/benchmark-report.md`        | Merged by Gabato (`f617a37`)    |
| **#29** | CLI benchmark menu option (10), `TestRunner` wiring, `crewId` tie-breaker fix, and Ngujo contribution log  | Ready to open for Gabato review |

### Pull Requests Reviewed and Merged by Ngujo (`feat/gabato-structures-service` -> `main`)
| PR # | Scope Reviewed | Merge Commit |
| :--- | :--- | :--- |
| **#12** | Core domain models (`Zone`, `Crew`, `Request`, `Status`, `StatusRecord`, `ServiceCategory`), `MyLinkedList`, `MyQueue`, `MyStack`, and unit tests | `1c00790` |
| **#18** | `main` branch sync PR | `2009e68` |
| **#20** | Custom array binary heap `MyPriorityQueue` and duplicate-safe `MyBST` with unit tests | `e62d428` |
| **#27** | Sample CSV datasets (`sample-data/*.csv`), `SampleDataLoader`, `DispatchService`, `ConsoleApp`, `DispatchServiceTest`, and `TestRunner` | `7c9b9b2` |

---

## 4. Modules Completed and Big-O Complexity Summary

| Class / Algorithm | Average Time Complexity | Worst-Case Time Complexity | Space Complexity | Role in System |
| :--- | :--- | :--- | :--- | :--- |
| [`Graph`](../src/algorithms/Graph.java) (`bfs`, `dfs`) | `O(V + E)` | `O(V + E)` | `O(V)` space | Traverses zones level-by-level or depth-first using array queues and stacks |
| [`Graph`](../src/algorithms/Graph.java) (`shortestDistance`) | `O((V + E) log V)` | `O((V + E) log V)` | `O(V + E)` space | Finds shortest weighted road distance between zones using Dijkstra's algorithm |
| [`Sorters`](../src/algorithms/Sorters.java) (Bubble / Selection / Insertion Sort) | `O(n^2)` | `O(n^2)` | `O(1)` space | Simple in-place sorts compared side-by-side (`Bubble` and `Insertion` hit `O(n)` on already sorted arrays) |
| [`Sorters`](../src/algorithms/Sorters.java) (Merge Sort) | `O(n log n)` | `O(n log n)` | `O(n)` space | Stable sort that splits in half and merges using a helper array |
| [`Sorters`](../src/algorithms/Sorters.java) (Quick Sort) | `O(n log n)` | `O(n^2)` | `O(log n)` average space (`O(n)` worst) | Uses median-of-three pivot choice so sorted and reverse-sorted arrays stay fast |
| [`Searchers`](../src/algorithms/Searchers.java) (`sequentialSearch`) | `O(n)` | `O(n)` | `O(1)` space | Scans request arrays item by item (works on unsorted or sorted data) |
| [`Searchers`](../src/algorithms/Searchers.java) (`binarySearchIterative`) | `O(log n)` search (`O(n)` with `isSorted`) | `O(log n)` search (`O(n)` with `isSorted`) | `O(1)` space | Loop halving search after running `isSorted()` to reject unsorted inputs |
| [`Searchers`](../src/algorithms/Searchers.java) (`binarySearchRecursive`) | `O(log n)` search (`O(n)` with `isSorted`) | `O(log n)` search (`O(n)` with `isSorted`) | `O(log n)` space | Deep recursion halving search (`log n` stack space) after running `isSorted()` |
| [`CrewRanker`](../src/algorithms/CrewRanker.java) (`rankCrews`) | `O(C log C)` | `O(C log C)` | `O(C)` space | Ranks `C` crews using `java.util.PriorityQueue` and `CrewReadinessComparator` (availability -> workload -> `crewId`) |
| [`GreedyDispatcher`](../src/algorithms/GreedyDispatcher.java) (`selectBestCrew`) | `O(C * (V + E) log V)` | `O(C * (V + E) log V)` | `O(V + E)` space | Picks best available matching crew by shortest graph distance + workload with `crewId` tie-breaker |
| [`GreedyDispatcher`](../src/algorithms/GreedyDispatcher.java) (`buildGreedyRoute`) | `O(K^2 * (V + E) log V)` | `O(K^2 * (V + E) log V)` | `O(K + V + E)` space | Builds a nearest-neighbor zone route across `K` unique target stops |
| [`BenchmarkRunner`](../src/algorithms/BenchmarkRunner.java) | Runs `N = 100`, `1,000`, `10,000` | `O(n^2)` from quadratic sorts and one-sided `MyBST` | `O(n + V + E)` space | Benchmarks all 5 sorts, 3 searches, 5 custom structures, and `BFS`/`DFS` |

---

## 5. Unit Tests Written and Master Suite Verification

Clean rebuild command run on `2026-12-08`:
`javac -d out src/model/*.java src/structures/*.java src/algorithms/*.java src/service/*.java src/tests/*.java` followed by `java -cp out tests.TestRunner`.

| Test Suite | Passed | Failed | Key Cases Verified |
| :--- | ---: | ---: | :--- |
| [`GraphTest`](../src/tests/GraphTest.java) | `58` | `0` | Directed/undirected routes, `BFS`/`DFS` traversal order, cycles, shortest paths, disconnected zones, duplicate/invalid inputs |
| [`SortersTest`](../src/tests/SortersTest.java) | `108` | `0` | All 5 sorts matching `Arrays.sort`, `compareAll` separate-copy safety, `isSorted` checks, empty/1-element/2-element arrays, null guards |
| [`SearchersTest`](../src/tests/SearchersTest.java) | `139` | `0` | First/middle/last/missing targets, duplicate matches, empty and 1-element arrays, `IllegalArgumentException` on unsorted binary search, null checks |
| [`CrewRankerTest`](../src/tests/CrewRankerTest.java) | `28` | `0` | Available vs. unavailable crews, workload ordering, `crewId` tie-breakers, empty crew list, original list unchanged, null inputs |
| [`GreedyDispatcherTest`](../src/tests/GreedyDispatcherTest.java) | `62` | `0` | Nearest matching crew (including indirect graph routes), skips wrong-specialty crews, equal-distance `crewId` tie-breakers (`C2` vs. `C10`, mixed case, distance `0`), unreachable zones, invalid inputs |
| [`BenchmarkTest`](../src/tests/BenchmarkTest.java) | `82` | `0` | `RANDOM`/`SORTED`/`REVERSE_SORTED` generation, seed array untouched after all 5 sorts, `N/A` search guard on unsorted data, one-sided `MyBST`, `N = 1` and invalid inputs |
| **Ngujo Total (6 Suites)** | **`477`** | **`0`** | **100% passing across normal, boundary, and invalid test sections** |
| **Master [`TestRunner`](../src/tests/TestRunner.java) (All 13 Suites)** | **`615`** | **`0`** | **`13/13` suites passing** (includes Gabato's 6 model/structure suites + `DispatchServiceTest`) |

---

## 6. Bugs Fixed and Import Audit Verification

- **Crew ID Sorting Bug in `GreedyDispatcher`:**
  - **The Bug:** When two crews were the exact same distance away, the system used standard text sorting to break the tie. This caused "C10" to be picked before "C2" (because "1" comes before "2" in text).
  - **The Fix:** We wrote a custom tie-breaker method (`compareCrewIds`) that reads the numbers logically, so "C2" is correctly picked before "C10". Tested with 7 new checks.
- **BST Memory Crash (`StackOverflowError`) at `N = 10,000`:**
  - **The Bug:** When the BST was loaded with 10,000 already-sorted items, it turned into a straight line (a linked list). Trying to traverse this recursively crashed the program because it ran out of memory.
  - **The Fix:** We moved the BST benchmark into a separate worker thread and gave it 16 MB of memory (instead of Java's default), allowing the 10,000-step recursion to finish cleanly.
- **Menu Input Crash in `ConsoleApp`:**
  - **The Bug:** If a user typed letters (like "abc") instead of a number in the main menu or the sort report menu, the program could crash.
  - **The Fix:** Added input validation so it prints `[Invalid Input]` and safely returns to the menu.
- **Forbidden `java.util` Import Audit:**
  - **The Check:** We scanned every single `.java` file to make sure we didn't cheat by using Java's built-in structures.
  - **The Result:** Zero files use built-in `LinkedList`, `Stack`, `Queue`, `TreeMap`, or `TreeSet`. The only allowed built-in is `java.util.PriorityQueue`, which is used *only* in `CrewRanker` and `Graph` (Dijkstra), exactly as the assignment requires.