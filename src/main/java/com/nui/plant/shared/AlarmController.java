package com.nui.plant.shared;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/alarms")
public class AlarmController {
    private final AlarmService alarms;

    public AlarmController(AlarmService alarms) { this.alarms = alarms; }

    @GetMapping
    public Map<String, Object> list(@RequestParam(required = false) String level,
                                    @RequestParam(defaultValue = "50") int limit) {
        Alarm.Level filter = level == null ? null : Alarm.Level.valueOf(level);
        List<Alarm> items = alarms.list(filter, limit);
        return Map.of("count", items.size(), "items", items);
    }

    @PostMapping("/{id}/ack")
    public Alarm ack(@PathVariable String id) {
        return alarms.ack(id, "operator").orElseThrow(() ->
                DomainException.notFound("NOT_FOUND", "Alarm " + id + " not found"));
    }
}
