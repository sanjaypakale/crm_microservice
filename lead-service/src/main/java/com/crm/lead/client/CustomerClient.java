package com.crm.lead.client;

import com.crm.lead.dto.CreateCustomerRequest;
import com.crm.lead.dto.CustomerResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "customer-service")
public interface CustomerClient {

    @PostMapping("/api/customers")
    CustomerResponse createCustomer(@RequestBody CreateCustomerRequest request);
}
