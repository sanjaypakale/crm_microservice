package com.crm.customer.dto;

import java.time.Instant;

public record CustomerResponse(
        Long id,
        String name,
        String email,
        String phone,
        String company,
        Long convertedFromLeadId,
        Instant createdAt
) {}
