package tests;

import model.Crew;
import model.Request;
import model.ServiceCategory;
import model.Status;
import model.StatusRecord;
import model.Zone;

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
                "Create Zone Z1 (expects Downtown, weight 3)");

        downtown.setPriorityWeight(5);
        check(downtown.getPriorityWeight() == 5,
                "Update Zone weight (expects 5)");

        Crew crew = new Crew("C1", "Water Response Alpha", ServiceCategory.WATER, "Z1", true, 2);
        check("C1".equals(crew.getCrewId())
                && "Water Response Alpha".equals(crew.getName())
                && crew.getSpecialty() == ServiceCategory.WATER
                && "Z1".equals(crew.getCurrentZoneId())
                && crew.isAvailable()
                && crew.getActiveWorkload() == 2,
                "Create Crew C1 (expects WATER, zone Z1, workload 2)");

        crew.setCurrentZoneId("Z2");
        crew.setAvailable(false);
        crew.setActiveWorkload(3);
        check("Z2".equals(crew.getCurrentZoneId())
                && !crew.isAvailable()
                && crew.getActiveWorkload() == 3,
                "Update Crew state (expects zone Z2, available false, workload 3)");

        StatusRecord record = new StatusRecord(Status.QUEUED, 1700000100L, "Queued for dispatch");
        check(record.getStatus() == Status.QUEUED
                && record.getTimestamp() == 1700000100L
                && "Queued for dispatch".equals(record.getNote()),
                "Create StatusRecord (expects QUEUED, timestamp 1700000100)");

        Request req = new Request(101, "Burst water main on 5th Ave", ServiceCategory.WATER, "Z1", 5, 1700000000L);
        check(req.getRequestId() == 101
                && req.getCategory() == ServiceCategory.WATER
                && req.isUrgent()
                && !req.isRoutine()
                && req.getStatus() == Status.SUBMITTED
                && req.getStatusHistory().size() == 1,
                "Create urgent Request 101 (expects SUBMITTED, history size 1)");

        req.updateStatus(Status.ASSIGNED, 1700000200L, "Assigned to crew C1");
        req.setAssignedCrewId("C1");
        req.updateStatus(Status.IN_PROGRESS, 1700000500L);
        req.updateStatus(Status.RESOLVED, 1700000900L, "Main valve repaired");
        check(req.getStatus() == Status.RESOLVED
                && "C1".equals(req.getAssignedCrewId())
                && req.getStatusHistory().size() == 4
                && req.getStatusHistory().get(3).getStatus() == Status.RESOLVED,
                "Update Request lifecycle (expects RESOLVED, history size 4)");

        req.setAssignedCrewId(null);
        check(req.getAssignedCrewId() == null,
                "Clear assignedCrewId for undo (expects null)");
    }

    private static void runBoundaryTests() {
        System.out.println("----- BOUNDARY TESTS -----");

        Request urgency1 = new Request(1, "Park bench repaint", ServiceCategory.PARKS, "Z3", 1, 0L);
        Request urgency3 = new Request(2, "Streetlight flicker", ServiceCategory.ELECTRICAL, "Z3", 3, 10L);
        Request urgency4 = new Request(3, "Major pothole", ServiceCategory.ROAD, "Z2", 4, 20L);
        Request urgency5 = new Request(4, "Downed power line", ServiceCategory.ELECTRICAL, "Z1", 5, 30L);

        check(urgency1.isRoutine() && !urgency1.isUrgent(),
                "Urgency 1 lower bound (expects isRoutine true)");
        check(urgency3.isRoutine() && !urgency3.isUrgent(),
                "Urgency 3 upper routine bound (expects isRoutine true)");
        check(urgency4.isUrgent() && !urgency4.isRoutine(),
                "Urgency 4 lower urgent bound (expects isUrgent true)");
        check(urgency5.isUrgent() && !urgency5.isRoutine(),
                "Urgency 5 upper bound (expects isUrgent true)");

        Zone zeroWeightZone = new Zone("  Z0  ", "  Outskirts  ", 0);
        Crew zeroLoadCrew = new Crew("  C0  ", "  Standby Crew  ", ServiceCategory.SANITATION, "  Z0  ", true, 0);
        StatusRecord zeroTimeRecord = new StatusRecord(Status.SUBMITTED, 0L, "  Created at epoch 0  ");
        Request zeroIdReq = new Request(0, "  Trash bin overflow  ", ServiceCategory.SANITATION, "  Z0  ", 2, 0L);

        check("Z0".equals(zeroWeightZone.getZoneId()) && zeroWeightZone.getPriorityWeight() == 0,
                "Zone weight 0 and trimmed ID (expects Z0, weight 0)");
        check("C0".equals(zeroLoadCrew.getCrewId()) && zeroLoadCrew.getActiveWorkload() == 0,
                "Crew workload 0 and trimmed ID (expects C0, workload 0)");
        check(zeroTimeRecord.getTimestamp() == 0L && "Created at epoch 0".equals(zeroTimeRecord.getNote()),
                "StatusRecord timestamp 0 and trimmed note (expects 0)");
        check(zeroIdReq.getRequestId() == 0 && zeroIdReq.getCreatedAt() == 0L,
                "Request ID 0 and createdAt 0 (expects 0, 0)");
    }

    private static void runInvalidInputTests() {
        System.out.println("----- INVALID INPUT TESTS -----");

        boolean caught = false;
        try {
            new Zone(null, "North", 1);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Zone null zoneId (expects IllegalArgumentException)");

        caught = false;
        try {
            new Zone("   ", "North", 1);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Zone blank zoneId (expects IllegalArgumentException)");

        caught = false;
        try {
            new Zone("Z1", "", 1);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Zone empty zoneName (expects IllegalArgumentException)");

        caught = false;
        try {
            new Zone("Z1", "North", -1);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Zone negative priorityWeight (expects IllegalArgumentException)");

        caught = false;
        try {
            new Crew("", "Alpha", ServiceCategory.ROAD, "Z1", true, 0);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Crew empty crewId (expects IllegalArgumentException)");

        caught = false;
        try {
            new Crew("C1", "Alpha", null, "Z1", true, 0);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Crew null specialty (expects IllegalArgumentException)");

        caught = false;
        try {
            new Crew("C1", "Alpha", ServiceCategory.ROAD, "   ", true, 0);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Crew blank currentZoneId (expects IllegalArgumentException)");

        caught = false;
        try {
            new Crew("C1", "Alpha", ServiceCategory.ROAD, "Z1", true, -1);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Crew negative activeWorkload (expects IllegalArgumentException)");

        caught = false;
        try {
            new StatusRecord(null, 100L, "Note");
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "StatusRecord null status (expects IllegalArgumentException)");

        caught = false;
        try {
            new StatusRecord(Status.QUEUED, -1L, "Note");
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "StatusRecord negative timestamp (expects IllegalArgumentException)");

        caught = false;
        try {
            new StatusRecord(Status.QUEUED, 100L, "   ");
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "StatusRecord blank note (expects IllegalArgumentException)");

        caught = false;
        try {
            new Request(-1, "Leak", ServiceCategory.WATER, "Z1", 3, 100L);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Request negative requestId (expects IllegalArgumentException)");

        caught = false;
        try {
            new Request(10, "   ", ServiceCategory.WATER, "Z1", 3, 100L);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Request blank description (expects IllegalArgumentException)");

        caught = false;
        try {
            new Request(10, "Leak", null, "Z1", 3, 100L);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Request null category (expects IllegalArgumentException)");

        caught = false;
        try {
            new Request(10, "Leak", ServiceCategory.WATER, "Z1", 0, 100L);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Request urgency 0 below range (expects IllegalArgumentException)");

        caught = false;
        try {
            new Request(10, "Leak", ServiceCategory.WATER, "Z1", 6, 100L);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Request urgency 6 above range (expects IllegalArgumentException)");

        caught = false;
        try {
            new Request(10, "Leak", ServiceCategory.WATER, "Z1", 3, -5L);
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Request negative createdAt (expects IllegalArgumentException)");

        Request validReq = new Request(10, "Leak", ServiceCategory.WATER, "Z1", 3, 100L);
        caught = false;
        try {
            validReq.setAssignedCrewId("   ");
        } catch (IllegalArgumentException e) {
            caught = true;
        }
        check(caught, "Request blank assignedCrewId (expects IllegalArgumentException)");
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
