package com.crm.lead.event;

import java.time.Instant;

public record LeadCreatedEvent(
        String eventType,
        Long leadId,
        String name,
        String email,
        String source,
        Instant occurredAt
) {
    public static LeadCreatedEvent of(Long leadId, String name, String email, String source) {
        return new LeadCreatedEvent("LeadCreated", leadId, name, email, source, Instant.now());
    }
}
