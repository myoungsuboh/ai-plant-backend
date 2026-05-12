package com.nui.plant.config;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class HealthController {

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "OK",
                "service", "Plant Cloud API Gateway",
                "runtime", "Java " + Runtime.version() + " / Spring Boot 3.5",
                "uptimeSec", ManagementFactory.getRuntimeMXBean().getUptime() / 1000.0,
                "timestamp", Instant.now().toString()
        );
    }
}
