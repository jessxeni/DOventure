package com.example.mqtt;

public class MqttConfig {
    public static final String BROKER_URL =
            System.getenv().getOrDefault("MQTT_BROKER_URL", "tcp://localhost:1883");
    public static final String CLIENT_ID = "doventure-mqtt-subscriber";
    public static final String TOPIC_LOCATION_VISITED = "doventure/location/visited";
}
