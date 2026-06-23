package com.crm.opportunity.config;

import com.crm.opportunity.event.OpportunityCreatedEvent;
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
    public NewTopic opportunityCreatedTopic(
            @Value("${crm.kafka.topics.opportunity-created:opportunity-created}") String topic) {
        return TopicBuilder.name(topic).partitions(3).replicas(1).build();
    }

    @Bean
    public KafkaTemplate<String, OpportunityCreatedEvent> opportunityKafkaTemplate(
            ProducerFactory<String, OpportunityCreatedEvent> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
}
