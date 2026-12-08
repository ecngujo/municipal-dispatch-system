package algorithms;

import java.util.ArrayList;
import java.util.PriorityQueue;
import java.util.Comparator;

public class Graph {

    // Zone names (each zone has an index 0, 1, 2, ...)
    private ArrayList<String> zoneNames;

    // For each zone index, the list of neighbor zone indexes
    private ArrayList<ArrayList<Integer>> neighborIndexes;

    // For each zone index, the list of edge weights (same order as neighborIndexes)
    private ArrayList<ArrayList<Integer>> neighborWeights;

    // true means one-way routes and false means two-way routes
    private boolean directed;

    public Graph() {
        zoneNames = new ArrayList<>();
        neighborIndexes = new ArrayList<>();
        neighborWeights = new ArrayList<>();
        directed = false;
    }

    public Graph(boolean directed) {
        zoneNames = new ArrayList<>();
        neighborIndexes = new ArrayList<>();
        neighborWeights = new ArrayList<>();
        this.directed = directed;
    }

    // Returns the index of a zone, or -1 if not found
    public int indexOf(String zoneId) {
        if (zoneId == null) return -1;
        for (int i = 0; i < zoneNames.size(); i++) {
            if (zoneNames.get(i).equals(zoneId)) {
            	return i;
            }
        }
        return -1;
    }

    public void addZone(String zoneId) {
        if (zoneId == null || zoneId.trim().equals("")) {
            throw new IllegalArgumentException("Zone ID cannot be empty");
        }
        if (indexOf(zoneId) != -1) {
            throw new IllegalArgumentException("Zone already exists: " + zoneId);
        }
        zoneNames.add(zoneId);
        neighborIndexes.add(new ArrayList<Integer>());
        neighborWeights.add(new ArrayList<Integer>());
    }

    public void addRoute(String fromZoneId, String toZoneId, int weight) {
        int from = indexOf(fromZoneId);
        int to = indexOf(toZoneId);

        if (from == -1) throw new IllegalArgumentException("Unknown zone: " + fromZoneId);
        if (to == -1) throw new IllegalArgumentException("Unknown zone: " + toZoneId);
        if (from == to) throw new IllegalArgumentException("Cannot route a zone to itself");
        if (weight <= 0) throw new IllegalArgumentException("Weight must be greater than 0");

        // Check for duplicate route
        ArrayList<Integer> existing = neighborIndexes.get(from);
        for (int i = 0; i < existing.size(); i++) {
            if (existing.get(i) == to) {
                throw new IllegalStateException("Route already exists: " + fromZoneId + " -> " + toZoneId);
            }
        }

        neighborIndexes.get(from).add(to);
        neighborWeights.get(from).add(weight);

        // If undirected, add the reverse route too
        if (!directed) {
            neighborIndexes.get(to).add(from);
            neighborWeights.get(to).add(weight);
        }
    }

    // Returns neighbor zone IDs (names) in the order they were added
    public ArrayList<String> getNeighbors(String zoneId) {
        int idx = indexOf(zoneId);
        if (idx == -1) throw new IllegalArgumentException("Unknown zone: " + zoneId);

        ArrayList<String> result = new ArrayList<>();
        ArrayList<Integer> nbrs = neighborIndexes.get(idx);
        for (int i = 0; i < nbrs.size(); i++) {
            result.add(zoneNames.get(nbrs.get(i)));
        }
        return result;
    }

    public ArrayList<String> bfs(String startZoneId) {
        int start = indexOf(startZoneId);
        if (start == -1) throw new IllegalArgumentException("Unknown zone: " + startZoneId);

        int n = zoneNames.size();
        boolean[] visited = new boolean[n];
        ArrayList<String> order = new ArrayList<>();

        // Simple array queue using head and tail indexes instead of java.util.Queue
        int[] queue = new int[n];
        int head = 0;
        int tail = 0;

        // Mark visited before queuing so the same zone is not added twice
        visited[start] = true;
        queue[tail] = start;
        tail++;

        while (head < tail) {
            int current = queue[head];
            head++;
            order.add(zoneNames.get(current));

            ArrayList<Integer> nbrs = neighborIndexes.get(current);
            for (int i = 0; i < nbrs.size(); i++) {
                int next = nbrs.get(i);
                if (!visited[next]) {
                    visited[next] = true;
                    queue[tail] = next;
                    tail++;
                }
            }
        }
        return order;
    }

	public ArrayList<String> dfs(String startZoneId) {
	    int start = indexOf(startZoneId);
	    if (start == -1) throw new IllegalArgumentException("Unknown zone: " + startZoneId);

	    int n = zoneNames.size();
	    boolean[] visited = new boolean[n];
	    ArrayList<String> order = new ArrayList<>();

	    // Simple array stack instead of java.util.Stack
	    int[] stack = new int[n];
	    int top = -1;

	    // Mark visited when pushing to avoid duplicates in cyclic graphs
	    visited[start] = true;
	    stack[++top] = start;

	    while (top >= 0) {
	        int current = stack[top--];
	        order.add(zoneNames.get(current));

	        // Push neighbors backwards so the first neighbor pops off the stack first
	        ArrayList<Integer> nbrs = neighborIndexes.get(current);
	        for (int i = nbrs.size() - 1; i >= 0; i--) {
	            int next = nbrs.get(i);
	            if (!visited[next]) {
	                visited[next] = true;
	                stack[++top] = next;
	            }
	        }
	    }
	    return order;
	}

    public int shortestDistance(String fromZoneId, String toZoneId) {
	    int from = indexOf(fromZoneId);
	    int to   = indexOf(toZoneId);
	    if (from == -1) throw new IllegalArgumentException("Unknown zone: " + fromZoneId);
	    if (to   == -1) throw new IllegalArgumentException("Unknown zone: " + toZoneId);
	    if (from == to) return 0;

	    // Set every distance to max value except the starting zone at 0
	    int n = zoneNames.size();
	    int INF = Integer.MAX_VALUE;
	    int[] distance = new int[n];
	    for (int i = 0; i < n; i++) distance[i] = INF;
	    distance[from] = 0;

	    // Min-heap holds (zoneIndex, distanceSoFar) and pops the shortest distance next
	    PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(pair -> pair[1]));
	    pq.add(new int[]{from, 0});

	    while (!pq.isEmpty()) {
	        int[] current = pq.poll();
	        int zone = current[0];
	        int dist = current[1];

	        // Skip outdated heap entry if a shorter path was already recorded
	        if (dist > distance[zone]) continue;

	        // Stop right away once the target zone is popped with its shortest distance
	        if (zone == to) return dist;

	        // Check neighbors to see if going through this zone gives a shorter path
	        ArrayList<Integer> nbrs = neighborIndexes.get(zone);
	        ArrayList<Integer> weights = neighborWeights.get(zone);
	        for (int i = 0; i < nbrs.size(); i++) {
	            int next = nbrs.get(i);
	            int w = weights.get(i);
	            int newDist = dist + w;
	            if (newDist < distance[next]) {
	                distance[next] = newDist;
	                pq.add(new int[] { next, newDist });
	            }
	        }
	    }
	    return -1;
	}

    public int size() { return zoneNames.size(); }
    public boolean containsZone(String zoneId) { return indexOf(zoneId) != -1; }
    public ArrayList<String> getZones() { return new ArrayList<>(zoneNames); }
    public boolean isDirected() { return directed; }
}