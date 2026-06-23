package com.crm.notification.consumer;

import com.crm.notification.event.CustomerCreatedEvent;
import com.crm.notification.event.LeadCreatedEvent;
import com.crm.notification.event.OpportunityCreatedEvent;
import com.crm.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CrmEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(CrmEventConsumer.class);

    private final NotificationService notificationService;

    public CrmEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "${crm.kafka.topics.lead-created:lead-created}", groupId = "crm-notification-group")
    public void onLeadCreated(LeadCreatedEvent event) {
        log.info("Received LeadCreated event: leadId={}", event.leadId());
        String message = String.format(
                "New lead '%s' from source '%s' has been created.",
                event.name(),
                event.source() != null ? event.source() : "unknown"
        );
        notificationService.save("LeadCreated", message, event.email(), event.leadId());
    }

    @KafkaListener(topics = "${crm.kafka.topics.customer-created:customer-created}", groupId = "crm-notification-group")
    public void onCustomerCreated(CustomerCreatedEvent event) {
        log.info("Received CustomerCreated event: customerId={}", event.customerId());
        String message = event.convertedFromLeadId() != null
                ? String.format("Lead #%d converted to customer '%s'.", event.convertedFromLeadId(), event.name())
                : String.format("New customer '%s' has been created.", event.name());
        notificationService.save("CustomerCreated", message, event.email(), event.customerId());
    }

    @KafkaListener(topics = "${crm.kafka.topics.opportunity-created:opportunity-created}", groupId = "crm-notification-group")
    public void onOpportunityCreated(OpportunityCreatedEvent event) {
        log.info("Received OpportunityCreated event: opportunityId={}", event.opportunityId());
        String message = String.format(
                "New opportunity '%s' worth %s created for customer #%d.",
                event.title(),
                event.amount(),
                event.customerId()
        );
        notificationService.save("OpportunityCreated", message, null, event.opportunityId());
    }
}
