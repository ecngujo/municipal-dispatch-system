package structures;

import java.util.Comparator;
import model.Request;

public class RequestPriorityComparator implements Comparator<Request> {

    public int compare(Request a, Request b) {
        if (a.getUrgencyLevel() != b.getUrgencyLevel()) {
            // Higher urgencyLevel comes first
            return Integer.compare(b.getUrgencyLevel(), a.getUrgencyLevel());
        }
        if (a.getCreatedAt() != b.getCreatedAt()) {
            // Earlier createdAt timestamp comes first on tie
            return Long.compare(a.getCreatedAt(), b.getCreatedAt());
        }
        return Integer.compare(a.getRequestId(), b.getRequestId());
    }
}
