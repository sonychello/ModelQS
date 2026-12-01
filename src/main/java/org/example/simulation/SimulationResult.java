
package org.example.simulation;

public record SimulationResult(
        SimulationConfig config,
        double rejectionProbability,
        double averageSystemTime,
        double averageDeviceUtilization,
        double totalModelingTime
) {}
