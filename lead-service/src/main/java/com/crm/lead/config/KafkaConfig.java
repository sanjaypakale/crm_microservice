package com.crm.lead.config;

import com.crm.lead.event.LeadCreatedEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic leadCreatedTopic(
            @Value("${crm.kafka.topics.lead-created:lead-created}") String topic) {
        return TopicBuilder.name(topic).partitions(3).replicas(1).build();
    }

    @Bean
    public KafkaTemplate<String, LeadCreatedEvent> leadKafkaTemplate(
            ProducerFactory<String, LeadCreatedEvent> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
}
