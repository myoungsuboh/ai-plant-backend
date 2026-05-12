package com.nui.plant.plantcontrol;

import java.time.Instant;

public record SystemEvent(
        String eventId,
        String plantId,
        String type,
        String reason,
        int transitionDurationSec,
        boolean compliesWithPolicy,
        Instant timestamp
) {}
