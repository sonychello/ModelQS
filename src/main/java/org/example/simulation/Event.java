package org.example.simulation;


public record Event(double time, TypeOfEvent type, Object target) {}
