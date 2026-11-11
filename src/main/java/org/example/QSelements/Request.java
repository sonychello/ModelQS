package org.example.QSelements;

import java.sql.Timestamp;

public class Request {
    private final int id;
    private final Source source;
    private final double creationTime;
    private RequestState state;
    private static int nextId = 1;
    private double serviceStartTime;
    private double serviceEndTime;

    public Request(Source source, double creationTime) {
        this.source = source;
        this.creationTime = creationTime;
        state = RequestState.CREATED;
        id = nextId++;
    }

    public int getId() {
        return  id;
    }

    public double getCreationTime() {
        return  creationTime;
    }

    public int getPriority() {
        return  source.getPriority();
    }

    public void setState(RequestState newState) {
        state = newState;
    }

    public Source getSource() {
        return  source;
    }

    public void setServiceStartTime(double time) {
        serviceStartTime = time;
    }

    public void setServiceEndTime(double time) {
        serviceEndTime = time;
    }

    public double getServiceEndTime() {
        return serviceEndTime;
    }

    public double getServiceStartTime() {
        return serviceStartTime;
    }
}
