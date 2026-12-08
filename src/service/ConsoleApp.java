package service;

import algorithms.BenchmarkRunner;
import algorithms.Graph;
import algorithms.GreedyDispatcher;
import algorithms.SortResult;
import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;
import model.Crew;
import model.Request;
import model.ServiceCategory;
import model.Status;
import model.StatusRecord;
import model.Zone;
import structures.MyLinkedList;

public class ConsoleApp {

    private static final String REQ_HEADER = " Pos | Req ID | Urgency | Category     | Zone | Status      | Crew       | Description";
    private static final String REQ_DIVIDER = "-----+--------+---------+--------------+------+-------------+------------+----------------------";

    public static void main(String[] args) {
        DispatchService service = new DispatchService();
        loadInitialData(service);

        System.out.println("============================================================");
        System.out.println("  MUNICIPAL SERVICE REQUEST AND FIELD CREW DISPATCH SYSTEM");
        System.out.println("============================================================");
        System.out.printf("Loaded Zones: %d | Crews: %d | Urgent Heap: %d | Routine Queue: %d%n",
                service.getZones().size(), service.getCrews().size(),
                service.getUrgentQueueSize(), service.getRoutineQueueSize());

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu(service);
            if (!scanner.hasNextLine()) break;
            
            String rawChoice = scanner.nextLine().trim();
            if (rawChoice.isEmpty()) continue;

            int choice;
            try {
                choice = Integer.parseInt(rawChoice);
            } catch (NumberFormatException e) {
                System.out.println("[Invalid Input] Please enter a valid menu number.");
                continue;
            }

            switch (choice) {
                case 0: 
                    System.out.println("Exiting Municipal Dispatch System. Goodbye!");
                    running = false;
                    break;
                case 1: handleNetworkAndTraversal(service, scanner); break;
                case 2: handleSubmitRequest(service, scanner); break;
                case 3: handleViewQueues(service); break;
                case 4: handleViewRankedCrews(service); break;
                case 5: handleDispatchNext(service); break;
                case 6: handleSearchById(service, scanner); break;
                case 7: handleUpdateStatus(service, scanner); break;
                case 8: handleServiceReportAndSorts(service, scanner); break;
                case 9: handleUndo(service); break;
                case 10: handleRunBenchmarks(); break;
                default: System.out.println("[Invalid Choice] Please choose an option from the menu."); break;
            }
        }
    }

    private static void loadInitialData(DispatchService service) {
        File sampleDir = new File("sample-data");
        if (sampleDir.exists() && sampleDir.isDirectory()) {
            try {
                SampleDataLoader.loadAllIntoService("sample-data", service);
            } catch (RuntimeException e) {
                System.out.println("[Warning] Could not load sample-data CSV files: " + e.getMessage());
            }
        } else {
            System.out.println("[Notice] sample-data directory not found. Starting with empty state.");
        }
    }

    private static void printMenu(DispatchService service) {
        System.out.println();
        System.out.println("------------------------ MAIN MENU -------------------------");
        System.out.println(" (1) View Zone Network & Run BFS / DFS Traversal");
        System.out.println(" (2) Submit Citizen Service Request");
        System.out.printf(" (3) View Urgent Heap (%d) & Routine FIFO Queue (%d)%n",
                service.getUrgentQueueSize(), service.getRoutineQueueSize());
        System.out.println(" (4) View Standby Crews Ranked by Readiness (CrewRanker)");
        System.out.println(" (5) Dispatch Next Request (GreedyDispatcher) & Crew Route");
        System.out.println(" (6) Search Request by ID (MyBST + 3 Search Algorithms)");
        System.out.println(" (7) Update Request Status & View MyLinkedList History");
        System.out.println(" (8) Service Report & Compare All 5 Sorting Algorithms");
        System.out.printf(" (9) Undo Last Action (MyStack depth: %d)%n", service.getUndoStackSize());
        System.out.println(" (10) Run Benchmarks (100 / 1,000 / 10,000)");
        System.out.println(" (0) Exit");
        System.out.print("Select option: ");
    }

    private static void handleNetworkAndTraversal(DispatchService service, Scanner scanner) {
        ArrayList<Zone> zones = service.getZones();
        Graph graph = service.getZoneGraph();

        System.out.println("\n--- Municipal Service Zones & Connected Routes ---");
        if (zones.isEmpty()) {
            System.out.println("No service zones loaded.");
            return;
        }

        for (Zone z : zones) {
            ArrayList<String> neighbors = graph.getNeighbors(z.getZoneId());
            System.out.printf(" %s - %-20s (weight %d) -> Neighbors: %s%n",
                    z.getZoneId(), z.getZoneName(), z.getPriorityWeight(), neighbors);
        }

        System.out.print("\nEnter start zone ID for BFS/DFS (press Enter for Z01): ");
        if (!scanner.hasNextLine()) return;
        String startZone = scanner.nextLine().trim();
        if (startZone.isEmpty()) startZone = "Z01";

        try {
            ArrayList<String> bfsOrder = service.bfsZones(startZone);
            ArrayList<String> dfsOrder = service.dfsZones(startZone);
            System.out.printf("BFS Order from %s: %s%n", startZone, bfsOrder);
            System.out.printf("DFS Order from %s: %s%n", startZone, dfsOrder);
        } catch (IllegalArgumentException e) {
            System.out.println("[Validation Error] " + e.getMessage());
        }
    }

    private static void handleSubmitRequest(DispatchService service, Scanner scanner) {
        System.out.println("\n--- Submit Citizen Service Request ---");

        int autoId = service.getNextAutoRequestId();
        System.out.print("Enter Request ID (press Enter for auto ID " + autoId + "): ");
        if (!scanner.hasNextLine()) return;
        String rawId = scanner.nextLine().trim();
        int requestId = autoId;
        if (!rawId.isEmpty()) {
            try {
                requestId = Integer.parseInt(rawId);
            } catch (NumberFormatException e) {
                System.out.println("[Validation Error] Request ID must be an integer.");
                return;
            }
        }

        System.out.print("Enter description: ");
        if (!scanner.hasNextLine()) return;
        String description = scanner.nextLine().trim();

        System.out.print("Enter category (WATER, ROAD, ELECTRICAL, SANITATION, PARKS): ");
        if (!scanner.hasNextLine()) return;
        String rawCategory = scanner.nextLine().trim().toUpperCase();
        ServiceCategory category;
        try {
            category = ServiceCategory.valueOf(rawCategory);
        } catch (IllegalArgumentException e) {
            System.out.println("[Validation Error] Invalid category: " + rawCategory);
            return;
        }

        System.out.print("Enter zone ID (e.g. Z01 to Z10): ");
        if (!scanner.hasNextLine()) return;
        String zoneId = scanner.nextLine().trim().toUpperCase();

        System.out.print("Enter urgency level (1-3 Routine, 4-5 Urgent): ");
        if (!scanner.hasNextLine()) return;
        String rawUrgency = scanner.nextLine().trim();
        int urgency;
        try {
            urgency = Integer.parseInt(rawUrgency);
        } catch (NumberFormatException e) {
            System.out.println("[Validation Error] Urgency level must be an integer from 1 to 5.");
            return;
        }

        try {
            long nowEpochSec = System.currentTimeMillis() / 1000L;
            Request req = new Request(requestId, description, category, zoneId, urgency, nowEpochSec);
            service.submitRequest(req);

            String targetQueue = req.isUrgent() ? "MyPriorityQueue (Urgent Binary Heap)" : "MyQueue (Routine Circular FIFO Queue)";
            System.out.printf("[Submitted] Request #%d routed to %s.%n", req.getRequestId(), targetQueue);

            ArrayList<Request> dupes = service.findDuplicateRequestsById(req.getRequestId());
            if (dupes.size() > 1) {
                System.out.printf("[MyBST Notice] Duplicate key #%d stored in bucket (bucket size: %d).%n", req.getRequestId(), dupes.size());
            }
        } catch (IllegalArgumentException e) {
            System.out.println("[Validation Error] " + e.getMessage());
        }
    }

    private static void handleViewQueues(DispatchService service) {
        System.out.println("\n--- Urgent Priority Queue (MyPriorityQueue Binary Heap) ---");
        printQueue(service.getPendingUrgentRequests());

        System.out.println("\n--- Routine Queue (MyQueue Circular FIFO) ---");
        printQueue(service.getPendingRoutineRequests());
    }

    private static void printQueue(ArrayList<Request> list) {
        if (list.isEmpty()) {
            System.out.println(" (Empty)");
            return;
        }
        System.out.println(REQ_HEADER);
        System.out.println(REQ_DIVIDER);
        for (int i = 0; i < list.size(); i++) {
            printRequestLine(i + 1, list.get(i));
        }
    }

    private static void handleViewRankedCrews(DispatchService service) {
        System.out.println("\n--- Standby Crews Ranked by Readiness (CrewRanker + Comparator) ---");
        ArrayList<Crew> ranked = service.getRankedCrews();
        if (ranked.isEmpty()) {
            System.out.println("No crews registered.");
            return;
        }
		
        System.out.printf(" %-4s | %-8s | %-24s | %-12s | %-4s | %-9s | %s%n", 
                "Rank", "Crew ID", "Name", "Specialty", "Zone", "Available", "Workload");
        System.out.println("------+----------+--------------------------+--------------+------+-----------+---------");
        
        for (int i = 0; i < ranked.size(); i++) {
            Crew c = ranked.get(i);
            System.out.printf(" %-4d | %-8s | %-24s | %-12s | %-4s | %-9b | %d%n",
                    (i + 1), c.getCrewId(), c.getName(), c.getSpecialty(),
                    c.getCurrentZoneId(), c.isAvailable(), c.getActiveWorkload());
        }
    }

    private static void handleDispatchNext(DispatchService service) {
        System.out.println("\n--- Greedy Crew Dispatch ---");
        Request dispatched = service.dispatchNext();
        if (dispatched == null) {
            System.out.println("No queued request could be matched with an available crew right now.");
            return;
        }

        Crew crew = service.findCrewById(dispatched.getAssignedCrewId());
        System.out.printf("[Dispatched] Request #%d (Urgency %d, %s, Zone %s) -> Crew %s (%s)%n",
                dispatched.getRequestId(), dispatched.getUrgencyLevel(), dispatched.getCategory(),
                dispatched.getZoneId(), crew.getCrewId(), crew.getName());
                
        System.out.printf("Updated Crew State -> Zone: %s | Active Workload: %d | Available: %b%n",
                crew.getCurrentZoneId(), crew.getActiveWorkload(), crew.isAvailable());

        ArrayList<String> route = service.planCrewRoute(crew.getCrewId());
        int routeKm = GreedyDispatcher.calculateRouteDistance(route, service.getZoneGraph());
        System.out.printf("Crew Active Multi-Stop Route: %s (total %d km)%n", route, routeKm);
    }

    private static void handleSearchById(DispatchService service, Scanner scanner) {
        System.out.print("\nEnter Request ID to search: ");
        if (!scanner.hasNextLine()) return;
        String raw = scanner.nextLine().trim();
        int requestId;
        try {
            requestId = Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            System.out.println("[Validation Error] Request ID must be an integer.");
            return;
        }

        if (requestId < 0) {
            System.out.println("[Validation Error] Request ID must be non-negative: " + requestId);
            return;
        }

        Request bstHit = service.findRequestByIdBst(requestId);
        ArrayList<Request> dupes = service.findDuplicateRequestsById(requestId);
        Request seqHit = service.searchByIdSequential(requestId);
        Request binIterHit = service.searchByIdBinaryIterative(requestId);
        Request binRecHit = service.searchByIdBinaryRecursive(requestId);

        System.out.printf("--- Lookup Results for Request #%d ---%n", requestId);
        System.out.printf(" %-25s : %s%n", "MyBST Search", formatSearchHit(bstHit));
        System.out.printf(" %-25s : %s%n", "Sequential Search", formatSearchHit(seqHit));
        System.out.printf(" %-25s : %s%n", "Iterative Binary Search", formatSearchHit(binIterHit));
        System.out.printf(" %-25s : %s%n", "Recursive Binary Search", formatSearchHit(binRecHit));

        if (dupes.size() > 1) {
            System.out.printf("\n MyBST Duplicate Bucket (%d entries with ID #%d):%n", dupes.size(), requestId);
            printQueue(dupes);
        }
        if (bstHit != null) {
            printStatusHistory(bstHit);
        }
    }

    private static void handleUpdateStatus(DispatchService service, Scanner scanner) {
        System.out.print("\nEnter Request ID to update: ");
        if (!scanner.hasNextLine()) return;
        String rawId = scanner.nextLine().trim();
        int requestId;
        try {
            requestId = Integer.parseInt(rawId);
        } catch (NumberFormatException e) {
            System.out.println("[Validation Error] Request ID must be an integer.");
            return;
        }

        if (requestId < 0) {
            System.out.println("[Validation Error] Request ID must be non-negative.");
            return;
        }

        Request existingRequest = service.findRequestByIdBst(requestId);
        if (existingRequest == null) {
            System.out.println("[Validation Error] Request #" + requestId + " does not exist in the system.");
            return;
        }

        if (existingRequest.getStatus() == Status.RESOLVED) {
            System.out.println("[Notice] Request #" + requestId + " is already RESOLVED. No further updates allowed.");
            printStatusHistory(existingRequest);
            return;
        }

        System.out.print("Enter new Status (QUEUED, ASSIGNED, IN_PROGRESS, RESOLVED, CANCELLED): ");
        if (!scanner.hasNextLine()) return;
        String rawStatus = scanner.nextLine().trim().toUpperCase();
        Status newStatus;
        try {
            newStatus = Status.valueOf(rawStatus);
        } catch (IllegalArgumentException e) {
            System.out.println("[Validation Error] Invalid status: " + rawStatus);
            return;
        }

        System.out.print("Enter status note: ");
        if (!scanner.hasNextLine()) return;
        String note = scanner.nextLine().trim();
        if (note.isEmpty()) note = "Status updated via console";

        try {
            Request updated = service.updateRequestStatus(requestId, newStatus, note);
            System.out.printf("[Updated] Request #%d is now %s.%n", updated.getRequestId(), updated.getStatus());
            printStatusHistory(updated);
        } catch (IllegalArgumentException e) {
            System.out.println("[Validation Error] " + e.getMessage());
        }
    }

    private static void handleServiceReportAndSorts(DispatchService service, Scanner scanner) {
        System.out.println("\n--- Service Report & 5-Algorithm Sort Comparison ---");
        System.out.println(" (1) Sort by Priority (Urgency high-to-low, then earliest timestamp)");
        System.out.println(" (2) Sort by Request ID (Ascending)");
        System.out.print("Choose sort order (press Enter for 1): ");
        if (!scanner.hasNextLine()) return;
        
        String mode = scanner.nextLine().trim();
        int sortChoice = 1;
        if (!mode.isEmpty()) {
            try {
                sortChoice = Integer.parseInt(mode);
            } catch (NumberFormatException e) {
                System.out.println("[Invalid Input] Please enter 1 or 2 (or press Enter for 1).");
                return;
            }
            if (sortChoice != 1 && sortChoice != 2) {
                System.out.println("[Invalid Input] Please enter 1 or 2 (or press Enter for 1).");
                return;
            }
        }

        ArrayList<SortResult<Request>> results = (sortChoice == 2) ? 
                service.compareAllSortsById() : service.compareAllSortsByPriority();

        System.out.printf("%nComparison across 5 identical array copies (%d requests):%n", service.getAllRequests().size());
        System.out.printf(" %-20s | %-15s | %s%n", "Algorithm", "Time (ns)", "Sorted Verified");
        System.out.println("----------------------+-----------------+----------------");
        
        for (SortResult<Request> r : results) {
            System.out.printf(" %-20s | %-15d | %b%n", r.algorithmName, r.elapsedNanos, r.sortedCorrectly);
        }

        if (!results.isEmpty()) {
            Request[] sortedReport = results.get(results.size() - 1).sortedArray;
            System.out.println("\n--- Sorted Service Report ---");
            System.out.println(REQ_HEADER);
            System.out.println(REQ_DIVIDER);
            for (int i = 0; i < sortedReport.length; i++) {
                printRequestLine(i + 1, sortedReport[i]);
            }
        }
    }

    private static void handleUndo(DispatchService service) {
        System.out.println();
        try {
            UndoAction undone = service.undoLastAction();
            System.out.printf("[Undo Complete] Reverted %s on Request #%d (remaining undo stack size: %d).%n",
                    undone.getActionType(), undone.getRequestId(), service.getUndoStackSize());
            Request current = service.findRequestByIdBst(undone.getRequestId());
            if (current != null) {
                printStatusHistory(current);
            }
        } catch (IllegalStateException e) {
            System.out.println("[Undo Notice] " + e.getMessage());
        }
    }

    private static void handleRunBenchmarks() {
        System.out.println("\n--- Running Benchmarks (N = 100 / 1,000 / 10,000) ---");
        BenchmarkRunner.runAllBenchmarks();
    }

    private static void printRequestLine(int position, Request r) {
        String crewLabel = (r.getAssignedCrewId() != null) ? r.getAssignedCrewId() : "Unassigned";
        System.out.printf(" %-3d | #%-5d | %-7d | %-12s | %-4s | %-11s | %-10s | %s%n",
                position, r.getRequestId(), r.getUrgencyLevel(), r.getCategory(),
                r.getZoneId(), r.getStatus(), crewLabel, r.getDescription());
    }

    private static void printStatusHistory(Request r) {
        MyLinkedList<StatusRecord> history = r.getStatusHistory();
        System.out.printf(" Status History (MyLinkedList, %d entries):%n", history.size());
        System.out.println("   [Idx] Status      | Timestamp  | Note");
        System.out.println("   ------+-------------+------------+---------------------");
        
        for (int i = 0; i < history.size(); i++) {
            StatusRecord rec = history.get(i);
            System.out.printf("   [%-3d] %-11s | %-10s | %s%n",
                    (i + 1), rec.getStatus(), rec.getTimestamp(), rec.getNote());
        }
    }

    private static String formatSearchHit(Request hit) {
        if (hit == null) return "NOT FOUND";
        return String.format("FOUND [#%d | %s | Zone %s | Status %s]",
                hit.getRequestId(), hit.getCategory(), hit.getZoneId(), hit.getStatus());
    }
}