package com.example.app.mqtt;

import com.example.app.score.LocationVisitEvent;
import com.example.app.score.LocationVisitObserver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MqttPublisher implements LocationVisitObserver {

    private static final String TOPIC = "doventure/location/visited";

    private final MqttGateway mqttGateway;

    @Override
    public void onLocationVisited(LocationVisitEvent event) {
        String payload = String.format(
                "{\"userId\":%d,\"mapObjectId\":%d,\"mapObjectType\":\"%s\",\"points\":%d}",
                event.user().getId(),
                event.mapObjectId(),
                event.mapObjectType(),
                event.points()
        );
        mqttGateway.publish(TOPIC, payload);
    }
}
