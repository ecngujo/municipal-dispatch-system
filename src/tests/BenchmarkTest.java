package tests;

import algorithms.BenchmarkRunner;
import algorithms.Graph;
import algorithms.SortResult;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Comparator;
import model.Request;

public class BenchmarkTest {

    static int passed = 0;
    static int failed = 0;

    static Comparator<Request> ascComparator = BenchmarkRunner.getRequestIdComparator();

    public static void main(String[] args) {
        System.out.println("----- NORMAL TESTS -----");
        testGenerateRequestsConditions();
        testSortsDoNotMutateSeedArray();
        testBenchmarkSearchesAcrossConditions();
        testBenchmarkCustomStructures();
        testBenchmarkGraphTraversals();
        testRunBenchmarksForSizesClean();

        System.out.println();
        System.out.println("----- BOUNDARY TESTS -----");
        testSingleElementDataset();
        testTwoElementReversePreserved();
        testSkewedSortedBstBenchmark();

        System.out.println();
        System.out.println("----- INVALID INPUT TESTS -----");
        testInvalidGenerationInputs();
        testInvalidBenchmarkInputs();

        System.out.println();
        System.out.println("BenchmarkTest: " + passed + " passed, " + failed + " failed");
    }

    static void testGenerateRequestsConditions() {
        Request[] sorted = BenchmarkRunner.generateRequests(100, BenchmarkRunner.CONDITION_SORTED, BenchmarkRunner.DEFAULT_SEED);
        checkTrue("generateRequests SORTED length 100 (expects 100)", sorted.length == 100);
        checkTrue("generateRequests SORTED ascending IDs (expects 1..100)", isStrictlyAscending(sorted));

        Request[] reverse = BenchmarkRunner.generateRequests(100, BenchmarkRunner.CONDITION_REVERSE, BenchmarkRunner.DEFAULT_SEED);
        checkTrue("generateRequests REVERSE_SORTED descending IDs (expects 100..1)", isStrictlyDescending(reverse));

        Request[] randomA = BenchmarkRunner.generateRequests(100, BenchmarkRunner.CONDITION_RANDOM, BenchmarkRunner.DEFAULT_SEED);
        Request[] randomB = BenchmarkRunner.generateRequests(100, BenchmarkRunner.CONDITION_RANDOM, BenchmarkRunner.DEFAULT_SEED);
        checkTrue("generateRequests RANDOM deterministic with same seed (expects true)", sameIdSequence(randomA, randomB));
        checkTrue("generateRequests RANDOM not sorted (expects false)", !isStrictlyAscending(randomA));
    }

    // Verify all 5 sorts work on separate clones and leave the original seed array untouched
    static void testSortsDoNotMutateSeedArray() {
        for (int c = 0; c < BenchmarkRunner.CONDITIONS.length; c++) {
            String condition = BenchmarkRunner.CONDITIONS[c];
            Request[] seed = BenchmarkRunner.generateRequests(100, condition, BenchmarkRunner.DEFAULT_SEED);
            Request[] refSnapshot = new Request[seed.length];
            int[] idSnapshot = new int[seed.length];
            for (int i = 0; i < seed.length; i++) {
                refSnapshot[i] = seed[i];
                idSnapshot[i] = seed[i].getRequestId();
            }

            ArrayList<SortResult<Request>> results = BenchmarkRunner.benchmarkSorts(seed, ascComparator);
            checkTrue("benchmarkSorts " + condition + " returns 5 results (expects 5)", results.size() == 5);

            boolean allCorrect = true;
            boolean allNonNegative = true;
            boolean allSeparateArrays = true;
            boolean allSameOutput = true;
            Request[] expectedSorted = results.get(0).sortedArray;

            for (int r = 0; r < results.size(); r++) {
                SortResult<Request> result = results.get(r);
                if (!result.sortedCorrectly) {
                    allCorrect = false;
                }
                if (result.elapsedNanos < 0) {
                    allNonNegative = false;
                }
                if (result.sortedArray == seed) {
                    allSeparateArrays = false;
                }
                if (!sameIdSequence(expectedSorted, result.sortedArray)) {
                    allSameOutput = false;
                }
            }

            checkTrue("benchmarkSorts " + condition + " all 5 verified sorted (expects true)", allCorrect);
            checkTrue("benchmarkSorts " + condition + " all timings non-negative (expects true)", allNonNegative);
            checkTrue("benchmarkSorts " + condition + " clones output arrays (expects true)", allSeparateArrays);
            checkTrue("benchmarkSorts " + condition + " all 5 match order (expects true)", allSameOutput);
            checkTrue("benchmarkSorts " + condition + " seed array untouched (expects exact match)",
                matchesSnapshot(seed, refSnapshot, idSnapshot));
        }
    }

    static void testBenchmarkSearchesAcrossConditions() {
        Request[] sorted = BenchmarkRunner.generateRequests(100, BenchmarkRunner.CONDITION_SORTED, BenchmarkRunner.DEFAULT_SEED);
        long[] sortedTimes = BenchmarkRunner.benchmarkSearches(sorted, BenchmarkRunner.CONDITION_SORTED, ascComparator);
        checkTrue("benchmarkSearches SORTED returns 3 timings (expects 3)", sortedTimes.length == 3);
        checkTrue("benchmarkSearches SORTED all timings >= 0 (expects true)",
            sortedTimes[0] >= 0 && sortedTimes[1] >= 0 && sortedTimes[2] >= 0);

        Request[] reverse = BenchmarkRunner.generateRequests(100, BenchmarkRunner.CONDITION_REVERSE, BenchmarkRunner.DEFAULT_SEED);
        long[] reverseTimes = BenchmarkRunner.benchmarkSearches(reverse, BenchmarkRunner.CONDITION_REVERSE, ascComparator);
        checkTrue("benchmarkSearches REVERSE_SORTED all timings >= 0 (expects true)",
            reverseTimes[0] >= 0 && reverseTimes[1] >= 0 && reverseTimes[2] >= 0);

        Request[] random = BenchmarkRunner.generateRequests(100, BenchmarkRunner.CONDITION_RANDOM, BenchmarkRunner.DEFAULT_SEED);
        long[] randomTimes = BenchmarkRunner.benchmarkSearches(random, BenchmarkRunner.CONDITION_RANDOM, ascComparator);
        checkTrue("benchmarkSearches RANDOM sequential >= 0 and binary N/A (expects -1)",
            randomTimes[0] >= 0 && randomTimes[1] == -1L && randomTimes[2] == -1L);
    }

    static void testBenchmarkCustomStructures() {
        for (int c = 0; c < BenchmarkRunner.CONDITIONS.length; c++) {
            String condition = BenchmarkRunner.CONDITIONS[c];
            Request[] dataset = BenchmarkRunner.generateRequests(100, condition, BenchmarkRunner.DEFAULT_SEED);
            long[] timings = BenchmarkRunner.benchmarkCustomStructures(dataset);
            checkTrue("benchmarkCustomStructures " + condition + " length 5 (expects 5)", timings.length == 5);
            boolean nonNegative = timings[0] >= 0
                && timings[1] >= 0
                && timings[2] >= 0
                && timings[3] >= 0
                && timings[4] >= 0;
            checkTrue("benchmarkCustomStructures " + condition + " all timings >= 0 (expects true)", nonNegative);
        }
    }

    static void testBenchmarkGraphTraversals() {
        for (int c = 0; c < BenchmarkRunner.CONDITIONS.length; c++) {
            String condition = BenchmarkRunner.CONDITIONS[c];
            Graph graph = BenchmarkRunner.generateZoneGraph(100, condition, BenchmarkRunner.DEFAULT_SEED);
            checkTrue("generateZoneGraph " + condition + " 100 zones connected BFS (expects 100)",
                graph.bfs("Z0").size() == 100);
            checkTrue("generateZoneGraph " + condition + " 100 zones connected DFS (expects 100)",
                graph.dfs("Z0").size() == 100);
            long[] timings = BenchmarkRunner.benchmarkGraphTraversals(graph, "Z0");
            checkTrue("benchmarkGraphTraversals " + condition + " timings >= 0 (expects true)",
                timings.length == 2 && timings[0] >= 0 && timings[1] >= 0);
        }
    }

    // Capture printed output temporarily so the test log stays clean while verifying all 4 sections
    static void testRunBenchmarksForSizesClean() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        String output = "";
        boolean ranCleanly = false;

        try {
            System.setOut(new PrintStream(buffer));
            BenchmarkRunner.runBenchmarksForSizes(new int[]{25, 50});
            ranCleanly = true;
            output = buffer.toString();
        } finally {
            System.setOut(originalOut);
        }

        checkTrue("runBenchmarksForSizes(25, 50) finishes cleanly (expects true)", ranCleanly);
        checkTrue("runBenchmarksForSizes output includes all 4 sections (expects true)",
            output.contains("1. Sorting Algorithms")
                && output.contains("2. Searching Algorithms")
                && output.contains("3. Custom Data Structures")
                && output.contains("4. Graph Traversals"));
    }

    static void testSingleElementDataset() {
        for (int c = 0; c < BenchmarkRunner.CONDITIONS.length; c++) {
            String condition = BenchmarkRunner.CONDITIONS[c];
            Request[] single = BenchmarkRunner.generateRequests(1, condition, BenchmarkRunner.DEFAULT_SEED);
            Request originalRef = single[0];

            ArrayList<SortResult<Request>> sortResults = BenchmarkRunner.benchmarkSorts(single, ascComparator);
            checkTrue("boundary N=1 sorts " + condition + " preserves element (expects true)",
                sortResults.size() == 5 && single[0] == originalRef && single[0].getRequestId() == 1);

            long[] searchTimes = BenchmarkRunner.benchmarkSearches(single, condition, ascComparator);
            checkTrue("boundary N=1 searches " + condition + " valid sequential (expects >= 0)", searchTimes[0] >= 0);

            long[] structTimes = BenchmarkRunner.benchmarkCustomStructures(single);
            checkTrue("boundary N=1 custom structures " + condition + " (expects >= 0)",
                structTimes.length == 5 && structTimes[4] >= 0);

            Graph singleGraph = BenchmarkRunner.generateZoneGraph(1, condition, BenchmarkRunner.DEFAULT_SEED);
            long[] graphTimes = BenchmarkRunner.benchmarkGraphTraversals(singleGraph, "Z0");
            checkTrue("boundary V=1 graph " + condition + " (expects 1 zone)",
                singleGraph.bfs("Z0").size() == 1 && graphTimes[0] >= 0 && graphTimes[1] >= 0);
        }
    }

    static void testTwoElementReversePreserved() {
        Request[] seed = BenchmarkRunner.generateRequests(2, BenchmarkRunner.CONDITION_REVERSE, BenchmarkRunner.DEFAULT_SEED);
        checkTrue("boundary N=2 REVERSE_SORTED starts as [2, 1] (expects true)",
            seed[0].getRequestId() == 2 && seed[1].getRequestId() == 1);

        ArrayList<SortResult<Request>> results = BenchmarkRunner.benchmarkSorts(seed, ascComparator);
        checkTrue("boundary N=2 original seed remains [2, 1] (expects true)",
            seed[0].getRequestId() == 2 && seed[1].getRequestId() == 1);

        boolean allAsc = true;
        for (int r = 0; r < results.size(); r++) {
            Request[] sorted = results.get(r).sortedArray;
            if (sorted[0].getRequestId() != 1 || sorted[1].getRequestId() != 2) {
                allAsc = false;
            }
        }
        checkTrue("boundary N=2 all 5 sorted copies are [1, 2] (expects true)", allAsc);
    }

    // Sorted IDs create a one-sided BST chain, so verify the larger-stack thread avoids overflow
    static void testSkewedSortedBstBenchmark() {
        Request[] sorted1500 = BenchmarkRunner.generateRequests(1500, BenchmarkRunner.CONDITION_SORTED, BenchmarkRunner.DEFAULT_SEED);
        long[] sortedTimes = BenchmarkRunner.benchmarkCustomStructures(sorted1500);
        checkTrue("boundary skewed SORTED N=1500 BST completes (expects >= 0)", sortedTimes[4] >= 0);

        Request[] reverse1500 = BenchmarkRunner.generateRequests(1500, BenchmarkRunner.CONDITION_REVERSE, BenchmarkRunner.DEFAULT_SEED);
        long[] reverseTimes = BenchmarkRunner.benchmarkCustomStructures(reverse1500);
        checkTrue("boundary skewed REVERSE_SORTED N=1500 BST completes (expects >= 0)", reverseTimes[4] >= 0);
    }

    static void testInvalidGenerationInputs() {
        checkThrows("generateRequests size 0 (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.generateRequests(0, BenchmarkRunner.CONDITION_RANDOM, 1L);
            }
        });
        checkThrows("generateRequests negative size (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.generateRequests(-10, BenchmarkRunner.CONDITION_SORTED, 1L);
            }
        });
        checkThrows("generateRequests null condition (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.generateRequests(10, null, 1L);
            }
        });
        checkThrows("generateRequests unknown condition (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.generateRequests(10, "SHUFFLED", 1L);
            }
        });
        checkThrows("generateZoneGraph size 0 (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.generateZoneGraph(0, BenchmarkRunner.CONDITION_RANDOM, 1L);
            }
        });
        checkThrows("generateZoneGraph null condition (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.generateZoneGraph(5, null, 1L);
            }
        });
    }

    static void testInvalidBenchmarkInputs() {
        final Request[] valid = BenchmarkRunner.generateRequests(5, BenchmarkRunner.CONDITION_SORTED, 1L);
        final Graph validGraph = BenchmarkRunner.generateZoneGraph(5, BenchmarkRunner.CONDITION_SORTED, 1L);

        checkThrows("benchmarkSorts null array (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.benchmarkSorts(null, ascComparator);
            }
        });
        checkThrows("benchmarkSorts null comparator (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.benchmarkSorts(valid, null);
            }
        });
        checkThrows("benchmarkSearches null dataset (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.benchmarkSearches(null, BenchmarkRunner.CONDITION_SORTED, ascComparator);
            }
        });
        checkThrows("benchmarkSearches empty dataset (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.benchmarkSearches(new Request[]{}, BenchmarkRunner.CONDITION_SORTED, ascComparator);
            }
        });
        checkThrows("benchmarkSearches null condition (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.benchmarkSearches(valid, null, ascComparator);
            }
        });
        checkThrows("benchmarkSearches null comparator (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.benchmarkSearches(valid, BenchmarkRunner.CONDITION_SORTED, null);
            }
        });
        checkThrows("benchmarkCustomStructures null dataset (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.benchmarkCustomStructures(null);
            }
        });
        checkThrows("benchmarkCustomStructures empty dataset (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.benchmarkCustomStructures(new Request[]{});
            }
        });
        checkThrows("benchmarkCustomStructures null element (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                Request[] bad = new Request[]{valid[0], null, valid[2]};
                BenchmarkRunner.benchmarkCustomStructures(bad);
            }
        });
        checkThrows("benchmarkGraphTraversals null graph (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.benchmarkGraphTraversals(null, "Z0");
            }
        });
        checkThrows("benchmarkGraphTraversals null start zone (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.benchmarkGraphTraversals(validGraph, null);
            }
        });
        checkThrows("benchmarkGraphTraversals unknown start zone (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.benchmarkGraphTraversals(validGraph, "Z999");
            }
        });
        checkThrows("runBenchmarksForSizes null array (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.runBenchmarksForSizes(null);
            }
        });
        checkThrows("runBenchmarksForSizes empty array (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.runBenchmarksForSizes(new int[]{});
            }
        });
        checkThrows("runBenchmarksForSizes zero element (expects exception)", new BenchmarkCheckAction() {
            public void run() {
                BenchmarkRunner.runBenchmarksForSizes(new int[]{100, 0});
            }
        });
    }

    static boolean isStrictlyAscending(Request[] array) {
        for (int i = 1; i < array.length; i++) {
            if (array[i - 1].getRequestId() >= array[i].getRequestId()) {
                return false;
            }
        }
        return true;
    }

    static boolean isStrictlyDescending(Request[] array) {
        for (int i = 1; i < array.length; i++) {
            if (array[i - 1].getRequestId() <= array[i].getRequestId()) {
                return false;
            }
        }
        return true;
    }

    static boolean sameIdSequence(Request[] first, Request[] second) {
        if (first.length != second.length) {
            return false;
        }
        for (int i = 0; i < first.length; i++) {
            if (first[i].getRequestId() != second[i].getRequestId()) {
                return false;
            }
        }
        return true;
    }

    static boolean matchesSnapshot(Request[] current, Request[] refSnapshot, int[] idSnapshot) {
        if (current.length != refSnapshot.length) {
            return false;
        }
        for (int i = 0; i < current.length; i++) {
            if (current[i] != refSnapshot[i]) {
                return false;
            }
            if (current[i].getRequestId() != idSnapshot[i]) {
                return false;
            }
        }
        return true;
    }

    static void checkTrue(String label, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS: " + label);
        } else {
            failed++;
            System.out.println("FAIL: " + label);
        }
    }

    static void checkThrows(String label, BenchmarkCheckAction action) {
        try {
            action.run();
            failed++;
            System.out.println("FAIL: " + label + " (no exception thrown)");
        } catch (IllegalArgumentException ex) {
            passed++;
            System.out.println("PASS: " + label);
        } catch (Exception ex) {
            failed++;
            System.out.println("FAIL: " + label + " (unexpected " + ex.getClass().getSimpleName() + ")");
        }
    }
}

interface BenchmarkCheckAction {
    void run();
}
