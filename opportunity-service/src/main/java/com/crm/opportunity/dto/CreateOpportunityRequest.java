package com.crm.opportunity.dto;

import com.crm.opportunity.model.OpportunityStage;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;

public record CreateOpportunityRequest(
        @NotBlank String title,
        String description,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        OpportunityStage stage,
        @NotNull Long customerId,
        Instant expectedCloseDate
) {}
