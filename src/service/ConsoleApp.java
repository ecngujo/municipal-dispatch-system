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

    public static void main(String[] args) {
        DispatchService service = new DispatchService();
        loadInitialData(service);

        System.out.println("============================================================");
        System.out.println("  MUNICIPAL SERVICE REQUEST AND FIELD CREW DISPATCH SYSTEM");
        System.out.println("============================================================");
        System.out.println("Loaded Zones: " + service.getZones().size()
                + " | Crews: " + service.getCrews().size()
                + " | Urgent Heap: " + service.getUrgentQueueSize()
                + " | Routine Queue: " + service.getRoutineQueueSize());

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu(service);
            if (!scanner.hasNextLine()) {
                break;
            }
            String rawChoice = scanner.nextLine().trim();
            if (rawChoice.isEmpty()) {
                continue;
            }

            // Guard against non-numeric menu input so invalid text returns cleanly to the menu
            int choice;
            try {
                choice = Integer.parseInt(rawChoice);
            } catch (NumberFormatException e) {
                System.out.println("[Invalid Input] Please enter a valid menu number.");
                continue;
            }

            if (choice == 0) {
                System.out.println("Exiting Municipal Dispatch System. Goodbye!");
                running = false;
            } else if (choice == 1) {
                handleNetworkAndTraversal(service, scanner);
            } else if (choice == 2) {
                handleSubmitRequest(service, scanner);
            } else if (choice == 3) {
                handleViewQueues(service);
            } else if (choice == 4) {
                handleViewRankedCrews(service);
            } else if (choice == 5) {
                handleDispatchNext(service);
            } else if (choice == 6) {
                handleSearchById(service, scanner);
            } else if (choice == 7) {
                handleUpdateStatus(service, scanner);
            } else if (choice == 8) {
                handleServiceReportAndSorts(service, scanner);
            } else if (choice == 9) {
                handleUndo(service);
            } else if (choice == 10) {
                handleRunBenchmarks();
            } else {
                System.out.println("[Invalid Choice] Please choose an option from the menu.");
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
        System.out.println(" (3) View Urgent Heap (" + service.getUrgentQueueSize()
                + ") & Routine FIFO Queue (" + service.getRoutineQueueSize() + ")");
        System.out.println(" (4) View Standby Crews Ranked by Readiness (CrewRanker)");
        System.out.println(" (5) Dispatch Next Request (GreedyDispatcher) & Crew Route");
        System.out.println(" (6) Search Request by ID (MyBST + 3 Search Algorithms)");
        System.out.println(" (7) Update Request Status & View MyLinkedList History");
        System.out.println(" (8) Service Report & Compare All 5 Sorting Algorithms");
        System.out.println(" (9) Undo Last Action (MyStack depth: " + service.getUndoStackSize() + ")");
        System.out.println(" (10) Run Benchmarks (100 / 1,000 / 10,000)");
        System.out.println(" (0) Exit");
        System.out.print("Select option: ");
    }

    private static void handleNetworkAndTraversal(DispatchService service, Scanner scanner) {
        ArrayList<Zone> zones = service.getZones();
        Graph graph = service.getZoneGraph();

        System.out.println();
        System.out.println("--- Municipal Service Zones & Connected Routes ---");
        if (zones.isEmpty()) {
            System.out.println("No service zones loaded.");
            return;
        }

        for (int i = 0; i < zones.size(); i++) {
            Zone z = zones.get(i);
            ArrayList<String> neighbors = graph.getNeighbors(z.getZoneId());
            System.out.println(" " + z.getZoneId() + " - " + z.getZoneName()
                    + " (weight " + z.getPriorityWeight() + ") -> Neighbors: " + neighbors);
        }

        System.out.print("Enter start zone ID for BFS/DFS (press Enter for Z01): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String startZone = scanner.nextLine().trim();
        if (startZone.isEmpty()) {
            startZone = "Z01";
        }

        try {
            ArrayList<String> bfsOrder = service.bfsZones(startZone);
            ArrayList<String> dfsOrder = service.dfsZones(startZone);
            System.out.println("BFS Order from " + startZone + ": " + bfsOrder);
            System.out.println("DFS Order from " + startZone + ": " + dfsOrder);
        } catch (IllegalArgumentException e) {
            System.out.println("[Validation Error] " + e.getMessage());
        }
    }

    private static void handleSubmitRequest(DispatchService service, Scanner scanner) {
        System.out.println();
        System.out.println("--- Submit Citizen Service Request ---");

        int autoId = service.getNextAutoRequestId();
        System.out.print("Enter Request ID (press Enter for auto ID " + autoId + "): ");
        if (!scanner.hasNextLine()) {
            return;
        }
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
        if (!scanner.hasNextLine()) {
            return;
        }
        String description = scanner.nextLine().trim();

        System.out.print("Enter category (WATER, ROAD, ELECTRICAL, SANITATION, PARKS): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String rawCategory = scanner.nextLine().trim().toUpperCase();
        ServiceCategory category;
        try {
            category = ServiceCategory.valueOf(rawCategory);
        } catch (IllegalArgumentException e) {
            System.out.println("[Validation Error] Invalid category: " + rawCategory);
            return;
        }

        System.out.print("Enter zone ID (e.g. Z01 to Z10): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String zoneId = scanner.nextLine().trim().toUpperCase();

        System.out.print("Enter urgency level (1-3 Routine, 4-5 Urgent): ");
        if (!scanner.hasNextLine()) {
            return;
        }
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

            String targetQueueName;
            if (req.isUrgent()) {
                targetQueueName = "MyPriorityQueue (Urgent Binary Heap)";
            } else {
                targetQueueName = "MyQueue (Routine Circular FIFO Queue)";
            }
            System.out.println("[Submitted] Request #" + req.getRequestId()
                    + " routed to " + targetQueueName + ".");

            ArrayList<Request> dupes = service.findDuplicateRequestsById(req.getRequestId());
            if (dupes.size() > 1) {
                System.out.println("[MyBST Notice] Duplicate key #" + req.getRequestId()
                        + " stored safely in BST node bucket (bucket size: " + dupes.size() + ").");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("[Validation Error] " + e.getMessage());
        }
    }

    private static void handleViewQueues(DispatchService service) {
        System.out.println();
        System.out.println("--- Urgent Priority Queue (MyPriorityQueue Binary Heap) ---");
        ArrayList<Request> urgent = service.getPendingUrgentRequests();
        if (urgent.isEmpty()) {
            System.out.println(" (Empty)");
        } else {
            for (int i = 0; i < urgent.size(); i++) {
                printRequestLine(i + 1, urgent.get(i));
            }
        }

        System.out.println();
        System.out.println("--- Routine Queue (MyQueue Circular FIFO) ---");
        ArrayList<Request> routine = service.getPendingRoutineRequests();
        if (routine.isEmpty()) {
            System.out.println(" (Empty)");
        } else {
            for (int i = 0; i < routine.size(); i++) {
                printRequestLine(i + 1, routine.get(i));
            }
        }
    }

    private static void handleViewRankedCrews(DispatchService service) {
        System.out.println();
        System.out.println("--- Standby Crews Ranked by Readiness (CrewRanker + Comparator) ---");
        ArrayList<Crew> ranked = service.getRankedCrews();
        if (ranked.isEmpty()) {
            System.out.println("No crews registered.");
            return;
        }
        for (int i = 0; i < ranked.size(); i++) {
            Crew c = ranked.get(i);
            System.out.println(" #" + (i + 1) + " [" + c.getCrewId() + "] " + c.getName()
                    + " | Specialty: " + c.getSpecialty()
                    + " | Zone: " + c.getCurrentZoneId()
                    + " | Available: " + c.isAvailable()
                    + " | Workload: " + c.getActiveWorkload());
        }
    }

    private static void handleDispatchNext(DispatchService service) {
        System.out.println();
        System.out.println("--- Greedy Crew Dispatch ---");
        Request dispatched = service.dispatchNext();
        if (dispatched == null) {
            System.out.println("No queued request could be matched with an available crew right now.");
            return;
        }

        Crew crew = service.findCrewById(dispatched.getAssignedCrewId());
        System.out.println("[Dispatched] Request #" + dispatched.getRequestId()
                + " (Urgency " + dispatched.getUrgencyLevel() + ", " + dispatched.getCategory()
                + ", Zone " + dispatched.getZoneId() + ") -> Crew " + crew.getCrewId()
                + " (" + crew.getName() + ")");
        System.out.println("Updated Crew State -> Zone: " + crew.getCurrentZoneId()
                + " | Active Workload: " + crew.getActiveWorkload()
                + " | Available: " + crew.isAvailable());

        ArrayList<String> route = service.planCrewRoute(crew.getCrewId());
        int routeKm = GreedyDispatcher.calculateRouteDistance(route, service.getZoneGraph());
        System.out.println("Crew Active Multi-Stop Route: " + route + " (total " + routeKm + " km)");
    }

    private static void handleSearchById(DispatchService service, Scanner scanner) {
        System.out.println();
        System.out.print("Enter Request ID to search: ");
        if (!scanner.hasNextLine()) {
            return;
        }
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

        System.out.println("--- Lookup Results for Request #" + requestId + " ---");
        System.out.println(" MyBST Search:               " + formatSearchHit(bstHit));
        System.out.println(" Sequential Search:          " + formatSearchHit(seqHit));
        System.out.println(" Iterative Binary Search:    " + formatSearchHit(binIterHit));
        System.out.println(" Recursive Binary Search:    " + formatSearchHit(binRecHit));

        if (dupes.size() > 1) {
            System.out.println(" MyBST Duplicate Bucket (" + dupes.size() + " entries with ID #" + requestId + "):");
            for (int i = 0; i < dupes.size(); i++) {
                printRequestLine(i + 1, dupes.get(i));
            }
        }
        if (bstHit != null) {
            printStatusHistory(bstHit);
        }
    }

    private static void handleUpdateStatus(DispatchService service, Scanner scanner) {
        System.out.println();
        System.out.print("Enter Request ID to update: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String rawId = scanner.nextLine().trim();
        int requestId;
        try {
            requestId = Integer.parseInt(rawId);
        } catch (NumberFormatException e) {
            System.out.println("[Validation Error] Request ID must be an integer.");
            return;
        }

        System.out.print("Enter new Status (QUEUED, ASSIGNED, IN_PROGRESS, RESOLVED, CANCELLED): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String rawStatus = scanner.nextLine().trim().toUpperCase();
        Status newStatus;
        try {
            newStatus = Status.valueOf(rawStatus);
        } catch (IllegalArgumentException e) {
            System.out.println("[Validation Error] Invalid status: " + rawStatus);
            return;
        }

        System.out.print("Enter status note: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String note = scanner.nextLine().trim();
        if (note.isEmpty()) {
            note = "Status updated via console";
        }

        try {
            Request updated = service.updateRequestStatus(requestId, newStatus, note);
            System.out.println("[Updated] Request #" + updated.getRequestId()
                    + " is now " + updated.getStatus() + ".");
            printStatusHistory(updated);
        } catch (IllegalArgumentException e) {
            System.out.println("[Validation Error] " + e.getMessage());
        }
    }

    private static void handleServiceReportAndSorts(DispatchService service, Scanner scanner) {
        System.out.println();
        System.out.println("--- Service Report & 5-Algorithm Sort Comparison ---");
        System.out.println(" (1) Sort by Priority (Urgency high-to-low, then earliest timestamp)");
        System.out.println(" (2) Sort by Request ID (Ascending)");
        System.out.print("Choose sort order (press Enter for 1): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        // Guard sort menu input so only empty Enter, 1, or 2 is accepted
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

        ArrayList<SortResult<Request>> results;
        if (sortChoice == 2) {
            results = service.compareAllSortsById();
        } else {
            results = service.compareAllSortsByPriority();
        }

        System.out.println();
        System.out.println("Comparison across 5 identical array copies ("
                + service.getAllRequests().size() + " requests):");
        for (int i = 0; i < results.size(); i++) {
            SortResult<Request> r = results.get(i);
            System.out.println(" - " + padRight(r.algorithmName, 16)
                    + " | Time: " + r.elapsedNanos + " ns"
                    + " | Sorted Verified: " + r.sortedCorrectly);
        }

        if (!results.isEmpty()) {
            Request[] sortedReport = results.get(results.size() - 1).sortedArray;
            System.out.println();
            System.out.println("--- Sorted Service Report ---");
            for (int i = 0; i < sortedReport.length; i++) {
                printRequestLine(i + 1, sortedReport[i]);
            }
        }
    }

    private static void handleUndo(DispatchService service) {
        System.out.println();
        try {
            UndoAction undone = service.undoLastAction();
            System.out.println("[Undo Complete] Reverted " + undone.getActionType()
                    + " on Request #" + undone.getRequestId()
                    + " (remaining undo stack size: " + service.getUndoStackSize() + ").");
            Request current = service.findRequestByIdBst(undone.getRequestId());
            if (current != null) {
                printStatusHistory(current);
            }
        } catch (IllegalStateException e) {
            System.out.println("[Undo Notice] " + e.getMessage());
        }
    }

    private static void handleRunBenchmarks() {
        System.out.println();
        System.out.println("--- Running Benchmarks (N = 100 / 1,000 / 10,000) ---");
        BenchmarkRunner.runAllBenchmarks();
    }

    private static void printRequestLine(int position, Request r) {
        String crewLabel = "Unassigned";
        if (r.getAssignedCrewId() != null) {
            crewLabel = r.getAssignedCrewId();
        }
        System.out.println(" " + position + ". [#" + r.getRequestId() + "] "
                + "Urgency " + r.getUrgencyLevel()
                + " | " + r.getCategory()
                + " | Zone " + r.getZoneId()
                + " | Status: " + r.getStatus()
                + " | Crew: " + crewLabel
                + " | " + r.getDescription());
    }

    private static void printStatusHistory(Request r) {
        MyLinkedList<StatusRecord> history = r.getStatusHistory();
        System.out.println(" Status History (MyLinkedList, " + history.size() + " entries):");
        for (int i = 0; i < history.size(); i++) {
            StatusRecord rec = history.get(i);
            System.out.println("   [" + (i + 1) + "] " + rec.getStatus()
                    + " @ " + rec.getTimestamp() + " - " + rec.getNote());
        }
    }

    private static String formatSearchHit(Request hit) {
        if (hit == null) {
            return "NOT FOUND";
        }
        return "FOUND [#" + hit.getRequestId() + " | " + hit.getCategory()
                + " | Zone " + hit.getZoneId() + " | Status " + hit.getStatus() + "]";
    }

    private static String padRight(String text, int width) {
        StringBuilder sb = new StringBuilder(text);
        while (sb.length() < width) {
            sb.append(' ');
        }
        return sb.toString();
    }
}
