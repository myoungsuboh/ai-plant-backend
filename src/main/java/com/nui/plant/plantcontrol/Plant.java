package com.nui.plant.plantcontrol;

import java.time.Instant;

public class Plant {
    public enum OperationalStatus { NORMAL, EMERGENCY_SHUTDOWN, AUTONOMOUS_SAFETY }
    public enum OperationMode { SCADA, EDGE_AUTONOMOUS }
    public enum LockState { SCADA, LOCAL, BYPASS }

    private final String plantId;
    private final String name;
    private final String location;
    private final int productionBOE;
    private final Instant operatingSince;
    private OperationalStatus operationalStatus = OperationalStatus.NORMAL;
    private OperationMode operationMode = OperationMode.SCADA;
    private LockState lockState = LockState.SCADA;
    private Instant lastEsdAt;
    private Instant autonomousSince;

    public Plant(String plantId, String name, String location, int productionBOE, Instant operatingSince) {
        this.plantId = plantId;
        this.name = name;
        this.location = location;
        this.productionBOE = productionBOE;
        this.operatingSince = operatingSince;
    }

    public void triggerEmergencyShutdown(Instant at) {
        this.operationalStatus = OperationalStatus.EMERGENCY_SHUTDOWN;
        this.lastEsdAt = at;
    }

    public void enterAutonomousSafety(Instant at) {
        this.operationalStatus = OperationalStatus.AUTONOMOUS_SAFETY;
        this.operationMode = OperationMode.EDGE_AUTONOMOUS;
        this.autonomousSince = at;
    }

    public void resumeNormal() {
        this.operationalStatus = OperationalStatus.NORMAL;
        this.operationMode = OperationMode.SCADA;
        this.autonomousSince = null;
    }

    public String getPlantId() { return plantId; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public int getProductionBOE() { return productionBOE; }
    public Instant getOperatingSince() { return operatingSince; }
    public OperationalStatus getOperationalStatus() { return operationalStatus; }
    public OperationMode getOperationMode() { return operationMode; }
    public LockState getLockState() { return lockState; }
    public Instant getLastEsdAt() { return lastEsdAt; }
    public Instant getAutonomousSince() { return autonomousSince; }
}
