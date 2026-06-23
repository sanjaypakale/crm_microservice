package com.crm.customer.config;

import com.crm.customer.event.CustomerCreatedEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic customerCreatedTopic(
            @Value("${crm.kafka.topics.customer-created:customer-created}") String topic) {
        return TopicBuilder.name(topic).partitions(3).replicas(1).build();
    }

    @Bean
    public org.springframework.kafka.core.KafkaTemplate<String, CustomerCreatedEvent> customerKafkaTemplate(
            org.springframework.kafka.core.ProducerFactory<String, CustomerCreatedEvent> producerFactory) {
        return new org.springframework.kafka.core.KafkaTemplate<>(producerFactory);
    }
}
