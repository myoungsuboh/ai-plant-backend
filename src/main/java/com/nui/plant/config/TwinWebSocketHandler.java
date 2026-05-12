package com.nui.plant.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nui.plant.plantmonitoring.SensorDataRepository;
import com.nui.plant.shared.DomainEvent;
import com.nui.plant.shared.EventBus;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class TwinWebSocketHandler extends TextWebSocketHandler {

    private final Set<WebSocketSession> sessions = new CopyOnWriteArraySet<>();
    private final ObjectMapper json = new ObjectMapper().findAndRegisterModules();

    public TwinWebSocketHandler(EventBus bus, SensorDataRepository repo) {
        bus.subscribe(event -> {
            try {
                if (event instanceof DomainEvent.SensorDataReceived ev) {
                    Map<String, Object> msg = new LinkedHashMap<>();
                    msg.put("type", "TWIN_DELTA");
                    msg.put("plantId", ev.plantId());
                    msg.put("tick", ev.tick());
                    msg.put("timestamp", ev.occurredAt());
                    msg.put("sensors", ev.sensors());
                    broadcast(json.writeValueAsString(msg));
                } else if (event instanceof DomainEvent.AlarmRaised ev) {
                    Map<String, Object> msg = Map.of("type", "ALARM", "alarm", ev.alarm());
                    broadcast(json.writeValueAsString(msg));
                } else if (event instanceof DomainEvent.PlantEmergencyShutdownInitiated ev) {
                    broadcast(json.writeValueAsString(Map.of("type", "ESD_EXECUTED", "event", ev)));
                } else if (event instanceof DomainEvent.AutonomousSafetyModeActivated ev) {
                    broadcast(json.writeValueAsString(Map.of("type", "AUTONOMOUS_ACTIVATED", "event", ev)));
                }
            } catch (Exception ignored) {}
        });
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        session.sendMessage(new TextMessage(json.writeValueAsString(Map.of(
                "type", "WELCOME",
                "message", "Connected to Plant Twin Stream",
                "time", Instant.now().toString()
        ))));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
    }

    private void broadcast(String payload) {
        TextMessage msg = new TextMessage(payload);
        for (WebSocketSession s : sessions) {
            try {
                if (s.isOpen()) s.sendMessage(msg);
            } catch (Exception ignored) {
                sessions.remove(s);
            }
        }
    }
}
