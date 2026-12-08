package service;

import algorithms.Graph;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import model.Crew;
import model.Request;
import model.ServiceCategory;
import model.Zone;

public class SampleDataLoader {

    public static ArrayList<Zone> loadZones(String filePath) {
        validateFilePath(filePath);
        ArrayList<Zone> zones = new ArrayList<Zone>();
        ArrayList<String> lines = readNonEmptyLines(filePath);

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (i == 0 && line.startsWith("zoneId,")) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length != 3) {
                throw new IllegalArgumentException("Invalid zone CSV row: " + line);
            }
            String zoneId = parts[0].trim();
            String zoneName = parts[1].trim();
            int priorityWeight = parseIntField(parts[2], "priorityWeight", line);
            zones.add(new Zone(zoneId, zoneName, priorityWeight));
        }
        return zones;
    }

    public static int loadRoutes(String filePath, Graph graph) {
        validateFilePath(filePath);
        if (graph == null) {
            throw new IllegalArgumentException("Graph must not be null.");
        }
        ArrayList<String> lines = readNonEmptyLines(filePath);
        int count = 0;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (i == 0 && line.startsWith("fromZoneId,")) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length != 3) {
                throw new IllegalArgumentException("Invalid route CSV row: " + line);
            }
            String fromZoneId = parts[0].trim();
            String toZoneId = parts[1].trim();
            int distanceKm = parseIntField(parts[2], "distanceKm", line);
            graph.addRoute(fromZoneId, toZoneId, distanceKm);
            count++;
        }
        return count;
    }

    public static ArrayList<Crew> loadCrews(String filePath) {
        validateFilePath(filePath);
        ArrayList<Crew> crews = new ArrayList<Crew>();
        ArrayList<String> lines = readNonEmptyLines(filePath);

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (i == 0 && line.startsWith("crewId,")) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length != 6) {
                throw new IllegalArgumentException("Invalid crew CSV row: " + line);
            }
            String crewId = parts[0].trim();
            String name = parts[1].trim();
            ServiceCategory specialty = parseCategory(parts[2], line);
            String currentZoneId = parts[3].trim();
            boolean available = parseBooleanField(parts[4], "available", line);
            int activeWorkload = parseIntField(parts[5], "activeWorkload", line);
            crews.add(new Crew(crewId, name, specialty, currentZoneId, available, activeWorkload));
        }
        return crews;
    }

    public static ArrayList<Request> loadRequests(String filePath) {
        validateFilePath(filePath);
        ArrayList<Request> requests = new ArrayList<Request>();
        ArrayList<String> lines = readNonEmptyLines(filePath);

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (i == 0 && line.startsWith("requestId,")) {
                continue;
            }
            String[] parts = line.split(",", -1);
            if (parts.length != 6) {
                throw new IllegalArgumentException("Invalid request CSV row: " + line);
            }
            int requestId = parseIntField(parts[0], "requestId", line);
            String description = parts[1].trim();
            ServiceCategory category = parseCategory(parts[2], line);
            String zoneId = parts[3].trim();
            int urgencyLevel = parseIntField(parts[4], "urgencyLevel", line);
            long createdAt = parseLongField(parts[5], "createdAt", line);
            requests.add(new Request(requestId, description, category, zoneId, urgencyLevel, createdAt));
        }
        return requests;
    }

    public static void loadAllIntoService(String directoryPath, DispatchService service) {
        validateFilePath(directoryPath);
        if (service == null) {
            throw new IllegalArgumentException("DispatchService must not be null.");
        }
        File dir = new File(directoryPath.trim());
        if (!dir.exists() || !dir.isDirectory()) {
            throw new IllegalArgumentException("Sample data directory not found: " + directoryPath);
        }

        ArrayList<Zone> zones = loadZones(new File(dir, "zones.csv").getPath());
        for (int i = 0; i < zones.size(); i++) {
            service.addZone(zones.get(i));
        }

        loadRoutes(new File(dir, "routes.csv").getPath(), service.getZoneGraph());

        ArrayList<Crew> crews = loadCrews(new File(dir, "crews.csv").getPath());
        for (int i = 0; i < crews.size(); i++) {
            service.addCrew(crews.get(i));
        }

        ArrayList<Request> requests = loadRequests(new File(dir, "requests.csv").getPath());
        for (int i = 0; i < requests.size(); i++) {
            service.submitRequest(requests.get(i));
        }
        // Clear startup loading actions so undo only reverts user actions after launch
        service.clearUndoHistory();
    }

    private static void validateFilePath(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("File path must not be blank.");
        }
    }

    private static ArrayList<String> readNonEmptyLines(String filePath) {
        File file = new File(filePath.trim());
        if (!file.exists() || !file.isFile()) {
            throw new IllegalArgumentException("CSV file not found: " + filePath);
        }

        ArrayList<String> lines = new ArrayList<String>();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            String line = reader.readLine();
            while (line != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                    lines.add(trimmed);
                }
                line = reader.readLine();
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed reading CSV file: " + filePath);
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {
                    // Ignore close failure
                }
            }
        }
        return lines;
    }

    private static int parseIntField(String raw, String fieldName, String line) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing " + fieldName + " in row: " + line);
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid integer for " + fieldName + " in row: " + line);
        }
    }

    private static long parseLongField(String raw, String fieldName, String line) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing " + fieldName + " in row: " + line);
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid long for " + fieldName + " in row: " + line);
        }
    }

    private static boolean parseBooleanField(String raw, String fieldName, String line) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing " + fieldName + " in row: " + line);
        }
        String normalized = raw.trim().toLowerCase();
        if ("true".equals(normalized)) {
            return true;
        }
        if ("false".equals(normalized)) {
            return false;
        }
        throw new IllegalArgumentException("Invalid boolean for " + fieldName + " in row: " + line);
    }

    private static ServiceCategory parseCategory(String raw, String line) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing category in row: " + line);
        }
        try {
            return ServiceCategory.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown ServiceCategory in row: " + line);
        }
    }
}
