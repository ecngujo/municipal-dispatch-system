package model;

import java.util.Objects;

public class Crew {
    private final String crewId;
    private final String name;
    private final ServiceCategory specialty;
    private String zoneId;
    private boolean available;
    private int activeWorkload;

    public Crew(String crewId, String name, ServiceCategory specialty, String zoneId, boolean available, int activeWorkload) {
        if (crewId == null || crewId.trim().isEmpty()) {
            throw new IllegalArgumentException("crewId must not be blank.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("name must not be blank.");
        }
        if (specialty == null) {
            throw new IllegalArgumentException("specialty must not be null.");
        }
        if (zoneId == null || zoneId.trim().isEmpty()) {
            throw new IllegalArgumentException("zoneId must not be blank.");
        }
        if (activeWorkload < 0) {
            throw new IllegalArgumentException("activeWorkload must be non-negative.");
        }

        this.crewId = crewId.trim();
        this.name = name.trim();
        this.specialty = specialty;
        this.zoneId = zoneId.trim();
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

    public String getZoneId() {
        return zoneId;
    }

    public void setZoneId(String zoneId) {
        if (zoneId == null || zoneId.trim().isEmpty()) {
            throw new IllegalArgumentException("zoneId must not be blank.");
        }
        this.zoneId = zoneId.trim();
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