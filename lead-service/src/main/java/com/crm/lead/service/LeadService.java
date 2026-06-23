package com.crm.lead.service;

import com.crm.lead.dto.CreateCustomerRequest;
import com.crm.lead.dto.CreateLeadRequest;
import com.crm.lead.dto.CustomerResponse;
import com.crm.lead.dto.LeadResponse;
import com.crm.lead.event.LeadCreatedEvent;
import com.crm.lead.model.Lead;
import com.crm.lead.model.LeadStatus;
import com.crm.lead.repository.LeadRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class LeadService {

    private final LeadRepository leadRepository;
    private final CustomerIntegrationService customerIntegrationService;
    private final KafkaTemplate<String, LeadCreatedEvent> kafkaTemplate;
    private final String leadCreatedTopic;

    public LeadService(
            LeadRepository leadRepository,
            CustomerIntegrationService customerIntegrationService,
            KafkaTemplate<String, LeadCreatedEvent> kafkaTemplate,
            @Value("${crm.kafka.topics.lead-created:lead-created}") String leadCreatedTopic) {
        this.leadRepository = leadRepository;
        this.customerIntegrationService = customerIntegrationService;
        this.kafkaTemplate = kafkaTemplate;
        this.leadCreatedTopic = leadCreatedTopic;
    }

    @Transactional
    public LeadResponse create(CreateLeadRequest request) {
        Lead lead = new Lead();
        lead.setName(request.name());
        lead.setEmail(request.email());
        lead.setPhone(request.phone());
        lead.setCompany(request.company());
        lead.setSource(request.source());
        lead.setStatus(LeadStatus.NEW);

        Lead saved = leadRepository.save(lead);

        LeadCreatedEvent event = LeadCreatedEvent.of(
                saved.getId(), saved.getName(), saved.getEmail(), saved.getSource());
        kafkaTemplate.send(leadCreatedTopic, saved.getId().toString(), event);

        return toResponse(saved);
    }

    @Transactional
    public LeadResponse convertToCustomer(Long leadId) {
        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Lead not found"));

        if (lead.getStatus() == LeadStatus.CONVERTED) {
            throw new ResponseStatusException(BAD_REQUEST, "Lead already converted");
        }

        CreateCustomerRequest request = new CreateCustomerRequest(
                lead.getName(),
                lead.getEmail(),
                lead.getPhone(),
                lead.getCompany(),
                lead.getId()
        );

        CustomerResponse customer = customerIntegrationService.createCustomer(request);

        lead.setStatus(LeadStatus.CONVERTED);
        lead.setCustomerId(customer.id());
        Lead saved = leadRepository.save(lead);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public LeadResponse getById(Long id) {
        return leadRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Lead not found"));
    }

    @Transactional(readOnly = true)
    public List<LeadResponse> getAll() {
        return leadRepository.findAll().stream().map(this::toResponse).toList();
    }

    private LeadResponse toResponse(Lead lead) {
        return new LeadResponse(
                lead.getId(),
                lead.getName(),
                lead.getEmail(),
                lead.getPhone(),
                lead.getCompany(),
                lead.getSource(),
                lead.getStatus(),
                lead.getCustomerId(),
                lead.getCreatedAt()
        );
    }
}
