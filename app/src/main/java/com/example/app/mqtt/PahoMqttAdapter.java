package com.example.app.mqtt;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.eclipse.paho.client.mqttv3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PahoMqttAdapter implements MqttGateway {

    @Value("${mqtt.broker.url:tcp://localhost:1883}")
    private String brokerUrl;

    private MqttClient client;

    @PostConstruct
    public void connect() {
        try {
            client = new MqttClient(brokerUrl, "doventure-app-publisher");
            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);
            client.connect(options);
            System.out.println("Connected to MQTT broker: " + brokerUrl);
        } catch (MqttException e) {
            System.err.println("Could not connect to MQTT broker: " + e.getMessage());
        }
    }

    @Override
    public void publish(String topic, String message) {
        if (client == null || !client.isConnected()) {
            System.err.println("MQTT not connected, skipping publish to: " + topic);
            return;
        }
        try {
            MqttMessage mqttMessage = new MqttMessage(message.getBytes());
            mqttMessage.setQos(1);
            client.publish(topic, mqttMessage);
            System.out.println("Published to [" + topic + "]: " + message);
        } catch (MqttException e) {
            System.err.println("Failed to publish MQTT message: " + e.getMessage());
        }
    }

    @PreDestroy
    public void disconnect() {
        if (client != null && client.isConnected()) {
            try {
                client.disconnect();
            } catch (MqttException ignored) {}
        }
    }
}
