package tests;

import algorithms.Graph;
import java.util.ArrayList;
import java.util.Arrays;

public class GraphTest {

    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args) {
        System.out.println("----- NORMAL TESTS -----");
        testAddZone();
        testGetNeighbors();
        testBfs();
        testDfs();
        testShortestDistance();
        testCheaperIndirectPath();
        testDirectedGraph();

        System.out.println();
        System.out.println("----- BOUNDARY TESTS -----");
        testEmptyGraph();
        testSingleZone();
        testDisconnectedGraph();
        testCycle();
        testNullLookup();

        System.out.println();
        System.out.println("----- INVALID INPUT TESTS -----");
        testDuplicateZone();
        testBadZoneId();
        testBadWeight();
        testDuplicateRoute();
        testSelfLoop();
        testAddRouteUnknownZone();
        testTraversalUnknownZone();
        testShortestDistanceUnknownZone();

        System.out.println();
        System.out.println("GraphTest: " + passed + " passed, " + failed + " failed");
    }

    static Graph makeGraph(boolean directed, String[] zones) {
        Graph g = new Graph(directed);
        for (int i = 0; i < zones.length; i++) {
            g.addZone(zones[i]);
        }
        return g;
    }

    static void testAddZone() {
        Graph g = makeGraph(false, new String[] {"Z1", "Z2"});

        checkInt("addZone: size after 2 zones", g.size(), 2);
        check(g.containsZone("Z1"), "addZone: contains Z1 (expects true)");
        check(g.containsZone("Z2"), "addZone: contains Z2 (expects true)");
        checkOrder("addZone: getZones order", g.getZones(), new String[] {"Z1", "Z2"});
        check(!g.isDirected(), "Graph(): default is undirected (expects false)");
    }

    static void testGetNeighbors() {
        Graph g = makeGraph(false, new String[] {"A", "B", "C"});
        g.addRoute("A", "B", 3);
        g.addRoute("A", "C", 7);

        checkOrder("getNeighbors: A", g.getNeighbors("A"), new String[] {"B", "C"});
        checkOrder("getNeighbors: B, undirected", g.getNeighbors("B"), new String[] {"A"});
    }

    // Tree used by BFS and DFS: 1 connects to 2 and 3, and 2 connects to 4
    static Graph makeTree() {
        Graph g = makeGraph(false, new String[] {"1", "2", "3", "4"});
        g.addRoute("1", "2", 1);
        g.addRoute("1", "3", 1);
        g.addRoute("2", "4", 1);
        return g;
    }

    static void testBfs() {
        Graph g = makeTree();
        checkOrder("bfs: tree from 1", g.bfs("1"), new String[] {"1", "2", "3", "4"});
        checkOrder("bfs: tree from 4", g.bfs("4"), new String[] {"4", "2", "1", "3"});
    }

    static void testDfs() {
        Graph g = makeTree();
        checkOrder("dfs: tree from 1", g.dfs("1"), new String[] {"1", "2", "4", "3"});
        checkOrder("dfs: tree from 4", g.dfs("4"), new String[] {"4", "2", "1", "3"});
    }

    static void testShortestDistance() {
        Graph g = makeGraph(false, new String[] {"A", "B", "C", "D"});
        g.addRoute("A", "B", 4);
        g.addRoute("B", "D", 1);
        g.addRoute("A", "C", 10);
        g.addRoute("C", "D", 1);

        checkInt("shortestDistance: A to D via B", g.shortestDistance("A", "D"), 5);
        checkInt("shortestDistance: D to A, undirected", g.shortestDistance("D", "A"), 5);
        checkInt("shortestDistance: A to A", g.shortestDistance("A", "A"), 0);
    }

    static void testCheaperIndirectPath() {
        Graph g = makeGraph(false, new String[] {"A", "B", "C"});
        g.addRoute("A", "B", 10);
        g.addRoute("A", "C", 1);
        g.addRoute("C", "B", 1);

        checkInt("shortestDistance: A to B via C beats direct 10", g.shortestDistance("A", "B"), 2);
    }

    static void testDirectedGraph() {
        Graph g = makeGraph(true, new String[] {"A", "B"});
        g.addRoute("A", "B", 2);

        check(g.isDirected(), "Graph(true): is directed (expects true)");
        checkInt("directed: A to B", g.shortestDistance("A", "B"), 2);
        checkInt("directed: B to A unreachable", g.shortestDistance("B", "A"), -1);
        checkOrder("directed: neighbors of B", g.getNeighbors("B"), new String[]{});
        checkOrder("directed: bfs from B", g.bfs("B"), new String[] {"B"});

        try {
            g.addRoute("B", "A", 3);
            pass("directed: reverse route B to A allowed (expects no exception)");
        } catch (IllegalStateException e) {
            fail("directed: reverse route B to A allowed (expects no exception)");
        }
        checkInt("directed: B to A after reverse route", g.shortestDistance("B", "A"), 3);
    }

    static void testEmptyGraph() {
        Graph g = new Graph();

        checkInt("empty graph: size", g.size(), 0);
        checkOrder("empty graph: getZones", g.getZones(), new String[]{});
        check(!g.containsZone("A"), "empty graph: contains A (expects false)");
        checkInt("empty graph: indexOf A", g.indexOf("A"), -1);

        try {
            g.bfs("A");
            fail("empty graph: bfs (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("empty graph: bfs (expects exception)");
        }
    }

    static void testSingleZone() {
        Graph g = makeGraph(false, new String[] {"A"});

        checkOrder("single zone: bfs", g.bfs("A"), new String[] {"A"});
        checkOrder("single zone: dfs", g.dfs("A"), new String[] {"A"});
        checkOrder("single zone: neighbors", g.getNeighbors("A"), new String[]{});
        checkInt("single zone: A to A", g.shortestDistance("A", "A"), 0);
    }

    static void testDisconnectedGraph() {
        Graph g = makeGraph(false, new String[] {"A", "B", "C", "D"});
        g.addRoute("A", "B", 1);
        g.addRoute("C", "D", 1);

        checkOrder("disconnected: bfs from A", g.bfs("A"), new String[] {"A", "B"});
        checkOrder("disconnected: dfs from C", g.dfs("C"), new String[] {"C", "D"});
        checkInt("disconnected: A to C unreachable", g.shortestDistance("A", "C"), -1);

        Graph noRoutes = makeGraph(false, new String[] {"A", "B"});
        checkInt("no routes: A to B unreachable", noRoutes.shortestDistance("A", "B"), -1);
    }

    static void testCycle() {
        Graph g = makeGraph(false, new String[] {"A", "B", "C"});
        g.addRoute("A", "B", 1);
        g.addRoute("B", "C", 1);
        g.addRoute("C", "A", 1);

        checkOrder("cycle: bfs visits each once", g.bfs("A"), new String[] {"A", "B", "C"});
        checkOrder("cycle: dfs visits each once", g.dfs("A"), new String[] {"A", "B", "C"});
    }

    static void testNullLookup() {
        Graph g = makeGraph(false, new String[] {"A"});
        checkInt("indexOf: null", g.indexOf(null), -1);
        check(!g.containsZone(null), "containsZone: null (expects false)");
    }

    static void testDuplicateZone() {
        Graph g = makeGraph(false, new String[] {"A"});
        try {
            g.addZone("A");
            fail("addZone: duplicate A (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("addZone: duplicate A (expects exception)");
        }
        checkInt("addZone: size after rejected duplicate", g.size(), 1);
    }

    static void testBadZoneId() {
        Graph g = new Graph();
        try {
            g.addZone(null);
            fail("addZone: null (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("addZone: null (expects exception)");
        }
        try {
            g.addZone("");
            fail("addZone: empty string (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("addZone: empty string (expects exception)");
        }
        try {
            g.addZone("   ");
            fail("addZone: spaces only (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("addZone: spaces only (expects exception)");
        }
    }

    static void testBadWeight() {
        Graph g = makeGraph(false, new String[] {"A", "B"});
        try {
            g.addRoute("A", "B", 0);
            fail("addRoute: weight 0 (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("addRoute: weight 0 (expects exception)");
        }
        try {
            g.addRoute("A", "B", -3);
            fail("addRoute: weight -3 (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("addRoute: weight -3 (expects exception)");
        }
        checkOrder("addRoute: rejected routes not added", g.getNeighbors("A"), new String[]{});
    }

    static void testDuplicateRoute() {
        Graph g = makeGraph(false, new String[] {"A", "B"});
        g.addRoute("A", "B", 1);
        try {
            g.addRoute("A", "B", 2);
            fail("addRoute: duplicate A to B (expects exception)");
        } catch (IllegalStateException e) {
            pass("addRoute: duplicate A to B (expects exception)");
        }
        try {
            g.addRoute("B", "A", 2);
            fail("addRoute: B to A, undirected (expects exception)");
        } catch (IllegalStateException e) {
            pass("addRoute: B to A, undirected (expects exception)");
        }
        checkInt("addRoute: weight kept after duplicates", g.shortestDistance("A", "B"), 1);
    }

    static void testSelfLoop() {
        Graph g = makeGraph(false, new String[] {"A"});
        try {
            g.addRoute("A", "A", 1);
            fail("addRoute: A to A (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("addRoute: A to A (expects exception)");
        }
    }

    static void testAddRouteUnknownZone() {
        Graph g = makeGraph(false, new String[] {"A"});
        try {
            g.addRoute("A", "X", 1);
            fail("addRoute: unknown to-zone (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("addRoute: unknown to-zone (expects exception)");
        }
        try {
            g.addRoute("X", "A", 1);
            fail("addRoute: unknown from-zone (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("addRoute: unknown from-zone (expects exception)");
        }
    }

    static void testTraversalUnknownZone() {
        Graph g = makeGraph(false, new String[] {"A"});
        try {
            g.getNeighbors("X");
            fail("getNeighbors: unknown zone (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("getNeighbors: unknown zone (expects exception)");
        }
        try {
            g.bfs("X");
            fail("bfs: unknown zone (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("bfs: unknown zone (expects exception)");
        }
        try {
            g.dfs("X");
            fail("dfs: unknown zone (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("dfs: unknown zone (expects exception)");
        }
    }

    static void testShortestDistanceUnknownZone() {
        Graph g = makeGraph(false, new String[] {"A"});
        try {
            g.shortestDistance("X", "A");
            fail("shortestDistance: unknown from-zone (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("shortestDistance: unknown from-zone (expects exception)");
        }
        try {
            g.shortestDistance("A", "X");
            fail("shortestDistance: unknown to-zone (expects exception)");
        } catch (IllegalArgumentException e) {
            pass("shortestDistance: unknown to-zone (expects exception)");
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
