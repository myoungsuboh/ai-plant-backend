package com.nui.plant.shared;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;

@Service
public class AlarmService {
    private static final int MAX = 200;
    private final Deque<Alarm> alarms = new ConcurrentLinkedDeque<>();
    private final EventBus bus;

    public AlarmService(EventBus bus) {
        this.bus = bus;
    }

    public Alarm raise(Alarm.Level level, String source, String tag, String message) {
        Alarm alarm = new Alarm(
                "ALM-" + System.currentTimeMillis() + "-" + Integer.toHexString((int)(Math.random()*0xFFFF)),
                level, source, tag, message, Instant.now()
        );
        alarms.addFirst(alarm);
        while (alarms.size() > MAX) alarms.pollLast();
        bus.publish(new DomainEvent.AlarmRaised(alarm, alarm.getTimestamp()));
        return alarm;
    }

    public List<Alarm> list(Alarm.Level filter, int limit) {
        return alarms.stream()
                .filter(a -> filter == null || a.getLevel() == filter)
                .limit(limit)
                .toList();
    }

    public Optional<Alarm> ack(String id, String by) {
        return alarms.stream()
                .filter(a -> a.getId().equals(id))
                .findFirst()
                .map(a -> { a.acknowledge(by); return a; });
    }
}
