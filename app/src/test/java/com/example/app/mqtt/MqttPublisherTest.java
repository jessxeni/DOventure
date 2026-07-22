package com.example.app.mqtt;

import com.example.app.map.MapObjectType;
import com.example.app.score.LocationVisitEvent;
import com.example.app.user.User;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MqttPublisherTest {

    @Mock
    private MqttGateway mqttGateway;

    @Test
    void onLocationVisitedPublishesEventAsJson() throws Exception {
        MqttPublisher publisher = new MqttPublisher(mqttGateway);
        User user = new User(7L, "alice", "alice@example.com", "Alice", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 0, "hash");
        LocationVisitEvent event = new LocationVisitEvent(user, 42L, MapObjectType.PARK, 10);

        publisher.onLocationVisited(event);

        ArgumentCaptor<String> topicCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);
        verify(mqttGateway).publish(topicCaptor.capture(), payloadCaptor.capture());

        assertThat(topicCaptor.getValue()).isEqualTo("doventure/location/visited");

        Map<String, Object> payload = new ObjectMapper().readValue(
            payloadCaptor.getValue(),
            new TypeReference<>() {}
        );
        assertThat(payload).containsEntry("userId", 7)
                .containsEntry("mapObjectId", 42)
                .containsEntry("mapObjectType", "PARK")
                .containsEntry("points", 10);
    }

    @Test
    void onLocationVisitedSerializesMapObjectTypeAsEnumName() throws Exception {
        MqttPublisher publisher = new MqttPublisher(mqttGateway);
        User user = new User(3L, "bob", "bob@example.com", "Bob", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 0, "hash");
        LocationVisitEvent event = new LocationVisitEvent(user, 99L, MapObjectType.OFFICIAL_BUILDING, 5);

        publisher.onLocationVisited(event);

        ArgumentCaptor<String> topicCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);
        verify(mqttGateway).publish(topicCaptor.capture(), payloadCaptor.capture());

        assertThat(topicCaptor.getValue()).isEqualTo("doventure/location/visited");

        Map<String, Object> payload = new ObjectMapper().readValue(
            payloadCaptor.getValue(),
            new TypeReference<>() {}
        );
        assertThat(payload).containsEntry("userId", 3)
                .containsEntry("mapObjectId", 99)
                .containsEntry("mapObjectType", "OFFICIAL_BUILDING")
                .containsEntry("points", 5);
    }
}

