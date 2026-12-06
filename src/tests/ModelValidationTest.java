package tests;

import model.Crew;
import model.Request;
import model.ServiceCategory;
import model.Status;
import model.StatusRecord;
import model.Zone;

/**
 * Unit tests for domain model creation, state transitions, boundaries, and input validation.
 */
public class ModelValidationTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== ModelValidationTest ===");

        runNormalTests();
        runBoundaryTests();
        runInvalidInputTests();

        System.out.println("----------------------------------------");
        System.out.println("ModelValidationTest Summary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runNormalTests() {
        System.out.println("----- NORMAL TESTS -----");

        Zone downtown = new Zone("Z1", "Downtown", 3);
        check("Z1".equals(downtown.getZoneId())
                && "Downtown".equals(downtown.getZoneName())
                && downtown.getPriorityWeight() == 3,
                "Zone stores zoneId, zoneName, and priorityWeight");

        downtown.setPriorityWeight(5);
        check(downtown.getPriorityWeight() == 5, "Zone updates priorityWeight to valid value");

        Crew crew = new Crew("C1", "Water Response Alpha", ServiceCategory.WATER, "Z1", true, 2);
        check("C1".equals(crew.getCrewId())
                && "Water Response Alpha".equals(crew.getName())
                && crew.getSpecialty() == ServiceCategory.WATER
                && "Z1".equals(crew.getCurrentZoneId())
                && crew.isAvailable()
                && crew.getActiveWorkload() == 2,
                "Crew stores initial fields accurately");

        crew.setCurrentZoneId("Z2");
        crew.setAvailable(false);
        crew.setActiveWorkload(3);
        check("Z2".equals(crew.getCurrentZoneId())
                && !crew.isAvailable()
                && crew.getActiveWorkload() == 3,
                "Crew setters update zone, availability, and activeWorkload");

        StatusRecord record = new StatusRecord(Status.QUEUED, 1700000100L, "Queued for dispatch");
        check(record.getStatus() == Status.QUEUED
                && record.getTimestamp() == 1700000100L
                && "Queued for dispatch".equals(record.getNote()),
                "StatusRecord stores status, timestamp, and note");

        Request req = new Request(101, "Burst water main on 5th Ave", ServiceCategory.WATER, "Z1", 5, 1700000000L);
        check(req.getRequestId() == 101
                && "Burst water main on 5th Ave".equals(req.getDescription())
                && req.getCategory() == ServiceCategory.WATER
                && "Z1".equals(req.getZoneId())
                && req.getUrgencyLevel() == 5
                && req.isUrgent()
                && !req.isRoutine()
                && req.getStatus() == Status.SUBMITTED
                && req.getCreatedAt() == 1700000000L
                && req.getAssignedCrewId() == null
                && req.getStatusHistory().size() == 1,
                "Request initializes with SUBMITTED status and 1 history entry");

        req.updateStatus(Status.ASSIGNED, 1700000200L, "Assigned to crew C1");
        req.setAssignedCrewId("C1");
        req.updateStatus(Status.IN_PROGRESS, 1700000500L);
        req.updateStatus(Status.RESOLVED, 1700000900L, "Main valve repaired");
        check(req.getStatus() == Status.RESOLVED
                && "C1".equals(req.getAssignedCrewId())
                && req.getStatusHistory().size() == 4
                && req.getStatusHistory().get(0).getStatus() == Status.SUBMITTED
                && req.getStatusHistory().get(3).getStatus() == Status.RESOLVED,
                "Request tracks full status history in MyLinkedList");

        req.setAssignedCrewId(null);
        check(req.getAssignedCrewId() == null, "Request allows clearing assignedCrewId to null for undo");
    }

    private static void runBoundaryTests() {
        System.out.println("----- BOUNDARY TESTS -----");

        Request urgency1 = new Request(1, "Park bench repaint", ServiceCategory.PARKS, "Z3", 1, 0L);
        Request urgency3 = new Request(2, "Streetlight flicker", ServiceCategory.ELECTRICAL, "Z3", 3, 10L);
        Request urgency4 = new Request(3, "Major pothole", ServiceCategory.ROAD, "Z2", 4, 20L);
        Request urgency5 = new Request(4, "Downed power line", ServiceCategory.ELECTRICAL, "Z1", 5, 30L);

        check(urgency1.isRoutine() && !urgency1.isUrgent(), "Urgency 1 is routine (lower bound)");
        check(urgency3.isRoutine() && !urgency3.isUrgent(), "Urgency 3 is routine (upper routine bound)");
        check(urgency4.isUrgent() && !urgency4.isRoutine(), "Urgency 4 is urgent (lower urgent bound)");
        check(urgency5.isUrgent() && !urgency5.isRoutine(), "Urgency 5 is urgent (upper bound)");

        Zone zeroWeightZone = new Zone("  Z0  ", "  Outskirts  ", 0);
        Crew zeroLoadCrew = new Crew("  C0  ", "  Standby Crew  ", ServiceCategory.SANITATION, "  Z0  ", true, 0);
        StatusRecord zeroTimeRecord = new StatusRecord(Status.SUBMITTED, 0L, "  Created at epoch 0  ");
        Request zeroIdReq = new Request(0, "  Trash bin overflow  ", ServiceCategory.SANITATION, "  Z0  ", 2, 0L);

        check("Z0".equals(zeroWeightZone.getZoneId())
                && "Outskirts".equals(zeroWeightZone.getZoneName())
                && zeroWeightZone.getPriorityWeight() == 0,
                "Zone accepts priorityWeight 0 and trims whitespace");
        check("C0".equals(zeroLoadCrew.getCrewId()) && zeroLoadCrew.getActiveWorkload() == 0,
                "Crew accepts activeWorkload 0 and trims whitespace");
        check(zeroTimeRecord.getTimestamp() == 0L && "Created at epoch 0".equals(zeroTimeRecord.getNote()),
                "StatusRecord accepts timestamp 0 and trims note");
        check(zeroIdReq.getRequestId() == 0 && zeroIdReq.getCreatedAt() == 0L,
                "Request accepts requestId 0 and createdAt 0");
    }

    private static void runInvalidInputTests() {
        System.out.println("----- INVALID INPUT TESTS -----");

        expectIllegalArgument(() -> new Zone(null, "North", 1), "Zone rejects null zoneId");
        expectIllegalArgument(() -> new Zone("   ", "North", 1), "Zone rejects blank zoneId");
        expectIllegalArgument(() -> new Zone("Z1", null, 1), "Zone rejects null zoneName");
        expectIllegalArgument(() -> new Zone("Z1", "", 1), "Zone rejects empty zoneName");
        expectIllegalArgument(() -> new Zone("Z1", "North", -1), "Zone rejects negative priorityWeight");

        Zone validZone = new Zone("Z1", "North", 1);
        expectIllegalArgument(() -> validZone.setPriorityWeight(-2), "Zone setter rejects negative priorityWeight");

        expectIllegalArgument(() -> new Crew(null, "Alpha", ServiceCategory.ROAD, "Z1", true, 0),
                "Crew rejects null crewId");
        expectIllegalArgument(() -> new Crew(" ", "Alpha", ServiceCategory.ROAD, "Z1", true, 0),
                "Crew rejects blank crewId");
        expectIllegalArgument(() -> new Crew("C1", "  ", ServiceCategory.ROAD, "Z1", true, 0),
                "Crew rejects blank name");
        expectIllegalArgument(() -> new Crew("C1", "Alpha", null, "Z1", true, 0),
                "Crew rejects null specialty");
        expectIllegalArgument(() -> new Crew("C1", "Alpha", ServiceCategory.ROAD, "", true, 0),
                "Crew rejects empty currentZoneId");
        expectIllegalArgument(() -> new Crew("C1", "Alpha", ServiceCategory.ROAD, "Z1", true, -1),
                "Crew rejects negative activeWorkload");

        Crew validCrew = new Crew("C1", "Alpha", ServiceCategory.ROAD, "Z1", true, 1);
        expectIllegalArgument(() -> validCrew.setCurrentZoneId("   "), "Crew setter rejects blank currentZoneId");
        expectIllegalArgument(() -> validCrew.setActiveWorkload(-1), "Crew setter rejects negative activeWorkload");

        expectIllegalArgument(() -> new StatusRecord(null, 100L, "Note"), "StatusRecord rejects null status");
        expectIllegalArgument(() -> new StatusRecord(Status.QUEUED, -1L, "Note"),
                "StatusRecord rejects negative timestamp");
        expectIllegalArgument(() -> new StatusRecord(Status.QUEUED, 100L, null), "StatusRecord rejects null note");
        expectIllegalArgument(() -> new StatusRecord(Status.QUEUED, 100L, "   "), "StatusRecord rejects blank note");

        expectIllegalArgument(() -> new Request(-1, "Leak", ServiceCategory.WATER, "Z1", 3, 100L),
                "Request rejects negative requestId");
        expectIllegalArgument(() -> new Request(10, null, ServiceCategory.WATER, "Z1", 3, 100L),
                "Request rejects null description");
        expectIllegalArgument(() -> new Request(10, "   ", ServiceCategory.WATER, "Z1", 3, 100L),
                "Request rejects blank description");
        expectIllegalArgument(() -> new Request(10, "Leak", null, "Z1", 3, 100L),
                "Request rejects null category");
        expectIllegalArgument(() -> new Request(10, "Leak", ServiceCategory.WATER, "", 3, 100L),
                "Request rejects empty zoneId");
        expectIllegalArgument(() -> new Request(10, "Leak", ServiceCategory.WATER, "Z1", 0, 100L),
                "Request rejects urgencyLevel < 1 (0)");
        expectIllegalArgument(() -> new Request(10, "Leak", ServiceCategory.WATER, "Z1", 6, 100L),
                "Request rejects urgencyLevel > 5 (6)");
        expectIllegalArgument(() -> new Request(10, "Leak", ServiceCategory.WATER, "Z1", 3, -5L),
                "Request rejects negative createdAt");

        Request validReq = new Request(10, "Leak", ServiceCategory.WATER, "Z1", 3, 100L);
        expectIllegalArgument(() -> validReq.setUrgencyLevel(0), "Request setter rejects urgencyLevel 0");
        expectIllegalArgument(() -> validReq.setUrgencyLevel(7), "Request setter rejects urgencyLevel 7");
        expectIllegalArgument(() -> validReq.setAssignedCrewId("   "), "Request rejects blank assignedCrewId");
        expectIllegalArgument(() -> validReq.updateStatus(null, 200L, "Note"), "Request rejects null newStatus");
        expectIllegalArgument(() -> validReq.updateStatus(Status.CANCELLED, -1L, "Note"),
                "Request rejects negative updateStatus timestamp");
    }

    private static void expectIllegalArgument(Runnable action, String description) {
        try {
            action.run();
            check(false, description + " (expected IllegalArgumentException, but none thrown)");
        } catch (IllegalArgumentException expected) {
            check(true, description);
        } catch (Throwable unexpected) {
            check(false, description + " (unexpected exception: " + unexpected + ")");
        }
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
