package com.crm.notification.event;

import java.time.Instant;

public record CustomerCreatedEvent(
        String eventType,
        Long customerId,
        String name,
        String email,
        Long convertedFromLeadId,
        Instant occurredAt
) {}
