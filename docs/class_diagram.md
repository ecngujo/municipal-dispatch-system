# UML Class Diagram — Municipal Service Request and Field Crew Dispatch System

This diagram models the four core packages of the system (`model`, `structures`, `algorithms`, and `service`) and how `DispatchService` and `ConsoleApp` coordinate them.

## Full System Class Diagram

```mermaid
classDiagram
    direction TB

    namespace model {
        class ServiceCategory {
            <<enumeration>>
            WATER
            ROAD
            ELECTRICAL
            SANITATION
            PARKS
        }

        class Status {
            <<enumeration>>
            SUBMITTED
            QUEUED
            ASSIGNED
            IN_PROGRESS
            RESOLVED
            CANCELLED
        }

        class Zone {
            -String zoneId
            -String zoneName
            -int priorityWeight
            +Zone(zoneId, zoneName, priorityWeight)
            +getZoneId() String
            +getZoneName() String
            +getPriorityWeight() int
            +setPriorityWeight(priorityWeight) void
        }

        class Crew {
            -String crewId
            -String name
            -ServiceCategory specialty
            -String currentZoneId
            -boolean available
            -int activeWorkload
            +Crew(crewId, name, specialty, currentZoneId, available, activeWorkload)
            +getCrewId() String
            +getName() String
            +getSpecialty() ServiceCategory
            +getCurrentZoneId() String
            +setCurrentZoneId(currentZoneId) void
            +isAvailable() boolean
            +setAvailable(available) void
            +getActiveWorkload() int
            +setActiveWorkload(activeWorkload) void
        }

        class StatusRecord {
            -Status status
            -long timestamp
            -String note
            +StatusRecord(status, timestamp, note)
            +getStatus() Status
            +getTimestamp() long
            +getNote() String
        }

        class Request {
            -int requestId
            -String description
            -ServiceCategory category
            -String zoneId
            -int urgencyLevel
            -Status status
            -long createdAt
            -String assignedCrewId
            -MyLinkedList~StatusRecord~ statusHistory
            +Request(requestId, description, category, zoneId, urgencyLevel, createdAt)
            +getRequestId() int
            +getCategory() ServiceCategory
            +getZoneId() String
            +getUrgencyLevel() int
            +isUrgent() boolean
            +isRoutine() boolean
            +getStatus() Status
            +getAssignedCrewId() String
            +setAssignedCrewId(assignedCrewId) void
            +getStatusHistory() MyLinkedList~StatusRecord~
            +updateStatus(newStatus, timestamp, note) void
        }
    }

    namespace structures {
        class ListNode~T~ {
            ~T data
            ~ListNode~T~ next
        }

        class MyLinkedList~T~ {
            -ListNode~T~ head
            -ListNode~T~ tail
            -int size
            +addFirst(data) void
            +addLast(data) void
            +get(index) T
            +removeAt(index) T
            +toArrayList() ArrayList~T~
            +size() int
            +isEmpty() boolean
        }

        class MyQueue~T~ {
            -Object[] data
            -int front
            -int rear
            -int size
            +enqueue(item) void
            +dequeue() T
            +peek() T
            +size() int
            +isEmpty() boolean
        }

        class MyStack~T~ {
            -ListNode~T~ top
            -int size
            +push(item) void
            +pop() T
            +peek() T
            +size() int
            +isEmpty() boolean
        }

        class MyPriorityQueue~T~ {
            -Object[] heap
            -int size
            -Comparator~T~ comparator
            +insert(item) void
            +extractTop() T
            +peek() T
            +size() int
            +isEmpty() boolean
        }

        class RequestPriorityComparator {
            +compare(a, b) int
        }

        class BSTNode {
            ~int key
            ~ArrayList~Request~ entries
            ~BSTNode left
            ~BSTNode right
        }

        class MyBST {
            -BSTNode root
            -int size
            +insert(request) void
            +search(requestId) Request
            +contains(requestId) boolean
            +getDuplicates(requestId) ArrayList~Request~
            +delete(requestId) boolean
            +inOrder() ArrayList~Request~
            +size() int
            +isEmpty() boolean
        }
    }

    namespace algorithms {
        class Graph {
            -ArrayList~String~ zoneNames
            -ArrayList~ArrayList~Integer~~ neighborIndexes
            -ArrayList~ArrayList~Integer~~ neighborWeights
            -boolean directed
            +addZone(zoneId) void
            +addRoute(fromZoneId, toZoneId, weight) void
            +getNeighbors(zoneId) ArrayList~String~
            +bfs(startZoneId) ArrayList~String~
            +dfs(startZoneId) ArrayList~String~
            +shortestDistance(fromZoneId, toZoneId) int
            +containsZone(zoneId) boolean
            +size() int
        }

        class SortResult~T~ {
            +String algorithmName
            +long elapsedNanos
            +T[] sortedArray
            +boolean sortedCorrectly
        }

        class Sorters {
            +isSorted(array, comparator)$ boolean
            +bubbleSort(array, comparator)$ void
            +selectionSort(array, comparator)$ void
            +insertionSort(array, comparator)$ void
            +mergeSort(array, comparator)$ void
            +quickSort(array, comparator)$ void
            +compareAll(input, comparator)$ ArrayList~SortResult~T~~
        }

        class Searchers {
            +isSorted(array, comparator)$ boolean
            +sequentialSearch(array, target, comparator)$ int
            +binarySearchIterative(array, target, comparator)$ int
            +binarySearchRecursive(array, target, comparator)$ int
        }

        class CrewRanker {
            +getComparator()$ Comparator~Crew~
            +rankCrews(crews)$ ArrayList~Crew~
            +rankCrewArray(crews)$ ArrayList~Crew~
            +peekTopCrew(crews)$ Crew
        }

        class GreedyDispatcher {
            +int DEFAULT_WORKLOAD_WEIGHT$
            +computeScore(distance, activeWorkload)$ int
            +selectBestCrew(request, crews, graph)$ Crew
            +compareCrewIds(firstId, secondId)$ int
            +buildGreedyRoute(startZoneId, targetZones, graph)$ ArrayList~String~
            +buildRequestRoute(startZoneId, requests, graph)$ ArrayList~String~
            +calculateRouteDistance(route, graph)$ int
        }

        class BenchmarkRunner {
            +int[] DEFAULT_SIZES$
            +generateRequests(size, condition, seed)$ Request[]
            +generateZoneGraph(zoneCount, condition, seed)$ Graph
            +benchmarkSorts(seedArray, comparator)$ ArrayList~SortResult~Request~~
            +benchmarkSearches(dataset, condition, ascComparator)$ long[]
            +benchmarkCustomStructures(dataset)$ long[]
            +benchmarkGraphTraversals(graph, startZoneId)$ long[]
            +runAllBenchmarks()$ void
        }
    }

    namespace service {
        class UndoAction {
            +String SUBMIT$
            +String DISPATCH$
            +String STATUS_CHANGE$
            -String actionType
            -int requestId
            -Request targetRequest
            -String crewId
            -Status previousStatus
            -String previousAssignedCrewId
            -String previousCrewZoneId
            -int previousCrewWorkload
            -boolean previousCrewAvailable
            -boolean wasQueuedBeforeChange
            +forSubmit(request)$ UndoAction
            +forDispatch(request, previousStatus, crewBeforeDispatch)$ UndoAction
            +forStatusChange(request, previousStatus, crewSnapshot, wasQueued)$ UndoAction
        }

        class RequestIdComparator {
            +compare(a, b) int
        }

        class SampleDataLoader {
            +loadZones(filePath)$ ArrayList~Zone~
            +loadRoutes(filePath, graph)$ int
            +loadCrews(filePath)$ ArrayList~Crew~
            +loadRequests(filePath)$ ArrayList~Request~
            +loadAllIntoService(directoryPath, service)$ void
        }

        class DispatchService {
            +int MAX_CREW_WORKLOAD$
            -ArrayList~Zone~ zones
            -Graph zoneGraph
            -ArrayList~Crew~ crews
            -MyPriorityQueue~Request~ urgentQueue
            -MyQueue~Request~ routineQueue
            -MyBST requestBst
            -ArrayList~Request~ allRequests
            -MyStack~UndoAction~ undoStack
            +addZone(zone) void
            +addRoute(fromZoneId, toZoneId, distanceKm) void
            +addCrew(crew) void
            +submitRequest(request) void
            +dispatchNext() Request
            +updateRequestStatus(requestId, newStatus, note) Request
            +undoLastAction() UndoAction
            +findRequestByIdBst(requestId) Request
            +searchByIdSequential(requestId) Request
            +searchByIdBinaryIterative(requestId) Request
            +searchByIdBinaryRecursive(requestId) Request
            +compareAllSortsByPriority() ArrayList~SortResult~Request~~
            +compareAllSortsById() ArrayList~SortResult~Request~~
            +getRankedCrews() ArrayList~Crew~
            +planCrewRoute(crewId) ArrayList~String~
        }

        class ConsoleApp {
            +main(args)$ void
        }
    }

    %% Model relationships
    Crew --> ServiceCategory : specialty
    Request --> ServiceCategory : category
    Request --> Status : current status
    StatusRecord --> Status : recorded status
    Request *-- MyLinkedList : statusHistory
    MyLinkedList o-- ListNode : nodes
    MyStack o-- ListNode : top
    MyBST o-- BSTNode : root
    BSTNode o-- Request : duplicate bucket

    %% Service composition & usage
    DispatchService *-- Zone : zones
    DispatchService *-- Crew : crews
    DispatchService *-- Graph : zoneGraph
    DispatchService *-- MyPriorityQueue : urgentQueue
    DispatchService *-- MyQueue : routineQueue
    DispatchService *-- MyBST : requestBst
    DispatchService *-- MyStack : undoStack
    DispatchService ..> RequestPriorityComparator : orders urgentQueue
    DispatchService ..> RequestIdComparator : ID search & sort
    DispatchService ..> GreedyDispatcher : crew selection & routing
    DispatchService ..> CrewRanker : standby ranking
    DispatchService ..> Sorters : 5-sort reports
    DispatchService ..> Searchers : 3-search lookup
    MyStack o-- UndoAction : undo history
    UndoAction --> Request : targetRequest
    UndoAction --> Status : previousStatus

    %% Algorithm & CLI dependencies
    Sorters ..> SortResult : returns
    GreedyDispatcher ..> Graph : shortestDistance
    GreedyDispatcher ..> Crew : evaluates
    GreedyDispatcher ..> Request : dispatches
    CrewRanker ..> Crew : ranks via Java PriorityQueue
    BenchmarkRunner ..> Sorters : benchmarks
    BenchmarkRunner ..> Searchers : benchmarks
    BenchmarkRunner ..> Graph : benchmarks
    BenchmarkRunner ..> MyLinkedList : benchmarks
    BenchmarkRunner ..> MyQueue : benchmarks
    BenchmarkRunner ..> MyStack : benchmarks
    BenchmarkRunner ..> MyPriorityQueue : benchmarks
    BenchmarkRunner ..> MyBST : benchmarks
    SampleDataLoader ..> DispatchService : populates
    ConsoleApp --> DispatchService : drives menu
    ConsoleApp ..> SampleDataLoader : loads CSV data
    ConsoleApp ..> BenchmarkRunner : option 10
```

## Package Architecture Notes

- **`model`:** Domain entities (`Zone`, `Crew`, `Request`, `StatusRecord`) and enums (`ServiceCategory`, `Status`). Each `Request` owns its own `MyLinkedList<StatusRecord>` audit log.
- **`structures`:** Custom generic and domain data structures built from scratch without forbidden `java.util` collection types (`MyLinkedList`, circular-array `MyQueue`, linked `MyStack`, array binary heap `MyPriorityQueue`, and duplicate-bucket `MyBST`).
- **`algorithms`:** Graph traversals and Dijkstra shortest paths (`Graph`), five sorting algorithms (`Sorters`), three search algorithms (`Searchers`), Java `PriorityQueue`-backed crew readiness ranking (`CrewRanker`), greedy crew selection and nearest-neighbor routing (`GreedyDispatcher`), and the multi-size `BenchmarkRunner`.
- **`service`:** `DispatchService` connects all structures and algorithms behind one cohesive workflow, `SampleDataLoader` parses and validates `sample-data/*.csv`, `UndoAction` snapshots pre-change state for `MyStack`, and `ConsoleApp` exposes the 10-option interactive menu.
