package com.crm.lead.dto;

public record CreateCustomerRequest(
        String name,
        String email,
        String phone,
        String company,
        Long convertedFromLeadId
) {}
