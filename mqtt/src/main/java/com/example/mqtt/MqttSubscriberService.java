package com.example.mqtt;

import org.eclipse.paho.client.mqttv3.*;

public class MqttSubscriberService implements MqttCallback {

    private MqttClient client;

    public void start() {
        try {
            client = new MqttClient(MqttConfig.BROKER_URL, MqttConfig.CLIENT_ID);
            client.setCallback(this);
            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);
            client.connect(options);
            client.subscribe(MqttConfig.TOPIC_LOCATION_VISITED);
            System.out.println("Subscribed to: " + MqttConfig.TOPIC_LOCATION_VISITED);
        } catch (MqttException e) {
            System.err.println("Failed to connect to MQTT broker: " + e.getMessage());
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        System.err.println("MQTT connection lost: " + cause.getMessage());
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
        System.out.println("Received on [" + topic + "]: " + new String(message.getPayload()));
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        // subscriber does not publish
    }
}
