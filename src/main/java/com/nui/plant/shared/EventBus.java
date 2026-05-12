package com.nui.plant.shared;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

@Component
public class EventBus {
    private final List<Consumer<DomainEvent>> subscribers = new CopyOnWriteArrayList<>();

    public void subscribe(Consumer<DomainEvent> handler) {
        subscribers.add(handler);
    }

    public void publish(DomainEvent event) {
        for (Consumer<DomainEvent> s : subscribers) {
            try { s.accept(event); } catch (Exception ignored) {}
        }
    }
}
