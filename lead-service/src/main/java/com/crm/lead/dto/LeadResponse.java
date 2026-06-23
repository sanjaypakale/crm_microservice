package com.crm.lead.dto;

import com.crm.lead.model.LeadStatus;
import java.time.Instant;

public record LeadResponse(
        Long id,
        String name,
        String email,
        String phone,
        String company,
        String source,
        LeadStatus status,
        Long customerId,
        Instant createdAt
) {}
