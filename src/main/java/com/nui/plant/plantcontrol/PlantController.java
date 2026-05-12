package com.nui.plant.plantcontrol;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/plants")
public class PlantController {

    private final PlantRepository plants;
    private final ControlCommandRepository commands;
    private final ControlService control;

    public PlantController(PlantRepository plants, ControlCommandRepository commands, ControlService control) {
        this.plants = plants;
        this.commands = commands;
        this.control = control;
    }

    @GetMapping
    public Collection<Plant> all() { return plants.findAll(); }

    @GetMapping("/{plantId}")
    public Plant one(@PathVariable String plantId) { return plants.findById(plantId); }

    public record EsdRequest(String reason, String pin) {}

    @PostMapping("/{plantId}/commands/esd")
    public ResponseEntity<Map<String, Object>> esd(@PathVariable String plantId, @RequestBody EsdRequest req) {
        return ResponseEntity.accepted().body(control.issueEsd(plantId, req.reason(), req.pin()));
    }

    @PostMapping("/{plantId}/commands/{commandId}/approve")
    public Map<String, Object> approve(@PathVariable String plantId, @PathVariable String commandId) {
        return control.approveEsd(plantId, commandId);
    }

    public record SafetyModeRequest(String reason) {}

    @PostMapping("/{plantId}/states/safety-mode")
    public ResponseEntity<Map<String, Object>> safetyMode(@PathVariable String plantId, @RequestBody(required = false) SafetyModeRequest req) {
        String reason = (req == null) ? null : req.reason();
        return ResponseEntity.status(201).body(control.activateAutonomous(plantId, reason));
    }

    @PostMapping("/{plantId}/states/resume")
    public Map<String, Object> resume(@PathVariable String plantId) {
        return control.resumeNormal(plantId);
    }

    @GetMapping("/{plantId}/commands/history")
    public List<ControlCommand> history(@PathVariable String plantId) {
        return commands.historyFor(plantId);
    }

    @GetMapping("/{plantId}/commands/pending")
    public List<ControlCommand> pending(@PathVariable String plantId) {
        return commands.pendingFor(plantId);
    }
}
