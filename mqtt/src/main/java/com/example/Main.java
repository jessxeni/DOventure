package com.example;

import com.example.mqtt.MqttSubscriberService;

public class Main {
    public static void main(String[] args) {
        System.out.println("MQTT Subscriber starting...");
        new MqttSubscriberService().start();
    }
}