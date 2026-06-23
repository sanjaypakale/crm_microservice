package com.crm.opportunity.service;

import com.crm.opportunity.client.CustomerClient;
import com.crm.opportunity.dto.CustomerResponse;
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

    @CircuitBreaker(name = "customerService", fallbackMethod = "getCustomerFallback")
    @Retry(name = "customerService")
    public CustomerResponse getCustomer(Long customerId) {
        return customerClient.getCustomer(customerId);
    }

    @SuppressWarnings("unused")
    private CustomerResponse getCustomerFallback(Long customerId, Throwable ex) {
        throw new ResponseStatusException(
                SERVICE_UNAVAILABLE,
                "Customer service unavailable: " + ex.getMessage()
        );
    }
}
