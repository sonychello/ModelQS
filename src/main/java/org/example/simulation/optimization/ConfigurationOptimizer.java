
package org.example.simulation.optimization;

import org.example.simulation.Simulation;
import org.example.simulation.SimulationConfig;
import org.example.simulation.SimulationResult;

import org.example.simulation.optimization.OptimizationData.AverageMetrics;
import org.example.simulation.optimization.OptimizationData.FoundConfiguration;
import org.example.simulation.optimization.OptimizationData.GraphSample;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ConfigurationOptimizer {

    public static final int MAX_ITERATIONS = 100_000_000;

    private static final int MAX_BUFFER_CAPACITY = 20;
    private static final int MAX_DEVICE_COUNT = 20;
    private static final int MAX_SOURCE_COUNT = 20;

    private static final double MAX_REJECTION_PROBABILITY = 0.1;
    private static final double MAX_AVERAGE_SYSTEM_TIME = 60.0;
    private static final double MIN_DEVICE_UTILIZATION = 0.9;

    private static final double MIN_PARAMETER = 5.0;
    private static final double MAX_PARAMETER = 60.0;

    private static final double INITIAL_STEP = 5.0;
    private static final double MIN_STEP = 0.1;
    private static final double MAX_STEP = 15.0;
    private static final double TARGET_CHANGE = 0.1;

    private final OptimizationCriteria criteria;
    private final OptimizationReportWriter reportWriter;

    public ConfigurationOptimizer() {

        criteria = new OptimizationCriteria(
                MAX_REJECTION_PROBABILITY,
                MAX_AVERAGE_SYSTEM_TIME,
                MIN_DEVICE_UTILIZATION
        );

        reportWriter = new OptimizationReportWriter();
    }

    // ------------------------------------------------------------
    // ЗАПУСК ОПТИМИЗАЦИИ
    // ------------------------------------------------------------

    public void start() {

        OptimizationResult result = runOptimization();

        criteria.sortConfigurations(
                result.successfulConfigurations()
        );

        reportWriter.printLeaders(result);

        System.out.println(
                "\nКоличество выполненных итераций: "
                        + result.iteration()
        );

        if (result.iterationLimitReached()) {
            System.out.println("Достигнут лимит итераций.");
        }

        try {

            reportWriter.saveAll(result);

        } catch (IOException e) {

            System.err.println(
                    "Не удалось сохранить результаты: "
                            + e.getMessage()
            );
        }
    }

    // ------------------------------------------------------------
    // ОСНОВНОЙ АЛГОРИТМ
    // ------------------------------------------------------------

    private OptimizationResult runOptimization() {

        int iteration = 0;

        List<FoundConfiguration> successfulConfigurations =
                new ArrayList<>();

        List<GraphSample> graphSamples =
                new ArrayList<>();

        boolean iterationLimitReached = false;

        double arrivalMean = MIN_PARAMETER;
        double arrivalStep = INITIAL_STEP;

        AverageMetrics previousArrivalMetrics = null;

        while (arrivalMean <= MAX_PARAMETER
                && !iterationLimitReached) {

            System.out.printf(
                    "\n========== Средний интервал генерации: %.2f ==========%n",
                    arrivalMean
            );

            AverageMetrics arrivalMetrics =
                    new AverageMetrics();

            double serviceMean = MIN_PARAMETER;
            double serviceStep = INITIAL_STEP;

            AverageMetrics previousServiceMetrics = null;

            boolean arrivalSweepCompleted = true;

            while (serviceMean <= MAX_PARAMETER) {

                System.out.printf(
                        "\n--- Среднее время обслуживания: %.2f ---\n",
                        serviceMean
                );

                AverageMetrics serviceMetrics =
                        new AverageMetrics();

                boolean discreteSweepCompleted = true;

                discreteSearch:
                for (int sourceCount = MAX_SOURCE_COUNT;
                     sourceCount >= 1;
                     sourceCount--) {

                    for (int deviceCount = 1;
                         deviceCount <= MAX_DEVICE_COUNT;
                         deviceCount++) {

                        for (int bufferCapacity = 1;
                             bufferCapacity <= MAX_BUFFER_CAPACITY;
                             bufferCapacity++) {

                            if (iteration >= MAX_ITERATIONS) {

                                discreteSweepCompleted = false;
                                break discreteSearch;
                            }

                            iteration++;

                            double minArrival =
                                    arrivalMean * 2.0 / 3.0;

                            double maxArrival =
                                    arrivalMean * 4.0 / 3.0;

                            SimulationConfig config =
                                    new SimulationConfig(
                                            sourceCount,
                                            deviceCount,
                                            bufferCapacity,
                                            1000,
                                            minArrival,
                                            maxArrival,
                                            serviceMean,
                                            10000
                                    );

                            Simulation simulation =
                                    new Simulation(config);

                            SimulationResult result =
                                    simulation.run();

                            serviceMetrics.add(result);
                            arrivalMetrics.add(result);

                            double rejection =
                                    result.rejectionProbability();

                            double systemTime =
                                    result.averageSystemTime();

                            double utilization =
                                    result.averageDeviceUtilization();

                            collectGraphSamples(
                                    graphSamples,
                                    sourceCount,
                                    deviceCount,
                                    bufferCapacity,
                                    arrivalMean,
                                    serviceMean,
                                    rejection,
                                    systemTime,
                                    utilization
                            );

                            if (criteria.isSuccessful(result)) {

                                successfulConfigurations.add(
                                        new FoundConfiguration(
                                                result,
                                                simulation,
                                                arrivalMean
                                        )
                                );
                            }
                        }
                    }
                }

                if (!discreteSweepCompleted) {

                    arrivalSweepCompleted = false;
                    iterationLimitReached = true;
                    break;
                }

                if (previousServiceMetrics != null) {

                    serviceStep = adaptStep(
                            serviceStep,
                            previousServiceMetrics,
                            serviceMetrics
                    );
                }

                previousServiceMetrics = serviceMetrics;

                if (serviceMean >= MAX_PARAMETER) {
                    break;
                }

                serviceMean = Math.min(
                        serviceMean + serviceStep,
                        MAX_PARAMETER
                );
            }

            if (arrivalSweepCompleted
                    && previousArrivalMetrics != null) {

                arrivalStep = adaptStep(
                        arrivalStep,
                        previousArrivalMetrics,
                        arrivalMetrics
                );
            }

            if (!arrivalSweepCompleted) {
                break;
            }

            previousArrivalMetrics = arrivalMetrics;

            if (arrivalMean >= MAX_PARAMETER) {
                break;
            }

            arrivalMean = Math.min(
                    arrivalMean + arrivalStep,
                    MAX_PARAMETER
            );
        }

        return new OptimizationResult(
                successfulConfigurations,
                graphSamples,
                iteration,
                iterationLimitReached
        );
    }

    // ------------------------------------------------------------
    // СБОР ДАННЫХ ДЛЯ ГРАФИКОВ
    // ------------------------------------------------------------

    private void collectGraphSamples(
            List<GraphSample> samples,
            int sourceCount,
            int deviceCount,
            int bufferCapacity,
            double arrivalMean,
            double serviceMean,
            double rejection,
            double systemTime,
            double utilization
    ) {

        // Дискретные параметры при фиксированных
        // непрерывных параметрах = 5.

        if (arrivalMean == MIN_PARAMETER
                && serviceMean == MIN_PARAMETER) {

            // Изменение количества источников.
            if (deviceCount == 10
                    && bufferCapacity == 10) {

                samples.add(createSample(
                        "Источники",
                        "sourceCount",
                        sourceCount,
                        sourceCount,
                        deviceCount,
                        bufferCapacity,
                        arrivalMean,
                        serviceMean,
                        rejection,
                        systemTime,
                        utilization
                ));
            }

            // Изменение количества приборов.
            if (sourceCount == 10
                    && bufferCapacity == 10) {

                samples.add(createSample(
                        "Приборы",
                        "deviceCount",
                        deviceCount,
                        sourceCount,
                        deviceCount,
                        bufferCapacity,
                        arrivalMean,
                        serviceMean,
                        rejection,
                        systemTime,
                        utilization
                ));
            }

            // Изменение размера буфера.
            if (sourceCount == 10
                    && deviceCount == 10) {

                samples.add(createSample(
                        "Буфер",
                        "bufferCapacity",
                        bufferCapacity,
                        sourceCount,
                        deviceCount,
                        bufferCapacity,
                        arrivalMean,
                        serviceMean,
                        rejection,
                        systemTime,
                        utilization
                ));
            }
        }

        // Изменение среднего интервала генерации.
        if (sourceCount == 10
                && deviceCount == 10
                && bufferCapacity == 10
                && serviceMean == MIN_PARAMETER) {

            samples.add(createSample(
                    "Интервал генерации",
                    "arrivalMean",
                    arrivalMean,
                    sourceCount,
                    deviceCount,
                    bufferCapacity,
                    arrivalMean,
                    serviceMean,
                    rejection,
                    systemTime,
                    utilization
            ));
        }

        // Изменение среднего времени обслуживания.
        if (sourceCount == 10
                && deviceCount == 10
                && bufferCapacity == 10
                && arrivalMean == MIN_PARAMETER) {

            samples.add(createSample(
                    "Время обслуживания",
                    "serviceMean",
                    serviceMean,
                    sourceCount,
                    deviceCount,
                    bufferCapacity,
                    arrivalMean,
                    serviceMean,
                    rejection,
                    systemTime,
                    utilization
            ));
        }
    }

    private GraphSample createSample(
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
    ) {

        return new GraphSample(
                series,
                changedParameter,
                changedValue,
                sourceCount,
                deviceCount,
                bufferCapacity,
                arrivalMean,
                serviceMean,
                rejection,
                systemTime,
                utilization
        );
    }

    // ------------------------------------------------------------
    // АДАПТАЦИЯ ШАГА
    // ------------------------------------------------------------

    private double adaptStep(
            double currentStep,
            AverageMetrics previous,
            AverageMetrics current
    ) {

        double rejectionChange = relativeChange(
                previous.averageRejection(),
                current.averageRejection()
        );

        double systemTimeChange = relativeChange(
                previous.averageSystemTime(),
                current.averageSystemTime()
        );

        double utilizationChange = relativeChange(
                previous.averageUtilization(),
                current.averageUtilization()
        );

        double averageChange = (
                rejectionChange
                        + systemTimeChange
                        + utilizationChange
        ) / 3.0;

        if (averageChange < TARGET_CHANGE) {

            return Math.min(
                    currentStep * 1.5,
                    MAX_STEP
            );
        }

        return Math.max(
                currentStep / 2.0,
                MIN_STEP
        );
    }

    private double relativeChange(
            double previous,
            double current
    ) {

        if (previous == 0.0) {

            return current == 0.0
                    ? 0.0
                    : 1.0;
        }

        return Math.abs(current - previous)
                / Math.abs(previous);
    }
}
