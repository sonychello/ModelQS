
package org.example.simulation.optimization;

import org.example.simulation.SimulationConfig;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;

public class Top50RequestCountOptimizer {

    private static final String INPUT_FILE = "optimization-results.txt";

    private static final int CONFIGURATION_LIMIT = 50;

    // Параметры пробного моделирования
    private static final double GENERATION_DURATION = 1000.0;
    private static final int INITIAL_REQUEST_COUNT = 10000;

    public void start() {

        Path path = Path.of(INPUT_FILE);

        if (!Files.exists(path)) {
            System.out.println("Файл не найден: " + INPUT_FILE);
            return;
        }

        int count = 0;

        try (BufferedReader reader = Files.newBufferedReader(
                path,
                StandardCharsets.UTF_8
        )) {

            // Пропускаем заголовок
            reader.readLine();

            String line;

            while ((line = reader.readLine()) != null
                    && count < CONFIGURATION_LIMIT) {

                if (line.isBlank()) {
                    continue;
                }

                String[] values = line.split("\\t");

                if (values.length < 5) {
                    System.out.println(
                            "Пропущена некорректная строка: " + line
                    );
                    continue;
                }

                try {
                    SimulationConfig config = createConfig(values);

                    count++;

                    System.out.println("\n\n");
                    System.out.println("########################################");
                    System.out.println("КОНФИГУРАЦИЯ " + count);
                    System.out.println("########################################");

                    new RequestCountOptimizer(config).start();

                } catch (NumberFormatException | ParseException e) {
                    System.out.println(
                            "Не удалось прочитать конфигурацию: " + line
                    );
                }
            }

            System.out.println("\n========================================");
            System.out.println("ОБРАБОТКА ЗАВЕРШЕНА");
            System.out.println("Обработано конфигураций: " + count);
            System.out.println("========================================");

        } catch (IOException e) {
            System.out.println(
                    "Ошибка чтения файла: " + e.getMessage()
            );
        }
    }

    private SimulationConfig createConfig(String[] values)
            throws ParseException {

        NumberFormat numberFormat =
                NumberFormat.getInstance(Locale.forLanguageTag("ru-RU"));

        int sourceCount = Integer.parseInt(values[0].trim());
        int deviceCount = Integer.parseInt(values[1].trim());
        int bufferCapacity = Integer.parseInt(values[2].trim());

        double arrivalMean =
                numberFormat.parse(values[3].trim()).doubleValue();

        double serviceMean =
                numberFormat.parse(values[4].trim()).doubleValue();

        double minArrivalInterval = arrivalMean * 2.0 / 3.0;
        double maxArrivalInterval = arrivalMean * 4.0 / 3.0;

        return new SimulationConfig(
                sourceCount,
                deviceCount,
                bufferCapacity,
                GENERATION_DURATION,
                minArrivalInterval,
                maxArrivalInterval,
                serviceMean,
                INITIAL_REQUEST_COUNT
        );
    }
}
