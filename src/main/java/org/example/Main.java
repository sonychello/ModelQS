package org.example;

import org.example.simulation.Simulation;
import org.example.simulation.SimulationConfig;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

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
        scanner.nextLine();

        SimulationConfig config = new SimulationConfig(
                sourceCount,
                deviceCount,
                bufferSize,
                generationDuration,
                minArrivalInterval,
                maxArrivalInterval,
                meanServiceTime
        );

        Simulation simulation = new Simulation(config);

        System.out.println("Выберете режим:\n 1 - пошаговый; 2 - автоматический");
        int mode = scanner.nextInt();
        scanner.nextLine();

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
            case 2 -> simulation.run();
        }

        scanner.close();
    }
}