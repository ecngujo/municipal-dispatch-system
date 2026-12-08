package service;

import algorithms.CrewRanker;
import algorithms.Graph;
import algorithms.GreedyDispatcher;
import algorithms.Searchers;
import algorithms.SortResult;
import algorithms.Sorters;
import java.util.ArrayList;
import model.Crew;
import model.Request;
import model.ServiceCategory;
import model.Status;
import model.Zone;
import structures.MyBST;
import structures.MyPriorityQueue;
import structures.MyQueue;
import structures.MyStack;
import structures.RequestPriorityComparator;

public class DispatchService {
    public static final int MAX_CREW_WORKLOAD = 3;

    private final ArrayList<Zone> zones;
    private final Graph zoneGraph;
    private final ArrayList<Crew> crews;
    private final MyPriorityQueue<Request> urgentQueue;
    private final MyQueue<Request> routineQueue;
    private final MyBST requestBst;
    private final ArrayList<Request> allRequests;
    private final MyStack<UndoAction> undoStack;
    private int nextAutoRequestId;
    private long logicalClock;

    public DispatchService() {
        this.zones = new ArrayList<Zone>();
        this.zoneGraph = new Graph(false);
        this.crews = new ArrayList<Crew>();
        this.urgentQueue = new MyPriorityQueue<Request>(new RequestPriorityComparator());
        this.routineQueue = new MyQueue<Request>();
        this.requestBst = new MyBST();
        this.allRequests = new ArrayList<Request>();
        this.undoStack = new MyStack<UndoAction>();
        this.nextAutoRequestId = 1001;
        this.logicalClock = 1702000000L;
    }

    public void addZone(Zone zone) {
        if (zone == null) {
            throw new IllegalArgumentException("Zone must not be null.");
        }
        if (zoneGraph.containsZone(zone.getZoneId())) {
            throw new IllegalArgumentException("Duplicate zoneId: " + zone.getZoneId());
        }
        zones.add(zone);
        zoneGraph.addZone(zone.getZoneId());
    }

    public void addRoute(String fromZoneId, String toZoneId, int distanceKm) {
        zoneGraph.addRoute(fromZoneId, toZoneId, distanceKm);
    }

    public void addCrew(Crew crew) {
        if (crew == null) {
            throw new IllegalArgumentException("Crew must not be null.");
        }
        if (!zoneGraph.containsZone(crew.getCurrentZoneId())) {
            throw new IllegalArgumentException("Unknown crew zone: " + crew.getCurrentZoneId());
        }
        if (findCrewById(crew.getCrewId()) != null) {
            throw new IllegalArgumentException("Duplicate crewId: " + crew.getCrewId());
        }
        crews.add(crew);
    }

    public Crew findCrewById(String crewId) {
        if (crewId == null) {
            return null;
        }
        String trimmed = crewId.trim();
        for (int i = 0; i < crews.size(); i++) {
            Crew crew = crews.get(i);
            if (crew.getCrewId().equals(trimmed)) {
                return crew;
            }
        }
        return null;
    }

    public Request createAndSubmitRequest(
            String description,
            ServiceCategory category,
            String zoneId,
            int urgencyLevel) {
        int assignedId = nextAutoRequestId;
        long timestamp = nextTimestamp();
        Request request = new Request(assignedId, description, category, zoneId, urgencyLevel, timestamp);
        submitRequest(request);
        return request;
    }

    public void submitRequest(Request request) {
        if (request == null) {
            throw new IllegalArgumentException("Request must not be null.");
        }
        if (!zoneGraph.containsZone(request.getZoneId())) {
            throw new IllegalArgumentException("Unknown request zone: " + request.getZoneId());
        }
        if (request.getCreatedAt() >= logicalClock) {
            logicalClock = request.getCreatedAt() + 1;
        }
        if (request.getRequestId() >= nextAutoRequestId) {
            nextAutoRequestId = request.getRequestId() + 1;
        }

        request.updateStatus(Status.QUEUED, nextTimestamp(), "Queued for dispatch");
        requestBst.insert(request);
        allRequests.add(request);
        enqueueByUrgency(request);
        undoStack.push(UndoAction.forSubmit(request));
    }

    public Request dispatchNext() {
        // Urgent requests in MyPriorityQueue always take precedence over routine MyQueue
        Request dispatchedUrgent = tryDispatchFromUrgentHeap();
        if (dispatchedUrgent != null) {
            return dispatchedUrgent;
        }
        return tryDispatchFromRoutineQueue();
    }

    private Request tryDispatchFromUrgentHeap() {
        // Keep track of skipped urgent requests and put them back after finding a match
        ArrayList<Request> skipped = new ArrayList<Request>();
        Request assignedRequest = null;

        while (!urgentQueue.isEmpty()) {
            Request candidate = urgentQueue.extractTop();
            Crew bestCrew = GreedyDispatcher.selectBestCrew(candidate, crews, zoneGraph);
            if (bestCrew != null) {
                applyDispatch(candidate, bestCrew);
                assignedRequest = candidate;
                break;
            }
            skipped.add(candidate);
        }

        for (int i = 0; i < skipped.size(); i++) {
            urgentQueue.insert(skipped.get(i));
        }
        return assignedRequest;
    }

    private Request tryDispatchFromRoutineQueue() {
        // Check every routine item once and re-enqueue skipped ones to keep FIFO order
        int count = routineQueue.size();
        Request assignedRequest = null;

        for (int i = 0; i < count; i++) {
            Request candidate = routineQueue.dequeue();
            if (assignedRequest == null) {
                Crew bestCrew = GreedyDispatcher.selectBestCrew(candidate, crews, zoneGraph);
                if (bestCrew != null) {
                    applyDispatch(candidate, bestCrew);
                    assignedRequest = candidate;
                    continue;
                }
            }
            routineQueue.enqueue(candidate);
        }
        return assignedRequest;
    }

    private void applyDispatch(Request request, Crew crew) {
        // Save undo snapshot before changing crew workload or zone
        Status prevStatus = request.getStatus();
        UndoAction undo = UndoAction.forDispatch(request, prevStatus, crew);
        int travelKm = zoneGraph.shortestDistance(crew.getCurrentZoneId(), request.getZoneId());

        int newWorkload = crew.getActiveWorkload() + 1;
        crew.setActiveWorkload(newWorkload);
        crew.setCurrentZoneId(request.getZoneId());
        if (newWorkload >= MAX_CREW_WORKLOAD) {
            crew.setAvailable(false);
        }

        request.setAssignedCrewId(crew.getCrewId());
        request.updateStatus(
                Status.ASSIGNED,
                nextTimestamp(),
                "Assigned to crew " + crew.getCrewId() + " (travel " + travelKm + " km)");
        undoStack.push(undo);
    }

    public Request updateRequestStatus(int requestId, Status newStatus, String note) {
        if (newStatus == null) {
            throw new IllegalArgumentException("newStatus must not be null.");
        }
        if (note == null || note.trim().isEmpty()) {
            throw new IllegalArgumentException("note must not be blank.");
        }
        Request target = requestBst.search(requestId);
        if (target == null) {
            throw new IllegalArgumentException("Request ID not found: " + requestId);
        }

        Status prevStatus = target.getStatus();
        Crew assignedCrew = null;
        if (target.getAssignedCrewId() != null) {
            assignedCrew = findCrewById(target.getAssignedCrewId());
        }

        boolean wasInQueue = isCurrentlyInQueues(target);
        UndoAction undo = UndoAction.forStatusChange(target, prevStatus, assignedCrew, wasInQueue);

        if (wasInQueue && newStatus != Status.QUEUED) {
            removeFromQueues(target);
        }

        // Free one workload slot when an active request is resolved or cancelled
        boolean wasActiveAssignment = (prevStatus == Status.ASSIGNED || prevStatus == Status.IN_PROGRESS);
        boolean becomesFinished = (newStatus == Status.RESOLVED || newStatus == Status.CANCELLED);
        if (wasActiveAssignment && becomesFinished && assignedCrew != null) {
            int reducedLoad = assignedCrew.getActiveWorkload() - 1;
            if (reducedLoad < 0) {
                reducedLoad = 0;
            }
            assignedCrew.setActiveWorkload(reducedLoad);
            if (reducedLoad < MAX_CREW_WORKLOAD) {
                assignedCrew.setAvailable(true);
            }
        }

        target.updateStatus(newStatus, nextTimestamp(), note.trim());
        undoStack.push(undo);
        return target;
    }

    public UndoAction undoLastAction() {
        if (undoStack.isEmpty()) {
            throw new IllegalStateException("No actions to undo.");
        }

        // Pop last action from MyStack and restore the saved request and crew state
        UndoAction action = undoStack.pop();
        String type = action.getActionType();
        Request target = action.getTargetRequest();

        if (UndoAction.SUBMIT.equals(type)) {
            removeFromQueues(target);
            requestBst.delete(action.getRequestId());
            removeExactRequest(allRequests, target);
            target.updateStatus(Status.CANCELLED, nextTimestamp(), "Undo submission reverted");
        } else if (UndoAction.DISPATCH.equals(type)) {
            Crew crew = findCrewById(action.getCrewId());
            if (crew != null) {
                crew.setCurrentZoneId(action.getPreviousCrewZoneId());
                crew.setActiveWorkload(action.getPreviousCrewWorkload());
                crew.setAvailable(action.isPreviousCrewAvailable());
            }
            target.setAssignedCrewId(action.getPreviousAssignedCrewId());
            target.updateStatus(
                    action.getPreviousStatus(),
                    nextTimestamp(),
                    "Undo dispatch restored to " + action.getPreviousStatus());
            if (!isCurrentlyInQueues(target)) {
                enqueueByUrgency(target);
            }
        } else if (UndoAction.STATUS_CHANGE.equals(type)) {
            if (action.getCrewId() != null) {
                Crew crew = findCrewById(action.getCrewId());
                if (crew != null) {
                    crew.setCurrentZoneId(action.getPreviousCrewZoneId());
                    crew.setActiveWorkload(action.getPreviousCrewWorkload());
                    crew.setAvailable(action.isPreviousCrewAvailable());
                }
            }
            target.setAssignedCrewId(action.getPreviousAssignedCrewId());
            target.updateStatus(
                    action.getPreviousStatus(),
                    nextTimestamp(),
                    "Undo status restored to " + action.getPreviousStatus());
            if (action.wasQueuedBeforeChange() && !isCurrentlyInQueues(target)) {
                enqueueByUrgency(target);
            }
        }
        return action;
    }

    public void clearUndoHistory() {
        while (!undoStack.isEmpty()) {
            undoStack.pop();
        }
    }

    public Request findRequestByIdBst(int requestId) {
        return requestBst.search(requestId);
    }

    public ArrayList<Request> findDuplicateRequestsById(int requestId) {
        return requestBst.getDuplicates(requestId);
    }

    public Request searchByIdSequential(int requestId) {
        if (requestId < 0 || allRequests.isEmpty()) {
            return null;
        }
        Request[] array = toRequestArray(allRequests);
        Request probe = makeProbeRequest(requestId);
        int idx = Searchers.sequentialSearch(array, probe, new RequestIdComparator());
        if (idx < 0) {
            return null;
        }
        return array[idx];
    }

    public Request searchByIdBinaryIterative(int requestId) {
        if (requestId < 0 || requestBst.isEmpty()) {
            return null;
        }
        // Export sorted list from MyBST first because binary search requires sorted input
        Request[] sorted = toRequestArray(requestBst.inOrder());
        Request probe = makeProbeRequest(requestId);
        int idx = Searchers.binarySearchIterative(sorted, probe, new RequestIdComparator());
        if (idx < 0) {
            return null;
        }
        return sorted[idx];
    }

    public Request searchByIdBinaryRecursive(int requestId) {
        if (requestId < 0 || requestBst.isEmpty()) {
            return null;
        }
        Request[] sorted = toRequestArray(requestBst.inOrder());
        Request probe = makeProbeRequest(requestId);
        int idx = Searchers.binarySearchRecursive(sorted, probe, new RequestIdComparator());
        if (idx < 0) {
            return null;
        }
        return sorted[idx];
    }

    public ArrayList<SortResult<Request>> compareAllSortsByPriority() {
        Request[] snapshot = toRequestArray(allRequests);
        return Sorters.compareAll(snapshot, new RequestPriorityComparator());
    }

    public ArrayList<SortResult<Request>> compareAllSortsById() {
        Request[] snapshot = toRequestArray(allRequests);
        return Sorters.compareAll(snapshot, new RequestIdComparator());
    }

    public ArrayList<Crew> getRankedCrews() {
        return CrewRanker.rankCrews(crews);
    }

    public ArrayList<String> bfsZones(String startZoneId) {
        return zoneGraph.bfs(startZoneId);
    }

    public ArrayList<String> dfsZones(String startZoneId) {
        return zoneGraph.dfs(startZoneId);
    }

    public ArrayList<String> planCrewRoute(String crewId) {
        Crew crew = findCrewById(crewId);
        if (crew == null) {
            throw new IllegalArgumentException("Unknown crewId: " + crewId);
        }
        ArrayList<Request> assigned = getAssignedRequestsForCrew(crew.getCrewId());
        return GreedyDispatcher.buildRequestRoute(crew.getCurrentZoneId(), assigned, zoneGraph);
    }

    public ArrayList<Request> getAssignedRequestsForCrew(String crewId) {
        ArrayList<Request> assigned = new ArrayList<Request>();
        if (crewId == null) {
            return assigned;
        }
        String trimmed = crewId.trim();
        for (int i = 0; i < allRequests.size(); i++) {
            Request req = allRequests.get(i);
            Status st = req.getStatus();
            if (trimmed.equals(req.getAssignedCrewId())
                    && (st == Status.ASSIGNED || st == Status.IN_PROGRESS)) {
                assigned.add(req);
            }
        }
        return assigned;
    }

    public ArrayList<Request> getPendingUrgentRequests() {
        // Drain and re-insert items so the urgent heap stays unchanged after viewing
        ArrayList<Request> ordered = new ArrayList<Request>();
        while (!urgentQueue.isEmpty()) {
            ordered.add(urgentQueue.extractTop());
        }
        for (int i = 0; i < ordered.size(); i++) {
            urgentQueue.insert(ordered.get(i));
        }
        return ordered;
    }

    public ArrayList<Request> getPendingRoutineRequests() {
        ArrayList<Request> ordered = new ArrayList<Request>();
        // Dequeue and re-enqueue each routine item once to preview FIFO order without changing the queue
        int count = routineQueue.size();
        for (int i = 0; i < count; i++) {
            Request item = routineQueue.dequeue();
            ordered.add(item);
            routineQueue.enqueue(item);
        }
        return ordered;
    }

    public ArrayList<Zone> getZones() {
        return new ArrayList<Zone>(zones);
    }

    public Graph getZoneGraph() {
        return zoneGraph;
    }

    public ArrayList<Crew> getCrews() {
        return new ArrayList<Crew>(crews);
    }

    public ArrayList<Request> getAllRequests() {
        return new ArrayList<Request>(allRequests);
    }

    public ArrayList<Request> getRequestsInOrderById() {
        return requestBst.inOrder();
    }

    public int getUrgentQueueSize() {
        return urgentQueue.size();
    }

    public int getRoutineQueueSize() {
        return routineQueue.size();
    }

    public int getBstSize() {
        return requestBst.size();
    }

    public int getUndoStackSize() {
        return undoStack.size();
    }

    public int getNextAutoRequestId() {
        return nextAutoRequestId;
    }

    private void enqueueByUrgency(Request request) {
        if (request.isUrgent()) {
            urgentQueue.insert(request);
        } else {
            routineQueue.enqueue(request);
        }
    }

    private boolean isCurrentlyInQueues(Request target) {
        ArrayList<Request> urgent = getPendingUrgentRequests();
        for (int i = 0; i < urgent.size(); i++) {
            if (urgent.get(i) == target) {
                return true;
            }
        }
        ArrayList<Request> routine = getPendingRoutineRequests();
        for (int i = 0; i < routine.size(); i++) {
            if (routine.get(i) == target) {
                return true;
            }
        }
        return false;
    }

    private void removeFromQueues(Request target) {
        ArrayList<Request> keptUrgent = new ArrayList<Request>();
        while (!urgentQueue.isEmpty()) {
            Request item = urgentQueue.extractTop();
            if (item != target) {
                keptUrgent.add(item);
            }
        }
        for (int i = 0; i < keptUrgent.size(); i++) {
            urgentQueue.insert(keptUrgent.get(i));
        }

        int routineCount = routineQueue.size();
        for (int i = 0; i < routineCount; i++) {
            Request item = routineQueue.dequeue();
            if (item != target) {
                routineQueue.enqueue(item);
            }
        }
    }

    private void removeExactRequest(ArrayList<Request> list, Request target) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == target) {
                list.remove(i);
                return;
            }
        }
    }

    private Request[] toRequestArray(ArrayList<Request> list) {
        Request[] array = new Request[list.size()];
        for (int i = 0; i < list.size(); i++) {
            array[i] = list.get(i);
        }
        return array;
    }

    private Request makeProbeRequest(int requestId) {
        return new Request(requestId, "SearchProbe", ServiceCategory.WATER, "Z01", 1, 0L);
    }

    private long nextTimestamp() {
        long current = logicalClock;
        logicalClock++;
        return current;
    }
}
