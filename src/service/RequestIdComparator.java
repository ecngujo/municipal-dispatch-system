package service;

import java.util.Comparator;
import model.Request;

public class RequestIdComparator implements Comparator<Request> {

    public int compare(Request a, Request b) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("Request must not be null.");
        }
        return Integer.compare(a.getRequestId(), b.getRequestId());
    }
}
