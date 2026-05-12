package com.nui.plant.shared;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicBoolean;

public class Alarm {
    public enum Level { INFO, WARNING, CRITICAL }

    private final String id;
    private final Level level;
    private final String source;
    private final String tag;
    private final String message;
    private final Instant timestamp;
    private final AtomicBoolean acknowledged = new AtomicBoolean(false);
    private volatile String acknowledgedBy;
    private volatile Instant acknowledgedAt;

    public Alarm(String id, Level level, String source, String tag, String message, Instant timestamp) {
        this.id = id;
        this.level = level;
        this.source = source;
        this.tag = tag;
        this.message = message;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public Level getLevel() { return level; }
    public String getSource() { return source; }
    public String getTag() { return tag; }
    public String getMessage() { return message; }
    public Instant getTimestamp() { return timestamp; }
    public boolean isAcknowledged() { return acknowledged.get(); }
    public String getAcknowledgedBy() { return acknowledgedBy; }
    public Instant getAcknowledgedAt() { return acknowledgedAt; }

    public void acknowledge(String by) {
        if (acknowledged.compareAndSet(false, true)) {
            this.acknowledgedBy = by;
            this.acknowledgedAt = Instant.now();
        }
    }
}
