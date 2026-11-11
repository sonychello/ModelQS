package org.example.QSelements;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Buffer {
    private final int capacity;
    private final List<Request> buffer;

    public Buffer(int capacity) {
        this.capacity = capacity;
        buffer = new ArrayList<>();
    }

    public boolean isFull() {
        return buffer.size() == capacity;
    }

    public boolean isEmpty() {
        return buffer.isEmpty();
    }

    public void addToEnd(Request newRequest) {
        buffer.add(newRequest);
    }

    public void remove(Request request) {
        buffer.remove(request);
    }

    public Request findLowestPriority() {
        return buffer.stream()
                .max(Comparator.comparingInt(Request::getPriority))
                .orElse(null);
    }

    public int findHighPriority() {
        return buffer.stream()
                .min(Comparator.comparingInt(Request::getPriority))
                .map(Request::getPriority)
                .orElse(-1);
    }

    public List<Request> findPriorityRequests() {
        List<Request> list = new ArrayList<>();
        int priority = findHighPriority();
        for (Request request : buffer) {
            if (request.getPriority() == priority) {
                list.add(request);
            }
        }
        buffer.removeAll(list);
        return list;
    }

    public int getState() {
        return buffer.size();
    }

    public int getCapacity() {
        return capacity;
    }
}
