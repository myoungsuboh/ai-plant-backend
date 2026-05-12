package com.nui.plant.plantcontrol;

import com.nui.plant.shared.DomainException;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class PlantRepository {
    private final Map<String, Plant> plants = new ConcurrentHashMap<>();

    @PostConstruct
    void seed() {
        plants.put("PLT-NS-22A", new Plant(
                "PLT-NS-22A",
                "Quad22-Alpha NUI",
                "North Sea - Quad 22 (Central North Sea)",
                12000,
                Instant.parse("2025-03-03T00:00:00Z")
        ));
    }

    public Plant findById(String id) {
        Plant p = plants.get(id);
        if (p == null) throw DomainException.notFound("PLANT_NOT_FOUND", "Plant " + id + " not found");
        return p;
    }

    public Collection<Plant> findAll() {
        return plants.values();
    }
}
