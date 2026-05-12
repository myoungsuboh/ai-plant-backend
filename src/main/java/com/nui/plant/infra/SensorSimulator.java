package com.nui.plant.infra;

import com.nui.plant.plantmonitoring.SensorDatum;
import com.nui.plant.shared.Alarm;
import com.nui.plant.shared.AlarmService;
import com.nui.plant.shared.DomainEvent;
import com.nui.plant.shared.EventBus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class SensorSimulator {

    private static final String PLANT_ID = "PLT-NS-22A";
    private static final Random R = new Random();
    private final AtomicLong tick = new AtomicLong();

    private final EventBus bus;
    private final AlarmService alarms;

    private final List<SensorSpec> specs = List.of(
            new SensorSpec("PT-101", "pressure",    "bar",   85,   2,    "Deck-01", true),
            new SensorSpec("PT-102", "pressure",    "bar",   72,   1.5,  "Deck-01", false),
            new SensorSpec("PT-201", "pressure",    "bar",   110,  3,    "Deck-02", true),
            new SensorSpec("PT-202", "pressure",    "bar",   95,   2,    "Deck-02", false),
            new SensorSpec("TT-101", "temperature", "C",     78,   1.2,  "Deck-01", false),
            new SensorSpec("TT-102", "temperature", "C",     65,   1.0,  "Deck-01", false),
            new SensorSpec("TT-201", "temperature", "C",     92,   1.4,  "Deck-02", true),
            new SensorSpec("TT-301", "temperature", "C",     45,   1.0,  "Deck-03", false),
            new SensorSpec("GD-H2S-01", "gas-h2s",  "ppm",   1.5,  0.5,  "Deck-01", true),
            new SensorSpec("GD-CH4-01", "gas-ch4",  "%LEL",  3,    1.0,  "Deck-02", true),
            new SensorSpec("GD-CO-01",  "gas-co",   "ppm",   5,    1.0,  "Deck-03", false),
            new SensorSpec("FT-101", "flow",        "m3/h",  420,  8,    "Deck-02", false),
            new SensorSpec("FT-102", "flow",        "m3/h",  380,  7,    "Deck-02", false),
            new SensorSpec("ESDV-01", "valve",      "%open", 100,  0,    "Deck-01", true),
            new SensorSpec("ESDV-02", "valve",      "%open", 100,  0,    "Deck-02", true),
            new SensorSpec("PSV-101", "valve",      "%open", 0,    0,    "Deck-02", false),
            new SensorSpec("VIB-CMP-A", "vibration","mm/s",  4.2,  0.6,  "Deck-03", true),
            new SensorSpec("VIB-CMP-B", "vibration","mm/s",  3.9,  0.5,  "Deck-03", true),
            new SensorSpec("VIB-PMP-A", "vibration","mm/s",  2.5,  0.4,  "Deck-03", false),
            new SensorSpec("VIB-PMP-B", "vibration","mm/s",  2.7,  0.4,  "Deck-03", false),
            new SensorSpec("FG-IR3-01", "fire",     "state", 0,    0,    "Deck-01", true),
            new SensorSpec("FG-IR3-02", "fire",     "state", 0,    0,    "Deck-02", true),
            new SensorSpec("PWR-MAIN",  "power",    "kW",    1850, 30,   "Deck-01", false),
            new SensorSpec("PWR-EMG",   "power",    "kW",    0,    0,    "Deck-01", false)
    );

    public SensorSimulator(EventBus bus, AlarmService alarms) {
        this.bus = bus;
        this.alarms = alarms;
    }

    @Scheduled(fixedDelayString = "${plant.simulator.intervalMs:1500}")
    public void emit() {
        long t = tick.incrementAndGet();
        Instant ts = Instant.now();
        List<SensorDatum> batch = new ArrayList<>(specs.size());
        for (SensorSpec s : specs) {
            double value = s.nominal + R.nextGaussian() * s.variance;
            value = Math.max(0, Math.round(value * 100.0) / 100.0);

            String status = "NORMAL";
            if (s.kind.equals("gas-h2s") && value > 10) status = "CRITICAL";
            else if (s.kind.equals("gas-h2s") && value > 5) status = "WARNING";
            else if (s.kind.equals("gas-ch4") && value > 20) status = "CRITICAL";
            else if (s.kind.equals("gas-ch4") && value > 10) status = "WARNING";
            else if (s.kind.equals("vibration") && value > 7.1) status = "CRITICAL";
            else if (s.kind.equals("vibration") && value > 5.5) status = "WARNING";
            else if (s.kind.equals("pressure") && Math.abs(value - s.nominal) > s.variance * 4) status = "WARNING";

            if ("CRITICAL".equals(status)) {
                alarms.raise(Alarm.Level.CRITICAL, "PlantMonitoring", s.tag,
                        s.tag + " (" + s.kind + ") " + value + s.unit + " exceeds critical threshold");
            } else if ("WARNING".equals(status) && t % 7 == 0) {
                alarms.raise(Alarm.Level.WARNING, "PlantMonitoring", s.tag,
                        s.tag + " (" + s.kind + ") " + value + s.unit + " in warning band");
            }

            batch.add(new SensorDatum(s.tag, s.kind, s.unit, value, s.deck, s.critical, status, ts, null));
        }
        bus.publish(new DomainEvent.SensorDataReceived(PLANT_ID, t, batch, ts));
    }

    private record SensorSpec(String tag, String kind, String unit, double nominal, double variance, String deck, boolean critical) {}
}
