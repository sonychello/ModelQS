package org.example.QSelements;

import java.util.ArrayList;
import java.util.List;

public class RequestsPackage {
    private final int sourceId;
    private final List<Request> requests;

    public RequestsPackage(int sourceId, List<Request> requests) {
        this.requests = requests;
        this.sourceId = sourceId;
    }

    public RequestsPackage(int sourceId, Request request) {
        this.requests = new ArrayList<>();
        requests.add(request);
        this.sourceId = sourceId;
    }

    public boolean isEmpty() {
        return requests.isEmpty();
    }

    public Request getNextRequest() {
        return requests.removeFirst();
    }

    public int getSourceId() { return sourceId; }

}
