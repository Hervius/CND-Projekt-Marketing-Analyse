package com.example.marketing.adapter.out.messaging;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class RabattEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public RabattEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendeNeueAktion(String aktionName) {
        // Sendet eine Nachricht an das Topic "rabatt-aktionen"
        kafkaTemplate.send("rabatt-aktionen", "Neue Aktion: " + aktionName);
    }
}