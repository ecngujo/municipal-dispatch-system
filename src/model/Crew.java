package model;

import java.util.Objects;

/**
 * Represents a municipal field crew, its specialty, current zone, availability, and active workload.
 */
public class Crew {
    private final String crewId;
    private final String name;
    private final ServiceCategory specialty;
    private String currentZoneId;
    private boolean available;
    private int activeWorkload;

    public Crew(String crewId, String name, ServiceCategory specialty,
                String currentZoneId, boolean available, int activeWorkload) {
        if (crewId == null || crewId.trim().isEmpty()) {
            throw new IllegalArgumentException("crewId must not be blank.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("name must not be blank.");
        }
        if (specialty == null) {
            throw new IllegalArgumentException("specialty must not be null.");
        }
        if (currentZoneId == null || currentZoneId.trim().isEmpty()) {
            throw new IllegalArgumentException("currentZoneId must not be blank.");
        }
        if (activeWorkload < 0) {
            throw new IllegalArgumentException("activeWorkload must be non-negative.");
        }

        this.crewId = crewId.trim();
        this.name = name.trim();
        this.specialty = specialty;
        this.currentZoneId = currentZoneId.trim();
        this.available = available;
        this.activeWorkload = activeWorkload;
    }

    public String getCrewId() {
        return crewId;
    }

    public String getName() {
        return name;
    }

    public ServiceCategory getSpecialty() {
        return specialty;
    }

    public String getCurrentZoneId() {
        return currentZoneId;
    }

    public void setCurrentZoneId(String currentZoneId) {
        if (currentZoneId == null || currentZoneId.trim().isEmpty()) {
            throw new IllegalArgumentException("currentZoneId must not be blank.");
        }
        this.currentZoneId = currentZoneId.trim();
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public int getActiveWorkload() {
        return activeWorkload;
    }

    public void setActiveWorkload(int activeWorkload) {
        if (activeWorkload < 0) {
            throw new IllegalArgumentException("activeWorkload must be non-negative.");
        }
        this.activeWorkload = activeWorkload;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Crew)) {
            return false;
        }
        Crew crew = (Crew) o;
        return crewId.equals(crew.crewId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(crewId);
    }

    @Override
    public String toString() {
        return "Crew{"
                + "crewId='" + crewId + '\''
                + ", name='" + name + '\''
                + ", specialty=" + specialty
                + ", currentZoneId='" + currentZoneId + '\''
                + ", available=" + available
                + ", activeWorkload=" + activeWorkload
                + '}';
    }
}
