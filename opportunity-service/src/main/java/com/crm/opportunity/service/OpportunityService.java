package com.crm.opportunity.service;

import com.crm.opportunity.dto.CreateOpportunityRequest;
import com.crm.opportunity.dto.OpportunityResponse;
import com.crm.opportunity.event.OpportunityCreatedEvent;
import com.crm.opportunity.model.Opportunity;
import com.crm.opportunity.model.OpportunityStage;
import com.crm.opportunity.repository.OpportunityRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class OpportunityService {

    private final OpportunityRepository opportunityRepository;
    private final CustomerIntegrationService customerIntegrationService;
    private final KafkaTemplate<String, OpportunityCreatedEvent> kafkaTemplate;
    private final String opportunityCreatedTopic;

    public OpportunityService(
            OpportunityRepository opportunityRepository,
            CustomerIntegrationService customerIntegrationService,
            KafkaTemplate<String, OpportunityCreatedEvent> kafkaTemplate,
            @Value("${crm.kafka.topics.opportunity-created:opportunity-created}") String opportunityCreatedTopic) {
        this.opportunityRepository = opportunityRepository;
        this.customerIntegrationService = customerIntegrationService;
        this.kafkaTemplate = kafkaTemplate;
        this.opportunityCreatedTopic = opportunityCreatedTopic;
    }

    @Transactional
    public OpportunityResponse create(CreateOpportunityRequest request) {
        customerIntegrationService.getCustomer(request.customerId());

        Opportunity opportunity = new Opportunity();
        opportunity.setTitle(request.title());
        opportunity.setDescription(request.description());
        opportunity.setAmount(request.amount());
        opportunity.setStage(request.stage() != null ? request.stage() : OpportunityStage.PROSPECTING);
        opportunity.setCustomerId(request.customerId());
        opportunity.setExpectedCloseDate(request.expectedCloseDate());

        Opportunity saved = opportunityRepository.save(opportunity);

        OpportunityCreatedEvent event = OpportunityCreatedEvent.of(
                saved.getId(), saved.getTitle(), saved.getAmount(), saved.getCustomerId());
        kafkaTemplate.send(opportunityCreatedTopic, saved.getId().toString(), event);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OpportunityResponse getById(Long id) {
        return opportunityRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Opportunity not found"));
    }

    @Transactional(readOnly = true)
    public List<OpportunityResponse> getAll() {
        return opportunityRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<OpportunityResponse> getByCustomerId(Long customerId) {
        return opportunityRepository.findByCustomerId(customerId).stream().map(this::toResponse).toList();
    }

    private OpportunityResponse toResponse(Opportunity opportunity) {
        return new OpportunityResponse(
                opportunity.getId(),
                opportunity.getTitle(),
                opportunity.getDescription(),
                opportunity.getAmount(),
                opportunity.getStage(),
                opportunity.getCustomerId(),
                opportunity.getExpectedCloseDate(),
                opportunity.getCreatedAt()
        );
    }
}
