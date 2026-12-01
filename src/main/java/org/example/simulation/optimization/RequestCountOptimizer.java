
package org.example.simulation.optimization;

import org.example.simulation.Simulation;
import org.example.simulation.SimulationConfig;
import org.example.simulation.SimulationResult;

import java.util.Locale;

public class RequestCountOptimizer {

    private static final double T_ALPHA = 1.643;
    private static final double DELTA = 0.1;

    private static final int MAX_ITERATIONS = 100;

    private final SimulationConfig initialConfig;

    public RequestCountOptimizer(SimulationConfig config) {
        this.initialConfig = config;
    }

    public void start() {

        // Пробный запуск
        Simulation firstSimulation = new Simulation(initialConfig);
        SimulationResult firstResult = firstSimulation.run();

        double previousP = firstResult.rejectionProbability();

        if (previousP <= 0 || previousP >= 1) {
            System.out.println(
                    "Невозможно определить необходимое количество заявок. "
                            + "Вероятность отказа пробного запуска: " + previousP
            );
            return;
        }

        // Первоначальный расчёт количества заявок
        int requestCount = calculateRequestCount(previousP);

        SimulationResult result = null;
        Simulation simulation = null;
        int actualRequestCount = 0;

        // Повторение эксперимента до достижения точности
        for (int i = 0; i < MAX_ITERATIONS; i++) {

            SimulationConfig config = new SimulationConfig(
                    initialConfig.sourceCount(),
                    initialConfig.deviceCount(),
                    initialConfig.bufferCapacity(),
                    Double.MAX_VALUE,
                    initialConfig.minArrivalInterval(),
                    initialConfig.maxArrivalInterval(),
                    initialConfig.meanServiceTime(),
                    requestCount
            );

            simulation = new Simulation(config);
            result = simulation.run();

            actualRequestCount =
                    simulation.getTotalGeneratedRequests();

            double currentP = result.rejectionProbability();

            // Проверка корректности полученной вероятности
            if (currentP <= 0 || currentP >= 1) {
                System.out.println(
                        "Не удалось продолжить подбор: "
                                + "вероятность отказа равна " + currentP
                );
                return;
            }

            // Проверка относительной разницы вероятностей
            double relativeDifference =
                    Math.abs(previousP - currentP) / previousP;

            if (relativeDifference < DELTA) {
                printResult(
                        config,
                        result,
                        actualRequestCount
                );
                return;
            }

            // Новая оценка вероятности отказа
            previousP = currentP;

            // Пересчёт необходимого количества заявок
            requestCount = calculateRequestCount(previousP);
        }

        System.out.println(
                "Необходимая точность не достигнута за "
                        + MAX_ITERATIONS + " итераций."
        );
    }

    private int calculateRequestCount(double p) {

        double n = T_ALPHA * T_ALPHA * (1 - p)
                / (p * DELTA * DELTA);

        return (int) Math.ceil(n);
    }

    private void printResult(
            SimulationConfig config,
            SimulationResult result,
            int actualRequestCount
    ) {

        System.out.println("\n========================================");
        System.out.println("РЕЗУЛЬТАТЫ МОДЕЛИРОВАНИЯ");
        System.out.println("========================================");

        System.out.println("\nКонфигурация:");

        System.out.println("Количество источников: "
                + config.sourceCount());

        System.out.println("Количество приборов: "
                + config.deviceCount());

        System.out.println("Размер буфера: "
                + config.bufferCapacity());

        System.out.println("Минимальный интервал генерации: "
                + config.minArrivalInterval());

        System.out.println("Максимальный интервал генерации: "
                + config.maxArrivalInterval());

        System.out.println("Среднее время обслуживания: "
                + config.meanServiceTime());

        System.out.println("Рассчитанное количество заявок: "
                + config.requestCount());

        System.out.println("Фактически сгенерировано заявок: "
                + actualRequestCount);

        System.out.println("\nВыходные показатели:");

        System.out.printf(
                Locale.US,
                "Вероятность отказа: %.4f%%%n",
                result.rejectionProbability() * 100
        );

        System.out.printf(
                Locale.US,
                "Среднее время пребывания: %.4f%n",
                result.averageSystemTime()
        );

        System.out.printf(
                Locale.US,
                "Средняя загрузка приборов: %.2f%%%n",
                result.averageDeviceUtilization() * 100
        );

        System.out.printf(
                Locale.US,
                "Общее время моделирования: %.4f%n",
                result.totalModelingTime()
        );
    }
}
