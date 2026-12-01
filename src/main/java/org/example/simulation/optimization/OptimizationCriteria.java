
package org.example.simulation.optimization;

import org.example.simulation.SimulationResult;
import org.example.simulation.optimization.OptimizationData.FoundConfiguration;

import java.util.Comparator;
import java.util.List;

public class OptimizationCriteria {

    private final double maxRejectionProbability;
    private final double maxAverageSystemTime;
    private final double minDeviceUtilization;

    public OptimizationCriteria(
            double maxRejectionProbability,
            double maxAverageSystemTime,
            double minDeviceUtilization
    ) {

        this.maxRejectionProbability = maxRejectionProbability;
        this.maxAverageSystemTime = maxAverageSystemTime;
        this.minDeviceUtilization = minDeviceUtilization;
    }

    // Проверка успешности конфигурации.
    public boolean isSuccessful(SimulationResult result) {

        return result.rejectionProbability()
                <= maxRejectionProbability

                && result.averageSystemTime()
                <= maxAverageSystemTime

                && result.averageDeviceUtilization()
                >= minDeviceUtilization;
    }

    // Сортировка найденных конфигураций.
    public void sortConfigurations(
            List<FoundConfiguration> configurations
    ) {

        configurations.sort(
                Comparator
                        .comparingDouble(
                                (FoundConfiguration c) ->
                                        Math.abs(
                                                1.0 - c.result()
                                                        .averageDeviceUtilization()
                                        )
                        )
                        .thenComparingInt(
                                c -> c.result().config().deviceCount()
                        )
                        .thenComparing(
                                (FoundConfiguration c) ->
                                        c.result().config().sourceCount(),
                                Comparator.reverseOrder()
                        )
                        .thenComparing(
                                (FoundConfiguration c) ->
                                        c.result().config().meanServiceTime(),
                                Comparator.reverseOrder()
                        )
                        .thenComparingInt(
                                c -> c.result().config().bufferCapacity()
                        )
        );
    }
}
