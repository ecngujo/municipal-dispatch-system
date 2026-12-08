package algorithms;

import java.util.ArrayList;
import model.Crew;
import model.Request;

// Assigns the best available matching crew and builds greedy multi-stop zone routes
public class GreedyDispatcher {

    public static final int DEFAULT_WORKLOAD_WEIGHT = 1;

    public static int computeScore(int distance, int activeWorkload) {
        return computeScore(distance, activeWorkload, DEFAULT_WORKLOAD_WEIGHT);
    }

    public static int computeScore(int distance, int activeWorkload, int workloadWeight) {
        if (distance < 0) {
            throw new IllegalArgumentException("Distance cannot be negative");
        }
        if (activeWorkload < 0) {
            throw new IllegalArgumentException("Active workload cannot be negative");
        }
        if (workloadWeight < 0) {
            throw new IllegalArgumentException("Workload weight cannot be negative");
        }
        // Lower score wins by combining travel distance with active crew workload
        return distance + (activeWorkload * workloadWeight);
    }

    public static Crew selectBestCrew(Request request, ArrayList<Crew> crews, Graph graph) {
        return selectBestCrew(request, crews, graph, DEFAULT_WORKLOAD_WEIGHT);
    }

    public static Crew selectBestCrew(Request request, ArrayList<Crew> crews, Graph graph, int workloadWeight) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        if (crews == null) {
            throw new IllegalArgumentException("Crew list cannot be null");
        }
        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null");
        }
        if (workloadWeight < 0) {
            throw new IllegalArgumentException("Workload weight cannot be negative");
        }

        String requestZone = request.getZoneId();
        if (!graph.containsZone(requestZone)) {
            throw new IllegalArgumentException("Unknown request zone: " + requestZone);
        }

        for (int i = 0; i < crews.size(); i++) {
            Crew crew = crews.get(i);
            if (crew == null) {
                throw new IllegalArgumentException("Crew list cannot contain null elements");
            }
            if (!graph.containsZone(crew.getCurrentZoneId())) {
                throw new IllegalArgumentException("Unknown crew zone: " + crew.getCurrentZoneId());
            }
        }

        Crew bestCrew = null;
        int bestScore = 0;
        int bestDistance = 0;

        for (int i = 0; i < crews.size(); i++) {
            Crew candidate = crews.get(i);
            // Skip crews that are busy, have the wrong specialty, or cannot reach the zone
            if (!candidate.isAvailable()) {
                continue;
            }
            if (candidate.getSpecialty() != request.getCategory()) {
                continue;
            }

            int distance = graph.shortestDistance(candidate.getCurrentZoneId(), requestZone);
            if (distance < 0) {
                continue;
            }

            int score = computeScore(distance, candidate.getActiveWorkload(), workloadWeight);
            if (bestCrew == null) {
                bestCrew = candidate;
                bestScore = score;
                bestDistance = distance;
            } else {
                if (isBetterCandidate(candidate, score, distance, bestCrew, bestScore, bestDistance)) {
                    bestCrew = candidate;
                    bestScore = score;
                    bestDistance = distance;
                }
            }
        }

        return bestCrew;
    }

    private static boolean isBetterCandidate(
            Crew candidate,
            int candidateScore,
            int candidateDistance,
            Crew currentBest,
            int bestScore,
            int bestDistance) {
        // Break ties by lower score, shorter distance, lower workload, then crewId
        if (candidateScore != bestScore) {
            return candidateScore < bestScore;
        }
        if (candidateDistance != bestDistance) {
            return candidateDistance < bestDistance;
        }
        if (candidate.getActiveWorkload() != currentBest.getActiveWorkload()) {
            return candidate.getActiveWorkload() < currentBest.getActiveWorkload();
        }
        return compareCrewIds(candidate.getCrewId(), currentBest.getCrewId()) < 0;
    }

    // Compare crew IDs naturally by prefix text first and trailing number second so C2 beats C10
    public static int compareCrewIds(String firstId, String secondId) {
        if (firstId == null || secondId == null) {
            throw new IllegalArgumentException("Crew IDs cannot be null");
        }
        String trimmedFirst = firstId.trim();
        String trimmedSecond = secondId.trim();

        int firstDigitIndex = findTrailingDigitStart(trimmedFirst);
        int secondDigitIndex = findTrailingDigitStart(trimmedSecond);

        String firstPrefix = trimmedFirst.substring(0, firstDigitIndex);
        String secondPrefix = trimmedSecond.substring(0, secondDigitIndex);
        int prefixCmp = firstPrefix.compareToIgnoreCase(secondPrefix);
        if (prefixCmp != 0) {
            return prefixCmp;
        }

        // Remove leading zeros and compare digit lengths first so numeric value orders properly
        if (firstDigitIndex < trimmedFirst.length() && secondDigitIndex < trimmedSecond.length()) {
            String firstDigits = stripLeadingZeros(trimmedFirst.substring(firstDigitIndex));
            String secondDigits = stripLeadingZeros(trimmedSecond.substring(secondDigitIndex));
            if (firstDigits.length() != secondDigits.length()) {
                return Integer.compare(firstDigits.length(), secondDigits.length());
            }
            int digitCmp = firstDigits.compareTo(secondDigits);
            if (digitCmp != 0) {
                return digitCmp;
            }
        }

        int ignoreCaseCmp = trimmedFirst.compareToIgnoreCase(trimmedSecond);
        if (ignoreCaseCmp != 0) {
            return ignoreCaseCmp;
        }
        return trimmedFirst.compareTo(trimmedSecond);
    }

    private static int findTrailingDigitStart(String text) {
        int index = text.length();
        while (index > 0 && Character.isDigit(text.charAt(index - 1))) {
            index--;
        }
        return index;
    }

    private static String stripLeadingZeros(String digits) {
        int index = 0;
        while (index < digits.length() - 1 && digits.charAt(index) == '0') {
            index++;
        }
        return digits.substring(index);
    }

    public static ArrayList<String> buildGreedyRoute(String startZoneId, ArrayList<String> targetZones, Graph graph) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null");
        }
        if (startZoneId == null || startZoneId.trim().isEmpty()) {
            throw new IllegalArgumentException("Start zone cannot be null or blank");
        }
        String trimmedStart = startZoneId.trim();
        if (!graph.containsZone(trimmedStart)) {
            throw new IllegalArgumentException("Unknown start zone: " + trimmedStart);
        }
        if (targetZones == null) {
            throw new IllegalArgumentException("Target zone list cannot be null");
        }

        ArrayList<String> remaining = new ArrayList<String>();
        for (int i = 0; i < targetZones.size(); i++) {
            String rawZone = targetZones.get(i);
            if (rawZone == null || rawZone.trim().isEmpty()) {
                throw new IllegalArgumentException("Target zone cannot be null or blank");
            }
            String zone = rawZone.trim();
            if (!graph.containsZone(zone)) {
                throw new IllegalArgumentException("Unknown target zone: " + zone);
            }
            if (!zone.equals(trimmedStart) && !remaining.contains(zone)) {
                remaining.add(zone);
            }
        }

        ArrayList<String> route = new ArrayList<String>();
        route.add(trimmedStart);
        String currentZone = trimmedStart;

        // Repeatedly pick the closest reachable stop from currentZone and stop if none are reachable
        while (!remaining.isEmpty()) {
            int bestIndex = -1;
            int bestDistance = 0;
            String bestZone = null;

            for (int i = 0; i < remaining.size(); i++) {
                String candidateZone = remaining.get(i);
                int distance = graph.shortestDistance(currentZone, candidateZone);
                if (distance < 0) {
                    continue;
                }
                if (bestIndex == -1) {
                    bestIndex = i;
                    bestDistance = distance;
                    bestZone = candidateZone;
                } else {
                    if (distance < bestDistance) {
                        bestIndex = i;
                        bestDistance = distance;
                        bestZone = candidateZone;
                    } else if (distance == bestDistance && candidateZone.compareTo(bestZone) < 0) {
                        bestIndex = i;
                        bestZone = candidateZone;
                    }
                }
            }

            if (bestIndex == -1) {
                break;
            }

            route.add(bestZone);
            currentZone = bestZone;
            remaining.remove(bestIndex);
        }

        return route;
    }

    public static ArrayList<String> buildRequestRoute(String startZoneId, ArrayList<Request> requests, Graph graph) {
        if (requests == null) {
            throw new IllegalArgumentException("Request list cannot be null");
        }

        ArrayList<String> targetZones = new ArrayList<String>();
        for (int i = 0; i < requests.size(); i++) {
            Request request = requests.get(i);
            if (request == null) {
                throw new IllegalArgumentException("Request list cannot contain null elements");
            }
            targetZones.add(request.getZoneId());
        }

        return buildGreedyRoute(startZoneId, targetZones, graph);
    }

    public static int calculateRouteDistance(ArrayList<String> route, Graph graph) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null");
        }
        if (route == null || route.isEmpty()) {
            throw new IllegalArgumentException("Route cannot be null or empty");
        }

        for (int i = 0; i < route.size(); i++) {
            String zone = route.get(i);
            if (zone == null || zone.trim().isEmpty()) {
                throw new IllegalArgumentException("Route cannot contain null or blank zones");
            }
            if (!graph.containsZone(zone.trim())) {
                throw new IllegalArgumentException("Unknown route zone: " + zone);
            }
        }

        int totalDistance = 0;
        for (int i = 0; i < route.size() - 1; i++) {
            int leg = graph.shortestDistance(route.get(i).trim(), route.get(i + 1).trim());
            if (leg < 0) {
                return -1;
            }
            totalDistance += leg;
        }

        return totalDistance;
    }
}
