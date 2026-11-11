package org.example.QSelements;

import org.example.simulation.ObservedEvent;
import org.example.simulation.ObservedEventType;
import org.example.simulation.SimulationMonitor;

import java.util.List;

public class ControlCenter {
    private List<Source> sources;
    private Buffer buffer;
    private List<Device> devices;
    private final SelectionDispatcher selectionDispatcher;
    private final PlacementDispatcher placementDispatcher;
    private final SimulationMonitor monitor;

    public ControlCenter(
            List<Source> sources,
            Buffer buffer,
            List<Device> devices,
            SelectionDispatcher selectionDispatcher,
            PlacementDispatcher placementDispatcher,
            SimulationMonitor monitor) {
        this.sources = sources;
        this.buffer = buffer;
        this.devices = devices;
        this.selectionDispatcher = selectionDispatcher;
        this.placementDispatcher = placementDispatcher;
        this.monitor = monitor;
    }

    public Device receiveRequest(Source source, double currentTime) {
        Request request = source.generateRequest(currentTime);
        monitor.registerEvent(new ObservedEvent(
                currentTime,
                ObservedEventType.CREATION_REQUEST,
                source,
                request));
        return placementDispatcher.placeRequest(request, currentTime);
    }

    public Device notifyDeviceReleased(Device device, double currentTime) {
        Request request = device.completeService(currentTime);

        monitor.registerEvent(new ObservedEvent(currentTime,
                ObservedEventType.END_REQUEST_SERVICE,
                device,
                request));

        return selectionDispatcher.sendRequestToService(currentTime);
    }
}
