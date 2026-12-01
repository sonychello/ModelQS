package org.example;

import org.example.simulation.optimization.ConfigurationOptimizer;
import org.example.simulation.Simulation;
import org.example.simulation.SimulationConfig;
import org.example.simulation.optimization.RequestCountOptimizer;
import org.example.simulation.optimization.Top50RequestCountOptimizer;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Выберите режим:");
        System.out.println("1 - пошаговый");
        System.out.println("2 - автоматический");
        System.out.println("3 - подбор параметров");
        System.out.println("4 - подбор количества заявок");
        System.out.println("5 - подбор количества заявок для топ-50 конфигураций");

        int mode = scanner.nextInt();
        scanner.nextLine();

        switch (mode) {
            case 1, 2, 4 -> {
                SimulationConfig config = getConfig(scanner);
                Simulation simulation = new Simulation(config);

                switch (mode) {
                    case 1 -> {
                        System.out.println("Начальное состояние системы:");
                        simulation.getState();

                        while (!simulation.isFinished()) {
                            System.out.println("Нажмите Enter для следующего шага...");
                            scanner.nextLine();
                            simulation.step();
                        }

                        simulation.finishModeling();
                    }
                    case 2 -> {
                        simulation.run();
                        simulation.printStatistic();
                    }
                    case 4 -> new RequestCountOptimizer(config).start();
                }
            }
            case 3 -> new ConfigurationOptimizer().start();
            case 5 -> new Top50RequestCountOptimizer().start();
        }

        scanner.close();
    }



    private static SimulationConfig getConfig(Scanner scanner) {
        System.out.print("Количество источников: ");
        int sourceCount = scanner.nextInt();

        System.out.print("Количество приборов: ");
        int deviceCount = scanner.nextInt();

        System.out.print("Размер буфера: ");
        int bufferSize = scanner.nextInt();

        System.out.print("Время моделирования: ");
        double generationDuration = scanner.nextDouble();

        System.out.print("Минимальный интервал между заявками: ");
        double minArrivalInterval = scanner.nextDouble();

        System.out.print("Максимальный интервал между заявками: ");
        double maxArrivalInterval = scanner.nextDouble();

        System.out.print("Среднее время обслуживания: ");
        double meanServiceTime = scanner.nextDouble();

        System.out.print("Начальное количество заявок: ");
        int requestCount = scanner.nextInt();

        scanner.nextLine();

        return new SimulationConfig(
                sourceCount,
                deviceCount,
                bufferSize,
                generationDuration,
                minArrivalInterval,
                maxArrivalInterval,
                meanServiceTime,
                requestCount
        );
    }
}