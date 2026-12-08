package tests;

import algorithms.SortResult;
import java.util.ArrayList;
import model.Crew;
import model.Request;
import model.ServiceCategory;
import model.Status;
import model.Zone;
import service.DispatchService;
import service.SampleDataLoader;
import service.UndoAction;

public class DispatchServiceTest {

    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== DispatchServiceTest ===");

        runNormalTests();
        runBoundaryTests();
        runInvalidInputTests();

        System.out.println("----------------------------------------");
        System.out.println("DispatchServiceTest Summary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runNormalTests() {
        System.out.println("----- NORMAL TESTS -----");

        DispatchService csvService = new DispatchService();
        SampleDataLoader.loadAllIntoService("sample-data", csvService);
        check(csvService.getZones().size() == 10
                && csvService.getCrews().size() == 8
                && csvService.getBstSize() == 20
                && (csvService.getUrgentQueueSize() + csvService.getRoutineQueueSize()) == 20,
                "Load CSV sample datasets (expects 10 zones, 8 crews, 20 queued requests)");

        DispatchService service = buildMiniService();
        Request routineRoad = new Request(101, "Minor curb repair", ServiceCategory.ROAD, "Z02", 2, 100L);
        Request urgentWater = new Request(102, "Main pipe rupture", ServiceCategory.WATER, "Z03", 5, 200L);
        Request urgentRoad = new Request(103, "Bridge joint crack", ServiceCategory.ROAD, "Z01", 4, 150L);

        service.submitRequest(routineRoad);
        service.submitRequest(urgentWater);
        service.submitRequest(urgentRoad);

        check(service.getUrgentQueueSize() == 2
                && service.getRoutineQueueSize() == 1
                && service.getBstSize() == 3,
                "Route requests by urgency (expects 2 urgent, 1 routine, 3 in MyBST)");

        // Urgent request 102 (urgency 5) must dispatch before 103 (urgency 4) and 101 (routine)
        Request firstDispatched = service.dispatchNext();
        Crew waterCrew = service.findCrewById("CW1");
        check(firstDispatched != null
                && firstDispatched.getRequestId() == 102
                && firstDispatched.getStatus() == Status.ASSIGNED
                && "CW1".equals(firstDispatched.getAssignedCrewId())
                && waterCrew.getActiveWorkload() == 1
                && "Z03".equals(waterCrew.getCurrentZoneId()),
                "Dispatch urgent 5 ahead of routine (expects Req 102 assigned to nearest CW1)");

        Request secondDispatched = service.dispatchNext();
        Request thirdDispatched = service.dispatchNext();
        check(secondDispatched != null && secondDispatched.getRequestId() == 103
                && thirdDispatched != null && thirdDispatched.getRequestId() == 101
                && service.getUrgentQueueSize() == 0
                && service.getRoutineQueueSize() == 0,
                "Dispatch remaining urgent then routine (expects IDs 103 then 101)");

        ArrayList<String> crewRoute = service.planCrewRoute("CR1");
        check(!crewRoute.isEmpty(),
                "Plan multi-stop route for road crew CR1 (expects non-empty zone route)");

        // Verify BST lookup and all 3 search algorithms agree
        check(service.findRequestByIdBst(102) != null
                && service.searchByIdSequential(102) != null
                && service.searchByIdBinaryIterative(102) != null
                && service.searchByIdBinaryRecursive(102) != null,
                "Lookup Req 102 via BST and 3 searches (expects found across all 4)");

        // Verify all 5 sorting algorithms on identical copies
        ArrayList<SortResult<Request>> sortResults = service.compareAllSortsByPriority();
        boolean allFiveSorted = (sortResults.size() == 5);
        for (int i = 0; i < sortResults.size(); i++) {
            if (!sortResults.get(i).sortedCorrectly) {
                allFiveSorted = false;
            }
        }
        check(allFiveSorted,
                "Compare all 5 sorts on active requests (expects 5 results all sortedCorrectly true)");

        // Status transitions recorded in MyLinkedList and crew workload released on RESOLVED
        service.updateRequestStatus(102, Status.IN_PROGRESS, "Crew excavating pipe");
        service.updateRequestStatus(102, Status.RESOLVED, "Pipe clamp installed");
        check(urgentWater.getStatus() == Status.RESOLVED
                && urgentWater.getStatusHistory().size() == 5
                && waterCrew.getActiveWorkload() == 0,
                "Resolve Req 102 updates MyLinkedList and frees crew (expects history 5, workload 0)");

        // Stack Undo 1: Undo RESOLVED back to IN_PROGRESS (restores CW1 workload to 1)
        UndoAction undoResolve = service.undoLastAction();
        check(UndoAction.STATUS_CHANGE.equals(undoResolve.getActionType())
                && urgentWater.getStatus() == Status.IN_PROGRESS
                && waterCrew.getActiveWorkload() == 1,
                "Undo RESOLVED status change (expects IN_PROGRESS and CW1 workload restored to 1)");

        // Undo IN_PROGRESS back to ASSIGNED
        service.undoLastAction();

        // Undo Routine 101 DISPATCH specifically returns it to routineQueue (not urgentQueue)
        Crew roadCrew = service.findCrewById("CR1");
        UndoAction undoRoutineDispatch = service.undoLastAction();
        check(UndoAction.DISPATCH.equals(undoRoutineDispatch.getActionType())
                && routineRoad.getStatus() == Status.QUEUED
                && routineRoad.getAssignedCrewId() == null
                && roadCrew.getActiveWorkload() == 1
                && service.getRoutineQueueSize() == 1
                && service.getUrgentQueueSize() == 0,
                "Undo routine DISPATCH puts Req 101 back into routineQueue only (expects 0 urgent, 1 routine)");

        // Undo Urgent 103 DISPATCH and Urgent 102 DISPATCH
        service.undoLastAction();
        UndoAction undoWaterDispatch = service.undoLastAction();
        check(UndoAction.DISPATCH.equals(undoWaterDispatch.getActionType())
                && urgentWater.getStatus() == Status.QUEUED
                && urgentWater.getAssignedCrewId() == null
                && waterCrew.getActiveWorkload() == 0
                && "Z02".equals(waterCrew.getCurrentZoneId())
                && service.getUrgentQueueSize() == 2
                && service.getRoutineQueueSize() == 1,
                "Undo urgent DISPATCH restores crew zone/workload and re-queues requests (expects 2 urgent, 1 routine)");

        // Undo SUBMIT of Req 103 removes it from BST and urgent queue
        UndoAction undoSubmit = service.undoLastAction();
        check(UndoAction.SUBMIT.equals(undoSubmit.getActionType())
                && service.findRequestByIdBst(103) == null
                && service.getUrgentQueueSize() == 1,
                "Undo SUBMIT removes Req 103 from MyBST and heap (expects search null, urgent size 1)");
    }

    private static void runBoundaryTests() {
        System.out.println("----- BOUNDARY TESTS -----");

        DispatchService emptyService = buildMiniService();
        check(emptyService.dispatchNext() == null,
                "dispatchNext on empty queues (expects null)");

        // Top urgent request has no matching PARKS crew, so next WATER request should still dispatch
        Request unassignableParks = new Request(501, "Tree trim", ServiceCategory.PARKS, "Z01", 5, 10L);
        Request assignableWater = new Request(502, "Valve check", ServiceCategory.WATER, "Z02", 4, 20L);
        emptyService.submitRequest(unassignableParks);
        emptyService.submitRequest(assignableWater);

        Request skippedResult = emptyService.dispatchNext();
        check(skippedResult != null
                && skippedResult.getRequestId() == 502
                && emptyService.getUrgentQueueSize() == 1
                && emptyService.findRequestByIdBst(501).getStatus() == Status.QUEUED,
                "Skip unmatched specialty in heap without losing it (expects 502 dispatched, 501 still queued)");

        // Undo DISPATCH when crew hits MAX_CREW_WORKLOAD restores workload, availability, zone, and urgentQueue
        DispatchService capService = new DispatchService();
        capService.addZone(new Zone("Z01", "Central", 5));
        capService.addZone(new Zone("Z02", "Harbor", 4));
        capService.addRoute("Z01", "Z02", 3);
        Crew nearCapCrew = new Crew("CE1", "Electric Alpha", ServiceCategory.ELECTRICAL, "Z01", true,
                DispatchService.MAX_CREW_WORKLOAD - 1);
        capService.addCrew(nearCapCrew);
        capService.clearUndoHistory();

        Request urgentPower = new Request(601, "Transformer spark", ServiceCategory.ELECTRICAL, "Z02", 5, 100L);
        capService.submitRequest(urgentPower);
        Request dispatchedCap = capService.dispatchNext();
        check(dispatchedCap != null
                && dispatchedCap.getRequestId() == 601
                && nearCapCrew.getActiveWorkload() == DispatchService.MAX_CREW_WORKLOAD
                && !nearCapCrew.isAvailable()
                && "Z02".equals(nearCapCrew.getCurrentZoneId())
                && capService.getUrgentQueueSize() == 0,
                "Dispatch at MAX_CREW_WORKLOAD marks crew unavailable (expects workload 3, available false)");

        UndoAction undoCapDispatch = capService.undoLastAction();
        check(UndoAction.DISPATCH.equals(undoCapDispatch.getActionType())
                && urgentPower.getStatus() == Status.QUEUED
                && urgentPower.getAssignedCrewId() == null
                && nearCapCrew.getActiveWorkload() == DispatchService.MAX_CREW_WORKLOAD - 1
                && nearCapCrew.isAvailable()
                && "Z01".equals(nearCapCrew.getCurrentZoneId())
                && capService.getUrgentQueueSize() == 1
                && capService.getRoutineQueueSize() == 0,
                "Undo MAX_CREW_WORKLOAD DISPATCH restores crew availability, workload, zone, and urgentQueue");

        Request redispatched = capService.dispatchNext();
        check(redispatched != null
                && redispatched.getRequestId() == 601
                && "CE1".equals(redispatched.getAssignedCrewId()),
                "Re-dispatch after undo succeeds with restored crew CE1 (expects Req 601 assigned to CE1)");

        // Duplicate requestId stored safely in MyBST through DispatchService
        Request dupe501 = new Request(501, "Duplicate ID submission", ServiceCategory.WATER, "Z01", 3, 30L);
        emptyService.submitRequest(dupe501);
        check(emptyService.findDuplicateRequestsById(501).size() == 2,
                "Submit duplicate requestId 501 (expects MyBST duplicate bucket size 2)");

        // Missing and negative ID lookups return null cleanly
        check(emptyService.findRequestByIdBst(99999) == null
                && emptyService.searchByIdSequential(99999) == null
                && emptyService.searchByIdBinaryIterative(99999) == null
                && emptyService.searchByIdBinaryRecursive(-1) == null,
                "Missing and negative ID searches (expects null without crashing)");
    }

    private static void runInvalidInputTests() {
        System.out.println("----- INVALID INPUT TESTS -----");

        DispatchService service = buildMiniService();

        boolean caught = false;
        try {
            service.undoLastAction();
        } catch (IllegalStateException e) {
            caught = true;
        }
        check(caught, "Undo on empty MyStack (expects IllegalStateException)");

        caught = false;
        try {
            service.submitRequest(null);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "submitRequest(null) check (expects IllegalArgumentException)");

        caught = false;
        try {
            Request unknownZoneReq = new Request(700, "Bad zone", ServiceCategory.WATER, "Z99", 3, 100L);
            service.submitRequest(unknownZoneReq);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Submit request with unknown zone Z99 (expects IllegalArgumentException)");

        caught = false;
        try {
            service.updateRequestStatus(88888, Status.RESOLVED, "Missing ID");
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Update status for missing requestId (expects IllegalArgumentException)");

        caught = false;
        try {
            service.addZone(new Zone("Z01", "Duplicate Zone", 2));
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Add duplicate zoneId Z01 (expects IllegalArgumentException)");

        caught = false;
        try {
            service.addCrew(new Crew("CW1", "Duplicate Crew", ServiceCategory.WATER, "Z01", true, 0));
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Add duplicate crewId CW1 (expects IllegalArgumentException)");

        caught = false;
        try {
            SampleDataLoader.loadZones("sample-data/non-existent-file.csv");
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Load missing CSV file path (expects IllegalArgumentException)");
    }

    private static DispatchService buildMiniService() {
        DispatchService s = new DispatchService();
        s.addZone(new Zone("Z01", "Central", 5));
        s.addZone(new Zone("Z02", "Harbor", 4));
        s.addZone(new Zone("Z03", "East", 3));
        s.addRoute("Z01", "Z02", 4);
        s.addRoute("Z02", "Z03", 3);
        s.addRoute("Z01", "Z03", 10);

        s.addCrew(new Crew("CW1", "Water Near", ServiceCategory.WATER, "Z02", true, 0));
        s.addCrew(new Crew("CW2", "Water Far", ServiceCategory.WATER, "Z01", true, 1));
        s.addCrew(new Crew("CR1", "Road Alpha", ServiceCategory.ROAD, "Z01", true, 0));
        s.clearUndoHistory();
        return s;
    }

    private static void check(boolean condition, String description) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + description);
        } else {
            failed++;
            System.out.println("[FAIL] " + description);
        }
    }
}