
package org.example.simulation.optimization;

import org.example.simulation.Simulation;
import org.example.simulation.SimulationResult;

public class OptimizationData {

    // Найденная конфигурация, её результат,
    // объект моделирования и средний интервал генерации.
    public record FoundConfiguration(
            SimulationResult result,
            Simulation simulation,
            double arrivalMean
    ) {}

    // Одна точка для графика.
    public record GraphSample(
            String series,
            String changedParameter,
            double changedValue,
            int sourceCount,
            int deviceCount,
            int bufferCapacity,
            double arrivalMean,
            double serviceMean,
            double rejection,
            double systemTime,
            double utilization
    ) {}

    // Накопление показателей для адаптации шага.
    public static class AverageMetrics {

        private double rejectionSum;
        private double systemTimeSum;
        private double utilizationSum;
        private int count;

        public void add(SimulationResult result) {

            rejectionSum += result.rejectionProbability();
            systemTimeSum += result.averageSystemTime();
            utilizationSum += result.averageDeviceUtilization();
            count++;
        }

        public double averageRejection() {
            return rejectionSum / count;
        }

        public double averageSystemTime() {
            return systemTimeSum / count;
        }

        public double averageUtilization() {
            return utilizationSum / count;
        }

        public int count() {
            return count;
        }
    }
}
