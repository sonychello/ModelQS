package org.example.simulation;

import org.example.QSelements.*;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class Simulation {
    private final PriorityQueue<Event> queue;
    private double currentTime;
    private final ControlCenter center;
    private final SimulationConfig config;
    private final SimulationMonitor monitor;
    private int printedEvents = 0;


    public Simulation(SimulationConfig config) {
        monitor = new SimulationMonitor();

        queue = new PriorityQueue<>(Comparator.comparingDouble(Event::time));
        this.currentTime = 0.0;
        this.config = config;
        List<Source> sources = generateSources();
        List<Device> devices = generateDevices();
        Buffer buffer = new Buffer(config.bufferCapacity());
        SelectionDispatcher selectionDispatcher = new SelectionDispatcher(buffer, devices, monitor);
        PlacementDispatcher placementDispatcher = new PlacementDispatcher(buffer, selectionDispatcher, monitor);
        this.center = new ControlCenter(
                sources,
                buffer,
                devices,
                selectionDispatcher,
                placementDispatcher,
                monitor
        );

        monitor.setComponent(sources, buffer, devices, selectionDispatcher, placementDispatcher, center);

        for (Source source : sources) {
            double nextTime = currentTime + generateRequestCreationTime();

            if (nextTime < config.generationDuration()) {
                queue.add(new Event(
                        nextTime,
                        TypeOfEvent.GENERATE_REQUEST,
                        source
                ));
            }
        }

    }


    public SimulationResult run() {
        while (!queue.isEmpty()) {
            eventProcessing(queue.poll());
        }
        finishModeling();
        return  monitor.getResult(config);
    }


    public void step() {
        if (!queue.isEmpty()) {
            Event event = queue.poll();

            System.out.println("\n========================================");
            System.out.println("Событие календаря:");
            System.out.println("Время: " + String.format("%.3f", event.time()));
            System.out.println("Тип: " + event.type());

            eventProcessing(event);

            printNewObservedEvents();

            System.out.println("========================================");
        }

        monitor.getState(currentTime);
    }


    public void finishModeling() {
        if (queue.isEmpty()) {
            monitor.setTotalModelingTime(currentTime);
        }
    }


    public boolean isFinished() {
        return queue.isEmpty();
    }


    public void getState() {
        monitor.getState(currentTime);
    }


    public void printStatistic() {
        monitor.getStatistic();
    }

    public int getTotalGeneratedRequests() {
        return monitor.getTotalGeneratedRequests();
    }


    private void eventProcessing(Event event) {
        currentTime = event.time();
        switch (event.type()) {
            case GENERATE_REQUEST -> {
                if (monitor.getTotalGeneratedRequests() >= config.requestCount()) {
                    break;
                }

                Source source = (Source) event.target();
                Device device = center.receiveRequest(source, currentTime);

                if (device != null) {
                    scheduleServiceCompletion(device);
                }
                double nextTime = currentTime + generateRequestCreationTime();

                if (nextTime < config.generationDuration() && monitor.getTotalGeneratedRequests() < config.requestCount()) {
                    queue.add(new Event(
                            nextTime,
                            TypeOfEvent.GENERATE_REQUEST,
                            source
                    ));
                }
            }

            case END_SERVICE_REQUEST -> {
                Device device = (Device) event.target();
                Device device1 = center.notifyDeviceReleased(device, currentTime);
                if (device1 != null) {
                    scheduleServiceCompletion(device1);
                }
            }
        }
    }



    private List<Source> generateSources() {
        List<Source> list = new ArrayList<>();
        for (int i = 1; i <= config.sourceCount(); i++) {
            list.add(new Source(i));
        }
        return list;
    }


    private List<Device> generateDevices() {
        List<Device> list = new ArrayList<>();
        for (int i = 1; i <= config.deviceCount(); i++) {
            list.add(new Device(i));
        }
        return list;
    }


    private double generateRequestCreationTime() {
        double random = ThreadLocalRandom.current().nextDouble();
        return config.minArrivalInterval()
                + random * (config.maxArrivalInterval() - config.minArrivalInterval());
    }


    private double generateRequestProcessingTime() {
        double random = ThreadLocalRandom.current().nextDouble();
        return -config.meanServiceTime() * Math.log(1 - random);
    }


    private void scheduleServiceCompletion(Device device) {
        double completionTime = device.getStartTime() + generateRequestProcessingTime();

        queue.add(new Event(
                completionTime,
                TypeOfEvent.END_SERVICE_REQUEST,
                device
        ));
    }


    private void printNewObservedEvents() {
        List<ObservedEvent> events = monitor.getObservedEvents();

        for (int i = printedEvents; i < events.size(); i++) {
            ObservedEvent event = events.get(i);

            System.out.println(
                    "[" + String.format("%.3f", event.time()) + "] "
                            + event.type()
                            + " | "
                            + event.component().getClass().getSimpleName()
                            + (event.request() != null
                            ? " | Заявка №" + event.request().getId()
                            : "")
            );
        }

        printedEvents = events.size();
    }

}
