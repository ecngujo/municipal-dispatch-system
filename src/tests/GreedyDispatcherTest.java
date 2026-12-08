package tests;

import algorithms.Graph;
import algorithms.GreedyDispatcher;
import java.util.ArrayList;
import java.util.Arrays;
import model.Crew;
import model.Request;
import model.ServiceCategory;

public class GreedyDispatcherTest {

    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args) {
        System.out.println("----- NORMAL TESTS -----");
        testNearestMatchingCrew();
        testWorkloadScoreAndTieBreakers();
        testCategoryMismatch();
        testNoAvailableCrews();
        testGreedyMultiStopRoute();

        System.out.println();
        System.out.println("----- BOUNDARY TESTS -----");
        testCrewAtSameZone();
        testUnreachableZoneInDisconnectedAndDirectedGraph();
        testEmptyAndDuplicateBoundaries();

        System.out.println();
        System.out.println("----- INVALID INPUT TESTS -----");
        testSelectBestCrewInvalidInputs();
        testRouteInvalidInputs();

        System.out.println();
        System.out.println("GreedyDispatcherTest: " + passed + " passed, " + failed + " failed");
    }

    static void testNearestMatchingCrew() {
        Graph g = makeConnectedCityGraph();
        Request req = makeRequest(101, ServiceCategory.WATER, "Z4");

        ArrayList<Crew> crews = new ArrayList<Crew>();
        // C01 in Z1 has direct route Z1 to Z4 of 12, but indirect path via Z2 and Z3 costs 7
        crews.add(makeCrew("C01", ServiceCategory.WATER, "Z1", true, 0));
        // C02 in Z3 has direct route Z3 to Z4 of 2
        crews.add(makeCrew("C02", ServiceCategory.WATER, "Z3", true, 0));
        // C03 in Z5 has route Z5 to Z4 of 4
        crews.add(makeCrew("C03", ServiceCategory.WATER, "Z5", true, 0));

        Crew chosen = GreedyDispatcher.selectBestCrew(req, crews, g);
        checkCrew("select nearest matching crew C02 over C01 and C03", chosen, "C02");

        // Remove C02 so C01 competes against C03 via shorter indirect graph path (7 vs 4 means C03 wins)
        crews.remove(1);
        Crew nextChosen = GreedyDispatcher.selectBestCrew(req, crews, g);
        checkCrew("select C03 at distance 4 over C01 at distance 7", nextChosen, "C03");

        // Test indirect graph path beats direct expensive edge
        Graph gIndirect = makeGraph(false, new String[]{"Z1", "Z2", "Z3"});
        gIndirect.addRoute("Z1", "Z3", 20);
        gIndirect.addRoute("Z1", "Z2", 2);
        gIndirect.addRoute("Z2", "Z3", 3);

        Request roadReq = makeRequest(102, ServiceCategory.ROAD, "Z3");
        ArrayList<Crew> indirectCrews = new ArrayList<Crew>();
        indirectCrews.add(makeCrew("C10", ServiceCategory.ROAD, "Z1", true, 0));
        indirectCrews.add(makeCrew("C11", ServiceCategory.ROAD, "Z3", false, 0));
        // Place C12 at distance 6 from Z3 so indirect path cost 5 from Z1 wins
        gIndirect.addZone("Z4");
        gIndirect.addRoute("Z4", "Z3", 6);
        indirectCrews.add(makeCrew("C12", ServiceCategory.ROAD, "Z4", true, 0));

        Crew indirectWinner = GreedyDispatcher.selectBestCrew(roadReq, indirectCrews, gIndirect);
        checkCrew("indirect path cost 5 beats direct distance 6", indirectWinner, "C10");
    }

    static void testWorkloadScoreAndTieBreakers() {
        Graph g = makeGraph(false, new String[]{"Z1", "Z2", "Z3"});
        g.addRoute("Z1", "Z2", 3);
        g.addRoute("Z1", "Z3", 5);

        Request req = makeRequest(201, ServiceCategory.ELECTRICAL, "Z1");

        // C01 closer (distance 3) but workload 4 gives score 7, C02 distance 5 and workload 0 gives score 5
        ArrayList<Crew> workloadCrews = new ArrayList<Crew>();
        workloadCrews.add(makeCrew("C01", ServiceCategory.ELECTRICAL, "Z2", true, 4));
        workloadCrews.add(makeCrew("C02", ServiceCategory.ELECTRICAL, "Z3", true, 0));
        checkInt("computeScore default weight", GreedyDispatcher.computeScore(3, 4), 7);
        checkInt("computeScore custom weight", GreedyDispatcher.computeScore(3, 4, 2), 11);

        Crew chosenDefault = GreedyDispatcher.selectBestCrew(req, workloadCrews, g);
        checkCrew("workload shifts choice to C02 with weight 1", chosenDefault, "C02");

        // With workloadWeight 0, pure shortest distance wins
        Crew chosenZeroWeight = GreedyDispatcher.selectBestCrew(req, workloadCrews, g, 0);
        checkCrew("weight 0 picks pure shortest distance C01", chosenZeroWeight, "C01");

        // Equal combined score breaks tie by smaller distance (C03 dist 3 + load 2 = 5 beats C04 dist 5 + load 0 = 5)
        ArrayList<Crew> sameScoreCrews = new ArrayList<Crew>();
        sameScoreCrews.add(makeCrew("C04", ServiceCategory.ELECTRICAL, "Z3", true, 0));
        sameScoreCrews.add(makeCrew("C03", ServiceCategory.ELECTRICAL, "Z2", true, 2));
        Crew chosenSameScore = GreedyDispatcher.selectBestCrew(req, sameScoreCrews, g);
        checkCrew("equal score tie breaks by shorter distance C03", chosenSameScore, "C03");

        // Equal distance and equal workload tie-break deterministically by crewId regardless of list order
        ArrayList<Crew> tieForward = new ArrayList<Crew>();
        tieForward.add(makeCrew("C09", ServiceCategory.ELECTRICAL, "Z2", true, 1));
        tieForward.add(makeCrew("C02", ServiceCategory.ELECTRICAL, "Z2", true, 1));
        tieForward.add(makeCrew("C05", ServiceCategory.ELECTRICAL, "Z2", true, 1));
        checkCrew("equal distance and workload tie breaks by crewId ascending",
                GreedyDispatcher.selectBestCrew(req, tieForward, g), "C02");

        ArrayList<Crew> tieReverse = new ArrayList<Crew>();
        tieReverse.add(makeCrew("C05", ServiceCategory.ELECTRICAL, "Z2", true, 1));
        tieReverse.add(makeCrew("C02", ServiceCategory.ELECTRICAL, "Z2", true, 1));
        tieReverse.add(makeCrew("C09", ServiceCategory.ELECTRICAL, "Z2", true, 1));
        checkCrew("tie break order independent of input list order",
                GreedyDispatcher.selectBestCrew(req, tieReverse, g), "C02");

        // Equal non-zero distance across different zones breaks ties consistently by crewId
        Graph eqDistGraph = makeGraph(false, new String[]{"Z1", "Z2", "Z3"});
        eqDistGraph.addRoute("Z1", "Z2", 3);
        eqDistGraph.addRoute("Z1", "Z3", 3);

        ArrayList<Crew> multiZoneA = new ArrayList<Crew>();
        multiZoneA.add(makeCrew("C07", ServiceCategory.ELECTRICAL, "Z3", true, 2));
        multiZoneA.add(makeCrew("C03", ServiceCategory.ELECTRICAL, "Z2", true, 2));
        checkCrew("equal distance across Z2 and Z3 breaks tie by crewId ascending",
                GreedyDispatcher.selectBestCrew(req, multiZoneA, eqDistGraph), "C03");

        ArrayList<Crew> multiZoneB = new ArrayList<Crew>();
        multiZoneB.add(makeCrew("C03", ServiceCategory.ELECTRICAL, "Z2", true, 2));
        multiZoneB.add(makeCrew("C07", ServiceCategory.ELECTRICAL, "Z3", true, 2));
        checkCrew("equal distance across Z2 and Z3 independent of list order",
                GreedyDispatcher.selectBestCrew(req, multiZoneB, eqDistGraph), "C03");

        // Unpadded numeric crewIds break ties numerically (C2 before C10)
        ArrayList<Crew> unpaddedIds = new ArrayList<Crew>();
        unpaddedIds.add(makeCrew("C10", ServiceCategory.ELECTRICAL, "Z2", true, 1));
        unpaddedIds.add(makeCrew("C2", ServiceCategory.ELECTRICAL, "Z3", true, 1));
        checkCrew("equal distance and workload prefers C2 over C10",
                GreedyDispatcher.selectBestCrew(req, unpaddedIds, eqDistGraph), "C2");
    }

    static void testCategoryMismatch() {
        Graph g = makeConnectedCityGraph();
        Request req = makeRequest(301, ServiceCategory.SANITATION, "Z1");

        // Closest crews in Z1 and Z2 do not match SANITATION, farther crew in Z5 does match
        ArrayList<Crew> mixedCrews = new ArrayList<Crew>();
        mixedCrews.add(makeCrew("C01", ServiceCategory.WATER, "Z1", true, 0));
        mixedCrews.add(makeCrew("C02", ServiceCategory.ROAD, "Z2", true, 0));
        mixedCrews.add(makeCrew("C03", ServiceCategory.ELECTRICAL, "Z3", true, 0));
        mixedCrews.add(makeCrew("C04", ServiceCategory.SANITATION, "Z5", true, 1));

        Crew matched = GreedyDispatcher.selectBestCrew(req, mixedCrews, g);
        checkCrew("category filter skips closer mismatched crews and picks C04", matched, "C04");

        // All crews mismatched
        ArrayList<Crew> noMatchCrews = new ArrayList<Crew>();
        noMatchCrews.add(makeCrew("C01", ServiceCategory.WATER, "Z1", true, 0));
        noMatchCrews.add(makeCrew("C02", ServiceCategory.PARKS, "Z2", true, 0));

        Crew noneMatched = GreedyDispatcher.selectBestCrew(req, noMatchCrews, g);
        check(noneMatched == null, "no matching specialty crew (expects null)");
    }

    static void testNoAvailableCrews() {
        Graph g = makeConnectedCityGraph();
        Request req = makeRequest(401, ServiceCategory.PARKS, "Z1");

        // Matching crew in Z1 is unavailable, farther matching crew in Z3 is available
        ArrayList<Crew> someBusy = new ArrayList<Crew>();
        someBusy.add(makeCrew("C01", ServiceCategory.PARKS, "Z1", false, 0));
        someBusy.add(makeCrew("C02", ServiceCategory.PARKS, "Z3", true, 2));
        checkCrew("skips unavailable matching crew at distance 0",
                GreedyDispatcher.selectBestCrew(req, someBusy, g), "C02");

        // All matching crews unavailable
        ArrayList<Crew> allBusy = new ArrayList<Crew>();
        allBusy.add(makeCrew("C01", ServiceCategory.PARKS, "Z1", false, 1));
        allBusy.add(makeCrew("C02", ServiceCategory.PARKS, "Z2", false, 0));
        allBusy.add(makeCrew("C03", ServiceCategory.WATER, "Z1", true, 0));
        check(GreedyDispatcher.selectBestCrew(req, allBusy, g) == null,
                "all matching crews unavailable (expects null)");
    }

    static void testGreedyMultiStopRoute() {
        Graph g = makeGraph(false, new String[]{"Z1", "Z2", "Z3", "Z4", "Z5"});
        g.addRoute("Z1", "Z2", 2);
        g.addRoute("Z2", "Z3", 3);
        g.addRoute("Z3", "Z4", 4);
        g.addRoute("Z1", "Z4", 8);
        g.addRoute("Z1", "Z5", 20);
        g.addRoute("Z4", "Z5", 1);

        ArrayList<String> targets = new ArrayList<String>();
        targets.add("Z5");
        targets.add("Z4");
        targets.add("Z2");

        // From Z1: nearest is Z2 (2), then Z4 (7), then Z5 (1), total distance 10
        ArrayList<String> route = GreedyDispatcher.buildGreedyRoute("Z1", targets, g);
        checkOrder("buildGreedyRoute nearest-neighbor sequence",
                route, new String[]{"Z1", "Z2", "Z4", "Z5"});
        checkInt("calculateRouteDistance for greedy route",
                GreedyDispatcher.calculateRouteDistance(route, g), 10);
        checkOrder("buildGreedyRoute does not mutate targets list",
                targets, new String[]{"Z5", "Z4", "Z2"});

        // Equal distance tie-break in route picks lexicographically smaller zoneId
        Graph tieGraph = makeGraph(false, new String[]{"Z1", "Z2", "Z3"});
        tieGraph.addRoute("Z1", "Z2", 4);
        tieGraph.addRoute("Z1", "Z3", 4);
        tieGraph.addRoute("Z2", "Z3", 5);

        ArrayList<String> tieTargets = new ArrayList<String>();
        tieTargets.add("Z3");
        tieTargets.add("Z2");
        checkOrder("buildGreedyRoute breaks equal distance by zoneId ascending",
                GreedyDispatcher.buildGreedyRoute("Z1", tieTargets, tieGraph),
                new String[]{"Z1", "Z2", "Z3"});

        // Request-based route helper
        ArrayList<Request> reqStops = new ArrayList<Request>();
        reqStops.add(makeRequest(501, ServiceCategory.WATER, "Z5"));
        reqStops.add(makeRequest(502, ServiceCategory.ROAD, "Z2"));
        reqStops.add(makeRequest(503, ServiceCategory.PARKS, "Z4"));
        checkOrder("buildRequestRoute matches zone nearest-neighbor order",
                GreedyDispatcher.buildRequestRoute("Z1", reqStops, g),
                new String[]{"Z1", "Z2", "Z4", "Z5"});
    }

    static void testCrewAtSameZone() {
        Graph g = makeConnectedCityGraph();
        Request req = makeRequest(601, ServiceCategory.WATER, "Z2");

        // C05 already in Z2 has distance 0, tied with C02 also in Z2 and same workload
        ArrayList<Crew> crews = new ArrayList<Crew>();
        crews.add(makeCrew("C05", ServiceCategory.WATER, "Z2", true, 1));
        crews.add(makeCrew("C02", ServiceCategory.WATER, "Z2", true, 1));
        crews.add(makeCrew("C01", ServiceCategory.WATER, "Z1", true, 0));

        // C01 has dist 3 + load 0 = 3, C02 and C05 have dist 0 + load 1 = 1, tie broken by C02
        Crew chosen = GreedyDispatcher.selectBestCrew(req, crews, g);
        checkCrew("same-zone crew at distance 0 beats farther idle crew", chosen, "C02");

        // Three same-zone crews at distance 0 break ties identically across input permutations
        String[][] orders = new String[][]{
            {"C08", "C05", "C02"},
            {"C05", "C02", "C08"},
            {"C02", "C08", "C05"}
        };
        for (int p = 0; p < orders.length; p++) {
            ArrayList<Crew> permuted = new ArrayList<Crew>();
            for (int k = 0; k < orders[p].length; k++) {
                permuted.add(makeCrew(orders[p][k], ServiceCategory.WATER, "Z2", true, 1));
            }
            checkCrew("distance 0 tie-break permutation " + (p + 1),
                    GreedyDispatcher.selectBestCrew(req, permuted, g), "C02");
        }

        // Mixed-case crewIds at distance 0 break ties consistently ignoring letter case
        ArrayList<Crew> mixedCase = new ArrayList<Crew>();
        mixedCase.add(makeCrew("C02", ServiceCategory.WATER, "Z2", true, 0));
        mixedCase.add(makeCrew("c01", ServiceCategory.WATER, "Z2", true, 0));
        checkCrew("distance 0 mixed-case tie-break selects c01 over C02",
                GreedyDispatcher.selectBestCrew(req, mixedCase, g), "c01");
    }

    static void testUnreachableZoneInDisconnectedAndDirectedGraph() {
        Graph disconnected = makeGraph(false, new String[]{"Z1", "Z2", "Z3", "Z4"});
        disconnected.addRoute("Z1", "Z2", 2);
        disconnected.addRoute("Z3", "Z4", 3);

        Request reqInZ4 = makeRequest(701, ServiceCategory.ROAD, "Z4");

        // Only matching crew is in Z1, disconnected from Z4
        ArrayList<Crew> unreachableOnly = new ArrayList<Crew>();
        unreachableOnly.add(makeCrew("C01", ServiceCategory.ROAD, "Z1", true, 0));
        check(GreedyDispatcher.selectBestCrew(reqInZ4, unreachableOnly, disconnected) == null,
                "disconnected graph with no reachable crew (expects null)");

        // Unreachable crew in Z1 skipped in favor of reachable crew in Z3
        ArrayList<Crew> mixedReachability = new ArrayList<Crew>();
        mixedReachability.add(makeCrew("C01", ServiceCategory.ROAD, "Z1", true, 0));
        mixedReachability.add(makeCrew("C02", ServiceCategory.ROAD, "Z3", true, 2));
        checkCrew("skips unreachable crew in disconnected component and picks C02",
                GreedyDispatcher.selectBestCrew(reqInZ4, mixedReachability, disconnected), "C02");

        // Directed one-way graph: Z1 -> Z2 only, crew in Z2 cannot reach request in Z1
        Graph directed = makeGraph(true, new String[]{"Z1", "Z2"});
        directed.addRoute("Z1", "Z2", 5);
        Request reqInZ1 = makeRequest(702, ServiceCategory.ELECTRICAL, "Z1");
        ArrayList<Crew> downstreamCrews = new ArrayList<Crew>();
        downstreamCrews.add(makeCrew("C03", ServiceCategory.ELECTRICAL, "Z2", true, 0));
        check(GreedyDispatcher.selectBestCrew(reqInZ1, downstreamCrews, directed) == null,
                "directed graph one-way unreachable zone (expects null)");

        // Multi-stop route omits unreachable stops in disconnected graph
        ArrayList<String> disconnectedStops = new ArrayList<String>();
        disconnectedStops.add("Z3");
        disconnectedStops.add("Z2");
        disconnectedStops.add("Z4");
        checkOrder("buildGreedyRoute visits reachable Z2 and skips unreachable Z3 and Z4",
                GreedyDispatcher.buildGreedyRoute("Z1", disconnectedStops, disconnected),
                new String[]{"Z1", "Z2"});

        ArrayList<String> allUnreachableStops = new ArrayList<String>();
        allUnreachableStops.add("Z3");
        allUnreachableStops.add("Z4");
        checkOrder("buildGreedyRoute with all targets unreachable keeps start zone only",
                GreedyDispatcher.buildGreedyRoute("Z1", allUnreachableStops, disconnected),
                new String[]{"Z1"});

        // calculateRouteDistance returns -1 when a manual route leg is unreachable
        ArrayList<String> brokenRoute = new ArrayList<String>();
        brokenRoute.add("Z1");
        brokenRoute.add("Z2");
        brokenRoute.add("Z4");
        checkInt("calculateRouteDistance with unreachable leg returns -1",
                GreedyDispatcher.calculateRouteDistance(brokenRoute, disconnected), -1);
    }

    static void testEmptyAndDuplicateBoundaries() {
        Graph g = makeConnectedCityGraph();
        Request req = makeRequest(801, ServiceCategory.WATER, "Z1");

        ArrayList<Crew> emptyCrews = new ArrayList<Crew>();
        check(GreedyDispatcher.selectBestCrew(req, emptyCrews, g) == null,
                "empty crew list (expects null)");

        ArrayList<String> emptyTargets = new ArrayList<String>();
        ArrayList<String> startOnlyRoute = GreedyDispatcher.buildGreedyRoute("Z1", emptyTargets, g);
        checkOrder("buildGreedyRoute empty target list", startOnlyRoute, new String[]{"Z1"});
        checkInt("calculateRouteDistance single zone route",
                GreedyDispatcher.calculateRouteDistance(startOnlyRoute, g), 0);

        ArrayList<Request> emptyRequests = new ArrayList<Request>();
        checkOrder("buildRequestRoute empty request list",
                GreedyDispatcher.buildRequestRoute("Z1", emptyRequests, g), new String[]{"Z1"});

        // Duplicate stops and target matching startZoneId are deduplicated
        ArrayList<String> dupTargets = new ArrayList<String>();
        dupTargets.add("Z1");
        dupTargets.add("Z2");
        dupTargets.add("Z2");
        dupTargets.add("Z3");
        checkOrder("buildGreedyRoute deduplicates start zone and repeat stops",
                GreedyDispatcher.buildGreedyRoute("Z1", dupTargets, g),
                new String[]{"Z1", "Z2", "Z3"});

        // Single-zone graph
        Graph singleZone = makeGraph(false, new String[]{"Z1"});
        Crew localCrew = makeCrew("C01", ServiceCategory.WATER, "Z1", true, 0);
        ArrayList<Crew> singleList = new ArrayList<Crew>();
        singleList.add(localCrew);
        checkCrew("single-zone graph selects local crew C01",
                GreedyDispatcher.selectBestCrew(req, singleList, singleZone), "C01");
    }

    static void testSelectBestCrewInvalidInputs() {
        Graph g = makeConnectedCityGraph();
        Request req = makeRequest(901, ServiceCategory.WATER, "Z1");
        ArrayList<Crew> crews = new ArrayList<Crew>();
        crews.add(makeCrew("C01", ServiceCategory.WATER, "Z2", true, 0));

        try {
            GreedyDispatcher.selectBestCrew(null, crews, g);
            fail("selectBestCrew: null request (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("selectBestCrew: null request (expects exception)");
        }

        try {
            GreedyDispatcher.selectBestCrew(req, null, g);
            fail("selectBestCrew: null crew list (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("selectBestCrew: null crew list (expects exception)");
        }

        try {
            GreedyDispatcher.selectBestCrew(req, crews, null);
            fail("selectBestCrew: null graph (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("selectBestCrew: null graph (expects exception)");
        }

        ArrayList<Crew> withNull = new ArrayList<Crew>();
        withNull.add(makeCrew("C01", ServiceCategory.WATER, "Z2", true, 0));
        withNull.add(null);
        try {
            GreedyDispatcher.selectBestCrew(req, withNull, g);
            fail("selectBestCrew: null crew element (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("selectBestCrew: null crew element (expects exception)");
        }

        try {
            GreedyDispatcher.selectBestCrew(req, crews, g, -1);
            fail("selectBestCrew: negative workload weight (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("selectBestCrew: negative workload weight (expects exception)");
        }

        try {
            GreedyDispatcher.computeScore(-1, 0);
            fail("computeScore: negative distance (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("computeScore: negative distance (expects exception)");
        }

        try {
            GreedyDispatcher.computeScore(1, -1);
            fail("computeScore: negative workload (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("computeScore: negative workload (expects exception)");
        }

        try {
            GreedyDispatcher.computeScore(1, 0, -2);
            fail("computeScore: negative weight (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("computeScore: negative weight (expects exception)");
        }

        Request badZoneReq = makeRequest(902, ServiceCategory.WATER, "Z99");
        try {
            GreedyDispatcher.selectBestCrew(badZoneReq, crews, g);
            fail("selectBestCrew: unknown request zone (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("selectBestCrew: unknown request zone (expects exception)");
        }

        ArrayList<Crew> badCrewZone = new ArrayList<Crew>();
        badCrewZone.add(makeCrew("C09", ServiceCategory.WATER, "Z99", true, 0));
        try {
            GreedyDispatcher.selectBestCrew(req, badCrewZone, g);
            fail("selectBestCrew: unknown crew zone (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("selectBestCrew: unknown crew zone (expects exception)");
        }
    }

    static void testRouteInvalidInputs() {
        Graph g = makeConnectedCityGraph();
        ArrayList<String> validTargets = new ArrayList<String>();
        validTargets.add("Z2");

        try {
            GreedyDispatcher.buildGreedyRoute(null, validTargets, g);
            fail("buildGreedyRoute: null start zone (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("buildGreedyRoute: null start zone (expects exception)");
        }

        try {
            GreedyDispatcher.buildGreedyRoute("   ", validTargets, g);
            fail("buildGreedyRoute: blank start zone (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("buildGreedyRoute: blank start zone (expects exception)");
        }

        try {
            GreedyDispatcher.buildGreedyRoute("Z99", validTargets, g);
            fail("buildGreedyRoute: unknown start zone (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("buildGreedyRoute: unknown start zone (expects exception)");
        }

        try {
            GreedyDispatcher.buildGreedyRoute("Z1", null, g);
            fail("buildGreedyRoute: null target list (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("buildGreedyRoute: null target list (expects exception)");
        }

        try {
            GreedyDispatcher.buildGreedyRoute("Z1", validTargets, null);
            fail("buildGreedyRoute: null graph (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("buildGreedyRoute: null graph (expects exception)");
        }

        ArrayList<String> targetWithNull = new ArrayList<String>();
        targetWithNull.add("Z2");
        targetWithNull.add(null);
        try {
            GreedyDispatcher.buildGreedyRoute("Z1", targetWithNull, g);
            fail("buildGreedyRoute: null target element (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("buildGreedyRoute: null target element (expects exception)");
        }

        ArrayList<String> targetUnknown = new ArrayList<String>();
        targetUnknown.add("Z99");
        try {
            GreedyDispatcher.buildGreedyRoute("Z1", targetUnknown, g);
            fail("buildGreedyRoute: unknown target zone (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("buildGreedyRoute: unknown target zone (expects exception)");
        }

        try {
            GreedyDispatcher.buildRequestRoute("Z1", null, g);
            fail("buildRequestRoute: null request list (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("buildRequestRoute: null request list (expects exception)");
        }

        ArrayList<Request> reqWithNull = new ArrayList<Request>();
        reqWithNull.add(null);
        try {
            GreedyDispatcher.buildRequestRoute("Z1", reqWithNull, g);
            fail("buildRequestRoute: null request element (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("buildRequestRoute: null request element (expects exception)");
        }

        try {
            GreedyDispatcher.calculateRouteDistance(null, g);
            fail("calculateRouteDistance: null route (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("calculateRouteDistance: null route (expects exception)");
        }

        try {
            GreedyDispatcher.calculateRouteDistance(new ArrayList<String>(), g);
            fail("calculateRouteDistance: empty route (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("calculateRouteDistance: empty route (expects exception)");
        }

        try {
            GreedyDispatcher.calculateRouteDistance(validTargets, null);
            fail("calculateRouteDistance: null graph (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("calculateRouteDistance: null graph (expects exception)");
        }

        ArrayList<String> routeUnknown = new ArrayList<String>();
        routeUnknown.add("Z1");
        routeUnknown.add("Z99");
        try {
            GreedyDispatcher.calculateRouteDistance(routeUnknown, g);
            fail("calculateRouteDistance: unknown zone in route (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("calculateRouteDistance: unknown zone in route (expects exception)");
        }
    }

    static Graph makeConnectedCityGraph() {
        Graph g = makeGraph(false, new String[]{"Z1", "Z2", "Z3", "Z4", "Z5"});
        g.addRoute("Z1", "Z2", 3);
        g.addRoute("Z2", "Z3", 2);
        g.addRoute("Z3", "Z4", 2);
        g.addRoute("Z1", "Z4", 12);
        g.addRoute("Z4", "Z5", 4);
        g.addRoute("Z2", "Z5", 9);
        return g;
    }

    static Graph makeGraph(boolean directed, String[] zones) {
        Graph g = new Graph(directed);
        for (int i = 0; i < zones.length; i++) {
            g.addZone(zones[i]);
        }
        return g;
    }

    static Crew makeCrew(String crewId, ServiceCategory specialty, String zoneId, boolean available, int workload) {
        return new Crew(crewId, "Crew " + crewId, specialty, zoneId, available, workload);
    }

    static Request makeRequest(int requestId, ServiceCategory category, String zoneId) {
        return new Request(requestId, "Issue " + requestId, category, zoneId, 5, 1000L + requestId);
    }

    static void checkCrew(String label, Crew actual, String expectedCrewId) {
        String message = label + " (expects " + expectedCrewId + ")";
        if (actual != null && actual.getCrewId().equals(expectedCrewId)) {
            pass(message);
        } else {
            String gotId;
            if (actual == null) {
                gotId = "null";
            } else {
                gotId = actual.getCrewId();
            }
            fail(message + " got " + gotId);
        }
    }

    static void checkOrder(String label, ArrayList<String> actual, String[] expected) {
        String message = label + " (expects " + Arrays.toString(expected) + ")";
        if (actual.equals(Arrays.asList(expected))) {
            pass(message);
        } else {
            fail(message + " got " + actual);
        }
    }

    static void checkInt(String label, int actual, int expected) {
        String message = label + " (expects " + expected + ")";
        if (actual == expected) {
            pass(message);
        } else {
            fail(message + " got " + actual);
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
