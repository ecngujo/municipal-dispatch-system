package model;

import java.util.Objects;
import structures.MyLinkedList;

/**
 * Represents a citizen service request with urgency classification and custom linked-list status history.
 */
public class Request {
    private final int requestId;
    private final String description;
    private final ServiceCategory category;
    private final String zoneId;
    private int urgencyLevel;
    private Status status;
    private final long createdAt;
    private String assignedCrewId;
    private final MyLinkedList<StatusRecord> statusHistory;

    public Request(int requestId, String description, ServiceCategory category,
                   String zoneId, int urgencyLevel, long createdAt) {
        if (requestId < 0) {
            throw new IllegalArgumentException("requestId must be non-negative.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("description must not be blank.");
        }
        if (category == null) {
            throw new IllegalArgumentException("category must not be null.");
        }
        if (zoneId == null || zoneId.trim().isEmpty()) {
            throw new IllegalArgumentException("zoneId must not be blank.");
        }
        if (urgencyLevel < 1 || urgencyLevel > 5) {
            throw new IllegalArgumentException("urgencyLevel must be between 1 and 5.");
        }
        if (createdAt < 0) {
            throw new IllegalArgumentException("createdAt must be non-negative.");
        }

        this.requestId = requestId;
        this.description = description.trim();
        this.category = category;
        this.zoneId = zoneId.trim();
        this.urgencyLevel = urgencyLevel;
        this.status = Status.SUBMITTED;
        this.createdAt = createdAt;
        this.assignedCrewId = null;
        this.statusHistory = new MyLinkedList<StatusRecord>();
        this.statusHistory.addLast(new StatusRecord(Status.SUBMITTED, createdAt, "Request submitted"));
    }

    public int getRequestId() {
        return requestId;
    }

    public String getDescription() {
        return description;
    }

    public ServiceCategory getCategory() {
        return category;
    }

    public String getZoneId() {
        return zoneId;
    }

    public int getUrgencyLevel() {
        return urgencyLevel;
    }

    public void setUrgencyLevel(int urgencyLevel) {
        if (urgencyLevel < 1 || urgencyLevel > 5) {
            throw new IllegalArgumentException("urgencyLevel must be between 1 and 5.");
        }
        this.urgencyLevel = urgencyLevel;
    }

    // Urgency 4-5 is classified as urgent (routed to the priority queue)
    public boolean isUrgent() {
        return urgencyLevel >= 4;
    }

    // Urgency 1-3 is classified as routine (routed to the FIFO queue)
    public boolean isRoutine() {
        return urgencyLevel <= 3;
    }

    public Status getStatus() {
        return status;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public String getAssignedCrewId() {
        return assignedCrewId;
    }

    public void setAssignedCrewId(String assignedCrewId) {
        if (assignedCrewId == null) {
            this.assignedCrewId = null;
            return;
        }
        if (assignedCrewId.trim().isEmpty()) {
            throw new IllegalArgumentException("assignedCrewId must not be blank.");
        }
        this.assignedCrewId = assignedCrewId.trim();
    }

    public MyLinkedList<StatusRecord> getStatusHistory() {
        return statusHistory;
    }

    public void updateStatus(Status newStatus, long timestamp, String note) {
        if (newStatus == null) {
            throw new IllegalArgumentException("newStatus must not be null.");
        }
        StatusRecord record = new StatusRecord(newStatus, timestamp, note);
        this.status = newStatus;
        this.statusHistory.addLast(record);
    }

    public void updateStatus(Status newStatus, long timestamp) {
        if (newStatus == null) {
            throw new IllegalArgumentException("newStatus must not be null.");
        }
        updateStatus(newStatus, timestamp, "Status changed to " + newStatus);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Request)) {
            return false;
        }
        Request request = (Request) o;
        return requestId == request.requestId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(requestId);
    }

    @Override
    public String toString() {
        return "Request{"
                + "requestId=" + requestId
                + ", description='" + description + '\''
                + ", category=" + category
                + ", zoneId='" + zoneId + '\''
                + ", urgencyLevel=" + urgencyLevel
                + ", status=" + status
                + ", createdAt=" + createdAt
                + ", assignedCrewId='" + assignedCrewId + '\''
                + ", historySize=" + statusHistory.size()
                + '}';
    }
}
