
package org.example.simulation.optimization;

import org.example.simulation.Simulation;
import org.example.simulation.SimulationConfig;
import org.example.simulation.SimulationResult;
import org.example.simulation.optimization.OptimizationData.FoundConfiguration;
import org.example.simulation.optimization.OptimizationData.GraphSample;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class OptimizationReportWriter {

    private static final double T_ALPHA = 1.643;
    private static final double DELTA = 0.1;

    private static final int MAX_SOURCE_COUNT = 20;
    private static final int MAX_DEVICE_COUNT = 20;
    private static final int MAX_BUFFER_CAPACITY = 20;

    private static final double MIN_PARAMETER = 5.0;
    private static final double MAX_PARAMETER = 60.0;

    private static final double MAX_REJECTION_PROBABILITY = 0.1;
    private static final double MAX_AVERAGE_SYSTEM_TIME = 60.0;
    private static final double MIN_DEVICE_UTILIZATION = 0.9;

    // Сохранение всех результатов.
    public void saveAll(OptimizationResult result) throws IOException {

        saveResults(result);
        saveGraphSamples(result);
        saveBestConfigurations(result);
        saveSummary(result);

        System.out.println(
                "\nВсе файлы эксперимента успешно сохранены."
        );
    }

    // ------------------------------------------------------------
    // ВЫВОД ПЯТИ ЛУЧШИХ КОНФИГУРАЦИЙ В КОНСОЛЬ
    // ------------------------------------------------------------

    public void printLeaders(OptimizationResult result) {

        int leadersCount = Math.min(
                5,
                result.successfulCount()
        );

        System.out.println(
                "\n========== ПЯТЬ ЛУЧШИХ КОНФИГУРАЦИЙ =========="
        );

        for (int i = 0; i < leadersCount; i++) {

            FoundConfiguration configuration =
                    result.successfulConfigurations().get(i);

            System.out.println(
                    "\n========== КОНФИГУРАЦИЯ №"
                            + (i + 1) + " =========="
            );

            printResult(
                    configuration.result(),
                    configuration.simulation()
            );
        }
    }

    private void printResult(
            SimulationResult result,
            Simulation simulation
    ) {

        SimulationConfig config = result.config();

        System.out.println(
                "\n========== СТАТИСТИКА ПО ИСТОЧНИКАМ И ПРИБОРАМ =========="
        );

        simulation.printStatistic();

        System.out.println("\n========== ПАРАМЕТРЫ КОНФИГУРАЦИИ ==========");

        System.out.println("Количество источников: " + config.sourceCount());
        System.out.println("Количество приборов: " + config.deviceCount());
        System.out.println("Размер буфера: " + config.bufferCapacity());
        System.out.println("Время генерации: " + config.generationDuration());
        System.out.println("Минимальный интервал генерации: " + config.minArrivalInterval());
        System.out.println("Максимальный интервал генерации: " + config.maxArrivalInterval());
        System.out.println("Среднее время обслуживания: " + config.meanServiceTime());
        System.out.println("Количество заявок: " + config.requestCount());

        System.out.println("\nИтоговые показатели:");

        System.out.printf(
                "Вероятность отказа: %.4f%n",
                result.rejectionProbability()
        );

        System.out.printf(
                "Среднее время пребывания заявки: %.2f%n",
                result.averageSystemTime()
        );

        System.out.printf(
                "Средняя загрузка приборов: %.2f%%%n",
                result.averageDeviceUtilization() * 100
        );

        System.out.printf(
                "Время моделирования: %.2f%n",
                result.totalModelingTime()
        );

        System.out.println("========================================");
    }

    // ------------------------------------------------------------
    // СОХРАНЕНИЕ ВСЕХ УСПЕШНЫХ КОНФИГУРАЦИЙ
    // ------------------------------------------------------------

    private void saveResults(OptimizationResult result)
            throws IOException {

        Path filePath = Path.of("optimization-results.txt");

        try (PrintWriter writer = new PrintWriter(
                Files.newBufferedWriter(
                        filePath,
                        StandardCharsets.UTF_8
                )
        )) {

            writer.println(
                    "Источники\tПриборы\tБуфер\t"
                            + "Интервал генерации\tОбслуживание\t"
                            + "Вероятность отказа\tВремя пребывания\tЗагрузка"
            );

            for (FoundConfiguration configuration :
                    result.successfulConfigurations()) {

                SimulationResult simulationResult =
                        configuration.result();

                SimulationConfig config =
                        simulationResult.config();

                writer.printf(
                        Locale.forLanguageTag("ru-RU"),
                        "%d\t%d\t%d\t%.2f\t%.2f\t%.4f\t%.2f\t%.2f%%%n",

                        config.sourceCount(),
                        config.deviceCount(),
                        config.bufferCapacity(),
                        configuration.arrivalMean(),
                        config.meanServiceTime(),
                        simulationResult.rejectionProbability(),
                        simulationResult.averageSystemTime(),
                        simulationResult.averageDeviceUtilization() * 100
                );
            }
        }

        System.out.println(
                "\nРезультаты подбора сохранены: "
                        + filePath.toAbsolutePath()
        );
    }

    // ------------------------------------------------------------
    // СОХРАНЕНИЕ ДАННЫХ ДЛЯ ГРАФИКОВ
    // ------------------------------------------------------------

    private void saveGraphSamples(OptimizationResult result)
            throws IOException {

        Path filePath = Path.of("graph-samples.csv");

        try (PrintWriter writer = new PrintWriter(
                Files.newBufferedWriter(
                        filePath,
                        StandardCharsets.UTF_8
                )
        )) {

            writer.println(
                    "Серия;Изменяемый параметр;Значение;"
                            + "Источники;Приборы;Буфер;"
                            + "Интервал генерации;Обслуживание;"
                            + "Вероятность отказа;Время пребывания;"
                            + "Загрузка"
            );

            for (GraphSample sample : result.graphSamples()) {

                writer.printf(
                        Locale.forLanguageTag("ru-RU"),
                        "%s;%s;%.2f;%d;%d;%d;%.2f;%.2f;%.6f;%.4f;%.4f%n",

                        sample.series(),
                        sample.changedParameter(),
                        sample.changedValue(),
                        sample.sourceCount(),
                        sample.deviceCount(),
                        sample.bufferCapacity(),
                        sample.arrivalMean(),
                        sample.serviceMean(),
                        sample.rejection(),
                        sample.systemTime(),
                        sample.utilization()
                );
            }
        }

        System.out.println(
                "\nДанные для графиков сохранены: "
                        + filePath.toAbsolutePath()
        );
    }

    // ------------------------------------------------------------
    // СОХРАНЕНИЕ ПЯТИ ЛУЧШИХ КОНФИГУРАЦИЙ
    // ------------------------------------------------------------

    private void saveBestConfigurations(OptimizationResult result)
            throws IOException {

        Path filePath = Path.of("best-configurations.txt");

        int leadersCount = Math.min(
                5,
                result.successfulCount()
        );

        try (PrintWriter writer = new PrintWriter(
                Files.newBufferedWriter(
                        filePath,
                        StandardCharsets.UTF_8
                )
        )) {

            writer.println("ПЯТЬ ЛУЧШИХ КОНФИГУРАЦИЙ");
            writer.println("==========================");

            for (int i = 0; i < leadersCount; i++) {

                FoundConfiguration configuration =
                        result.successfulConfigurations().get(i);

                SimulationResult simulationResult =
                        configuration.result();

                SimulationConfig config =
                        simulationResult.config();

                writer.println();
                writer.println("========================================");
                writer.println("КОНФИГУРАЦИЯ №" + (i + 1));
                writer.println("========================================");

                writer.println("\nВходные параметры:");

                writer.println("Количество источников: " + config.sourceCount());
                writer.println("Количество приборов: " + config.deviceCount());
                writer.println("Размер буфера: " + config.bufferCapacity());
                writer.println("Время генерации: " + config.generationDuration());

                writer.printf(
                        Locale.forLanguageTag("ru-RU"),
                        "Средний интервал генерации: %.4f%n",
                        configuration.arrivalMean()
                );

                writer.printf(
                        Locale.forLanguageTag("ru-RU"),
                        "Минимальный интервал генерации: %.4f%n",
                        config.minArrivalInterval()
                );

                writer.printf(
                        Locale.forLanguageTag("ru-RU"),
                        "Максимальный интервал генерации: %.4f%n",
                        config.maxArrivalInterval()
                );

                writer.printf(
                        Locale.forLanguageTag("ru-RU"),
                        "Среднее время обслуживания: %.4f%n",
                        config.meanServiceTime()
                );

                writer.println(
                        "Количество заявок: " + config.requestCount()
                );

                writer.println("\nВыходные характеристики:");

                writer.printf(
                        Locale.forLanguageTag("ru-RU"),
                        "Вероятность отказа: %.6f%n",
                        simulationResult.rejectionProbability()
                );

                writer.printf(
                        Locale.forLanguageTag("ru-RU"),
                        "Среднее время пребывания: %.4f%n",
                        simulationResult.averageSystemTime()
                );

                writer.printf(
                        Locale.forLanguageTag("ru-RU"),
                        "Средняя загрузка приборов: %.4f%%%n",
                        simulationResult.averageDeviceUtilization() * 100
                );

                writer.printf(
                        Locale.forLanguageTag("ru-RU"),
                        "Время моделирования: %.4f%n",
                        simulationResult.totalModelingTime()
                );

                saveRequestCountEstimate(writer, config, simulationResult);

                writer.println(
                        "\nСтатистика по источникам и приборам:"
                );

                writer.println(
                        captureStatistics(configuration.simulation())
                );

                writer.println();
            }
        }

        System.out.println(
                "\nПодробности пяти лучших конфигураций сохранены: "
                        + filePath.toAbsolutePath()
        );
    }

    // ------------------------------------------------------------
    // ОЦЕНКА НЕОБХОДИМОГО КОЛИЧЕСТВА ЗАЯВОК
    // ------------------------------------------------------------

    private void saveRequestCountEstimate(
            PrintWriter writer,
            SimulationConfig config,
            SimulationResult result
    ) {

        double p = result.rejectionProbability();

        writer.println("\nОценка количества реализаций:");

        writer.println(
                "Использованное количество заявок: "
                        + config.requestCount()
        );

        if (p > 0.0 && p < 1.0) {

            double requiredRequests =
                    (T_ALPHA * T_ALPHA * (1.0 - p))
                            / (p * DELTA * DELTA);

            long requiredRequestsRounded =
                    (long) Math.ceil(requiredRequests);

            writer.printf(
                    Locale.forLanguageTag("ru-RU"),
                    "Расчётное необходимое количество заявок: %.2f%n",
                    requiredRequests
            );

            writer.println(
                    "Количество заявок с округлением вверх: "
                            + requiredRequestsRounded
            );

            writer.println(
                    "Достаточность использованного количества заявок: "
                            + (config.requestCount()
                            >= requiredRequestsRounded
                            ? "достаточно по расчётной оценке"
                            : "недостаточно по расчётной оценке")
            );

        } else if (p == 0.0) {

            writer.println(
                    "Расчёт невозможен: наблюдаемая вероятность отказа "
                            + "равна нулю."
            );

            writer.println(
                    "Нулевое значение вероятности отказа в выборке "
                            + "не означает, что истинная вероятность "
                            + "отказа равна нулю."
            );

        } else {

            writer.println(
                    "Расчёт невозможен при наблюдаемой вероятности "
                            + "отказа, равной единице."
            );
        }
    }

    // Захват вывода статистики Simulation.
    private String captureStatistics(Simulation simulation) {

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        PrintStream originalOut = System.out;

        try (PrintStream captureStream = new PrintStream(
                outputStream,
                true,
                StandardCharsets.UTF_8
        )) {

            System.setOut(captureStream);
            simulation.printStatistic();

        } finally {

            System.setOut(originalOut);
        }

        return outputStream.toString(StandardCharsets.UTF_8);
    }

    // ------------------------------------------------------------
    // СОХРАНЕНИЕ СВОДКИ
    // ------------------------------------------------------------

    private void saveSummary(OptimizationResult result)
            throws IOException {

        Path filePath = Path.of("optimization-summary.txt");

        try (PrintWriter writer = new PrintWriter(
                Files.newBufferedWriter(
                        filePath,
                        StandardCharsets.UTF_8
                )
        )) {

            writer.println("СВОДКА ИМИТАЦИОННОГО ЭКСПЕРИМЕНТА");
            writer.println("==================================");

            writer.println(
                    "Количество выполненных итераций: "
                            + result.iteration()
            );

            writer.println(
                    "Количество успешных конфигураций: "
                            + result.successfulCount()
            );

            writer.println(
                    "Максимальное количество итераций: "
                            + ConfigurationOptimizer.MAX_ITERATIONS
            );

            writer.println(
                    "Лимит итераций достигнут: "
                            + (result.iterationLimitReached()
                            ? "да" : "нет")
            );

            writer.println("\nИсследуемые диапазоны:");

            writer.println(
                    "Количество источников: 1 - "
                            + MAX_SOURCE_COUNT
            );

            writer.println(
                    "Количество приборов: 1 - "
                            + MAX_DEVICE_COUNT
            );

            writer.println(
                    "Размер буфера: 1 - "
                            + MAX_BUFFER_CAPACITY
            );

            writer.println(
                    "Средний интервал генерации: "
                            + MIN_PARAMETER + " - " + MAX_PARAMETER
            );

            writer.println(
                    "Среднее время обслуживания: "
                            + MIN_PARAMETER + " - " + MAX_PARAMETER
            );

            writer.println("\nКритерии успешной конфигурации:");

            writer.println(
                    "Вероятность отказа <= "
                            + MAX_REJECTION_PROBABILITY
            );

            writer.println(
                    "Среднее время пребывания <= "
                            + MAX_AVERAGE_SYSTEM_TIME
            );

            writer.println(
                    "Средняя загрузка приборов >= "
                            + MIN_DEVICE_UTILIZATION
            );

            writer.println("\nКоличество заявок в моделировании: 10000");

            writer.println("\nПараметры расчёта количества заявок:");

            writer.println("t_alpha = " + T_ALPHA);
            writer.println("delta = " + DELTA);
        }

        System.out.println(
                "\nСводка эксперимента сохранена: "
                        + filePath.toAbsolutePath()
        );
    }
}
