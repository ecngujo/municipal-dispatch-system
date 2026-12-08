package service;

import model.Crew;
import model.Request;
import model.Status;

public class UndoAction {
    public static final String SUBMIT = "SUBMIT";
    public static final String DISPATCH = "DISPATCH";
    public static final String STATUS_CHANGE = "STATUS_CHANGE";

    private final String actionType;
    private final int requestId;
    private final Request targetRequest;
    private final String crewId;
    private final Status previousStatus;
    private final String previousAssignedCrewId;
    private final String previousCrewZoneId;
    private final int previousCrewWorkload;
    private final boolean previousCrewAvailable;
    private final boolean wasQueuedBeforeChange;

    public UndoAction(
            String actionType,
            int requestId,
            Request targetRequest,
            String crewId,
            Status previousStatus,
            String previousAssignedCrewId,
            String previousCrewZoneId,
            int previousCrewWorkload,
            boolean previousCrewAvailable,
            boolean wasQueuedBeforeChange) {
        if (actionType == null || actionType.trim().isEmpty()) {
            throw new IllegalArgumentException("actionType must not be blank.");
        }
        if (requestId < 0) {
            throw new IllegalArgumentException("requestId must be non-negative.");
        }
        if (targetRequest == null) {
            throw new IllegalArgumentException("targetRequest must not be null.");
        }
        this.actionType = actionType.trim();
        this.requestId = requestId;
        this.targetRequest = targetRequest;
        this.crewId = crewId;
        this.previousStatus = previousStatus;
        this.previousAssignedCrewId = previousAssignedCrewId;
        this.previousCrewZoneId = previousCrewZoneId;
        this.previousCrewWorkload = previousCrewWorkload;
        this.previousCrewAvailable = previousCrewAvailable;
        this.wasQueuedBeforeChange = wasQueuedBeforeChange;
    }

    public static UndoAction forSubmit(Request request) {
        return new UndoAction(
                SUBMIT,
                request.getRequestId(),
                request,
                null,
                Status.SUBMITTED,
                null,
                null,
                0,
                true,
                true);
    }

    // Save previous request and crew values before dispatching so undo can restore them
    public static UndoAction forDispatch(Request request, Status previousStatus, Crew crewBeforeDispatch) {
        if (crewBeforeDispatch == null) {
            throw new IllegalArgumentException("crewBeforeDispatch must not be null.");
        }
        return new UndoAction(
                DISPATCH,
                request.getRequestId(),
                request,
                crewBeforeDispatch.getCrewId(),
                previousStatus,
                request.getAssignedCrewId(),
                crewBeforeDispatch.getCurrentZoneId(),
                crewBeforeDispatch.getActiveWorkload(),
                crewBeforeDispatch.isAvailable(),
                true);
    }

    public static UndoAction forStatusChange(
            Request request,
            Status previousStatus,
            Crew crewSnapshot,
            boolean wasQueued) {
        String snapCrewId = null;
        String snapZone = null;
        int snapLoad = 0;
        boolean snapAvail = true;
        if (crewSnapshot != null) {
            snapCrewId = crewSnapshot.getCrewId();
            snapZone = crewSnapshot.getCurrentZoneId();
            snapLoad = crewSnapshot.getActiveWorkload();
            snapAvail = crewSnapshot.isAvailable();
        }
        return new UndoAction(
                STATUS_CHANGE,
                request.getRequestId(),
                request,
                snapCrewId,
                previousStatus,
                request.getAssignedCrewId(),
                snapZone,
                snapLoad,
                snapAvail,
                wasQueued);
    }

    public String getActionType() {
        return actionType;
    }

    public int getRequestId() {
        return requestId;
    }

    public Request getTargetRequest() {
        return targetRequest;
    }

    public String getCrewId() {
        return crewId;
    }

    public Status getPreviousStatus() {
        return previousStatus;
    }

    public String getPreviousAssignedCrewId() {
        return previousAssignedCrewId;
    }

    public String getPreviousCrewZoneId() {
        return previousCrewZoneId;
    }

    public int getPreviousCrewWorkload() {
        return previousCrewWorkload;
    }

    public boolean isPreviousCrewAvailable() {
        return previousCrewAvailable;
    }

    public boolean wasQueuedBeforeChange() {
        return wasQueuedBeforeChange;
    }

    public String toString() {
        return "UndoAction{"
                + "actionType='" + actionType + '\''
                + ", requestId=" + requestId
                + ", crewId='" + crewId + '\''
                + ", previousStatus=" + previousStatus
                + '}';
    }
}
