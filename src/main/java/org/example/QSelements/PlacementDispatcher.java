package org.example.QSelements;

import org.example.simulation.ObservedEvent;
import org.example.simulation.ObservedEventType;
import org.example.simulation.SimulationMonitor;

public class PlacementDispatcher {

    private final Buffer buffer;
    private final SelectionDispatcher selectionDispatcher;
    private final SimulationMonitor monitor;


    public PlacementDispatcher(Buffer buffer, SelectionDispatcher selectionDispatcher, SimulationMonitor monitor) {
        this.buffer = buffer;
        this.selectionDispatcher = selectionDispatcher;
        this.monitor = monitor;
    }


    public Device placeRequest(Request request, double currentTime) {

        if (buffer.isEmpty()) {
            Device device = selectionDispatcher.trySendRequestToService(request, currentTime);

            if (device == null) {
                buffer.addToEnd(request);
                request.setState(RequestState.IN_QUEUE);

                monitor.registerEvent(new ObservedEvent(
                        currentTime,
                        ObservedEventType.PLACING_REQUEST_INTO_BUFFER,
                        this,
                        request));
                return null;
            }

            return device;

        } else if (!buffer.isFull()) {

            buffer.addToEnd(request);
            request.setState(RequestState.IN_QUEUE);

            monitor.registerEvent(new ObservedEvent(
                    currentTime,
                    ObservedEventType.PLACING_REQUEST_INTO_BUFFER,
                    this,
                    request));
        } else {

            rejectRequest(currentTime);
            buffer.addToEnd(request);
            request.setState(RequestState.IN_QUEUE);

            monitor.registerEvent(new ObservedEvent(
                    currentTime,
                    ObservedEventType.PLACING_REQUEST_INTO_BUFFER,
                    this,
                    request));
        }
        return null;
    }


    private void rejectRequest(double currentTime) {

        Request requestOut = buffer.findLowestPriority();
        requestOut.setState(RequestState.REJECTED);
        buffer.remove(requestOut);

        monitor.registerEvent(new ObservedEvent(
                currentTime,
                ObservedEventType.REJECT_REQUEST,
                buffer,
                requestOut));
    }

}
