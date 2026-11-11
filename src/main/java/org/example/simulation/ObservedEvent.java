package org.example.simulation;

import org.example.QSelements.Request;

public record ObservedEvent(
        double time,
        ObservedEventType type,
        Object component,
        Request request){}
