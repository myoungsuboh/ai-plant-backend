package com.nui.plant.plantcontrol;

import java.time.Instant;
import java.util.Map;

public class ControlCommand {
    public enum Status { PENDING_APPROVAL, EXECUTED, EXPIRED }

    private final String commandId;
    private final String plantId;
    private final String type;
    private final String reason;
    private final String issuedBy;
    private final Instant issuedAt;
    private Status status = Status.PENDING_APPROVAL;
    private String approvedBy;
    private Instant approvedAt;
    private long executionRttMs;
    private final Map<String, Object> hsm;

    public ControlCommand(String commandId, String plantId, String type, String reason, String issuedBy, Instant issuedAt) {
        this.commandId = commandId;
        this.plantId = plantId;
        this.type = type;
        this.reason = reason;
        this.issuedBy = issuedBy;
        this.issuedAt = issuedAt;
        this.hsm = Map.of(
                "encrypted", true,
                "alg", "AES-256-GCM",
                "signedHashPreview", "sha256:" + Integer.toHexString((commandId + reason).hashCode())
        );
    }

    public void execute(String approver, Instant at, long rttMs) {
        this.status = Status.EXECUTED;
        this.approvedBy = approver;
        this.approvedAt = at;
        this.executionRttMs = rttMs;
    }
    public void expire() { this.status = Status.EXPIRED; }

    public String getCommandId() { return commandId; }
    public String getPlantId() { return plantId; }
    public String getType() { return type; }
    public String getReason() { return reason; }
    public String getIssuedBy() { return issuedBy; }
    public Instant getIssuedAt() { return issuedAt; }
    public Status getStatus() { return status; }
    public String getApprovedBy() { return approvedBy; }
    public Instant getApprovedAt() { return approvedAt; }
    public long getExecutionRttMs() { return executionRttMs; }
    public Map<String, Object> getHsm() { return hsm; }
}
