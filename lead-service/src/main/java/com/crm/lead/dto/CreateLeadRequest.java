package com.crm.lead.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateLeadRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        String phone,
        String company,
        String source
) {}
