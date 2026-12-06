package model;

import java.util.Objects;

/**
 * Represents one entry in a service request's status history.
 */
public class StatusRecord {
    private final Status status;
    private final long timestamp;
    private final String note;

    public StatusRecord(Status status, long timestamp, String note) {
        if (status == null) {
            throw new IllegalArgumentException("status must not be null.");
        }
        if (timestamp < 0) {
            throw new IllegalArgumentException("timestamp must be non-negative.");
        }
        if (note == null || note.trim().isEmpty()) {
            throw new IllegalArgumentException("note must not be blank.");
        }
        this.status = status;
        this.timestamp = timestamp;
        this.note = note.trim();
    }

    public Status getStatus() {
        return status;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getNote() {
        return note;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StatusRecord)) {
            return false;
        }
        StatusRecord that = (StatusRecord) o;
        return timestamp == that.timestamp
                && status == that.status
                && note.equals(that.note);
    }

    @Override
    public int hashCode() {
        return Objects.hash(status, timestamp, note);
    }

    @Override
    public String toString() {
        return "StatusRecord{"
                + "status=" + status
                + ", timestamp=" + timestamp
                + ", note='" + note + '\''
                + '}';
    }
}
