package com.crm.notification.event;

import java.math.BigDecimal;
import java.time.Instant;

public record OpportunityCreatedEvent(
        String eventType,
        Long opportunityId,
        String title,
        BigDecimal amount,
        Long customerId,
        Instant occurredAt
) {}
