package com.lostpet.backend.kafka;

import org.apache.kafka.clients.CommonClientConfigs;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {
    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;
    @Value("${spring.kafka.properties.security.protocol}")
    private String securityProtocol;
    @Value("${spring.kafka.properties.sasl.mechanism}")
    private String sslMechanism;
    @Value("${spring.kafka.properties.sasl.jaas.config}")
    private String jaasConfig;
    @Value("${spring.kafka.consumer.group-id}")
    private String consumerGroupId;

    private void applySaslIfNeeded(Map<String, Object> props) {
        if (securityProtocol != null && !securityProtocol.equals("PLAINTEXT")) {
            props.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, securityProtocol);
            props.put("sasl.mechanism", sslMechanism);
            props.put("sasl.jaas.config", jaasConfig);
        }
    }

    private Map<String, Object> buildProducerProperties() {
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        configProps.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        applySaslIfNeeded(configProps);
        return configProps;
    }

    private Map<String, Object> buildCommonConsumerProperties() {
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        configProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        configProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        configProps.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
        configProps.put(ConsumerConfig.GROUP_ID_CONFIG, consumerGroupId);
        applySaslIfNeeded(configProps);
        return configProps;
    }

    @Bean
    public ConsumerFactory<String, ImageDTO> imageConsumerFactory() {
        Map<String, Object> configProps = buildCommonConsumerProperties();
        configProps.put(JsonDeserializer.VALUE_DEFAULT_TYPE, "com.lostpet.backend.kafka.ImageDTO");
        JsonDeserializer<ImageDTO> deserializer = new JsonDeserializer<>(ImageDTO.class);
        return new DefaultKafkaConsumerFactory<>(configProps, new StringDeserializer(), deserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, ImageDTO> imageKafkaListenerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, ImageDTO> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(imageConsumerFactory());
        return factory;
    }

    // 🔹 Consumer Factory for ImageDTO
    @Bean
    public ConsumerFactory<String, PetExtractedDTO> petConsumerFactory() {
        Map<String, Object> configProps = buildCommonConsumerProperties();
        configProps.put(JsonDeserializer.VALUE_DEFAULT_TYPE, "com.lostpet.backend.kafka.PetExtractedDTO");
        JsonDeserializer<PetExtractedDTO> deserializer = new JsonDeserializer<>(PetExtractedDTO.class);
        return new DefaultKafkaConsumerFactory<>(configProps, new StringDeserializer(), deserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, PetExtractedDTO> petKafkaListenerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, PetExtractedDTO> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(petConsumerFactory());
        return factory;
    }

    @Bean
    public ProducerFactory<String, ImageDTO> producerFactory() {
        Map<String, Object> configProps = buildProducerProperties();
        return new DefaultKafkaProducerFactory<>(configProps);
    }

    @Bean
    public KafkaTemplate<String, ImageDTO> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
}