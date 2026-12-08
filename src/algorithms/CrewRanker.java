package algorithms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.PriorityQueue;
import model.Crew;

// Ranks crews in dispatch readiness order using PriorityQueue and a custom Comparator
public class CrewRanker {

    public static Comparator<Crew> getComparator() {
        return new CrewReadinessComparator();
    }

    public static ArrayList<Crew> rankCrews(ArrayList<Crew> crews) {
        if (crews == null) {
            throw new IllegalArgumentException("Crew list cannot be null");
        }

        PriorityQueue<Crew> pq = new PriorityQueue<Crew>(new CrewReadinessComparator());
        for (int i = 0; i < crews.size(); i++) {
            Crew crew = crews.get(i);
            if (crew == null) {
                throw new IllegalArgumentException("Crew list cannot contain null elements");
            }
            pq.add(crew);
        }

        // Poll items out of the heap in best-to-worst readiness order
        ArrayList<Crew> ranked = new ArrayList<Crew>();
        while (!pq.isEmpty()) {
            ranked.add(pq.poll());
        }
        return ranked;
    }

    public static ArrayList<Crew> rankCrewArray(Crew[] crews) {
        if (crews == null) {
            throw new IllegalArgumentException("Crew array cannot be null");
        }

        PriorityQueue<Crew> pq = new PriorityQueue<Crew>(new CrewReadinessComparator());
        for (int i = 0; i < crews.length; i++) {
            Crew crew = crews[i];
            if (crew == null) {
                throw new IllegalArgumentException("Crew array cannot contain null elements");
            }
            pq.add(crew);
        }

        // Poll items out of the heap in best-to-worst readiness order
        ArrayList<Crew> ranked = new ArrayList<Crew>();
        while (!pq.isEmpty()) {
            ranked.add(pq.poll());
        }
        return ranked;
    }

    public static Crew peekTopCrew(ArrayList<Crew> crews) {
        if (crews == null) {
            throw new IllegalArgumentException("Crew list cannot be null");
        }

        PriorityQueue<Crew> pq = new PriorityQueue<Crew>(new CrewReadinessComparator());
        for (int i = 0; i < crews.size(); i++) {
            Crew crew = crews.get(i);
            if (crew == null) {
                throw new IllegalArgumentException("Crew list cannot contain null elements");
            }
            pq.add(crew);
        }

        return pq.peek();
    }
}

// Orders available crews first, then lowest active workload, then crewId ascending
class CrewReadinessComparator implements Comparator<Crew> {

    public int compare(Crew a, Crew b) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("Crew cannot be null");
        }

        // Available crews always come ahead of unavailable crews
        if (a.isAvailable() != b.isAvailable()) {
            if (a.isAvailable()) {
                return -1;
            }
            return 1;
        }

        if (a.getActiveWorkload() != b.getActiveWorkload()) {
            return Integer.compare(a.getActiveWorkload(), b.getActiveWorkload());
        }

        return a.getCrewId().compareTo(b.getCrewId());
    }
}
