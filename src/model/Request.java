package model;

import structures.MyLinkedList;
import java.util.Objects;

public class Request {
    public static class StatusRecord {
        private final Status status;
        private final long timestampEpochMs;
        private final String note;

        public StatusRecord(Status status, long timestampEpochMs, String note) {
            if (status == null) {
                throw new IllegalArgumentException("status must not be null.");
            }
            if (timestampEpochMs < 0) {
                throw new IllegalArgumentException("timestampEpochMs must be non-negative.");
            }
            this.status = status;
            this.timestampEpochMs = timestampEpochMs;
            this.note = (note == null) ? "" : note.trim();
        }

        public Status getStatus() {
            return status;
        }

        public long getTimestampEpochMs() {
            return timestampEpochMs;
        }

        public String getNote() {
            return note;
        }

        @Override
        public String toString() {
            return "StatusRecord{" +
                    "status=" + status +
                    ", timestampEpochMs=" + timestampEpochMs +
                    ", note='" + note + '\'' +
                    '}';
        }
    }

    private final String requestId;
    private final String description;
    private final ServiceCategory category;
    private final String zoneId;
    private final int urgencyLevel;
    private Status status;
    private final long createdAtEpochMs;
    private final MyLinkedList<StatusRecord> statusHistory;

    public Request(String requestId, String description, ServiceCategory category,
                   String zoneId, int urgencyLevel, long createdAtEpochMs) {
        if (requestId == null || requestId.trim().isEmpty()) {
            throw new IllegalArgumentException("requestId must not be blank.");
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
        if (createdAtEpochMs < 0) {
            throw new IllegalArgumentException("createdAtEpochMs must be non-negative.");
        }

        this.requestId = requestId.trim();
        this.description = description.trim();
        this.category = category;
        this.zoneId = zoneId.trim();
        this.urgencyLevel = urgencyLevel;
        this.status = Status.SUBMITTED;
        this.createdAtEpochMs = createdAtEpochMs;
        this.statusHistory = new MyLinkedList<>();
        this.statusHistory.addLast(new StatusRecord(Status.SUBMITTED, createdAtEpochMs, "Request submitted"));
    }

    public String getRequestId() {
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

    public boolean isUrgent() {
        return urgencyLevel >= 4;
    }

    public boolean isRoutine() {
        return urgencyLevel <= 3;
    }

    public Status getStatus() {
        return status;
    }

    public long getCreatedAtEpochMs() {
        return createdAtEpochMs;
    }

    public MyLinkedList<StatusRecord> getStatusHistory() {
        return statusHistory;
    }

    public void