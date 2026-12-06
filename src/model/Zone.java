package model;

import java.util.Objects;

public class Zone {
    private final String zoneId;
    private final String zoneName;
    private final double riskFactor;

    public Zone(String zoneId, String zoneName, double riskFactor) {
        if (zoneId == null || zoneId.trim().isEmpty()) {
            throw new IllegalArgumentException("zoneId must not be blank.");
        }
        if (zoneName == null || zoneName.trim().isEmpty()) {
            throw new IllegalArgumentException("zoneName must not be blank.");
        }
        if (Double.isNaN(riskFactor) || riskFactor < 0.0) {
            throw new IllegalArgumentException("riskFactor must be non-negative.");
        }

        this.zoneId = zoneId.trim();
        this.zoneName = zoneName.trim();
        this.riskFactor = riskFactor;
    }

    public String getZoneId() {
        return zoneId;
    }

    public String getZoneName() {
        return zoneName;
    }

    public double getRiskFactor() {
        return riskFactor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Zone)) return false;
        Zone zone = (Zone) o;
        return zoneId.equals(zone.zoneId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(zoneId);
    }

    @Override
    public String toString() {
        return "Zone{" +
                "zoneId='" + zoneId + '\'' +
                ", zoneName='" + zoneName + '\'' +
                ", riskFactor=" + riskFactor +
                '}';
    }
}