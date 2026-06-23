package com.crm.customer.event;

import java.time.Instant;

public record CustomerCreatedEvent(
        String eventType,
        Long customerId,
        String name,
        String email,
        Long convertedFromLeadId,
        Instant occurredAt
) {
    public static CustomerCreatedEvent of(Long customerId, String name, String email, Long convertedFromLeadId) {
        return new CustomerCreatedEvent(
                "CustomerCreated",
                customerId,
                name,
                email,
                convertedFromLeadId,
                Instant.now()
        );
    }
}
