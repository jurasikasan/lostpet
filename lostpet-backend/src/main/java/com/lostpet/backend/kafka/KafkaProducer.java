package com.lostpet.backend.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaProducer {
    private final KafkaTemplate<String, ImageDTO> kafkaTemplate;

    @Autowired
    public KafkaProducer(KafkaTemplate<String, ImageDTO> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage(String topic, String id, ImageDTO message) {
        kafkaTemplate.send(topic, id, message);
    }
}