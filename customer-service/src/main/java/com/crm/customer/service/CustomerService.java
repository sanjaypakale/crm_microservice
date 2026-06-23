package com.crm.customer.service;

import com.crm.customer.dto.CreateCustomerRequest;
import com.crm.customer.dto.CustomerResponse;
import com.crm.customer.event.CustomerCreatedEvent;
import com.crm.customer.model.Customer;
import com.crm.customer.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final KafkaTemplate<String, CustomerCreatedEvent> kafkaTemplate;
    private final String customerCreatedTopic;

    public CustomerService(
            CustomerRepository customerRepository,
            KafkaTemplate<String, CustomerCreatedEvent> kafkaTemplate,
            @Value("${crm.kafka.topics.customer-created:customer-created}") String customerCreatedTopic) {
        this.customerRepository = customerRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.customerCreatedTopic = customerCreatedTopic;
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest request) {
        customerRepository.findByEmail(request.email()).ifPresent(c -> {
            throw new ResponseStatusException(CONFLICT, "Customer with email already exists");
        });

        Customer customer = new Customer();
        customer.setName(request.name());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        customer.setCompany(request.company());
        customer.setConvertedFromLeadId(request.convertedFromLeadId());

        Customer saved = customerRepository.save(customer);

        CustomerCreatedEvent event = CustomerCreatedEvent.of(
                saved.getId(), saved.getName(), saved.getEmail(), saved.getConvertedFromLeadId());
        kafkaTemplate.send(customerCreatedTopic, saved.getId().toString(), event);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(Long id) {
        return customerRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Customer not found"));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAll() {
        return customerRepository.findAll().stream().map(this::toResponse).toList();
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getCompany(),
                customer.getConvertedFromLeadId(),
                customer.getCreatedAt()
        );
    }
}
