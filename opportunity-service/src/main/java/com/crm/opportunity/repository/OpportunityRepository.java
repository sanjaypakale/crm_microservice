package com.crm.opportunity.repository;

import com.crm.opportunity.model.Opportunity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OpportunityRepository extends JpaRepository<Opportunity, Long> {
    List<Opportunity> findByCustomerId(Long customerId);
}
