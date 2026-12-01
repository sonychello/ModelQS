package org.example.simulation;

import org.example.QSelements.*;

import java.util.*;

public class SimulationMonitor {
    private List<Source> sources;
    private Buffer buffer;
    private List<Device> devices;
    private SelectionDispatcher selectionDispatcher;
    private PlacementDispatcher placementDispatcher;
    private ControlCenter controlCenter;
    private final Queue<ObservedEvent> calendar =  new ArrayDeque<>();
    private double totalModelingTime;
    private int totalGeneratedRequests = 0;

    private static class SourceStatistics {
        int generatedRequests;
        int rejectedRequests;
        int servicedRequests;
        double totalBufferWaitingTime;
        double totalServiceTime;
        double totalBufferWaitingTimeSquared;
        double totalServiceTimeSquared;
    }

    private final Map<Source, SourceStatistics> sourceStatistics = new HashMap<>();
    private final Map<Device, Double> deviceBusyTime = new HashMap<>();


    public void setComponent(
            List<Source> sources,
            Buffer buffer,
            List<Device> devices,
            SelectionDispatcher selectionDispatcher,
            PlacementDispatcher placementDispatcher,
            ControlCenter controlCenter
    ) {
        this.sources = sources;
        this.buffer = buffer;
        this.devices = devices;
        this.selectionDispatcher = selectionDispatcher;
        this.placementDispatcher = placementDispatcher;
        this.controlCenter = controlCenter;
        for (Source source : sources) {
            sourceStatistics.put(source, new SourceStatistics());
        }
        for (Device device : devices) {
            deviceBusyTime.put(device, 0.0);
        }
    }


    public void getState(double currentTime) {
        System.out.println("\n=== Simulation time: " + String.format("%.2f", currentTime) + " ===");
        System.out.println("Component\tState");

        for (Map.Entry<Source, SourceStatistics> entry : sourceStatistics.entrySet()) {
            Source source = entry.getKey();
            SourceStatistics statistics = entry.getValue();

            double rejectionRate = statistics.generatedRequests == 0
                    ? 0
                    : (double) statistics.rejectedRequests / statistics.generatedRequests * 100;

            System.out.println("Source " + source.getId()
                    + "\tGenerated: " + statistics.generatedRequests
                    + "\tRejected: " + statistics.rejectedRequests
                    + "\tRejection rate: " + String.format("%.2f", rejectionRate) + "%");
        }

        System.out.println("Buffer\t" + buffer.getState() + "/" + buffer.getCapacity());

        System.out.println("Selection dispatcher\tpointer device = " + selectionDispatcher.getPointer());

        for (Device device : devices) {
            System.out.println("Device " + device.getId()
                    + "\t" + (device.isFree() ? "free" : "busy")
                    + "\tRequest ID: " + (device.isFree() ? "—" : device.getCurrentRequest().getId())
                    + "\tPackage priority: " + (device.isFree() ? "—" : device.getCurrentRequest().getPriority()));
        }
    }


    public void registerEvent(ObservedEvent event) {
        calendar.add(event);

        switch (event.type()) {
            case CREATION_REQUEST -> {
                    sourceStatistics.get((Source) event.component()).generatedRequests++;
                    totalGeneratedRequests++;
            }

            case REJECT_REQUEST ->
                    sourceStatistics.get(Objects.requireNonNull(event.request()).getSource()).rejectedRequests++;

            case END_REQUEST_SERVICE -> {
                Request request = event.request();
                double timeEnd = event.time();
                Device device = (Device) event.component();

                deviceBusyTime.put(device, deviceBusyTime.get(device) + (timeEnd - device.getStartTime()));

                SourceStatistics statistics = sourceStatistics.get(Objects.requireNonNull(request).getSource());
                statistics.servicedRequests++;
                double bufferWaitingTime =
                        request.getServiceStartTime() - request.getCreationTime();

                double serviceTime =
                        request.getServiceEndTime() - request.getServiceStartTime();


                statistics.totalBufferWaitingTime += bufferWaitingTime;
                statistics.totalServiceTime += serviceTime;

                statistics.totalBufferWaitingTimeSquared += Math.pow(bufferWaitingTime, 2);
                statistics.totalServiceTimeSquared += Math.pow(serviceTime, 2);
            }
        }
    }


    public void getStatistic() {
        System.out.println("\n========== RESULTS ==========");

        // Таблица характеристик источников
        System.out.println("\nTable 1. Source statistics");

        System.out.printf(
                "%-10s %-12s %-12s %-15s %-15s %-15s %-15s %-15s%n",
                "Source ID",
                "Generated",
                "Reject prob.",
                "Avg system",
                "Avg buffer",
                "Avg service",
                "Buffer var.",
                "Service var."
        );

        for (Map.Entry<Source, SourceStatistics> entry : sourceStatistics.entrySet()) {
            Source source = entry.getKey();
            SourceStatistics statistics = entry.getValue();

            double rejectionProbability = statistics.generatedRequests == 0
                    ? 0
                    : (double) statistics.rejectedRequests / statistics.generatedRequests;

            int serviced = statistics.servicedRequests;

            double avgBufferWaitingTime = serviced == 0
                    ? 0
                    : statistics.totalBufferWaitingTime / serviced;

            double avgServiceTime = serviced == 0
                    ? 0
                    : statistics.totalServiceTime / serviced;

            double avgSystemTime = avgBufferWaitingTime + avgServiceTime;

            double bufferVariance = serviced == 0
                    ? 0
                    : statistics.totalBufferWaitingTimeSquared / serviced
                    - Math.pow(avgBufferWaitingTime, 2);

            double serviceVariance = serviced == 0
                    ? 0
                    : statistics.totalServiceTimeSquared / serviced
                    - Math.pow(avgServiceTime, 2);

            System.out.printf(
                    "%-10d %-12d %-12.4f %-15.4f %-15.4f %-15.4f %-15.4f %-15.4f%n",
                    source.getId(),
                    statistics.generatedRequests,
                    rejectionProbability,
                    avgSystemTime,
                    avgBufferWaitingTime,
                    avgServiceTime,
                    bufferVariance,
                    serviceVariance
            );
        }

        // Таблица характеристик приборов
        System.out.println("\nTable 2. Device statistics");

        System.out.printf(
                "%-12s %-20s %-20s%n",
                "Device ID",
                "Busy time",
                "Utilization"
        );

        for (Device device : devices) {
            double busyTime = deviceBusyTime.get(device);

            double utilization = totalModelingTime == 0
                    ? 0
                    : busyTime / totalModelingTime;

            System.out.printf(
                    "%-12d %-20.4f %-20.4f%n",
                    device.getId(),
                    busyTime,
                    utilization
            );
        }

        System.out.printf("%nTotal modeling time: %.4f%n", totalModelingTime);
    }

    public void setTotalModelingTime(double time) {
        totalModelingTime = time;
    }


    public SimulationResult getResult(SimulationConfig config) {

        int totalGenerated = 0;
        int totalRejected = 0;
        int totalServiced = 0;

        double totalBufferWaitingTime = 0;
        double totalServiceTime = 0;

        // Собираем общую статистику источников
        for (SourceStatistics statistics : sourceStatistics.values()) {
            totalGenerated += statistics.generatedRequests;
            totalRejected += statistics.rejectedRequests;
            totalServiced += statistics.servicedRequests;

            totalBufferWaitingTime += statistics.totalBufferWaitingTime;
            totalServiceTime += statistics.totalServiceTime;
        }

        double rejectionProbability = totalGenerated == 0
                ? 0
                : (double) totalRejected / totalGenerated;

        double averageSystemTime = totalServiced == 0
                ? 0
                : (totalBufferWaitingTime + totalServiceTime) / totalServiced;

        // Рассчитываем среднюю загрузку приборов
        double totalUtilization = 0;

        for (Device device : devices) {
            totalUtilization += totalModelingTime == 0
                    ? 0
                    : deviceBusyTime.get(device) / totalModelingTime;
        }

        double averageDeviceUtilization = devices.isEmpty()
                ? 0
                : totalUtilization / devices.size();

        return new SimulationResult(
                config,
                rejectionProbability,
                averageSystemTime,
                averageDeviceUtilization,
                totalModelingTime
        );
    }


    public int getTotalGeneratedRequests() {
        return totalGeneratedRequests;
    }


    public List<ObservedEvent> getObservedEvents() {
        return new ArrayList<>(calendar);
    }


    private String getComponentName(Object component) {
        if (component instanceof Source source) {
            return "Source " + source.getId();
        }

        if (component instanceof Device device) {
            return "Device " + device.getId();
        }

        return component.getClass().getSimpleName();
    }
}
