package com.crm.opportunity.event;

import java.math.BigDecimal;
import java.time.Instant;

public record OpportunityCreatedEvent(
        String eventType,
        Long opportunityId,
        String title,
        BigDecimal amount,
        Long customerId,
        Instant occurredAt
) {
    public static OpportunityCreatedEvent of(Long opportunityId, String title, BigDecimal amount, Long customerId) {
        return new OpportunityCreatedEvent(
                "OpportunityCreated",
                opportunityId,
                title,
                amount,
                customerId,
                Instant.now()
        );
    }
}
