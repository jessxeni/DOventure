package com.example.app.mqtt;

public interface MqttGateway {
    void publish(String topic, String message);
}
