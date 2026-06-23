package com.crm.lead.controller;

import com.crm.lead.dto.CreateLeadRequest;
import com.crm.lead.dto.LeadResponse;
import com.crm.lead.service.LeadService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leads")
public class LeadController {

    private final LeadService leadService;

    public LeadController(LeadService leadService) {
        this.leadService = leadService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeadResponse create(@Valid @RequestBody CreateLeadRequest request) {
        return leadService.create(request);
    }

    @PostMapping("/{id}/convert")
    public LeadResponse convert(@PathVariable Long id) {
        return leadService.convertToCustomer(id);
    }

    @GetMapping("/{id}")
    public LeadResponse getById(@PathVariable Long id) {
        return leadService.getById(id);
    }

    @GetMapping
    public List<LeadResponse> getAll() {
        return leadService.getAll();
    }
}
