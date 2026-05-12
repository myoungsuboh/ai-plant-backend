package com.nui.plant.plantmonitoring;

import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class SensorDataRepository {
    private static final int HISTORY = 60;
    private final Map<String, Map<String, SensorDatum>> snapshot = new ConcurrentHashMap<>();

    public void upsert(String plantId, SensorDatum datum) {
        Map<String, SensorDatum> tagMap = snapshot.computeIfAbsent(plantId, k -> new ConcurrentHashMap<>());
        SensorDatum prev = tagMap.get(datum.tag());
        List<SensorDatum.SeriesPoint> hist = prev != null && prev.history() != null
                ? new ArrayList<>(prev.history()) : new ArrayList<>();
        hist.add(new SensorDatum.SeriesPoint(datum.timestamp(), datum.value()));
        while (hist.size() > HISTORY) hist.remove(0);
        tagMap.put(datum.tag(), datum.withHistory(hist));
    }

    public Collection<SensorDatum> findAll(String plantId) {
        Map<String, SensorDatum> m = snapshot.get(plantId);
        return m == null ? List.of() : m.values();
    }

    public Optional<SensorDatum> findByTag(String plantId, String tag) {
        Map<String, SensorDatum> m = snapshot.get(plantId);
        return Optional.ofNullable(m == null ? null : m.get(tag));
    }
}
