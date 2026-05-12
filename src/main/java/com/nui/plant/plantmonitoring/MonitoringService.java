package com.nui.plant.plantmonitoring;

import com.nui.plant.plantcontrol.Plant;
import com.nui.plant.plantcontrol.PlantRepository;
import com.nui.plant.shared.DomainEvent;
import com.nui.plant.shared.EventBus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class MonitoringService {

    private final SensorDataRepository repo;
    private final PlantRepository plants;

    public MonitoringService(SensorDataRepository repo, PlantRepository plants, EventBus bus) {
        this.repo = repo;
        this.plants = plants;
        bus.subscribe(event -> {
            if (event instanceof DomainEvent.SensorDataReceived ev) {
                for (SensorDatum s : ev.sensors()) repo.upsert(ev.plantId(), s);
            }
        });
    }

    public Map<String, Object> twinData(String plantId) {
        Plant plant = plants.findById(plantId);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("plantId", plant.getPlantId());
        body.put("plantStatus", plant.getOperationalStatus());
        body.put("operationMode", plant.getOperationMode());
        body.put("lockState", plant.getLockState());
        body.put("lastUpdate", Instant.now());
        body.put("sensors", repo.findAll(plantId));
        return body;
    }

    public Map<String, Object> history(String plantId, String tag) {
        plants.findById(plantId);
        var found = repo.findByTag(plantId, tag);
        if (found.isEmpty()) {
            return Map.of("tag", tag, "series", List.of());
        }
        var d = found.get();
        return Map.of("tag", tag, "unit", d.unit(), "series", d.history());
    }
}
