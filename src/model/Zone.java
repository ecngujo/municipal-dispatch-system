package model;

import java.util.Objects;

/**
 * Represents a municipal service zone with a priority weight.
 */
public class Zone {
    private final String zoneId;
    private final String zoneName;
    private int priorityWeight;

    public Zone(String zoneId, String zoneName, int priorityWeight) {
        if (zoneId == null || zoneId.trim().isEmpty()) {
            throw new IllegalArgumentException("zoneId must not be blank.");
        }
        if (zoneName == null || zoneName.trim().isEmpty()) {
            throw new IllegalArgumentException("zoneName must not be blank.");
        }
        if (priorityWeight < 0) {
            throw new IllegalArgumentException("priorityWeight must be non-negative.");
        }

        this.zoneId = zoneId.trim();
        this.zoneName = zoneName.trim();
        this.priorityWeight = priorityWeight;
    }

    public String getZoneId() {
        return zoneId;
    }

    public String getZoneName() {
        return zoneName;
    }

    public int getPriorityWeight() {
        return priorityWeight;
    }

    public void setPriorityWeight(int priorityWeight) {
        if (priorityWeight < 0) {
            throw new IllegalArgumentException("priorityWeight must be non-negative.");
        }
        this.priorityWeight = priorityWeight;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Zone)) {
            return false;
        }
        Zone zone = (Zone) o;
        return zoneId.equals(zone.zoneId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(zoneId);
    }

    @Override
    public String toString() {
        return "Zone{"
                + "zoneId='" + zoneId + '\''
                + ", zoneName='" + zoneName + '\''
                + ", priorityWeight=" + priorityWeight
                + '}';
    }
}
