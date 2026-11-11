package org.example.simulation;

public record SimulationConfig(
        int sourceCount,
        int deviceCount,
        int bufferCapacity,
        double generationDuration,
        double minArrivalInterval,
        double maxArrivalInterval,
        double meanServiceTime
) {}
