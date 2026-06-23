package com.crm.notification.event;

import java.time.Instant;

public record LeadCreatedEvent(
        String eventType,
        Long leadId,
        String name,
        String email,
        String source,
        Instant occurredAt
) {}
