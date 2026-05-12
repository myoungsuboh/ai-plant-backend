package com.nui.plant.plantmonitoring;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/plants")
public class MonitoringController {

    private final MonitoringService svc;

    public MonitoringController(MonitoringService svc) { this.svc = svc; }

    @GetMapping("/{plantId}/twin-data")
    public Map<String, Object> twinData(@PathVariable String plantId) {
        return svc.twinData(plantId);
    }

    @GetMapping("/{plantId}/sensors/{tag}/history")
    public Map<String, Object> history(@PathVariable String plantId, @PathVariable String tag) {
        return svc.history(plantId, tag);
    }
}
