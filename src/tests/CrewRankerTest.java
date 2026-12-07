package tests;

import algorithms.CrewRanker;
import java.util.ArrayList;
import java.util.Arrays;
import model.Crew;
import model.ServiceCategory;

public class CrewRankerTest {

    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args) {
        System.out.println("----- NORMAL TESTS -----");
        testAvailableVsUnavailable();
        testWorkloadOrdering();
        testCrewIdTieBreaker();
        testFullReadinessOrderAndHelpers();
        testInputNotMutated();

        System.out.println();
        System.out.println("----- BOUNDARY TESTS -----");
        testEmptyCrewList();
        testSingleCrew();
        testReRankAfterCrewMutation();

        System.out.println();
        System.out.println("----- INVALID INPUT TESTS -----");
        testNullCollectionInputs();
        testNullElementInputs();

        System.out.println();
        System.out.println("CrewRankerTest: " + passed + " passed, " + failed + " failed");
    }

    static void testAvailableVsUnavailable() {
        ArrayList<Crew> crews = new ArrayList<Crew>();
        // Unavailable crew has 0 workload, yet must rank after available crew
        crews.add(makeCrew("C01", false, 0));
        crews.add(makeCrew("C02", true, 4));

        ArrayList<Crew> ranked = CrewRanker.rankCrews(crews);
        checkOrder("available outranks unavailable with zero workload", ranked, new String[]{"C02", "C01"});

        ArrayList<Crew> interleaved = new ArrayList<Crew>();
        interleaved.add(makeCrew("C04", false, 1));
        interleaved.add(makeCrew("C03", true, 3));
        interleaved.add(makeCrew("C01", false, 0));
        interleaved.add(makeCrew("C02", true, 2));

        ArrayList<Crew> rankedInterleaved = CrewRanker.rankCrews(interleaved);
        checkOrder("all available crews come before all unavailable crews",
                rankedInterleaved, new String[]{"C02", "C03", "C01", "C04"});
    }

    static void testWorkloadOrdering() {
        ArrayList<Crew> available = new ArrayList<Crew>();
        available.add(makeCrew("C04", true, 5));
        available.add(makeCrew("C01", true, 0));
        available.add(makeCrew("C03", true, 2));
        available.add(makeCrew("C02", true, 1));

        checkOrder("available crews ordered by lowest activeWorkload",
                CrewRanker.rankCrews(available), new String[]{"C01", "C02", "C03", "C04"});

        ArrayList<Crew> unavailable = new ArrayList<Crew>();
        unavailable.add(makeCrew("C03", false, 3));
        unavailable.add(makeCrew("C01", false, 1));
        unavailable.add(makeCrew("C02", false, 2));

        checkOrder("unavailable crews ordered by lowest activeWorkload",
                CrewRanker.rankCrews(unavailable), new String[]{"C01", "C02", "C03"});
    }

    static void testCrewIdTieBreaker() {
        ArrayList<Crew> availableTies = new ArrayList<Crew>();
        availableTies.add(makeCrew("C03", true, 2));
        availableTies.add(makeCrew("C01", true, 2));
        availableTies.add(makeCrew("C02", true, 2));

        checkOrder("available equal workload tie-break by crewId",
                CrewRanker.rankCrews(availableTies), new String[]{"C01", "C02", "C03"});

        ArrayList<Crew> unavailableTies = new ArrayList<Crew>();
        unavailableTies.add(makeCrew("C20", false, 1));
        unavailableTies.add(makeCrew("C10", false, 1));

        checkOrder("unavailable equal workload tie-break by crewId",
                CrewRanker.rankCrews(unavailableTies), new String[]{"C10", "C20"});
    }

    static void testFullReadinessOrderAndHelpers() {
        Crew c4 = makeCrew("C04", false, 0);
        Crew c3 = makeCrew("C03", true, 2);
        Crew c2 = makeCrew("C02", true, 1);
        Crew c5 = makeCrew("C05", false, 2);
        Crew c1 = makeCrew("C01", true, 1);
        Crew c6 = makeCrew("C06", false, 0);

        ArrayList<Crew> list = new ArrayList<Crew>();
        list.add(c4);
        list.add(c3);
        list.add(c2);
        list.add(c5);
        list.add(c1);
        list.add(c6);

        String[] expected = {"C01", "C02", "C03", "C04", "C06", "C05"};
        checkOrder("rankCrews mixed availability, workload, and IDs", CrewRanker.rankCrews(list), expected);

        Crew[] array = new Crew[]{c4, c3, c2, c5, c1, c6};
        checkOrder("rankCrewArray mixed availability, workload, and IDs", CrewRanker.rankCrewArray(array), expected);

        Crew top = CrewRanker.peekTopCrew(list);
        check(top != null && top.getCrewId().equals("C01"), "peekTopCrew: returns C01 (expects C01)");
    }

    static void testInputNotMutated() {
        ArrayList<Crew> original = new ArrayList<Crew>();
        original.add(makeCrew("C03", false, 1));
        original.add(makeCrew("C01", true, 2));
        original.add(makeCrew("C02", true, 0));

        ArrayList<Crew> ranked = CrewRanker.rankCrews(original);
        check(ranked != original, "rankCrews: returns a new list instance (expects true)");
        checkOrder("rankCrews: original input order untouched", original, new String[]{"C03", "C01", "C02"});
    }

    static void testEmptyCrewList() {
        ArrayList<Crew> emptyList = new ArrayList<Crew>();
        ArrayList<Crew> rankedEmpty = CrewRanker.rankCrews(emptyList);
        checkOrder("rankCrews: empty list", rankedEmpty, new String[]{});

        Crew topEmpty = CrewRanker.peekTopCrew(emptyList);
        check(topEmpty == null, "peekTopCrew: empty list (expects null)");

        ArrayList<Crew> rankedEmptyArray = CrewRanker.rankCrewArray(new Crew[]{});
        checkOrder("rankCrewArray: empty array", rankedEmptyArray, new String[]{});
    }

    static void testSingleCrew() {
        ArrayList<Crew> singleAvailable = new ArrayList<Crew>();
        singleAvailable.add(makeCrew("C07", true, 1));
        checkOrder("rankCrews: single available crew", CrewRanker.rankCrews(singleAvailable), new String[]{"C07"});
        Crew topAvailable = CrewRanker.peekTopCrew(singleAvailable);
        check(topAvailable != null && topAvailable.getCrewId().equals("C07"),
                "peekTopCrew: single available crew (expects C07)");

        ArrayList<Crew> singleUnavailable = new ArrayList<Crew>();
        singleUnavailable.add(makeCrew("C08", false, 0));
        checkOrder("rankCrews: single unavailable crew", CrewRanker.rankCrews(singleUnavailable), new String[]{"C08"});
        Crew topUnavailable = CrewRanker.peekTopCrew(singleUnavailable);
        check(topUnavailable != null && topUnavailable.getCrewId().equals("C08"),
                "peekTopCrew: single unavailable crew (expects C08)");
    }

    static void testReRankAfterCrewMutation() {
        Crew c1 = makeCrew("C01", true, 0);
        Crew c2 = makeCrew("C02", true, 2);
        ArrayList<Crew> crews = new ArrayList<Crew>();
        crews.add(c1);
        crews.add(c2);

        checkOrder("initial ranking before crew dispatch", CrewRanker.rankCrews(crews), new String[]{"C01", "C02"});

        c1.setAvailable(false);
        c1.setActiveWorkload(1);
        checkOrder("re-rank after C01 becomes unavailable", CrewRanker.rankCrews(crews), new String[]{"C02", "C01"});
    }

    static void testNullCollectionInputs() {
        try {
            CrewRanker.rankCrews(null);
            fail("rankCrews: null list (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("rankCrews: null list (expects exception)");
        }

        try {
            CrewRanker.rankCrewArray(null);
            fail("rankCrewArray: null array (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("rankCrewArray: null array (expects exception)");
        }

        try {
            CrewRanker.peekTopCrew(null);
            fail("peekTopCrew: null list (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("peekTopCrew: null list (expects exception)");
        }
    }

    static void testNullElementInputs() {
        Crew valid = makeCrew("C01", true, 0);

        ArrayList<Crew> listWithNull = new ArrayList<Crew>();
        listWithNull.add(valid);
        listWithNull.add(null);

        try {
            CrewRanker.rankCrews(listWithNull);
            fail("rankCrews: list containing null crew (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("rankCrews: list containing null crew (expects exception)");
        }

        try {
            CrewRanker.peekTopCrew(listWithNull);
            fail("peekTopCrew: list containing null crew (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("peekTopCrew: list containing null crew (expects exception)");
        }

        try {
            CrewRanker.rankCrewArray(new Crew[]{valid, null});
            fail("rankCrewArray: array containing null crew (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("rankCrewArray: array containing null crew (expects exception)");
        }

        try {
            CrewRanker.getComparator().compare(null, valid);
            fail("comparator: null first argument (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("comparator: null first argument (expects exception)");
        }

        try {
            CrewRanker.getComparator().compare(valid, null);
            fail("comparator: null second argument (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("comparator: null second argument (expects exception)");
        }
    }

    static Crew makeCrew(String id, boolean available, int workload) {
        return new Crew(id, "Crew " + id, ServiceCategory.WATER, "Z1", available, workload);
    }

    static void checkOrder(String label, ArrayList<Crew> actual, String[] expectedIds) {
        ArrayList<String> actualIds = new ArrayList<String>();
        for (int i = 0; i < actual.size(); i++) {
            actualIds.add(actual.get(i).getCrewId());
        }

        String message = label + " (expects " + Arrays.toString(expectedIds) + ")";
        if (actualIds.equals(Arrays.asList(expectedIds))) {
            pass(message);
        } else {
            fail(message + " got " + actualIds);
        }
    }

    static void check(boolean condition, String label) {
        if (condition) {
            pass(label);
        } else {
            fail(label);
        }
    }

    static void pass(String label) {
        passed++;
        System.out.println("PASS: " + label);
    }

    static void fail(String label) {
        failed++;
        System.out.println("FAIL: " + label);
    }
}
