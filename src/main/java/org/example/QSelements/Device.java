package org.example.QSelements;

public class Device {
    private final int id;
    private boolean free;
    private Request currentRequest;
    private double startTime;

    public Device(int id) {
        this.id = id;
        free = true;
    }

    public int getId() {
        return id;
    }

    public boolean isFree() {
        return free;
    }

    public void startService(Request request, double currentTime) {
        currentRequest = request;
        free = false;
        startTime = currentTime;
        request.setServiceStartTime(currentTime);
        request.setServiceStartTime(currentTime);
    }

    public Request completeService(double currentTime) {
        currentRequest.setState(RequestState.SERVICED);
        free = true;
        Request completedRequest = currentRequest;
        currentRequest = null;
        completedRequest.setServiceEndTime(currentTime);
        return completedRequest;
    }

    public double getStartTime() {
        return startTime;
    }

    public Request getCurrentRequest() {
        return currentRequest;
    }
}
