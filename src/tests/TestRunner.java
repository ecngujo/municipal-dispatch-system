package tests;

import java.util.ArrayList;

public class TestRunner {

    private static int suitesPassed = 0;
    private static int suitesFailed = 0;
    private static ArrayList<String> suiteSummaries = new ArrayList<String>();

    public static void main(String[] args) {
        suitesPassed = 0;
        suitesFailed = 0;
        suiteSummaries.clear();

        String[] emptyArgs = new String[]{};

        System.out.println("============================================================");
        System.out.println("     MUNICIPAL DISPATCH SYSTEM - MASTER TEST RUNNER");
        System.out.println("============================================================");

        // Gabato Model and Custom Data Structure Suites (exit non-zero on failure)
        runExitGuardedSuite("ModelValidationTest", 1, emptyArgs);
        runExitGuardedSuite("MyLinkedListTest", 2, emptyArgs);
        runExitGuardedSuite("MyQueueTest", 3, emptyArgs);
        runExitGuardedSuite("MyStackTest", 4, emptyArgs);
        runExitGuardedSuite("MyPriorityQueueTest", 5, emptyArgs);
        runExitGuardedSuite("MyBSTTest", 6, emptyArgs);

        // Ngujo Algorithm Suites
        GraphTest.passed = 0;
        GraphTest.failed = 0;
        GraphTest.main(emptyArgs);
        recordSuiteResult("GraphTest", GraphTest.passed, GraphTest.failed);

        SortersTest.passed = 0;
        SortersTest.failed = 0;
        SortersTest.main(emptyArgs);
        recordSuiteResult("SortersTest", SortersTest.passed, SortersTest.failed);

        SearchersTest.passed = 0;
        SearchersTest.failed = 0;
        SearchersTest.main(emptyArgs);
        recordSuiteResult("SearchersTest", SearchersTest.passed, SearchersTest.failed);

        CrewRankerTest.passed = 0;
        CrewRankerTest.failed = 0;
        CrewRankerTest.main(emptyArgs);
        recordSuiteResult("CrewRankerTest", CrewRankerTest.passed, CrewRankerTest.failed);

        GreedyDispatcherTest.passed = 0;
        GreedyDispatcherTest.failed = 0;
        GreedyDispatcherTest.main(emptyArgs);
        recordSuiteResult("GreedyDispatcherTest", GreedyDispatcherTest.passed, GreedyDispatcherTest.failed);

        BenchmarkTest.passed = 0;
        BenchmarkTest.failed = 0;
        BenchmarkTest.main(emptyArgs);
        recordSuiteResult("BenchmarkTest", BenchmarkTest.passed, BenchmarkTest.failed);

        // End-to-End Integration Suite
        DispatchServiceTest.passed = 0;
        DispatchServiceTest.failed = 0;
        DispatchServiceTest.main(emptyArgs);
        recordSuiteResult("DispatchServiceTest", DispatchServiceTest.passed, DispatchServiceTest.failed);

        System.out.println();
        System.out.println("============================================================");
        System.out.println("                 MASTER TEST SUITE SUMMARY");
        System.out.println("============================================================");
        for (int i = 0; i < suiteSummaries.size(); i++) {
            System.out.println(" " + suiteSummaries.get(i));
        }
        int totalSuites = suitesPassed + suitesFailed;
        System.out.println("------------------------------------------------------------");
        System.out.println("TestRunner Total: " + suitesPassed + "/" + totalSuites
                + " test suites passed, " + suitesFailed + " failed.");
        System.out.println("============================================================");

        if (suitesFailed > 0) {
            System.exit(1);
        }
    }

    private static void runExitGuardedSuite(String suiteName, int suiteIndex, String[] args) {
        try {
            if (suiteIndex == 1) {
                ModelValidationTest.main(args);
            } else if (suiteIndex == 2) {
                MyLinkedListTest.main(args);
            } else if (suiteIndex == 3) {
                MyQueueTest.main(args);
            } else if (suiteIndex == 4) {
                MyStackTest.main(args);
            } else if (suiteIndex == 5) {
                MyPriorityQueueTest.main(args);
            } else if (suiteIndex == 6) {
                MyBSTTest.main(args);
            }
            suitesPassed++;
            suiteSummaries.add("[SUITE PASS] " + suiteName);
        } catch (RuntimeException e) {
            suitesFailed++;
            suiteSummaries.add("[SUITE FAIL] " + suiteName + " (" + e.getMessage() + ")");
        }
    }

    private static void recordSuiteResult(String suiteName, int passedCount, int failedCount) {
        if (failedCount == 0) {
            suitesPassed++;
            suiteSummaries.add("[SUITE PASS] " + suiteName + " (" + passedCount + " passed, 0 failed)");
        } else {
            suitesFailed++;
            suiteSummaries.add("[SUITE FAIL] " + suiteName
                    + " (" + passedCount + " passed, " + failedCount + " failed)");
        }
    }
}
