package com.crm.opportunity.controller;

import com.crm.opportunity.dto.CreateOpportunityRequest;
import com.crm.opportunity.dto.OpportunityResponse;
import com.crm.opportunity.service.OpportunityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/opportunities")
public class OpportunityController {

    private final OpportunityService opportunityService;

    public OpportunityController(OpportunityService opportunityService) {
        this.opportunityService = opportunityService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OpportunityResponse create(@Valid @RequestBody CreateOpportunityRequest request) {
        return opportunityService.create(request);
    }

    @GetMapping("/{id}")
    public OpportunityResponse getById(@PathVariable Long id) {
        return opportunityService.getById(id);
    }

    @GetMapping
    public List<OpportunityResponse> getAll(
            @RequestParam(required = false) Long customerId) {
        if (customerId != null) {
            return opportunityService.getByCustomerId(customerId);
        }
        return opportunityService.getAll();
    }
}
