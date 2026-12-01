package org.example.simulation;

public class SimulationConfig {
    private int sourceCount;
    private int deviceCount;
    private int bufferCapacity;
    private double generationDuration;
    private double minArrivalInterval;
    private double maxArrivalInterval;
    private double meanServiceTime;
    private int requestCount;

    public SimulationConfig(
            int sourceCount,
            int deviceCount,
            int bufferCapacity,
            double generationDuration,
            double minArrivalInterval,
            double maxArrivalInterval,
            double meanServiceTime,
            int requestCount
    ) {
        this.sourceCount = sourceCount;
        this.deviceCount = deviceCount;
        this.bufferCapacity = bufferCapacity;
        this.generationDuration = generationDuration;
        this.minArrivalInterval = minArrivalInterval;
        this.maxArrivalInterval = maxArrivalInterval;
        this.meanServiceTime = meanServiceTime;
        this.requestCount = requestCount;
    }

    public int sourceCount() {
        return sourceCount;
    }

    public void setSourceCount(int sourceCount) {
        this.sourceCount = sourceCount;
    }

    public int deviceCount() {
        return deviceCount;
    }

    public void setDeviceCount(int deviceCount) {
        this.deviceCount = deviceCount;
    }

    public int bufferCapacity() {
        return bufferCapacity;
    }

    public void setBufferCapacity(int bufferCapacity) {
        this.bufferCapacity = bufferCapacity;
    }

    public double generationDuration() {
        return generationDuration;
    }

    public void setGenerationDuration(double generationDuration) {
        this.generationDuration = generationDuration;
    }

    public double minArrivalInterval() {
        return minArrivalInterval;
    }

    public void setMinArrivalInterval(double minArrivalInterval) {
        this.minArrivalInterval = minArrivalInterval;
    }

    public double maxArrivalInterval() {
        return maxArrivalInterval;
    }

    public void setMaxArrivalInterval(double maxArrivalInterval) {
        this.maxArrivalInterval = maxArrivalInterval;
    }

    public double meanServiceTime() {
        return meanServiceTime;
    }

    public void setMeanServiceTime(double meanServiceTime) {
        this.meanServiceTime = meanServiceTime;
    }

    public int requestCount() {
        return requestCount;
    }

    public void setRequestCount(int requestCount) {
        this.requestCount = requestCount;
    }
}