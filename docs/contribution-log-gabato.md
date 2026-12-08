# Contribution Log — [Full Name] Gabato

## 1. Member and Branch Summary

- **Team Member:** `GABATO, [FIRST NAME]`
- **Feature Branch:** `feat/gabato-structures-service`
- **GitHub Account Used:** `[github-username]`
- **Primary Responsibilities:**
  - Core domain models and enums (`ServiceCategory`, `Status`, `StatusRecord`, `Zone`, `Crew`, `Request`) with input validation
  - All five custom data structures built from scratch (`MyLinkedList`, `ListNode`, circular-array `MyQueue`, linked `MyStack`, array binary heap `MyPriorityQueue`, `RequestPriorityComparator`, and duplicate-safe `MyBST` / `BSTNode`)
  - CSV sample datasets (`sample-data/zones.csv`, `routes.csv`, `crews.csv`, `requests.csv`) and `SampleDataLoader`
  - End-to-end service layer (`DispatchService`, `UndoAction`, `RequestIdComparator`) and interactive menu-driven `ConsoleApp`
  - Unit and integration test suites (`ModelValidationTest`, `MyLinkedListTest`, `MyQueueTest`, `MyStackTest`, `MyPriorityQueueTest`, `MyBSTTest`, `DispatchServiceTest`) and master `TestRunner`
  - System documentation (`docs/class-diagram.md`, `docs/complexity-analysis.md`, `docs/contribution-log-gabato.md`, and final `README.md`)

---

## 2. Meaningful Commits on `feat/gabato-structures-service`

| Commit Hash | Date         | Summary                                                                                              |
| :---------- | :----------- | :--------------------------------------------------------------------------------------------------- |
| `cded36b`   | `2026-12-06` | `Add .gitignore file to exclude build artifacts`                                                     |
| `3645666`   | `2026-12-06` | `Add service category java file`                                                                     |
| `902d5ff`   | `2026-12-06` | `Add mga model classes`                                                                              |
| `c3a3c13`   | `2026-12-06` | `Add mylinkedlist`                                                                                   |
| `3f7ac33`   | `2026-12-06` | `Add Status, StatusRecord, Zone, and Crew model classes with validation (Refs #1)`                   |
| `11a7c15`   | `2026-12-06` | `Implement custom MyLinkedList and Request status history with unit tests (Closes #1, Closes #2)`    |
| `e1554f6`   | `2026-12-06` | `Implement custom MyQueue and MyStack with unit tests (Closes #3)`                                   |
| `69a99d7`   | `2026-12-06` | `Refactor models, structures, and tests to follow project specifications`                            |
| `3b214ba`   | `2026-12-07` | `Implement custom MyPriorityQueue binary heap with unit tests (Closes #13)`                          |
| `590c749`   | `2026-12-07` | `Implement MyBST, BSTNode, and MyBSTTest`                                                            |
| `09a6809`   | `2026-12-08` | `Add CSV sample datasets and SampleDataLoader with validation (Closes #21)`                          |
| `f91b561`   | `2026-12-08` | `Implement DispatchService integrating custom structures and algorithms (Refs #22)`                  |
| `a66e557`   | `2026-12-08` | `Add menu-driven ConsoleApp, DispatchServiceTest, and master TestRunner (Closes #22)`                |
| `8e1e0bc`   | `2026-12-08` | `Add UML class diagram and Big-O time and space complexity doc (Refs #25)`                           |
| `ba2d37e`   | `2026-12-08` | `Add DISPATCH undo workload/availability tests, Gabato contribution log, and complete README (Closes #25)` |

---

## 3. Pull Requests Opened and Reviewed

### Pull Requests Opened (`feat/gabato-structures-service` -> `main`)

| PR #    | Title / Scope                                                                                                          | Status                          |
| :------ | :--------------------------------------------------------------------------------------------------------------------- | :------------------------------ |
| **#12** | Core domain models (`Zone`, `Crew`, `Request`, `Status`, `StatusRecord`, `ServiceCategory`), `MyLinkedList`, `MyQueue`, `MyStack`, and unit tests | Merged by Ngujo (`1c00790`)     |
| **#18** | `main` branch sync PR                                                                                                  | Merged by Ngujo (`2009e68`)     |
| **#20** | Custom array binary heap `MyPriorityQueue` and duplicate-safe `MyBST` with unit tests                                  | Merged by Ngujo (`e62d428`)     |
| **#27** | Sample CSV datasets (`sample-data/*.csv`), `SampleDataLoader`, `DispatchService`, `ConsoleApp`, `DispatchServiceTest`, and `TestRunner` | Merged by Ngujo (`7c9b9b2`)     |
| **#30** | UML class diagram, Big-O complexity doc, `DISPATCH` undo test coverage, Gabato contribution log, and final `README.md` | Ready to open for Ngujo review  |

### Pull Requests Reviewed and Merged by Gabato (`feat/ngujo-algorithms-routing` -> `main`)

| PR #    | Scope Reviewed                                                                                                 | Merge Commit |
| :------ | :------------------------------------------------------------------------------------------------------------- | :----------- |
| **#11** | Service zone `Graph` (`BFS`, `DFS`, `shortestDistance`) and five sorting algorithms (`#4`, `#5`, `#6`)         | `904e903`    |
| **#19** | `Searchers` sorted guard, `CrewRanker` `Comparator`, `GreedyDispatcher`, and heuristic limitations doc         | `3dd3225`    |
| **#28** | `BenchmarkRunner` (`100` / `1,000` / `10,000`), `BenchmarkTest`, and `docs/benchmark-report.md`                | `f617a37`    |
| **#29** | CLI benchmark menu option (10), `TestRunner` wiring, `crewId` tie-breaker fix, and Ngujo contribution log      | Merged       |

---

## 4. Modules Completed and Big-O Complexity Summary

| Class / Module | Average Time Complexity | Worst-Case Time Complexity | Auxiliary Space | Role in System |
| :--- | :--- | :--- | :--- | :--- |
| [`model/*`](../src/model/) (`Zone`, `Crew`, `Request`, `StatusRecord`, `ServiceCategory`, `Status`) | `O(1)` per field/status append | `O(1)` per field/status append | `O(1)` per record (`O(k)` for `k` status records) | Validated domain entities; `Request` tracks status history in `MyLinkedList<StatusRecord>` |
| [`MyLinkedList`](../src/structures/MyLinkedList.java) | `O(1)` ends, `O(n)` index access | `O(1)` ends, `O(n)` index access | `O(n)` total (`O(1)` per op) | Singly linked list with `head`/`tail` backing `Request.statusHistory` |
| [`MyQueue`](../src/structures/MyQueue.java) | `O(1)` amortized `enqueue`, `O(1)` `dequeue`/`peek` | `O(n)` on resize | `O(n)` total | Circular-array FIFO queue for routine requests (urgency `1–3`) |
| [`MyStack`](../src/structures/MyStack.java) | `O(1)` `push`/`pop`/`peek` | `O(1)` `push`/`pop`/`peek` | `O(n)` total | Linked LIFO stack storing `UndoAction` snapshots for undo |
| [`MyPriorityQueue`](../src/structures/MyPriorityQueue.java) | `O(log n)` `insert`/`extractTop`, `O(1)` `peek` | `O(log n)` (`O(n)` on resize) | `O(n)` total | Array-backed binary heap ordering urgent requests (urgency `4–5`) via `RequestPriorityComparator` |
| [`MyBST`](../src/structures/MyBST.java) | `O(log n)` `insert`/`search`/`delete`, `O(n)` `inOrder` | `O(n)` per op on skewed tree | `O(n)` total (`O(h)` call stack) | Binary Search Tree indexed by `requestId` with per-node duplicate buckets |
| [`SampleDataLoader`](../src/service/SampleDataLoader.java) | `O(Z + R + C + Q)` | `O(Z + R + C + Q)` | `O(Z + C + Q)` | Parses and validates `sample-data/*.csv` (`zones`, `routes`, `crews`, `requests`) |
| [`DispatchService`](../src/service/DispatchService.java) & [`UndoAction`](../src/service/UndoAction.java) | `O(log n + C(V+E) log V)` dispatch | `O(n log n + n*C(V+E) log V)` | `O(n + V + E)` | Integrates all custom structures and algorithms with full `SUBMIT`/`DISPATCH`/`STATUS_CHANGE` undo |
| [`ConsoleApp`](../src/service/ConsoleApp.java) | Interactive CLI | Interactive CLI | `O(n + V + E)` | 10-option menu-driven terminal interface for live dispatch workflows and demos |

---

## 5. Unit & Integration Tests Written

Clean rebuild command:
`javac -d out src/model/*.java src/structures/*.java src/algorithms/*.java src/service/*.java src/tests/*.java` followed by `java -cp out tests.TestRunner`.

| Test Suite | Key Cases Verified |
| :--- | :--- |
| [`ModelValidationTest`](../src/tests/ModelValidationTest.java) | Valid/boundary/invalid `Zone`, `Crew`, `Request`, `StatusRecord`, urgency bounds (`1–5`), blank/null guards, and status history appends |
| [`MyLinkedListTest`](../src/tests/MyLinkedListTest.java) | `addFirst`/`addLast`, `get`, `removeAt` (head/middle/tail/single-item), `toArrayList`, empty and out-of-bounds exceptions |
| [`MyQueueTest`](../src/tests/MyQueueTest.java) | FIFO ordering, circular wrap-around, dynamic capacity doubling past 16, `peek`, empty `dequeue`/`peek` exceptions, null rejection |
| [`MyStackTest`](../src/tests/MyStackTest.java) | LIFO ordering, `peek` non-mutation, deep push/pop cycles, empty `pop`/`peek` exceptions, null rejection |
| [`MyPriorityQueueTest`](../src/tests/MyPriorityQueueTest.java) | Max-urgency + earliest-timestamp + lowest-ID tie-breaking via `RequestPriorityComparator`, heap resize, natural-order mode, empty/null guards |
| [`MyBSTTest`](../src/tests/MyBSTTest.java) | `insert`/`search`/`contains`/`inOrder`, duplicate `requestId` bucket storage and single-entry removal, 0/1/2-child node deletion, root deletion |
| [`DispatchServiceTest`](../src/tests/DispatchServiceTest.java) | CSV loading, urgent-before-routine dispatch, specialty skip without data loss, BST + 3 searches, 5-sort comparison, status history, `DISPATCH` undo restoring crew zone/workload/availability (`MAX_CREW_WORKLOAD`) and urgent/routine re-queueing, empty undo & invalid input guards |
| [`TestRunner`](../src/tests/TestRunner.java) | Master runner executing all 13 test suites (`7` Gabato + `6` Ngujo) with exit-guarded summary totals |

## 6. Edge Cases & Bugs Hardened

- **Unmatched Specialty Skip in Urgent/Routine Queues:** Ensured `DispatchService.tryDispatchFromUrgentHeap()` and `tryDispatchFromRoutineQueue()` temporarily hold skipped requests and re-insert/re-enqueue them in order when the top request has no available matching crew, preventing queue loss or deadlock.
- **Duplicate `requestId` Handling in `MyBST`:** Stored same-ID entries in `BSTNode.entries` (`ArrayList<Request>`) so duplicate IDs never overwrite existing records or corrupt BST ordering, and `delete(requestId)` removes one duplicate entry before removing the physical node.
- **Full `DISPATCH` Undo State Restoration:** Snapshotted crew zone, workload, availability, previous request status, and assigned crew ID in `UndoAction.forDispatch(...)` before mutating state, and added dedicated Round 2 tests in `DispatchServiceTest` verifying `MAX_CREW_WORKLOAD` (`3`) availability flip-back (`false -> true`) and accurate urgent vs. routine re-queueing on undo.
- **Clean Build Artifacts:** Added `.gitignore` (`cded36b`) so compiled `.class` files and `out/` never pollute git history.
