
package com.helpdesk.service;

import com.helpdesk.model.SLAPolicy;
import com.helpdesk.repository.SLARepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SLAService {

    private final SLARepository slaRepository;

    public SLAService(SLARepository slaRepository) {
        this.slaRepository = slaRepository;
    }

    // Create or update an SLA policy
    public SLAPolicy savePolicy(
            String priority,
            Integer responseTime,
            Integer resolutionTime) {

        if (priority == null || priority.isBlank()) {
            throw new IllegalArgumentException(
                    "Priority is required");
        }

        if (responseTime == null || responseTime <= 0) {
            throw new IllegalArgumentException(
                    "Response time must be greater than zero");
        }

        if (resolutionTime == null || resolutionTime <= 0) {
            throw new IllegalArgumentException(
                    "Resolution time must be greater than zero");
        }

        String normalizedPriority =
                priority.trim().toUpperCase();

        if (!List.of("LOW", "MEDIUM", "HIGH")
                .contains(normalizedPriority)) {
            throw new IllegalArgumentException(
                    "Invalid priority");
        }

        SLAPolicy policy = slaRepository
                .findByPriority(normalizedPriority)
                .orElseGet(SLAPolicy::new);

        policy.setPriority(normalizedPriority);
        policy.setResponseTime(responseTime);
        policy.setResolutionTime(resolutionTime);

        if (policy.getIsActive() == null) {
            policy.setIsActive(true);
        }

        return slaRepository.save(policy);
    }

    // Get all policies
    public List<SLAPolicy> getAllPolicies() {
        return slaRepository.findAll();
    }

    // Get active policies
    public List<SLAPolicy> getActivePolicies() {
        return slaRepository.findByIsActiveTrue();
    }

    // Activate or deactivate a policy
    public SLAPolicy updatePolicyStatus(
            Long id,
            Boolean active) {

        SLAPolicy policy = slaRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                            "SLA policy not found"));

        policy.setIsActive(active);

        return slaRepository.save(policy);
    }
}
