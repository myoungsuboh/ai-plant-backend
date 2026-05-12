package com.nui.plant.shared;

import java.time.Instant;

public sealed interface DomainEvent permits
        DomainEvent.PlantEmergencyShutdownInitiated,
        DomainEvent.AutonomousSafetyModeActivated,
        DomainEvent.SensorDataReceived,
        DomainEvent.AlarmRaised {

    String type();
    Instant occurredAt();

    record PlantEmergencyShutdownInitiated(String plantId, String commandId, String issuedBy, String approvedBy, String reason, Instant occurredAt) implements DomainEvent {
        public String type() { return "PlantEmergencyShutdownInitiated"; }
    }
    record AutonomousSafetyModeActivated(String plantId, String reason, int transitionDurationSec, Instant occurredAt) implements DomainEvent {
        public String type() { return "AutonomousSafetyModeActivated"; }
    }
    record SensorDataReceived(String plantId, long tick, java.util.List<com.nui.plant.plantmonitoring.SensorDatum> sensors, Instant occurredAt) implements DomainEvent {
        public String type() { return "SensorDataReceived"; }
    }
    record AlarmRaised(com.nui.plant.shared.Alarm alarm, Instant occurredAt) implements DomainEvent {
        public String type() { return "AlarmRaised"; }
    }
}
