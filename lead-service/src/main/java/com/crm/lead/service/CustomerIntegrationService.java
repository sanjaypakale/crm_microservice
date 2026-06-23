package com.crm.lead.service;

import com.crm.lead.client.CustomerClient;
import com.crm.lead.dto.CreateCustomerRequest;
import com.crm.lead.dto.CustomerResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

@Service
public class CustomerIntegrationService {

    private final CustomerClient customerClient;

    public CustomerIntegrationService(CustomerClient customerClient) {
        this.customerClient = customerClient;
    }

    @CircuitBreaker(name = "customerService", fallbackMethod = "createCustomerFallback")
    @Retry(name = "customerService")
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        return customerClient.createCustomer(request);
    }

    @SuppressWarnings("unused")
    private CustomerResponse createCustomerFallback(CreateCustomerRequest request, Throwable ex) {
        throw new ResponseStatusException(
                SERVICE_UNAVAILABLE,
                "Customer service unavailable: " + ex.getMessage()
        );
    }
}
