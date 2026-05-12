package com.nui.plant.plantmonitoring;

import java.time.Instant;
import java.util.List;

public record SensorDatum(
        String tag,
        String kind,
        String unit,
        double value,
        String deck,
        boolean critical,
        String status,   // NORMAL / WARNING / CRITICAL
        Instant timestamp,
        List<SeriesPoint> history
) {
    public SensorDatum withHistory(List<SeriesPoint> h) {
        return new SensorDatum(tag, kind, unit, value, deck, critical, status, timestamp, h);
    }
    public record SeriesPoint(Instant t, double v) {}
}
