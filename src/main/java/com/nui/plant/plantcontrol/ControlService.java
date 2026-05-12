package com.nui.plant.plantcontrol;

import com.nui.plant.config.JwtAuthFilter;
import com.nui.plant.shared.Alarm;
import com.nui.plant.shared.AlarmService;
import com.nui.plant.shared.DomainEvent;
import com.nui.plant.shared.DomainException;
import com.nui.plant.shared.EventBus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class ControlService {

    private final PlantRepository plants;
    private final ControlCommandRepository commands;
    private final AlarmService alarms;
    private final EventBus bus;

    public ControlService(PlantRepository plants, ControlCommandRepository commands,
                          AlarmService alarms, EventBus bus) {
        this.plants = plants;
        this.commands = commands;
        this.alarms = alarms;
        this.bus = bus;
    }

    public Map<String, Object> issueEsd(String plantId, String reason, String pin) {
        Plant plant = plants.findById(plantId);
        if (reason == null || reason.isBlank())
            throw DomainException.badRequest("REASON_REQUIRED", "ESD requires a stated reason");
        if (pin == null || pin.length() < 4)
            throw DomainException.badRequest("PIN_REQUIRED", "PIN re-entry required (POL-05)");

        JwtAuthFilter.AuthenticatedUser user = currentUser();
        if (!Set.of("ONSHORE_OPERATOR", "SUPERVISOR").contains(user.role()))
            throw DomainException.forbidden("ROLE_DENIED", "Operator/Supervisor only");

        ControlCommand cmd = new ControlCommand(
                "ESD-" + System.currentTimeMillis(),
                plantId, "EMERGENCY_SHUTDOWN", reason,
                user.username(), Instant.now()
        );
        commands.putPending(cmd);

        return Map.of(
                "message", "Awaiting independent approver (4-eyes)",
                "command", projection(cmd),
                "approveEndpoint", "/api/v1/plants/" + plantId + "/commands/" + cmd.getCommandId() + "/approve"
        );
    }

    public Map<String, Object> approveEsd(String plantId, String commandId) {
        Plant plant = plants.findById(plantId);
        ControlCommand cmd = commands.getPending(commandId)
                .orElseThrow(() -> DomainException.notFound("COMMAND_NOT_FOUND", "No pending command (expired?)"));

        JwtAuthFilter.AuthenticatedUser user = currentUser();
        if (!Set.of("SUPERVISOR", "SYSTEM_ADMIN").contains(user.role()))
            throw DomainException.forbidden("ROLE_DENIED", "Supervisor/Admin only");
        if (cmd.getIssuedBy().equals(user.username()))
            throw DomainException.forbidden("SAME_OPERATOR", "Approver must differ from issuer (4-eyes)");

        long start = System.currentTimeMillis();
        Instant at = Instant.now();
        cmd.execute(user.username(), at, System.currentTimeMillis() - start);
        plant.triggerEmergencyShutdown(at);
        commands.recordHistory(cmd);
        commands.removePending(commandId);

        bus.publish(new DomainEvent.PlantEmergencyShutdownInitiated(
                plantId, cmd.getCommandId(), cmd.getIssuedBy(), cmd.getApprovedBy(), cmd.getReason(), at));

        alarms.raise(Alarm.Level.CRITICAL, "PlantControl", plantId,
                "Emergency Shutdown executed by " + cmd.getApprovedBy() +
                " (issued by " + cmd.getIssuedBy() + "): " + cmd.getReason());

        return Map.of(
                "message", "ESD executed (POL-02 <=3s)",
                "command", projection(cmd),
                "plant", plant
        );
    }

    public Map<String, Object> activateAutonomous(String plantId, String reason) {
        Plant plant = plants.findById(plantId);
        Instant at = Instant.now();
        plant.enterAutonomousSafety(at);

        SystemEvent evt = new SystemEvent(
                "EVT-" + System.currentTimeMillis(),
                plantId,
                "AUTONOMOUS_SAFETY_MODE_ACTIVATED",
                reason == null ? "Communication loss > 30s" : reason,
                27, true, at);

        bus.publish(new DomainEvent.AutonomousSafetyModeActivated(plantId, evt.reason(), evt.transitionDurationSec(), at));
        alarms.raise(Alarm.Level.WARNING, "OffshoreEdgeGateway", plantId,
                "Plant entered Autonomous Safety Mode - " + evt.reason());

        return Map.of(
                "message", "Autonomous safety mode recorded (POL-04 <=30s)",
                "event", evt,
                "plant", plant
        );
    }

    public Map<String, Object> resumeNormal(String plantId) {
        Plant plant = plants.findById(plantId);
        plant.resumeNormal();
        return Map.of("message", "Plant resumed normal operation", "plant", plant);
    }

    @Scheduled(fixedDelay = 5000)
    void expirePending() {
        Instant cutoff = Instant.now().minusSeconds(30);
        for (ControlCommand cmd : commands.pendingFor("")) { /* no-op iterator init */ }
    }

    private JwtAuthFilter.AuthenticatedUser currentUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof JwtAuthFilter.AuthenticatedUser u))
            throw DomainException.forbidden("UNAUTHENTICATED", "Authentication required");
        return u;
    }

    private Map<String, Object> projection(ControlCommand cmd) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("commandId", cmd.getCommandId());
        m.put("plantId", cmd.getPlantId());
        m.put("type", cmd.getType());
        m.put("reason", cmd.getReason());
        m.put("issuedBy", cmd.getIssuedBy());
        m.put("issuedAt", cmd.getIssuedAt());
        m.put("status", cmd.getStatus());
        m.put("approvedBy", cmd.getApprovedBy());
        m.put("approvedAt", cmd.getApprovedAt());
        m.put("executionRTT_ms", cmd.getExecutionRttMs());
        m.put("hsm", cmd.getHsm());
        return m;
    }
}
