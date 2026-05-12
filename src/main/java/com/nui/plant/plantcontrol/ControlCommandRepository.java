package com.nui.plant.plantcontrol;

import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

@Repository
public class ControlCommandRepository {
    private final Map<String, ControlCommand> pending = new ConcurrentHashMap<>();
    private final Deque<ControlCommand> history = new ConcurrentLinkedDeque<>();

    public void putPending(ControlCommand cmd) { pending.put(cmd.getCommandId(), cmd); }
    public Optional<ControlCommand> getPending(String id) { return Optional.ofNullable(pending.get(id)); }
    public void removePending(String id) { pending.remove(id); }
    public void recordHistory(ControlCommand cmd) {
        history.addFirst(cmd);
        while (history.size() > 100) history.pollLast();
    }
    public List<ControlCommand> historyFor(String plantId) {
        return history.stream().filter(c -> c.getPlantId().equals(plantId)).toList();
    }
    public List<ControlCommand> pendingFor(String plantId) {
        return pending.values().stream().filter(c -> c.getPlantId().equals(plantId)).toList();
    }
}
