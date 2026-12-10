package com.example.analyseservice.adapter.in.messaging;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class RabattEventListener {

    @KafkaListener(topics = "rabatt-aktionen", groupId = "analyse-group")
    public void empfangeNachricht(String nachricht) {
        System.out.println("ANALYSE-SERVICE HAT EMPFANGEN: " + nachricht);
    }
}