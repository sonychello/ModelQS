package org.example.QSelements;

import org.example.simulation.ObservedEvent;
import org.example.simulation.ObservedEventType;
import org.example.simulation.SimulationMonitor;

import java.util.List;

public class SelectionDispatcher {
    private final Buffer buffer;
    private final List<Device> devices;
    private int currentDeviceIndex;
    private RequestsPackage currentPacket;
    private final SimulationMonitor monitor;


    public SelectionDispatcher(Buffer buffer, List<Device> devices, SimulationMonitor monitor) {
        this.devices = devices;
        currentDeviceIndex = 0;
        this.buffer = buffer;
        this.monitor = monitor;
    }


    public Device sendRequestToService(double currentTime) {

        if (currentPacket == null || currentPacket.isEmpty()) {

            if (!buffer.isEmpty()) {

                currentPacket = new RequestsPackage(
                        buffer.findHighPriority(),
                        buffer.findPriorityRequests());

            } else return null;
        }

        Device device = selectDevice();

        if (device != null) {

            Request request = currentPacket.getNextRequest();

            monitor.registerEvent(new ObservedEvent(
                    currentTime,
                    ObservedEventType.SELECT_REQUEST_FOR_SERVICE,
                    this,
                    request
            ));

            device.startService(request, currentTime + 0.001);
            request.setState(RequestState.BEING_PROCESSED);

            monitor.registerEvent(new ObservedEvent(
                    currentTime + 0.001,
                    ObservedEventType.START_REQUEST_SERVICE,
                    device,
                    request
            ));

            return device;

        } else return null;
    }


    public Device trySendRequestToService(Request request, double currentTime) {

        if (currentPacket != null && !currentPacket.isEmpty()) return null;
        else {

            currentPacket = new RequestsPackage(request.getPriority(), request);

            Device device = sendRequestToService(currentTime);

            if (device == null) {
                currentPacket = null;
            }

            return device;
        }
    }


    public int getPointer() {
        return currentDeviceIndex;
    }

    public int getPackagePriority() {
        return currentPacket.getSourceId();
    }


    private Device selectDevice() {

        int temp = 0;

        while (temp != devices.size()) {

            Device device = devices.get(currentDeviceIndex);

            if (device.isFree()) {
                currentDeviceIndex = (currentDeviceIndex + 1) % devices.size();
                return device;

            }
            else {
                temp++;
                currentDeviceIndex = (currentDeviceIndex + 1) % devices.size();
            }
        }

        return null;
    }
}
