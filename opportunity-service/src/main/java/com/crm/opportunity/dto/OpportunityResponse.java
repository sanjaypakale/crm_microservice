package com.crm.opportunity.dto;

import com.crm.opportunity.model.OpportunityStage;
import java.math.BigDecimal;
import java.time.Instant;

public record OpportunityResponse(
        Long id,
        String title,
        String description,
        BigDecimal amount,
        OpportunityStage stage,
        Long customerId,
        Instant expectedCloseDate,
        Instant createdAt
) {}
