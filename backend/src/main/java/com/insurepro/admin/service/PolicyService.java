package com.insurepro.admin.service;

import com.insurepro.admin.dto.PolicyRequest;
import com.insurepro.admin.entity.Customer;
import com.insurepro.admin.entity.InsuranceProduct;
import com.insurepro.admin.entity.Policy;
import com.insurepro.admin.entity.PolicyStatus;
import com.insurepro.admin.exception.ApiException;
import com.insurepro.admin.repository.ClaimRepository;
import com.insurepro.admin.repository.CustomerRepository;
import com.insurepro.admin.repository.InsuranceProductRepository;
import com.insurepro.admin.repository.PolicyRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PolicyService {

    private final PolicyRepository policyRepository;
    private final CustomerRepository customerRepository;
    private final InsuranceProductRepository productRepository;
    private final ClaimRepository claimRepository;

    public PolicyService(PolicyRepository policyRepository,
                         CustomerRepository customerRepository,
                         InsuranceProductRepository productRepository,
                         ClaimRepository claimRepository) {
        this.policyRepository = policyRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.claimRepository = claimRepository;
    }

    @Transactional(readOnly = true)
    public Page<Policy> list(String search, int page, int size, String status) {
        Pageable pageable = PageRequest.of(page, size);
        PolicyStatus policyStatus = parseStatus(status);
        boolean hasSearch = search != null && !search.isBlank();
        if (hasSearch && policyStatus != null) {
            return policyRepository.searchByStatus(search.trim(), policyStatus, pageable);
        }
        if (hasSearch) {
            return policyRepository.search(search.trim(), pageable);
        }
        if (policyStatus != null) {
            return policyRepository.findByPolicyStatus(policyStatus, pageable);
        }
        return policyRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Policy getById(Long id) {
        return policyRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Policy not found with id: " + id));
    }

    public Policy create(PolicyRequest request) {
        if (policyRepository.existsByPolicyNumber(request.getPolicyNumber())) {
            throw ApiException.conflict(
                    "Policy number already exists: " + request.getPolicyNumber());
        }
        validateDates(request.getStartDate(), request.getEndDate());
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> ApiException.notFound(
                        "Customer not found with id: " + request.getCustomerId()));
        InsuranceProduct product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> ApiException.notFound(
                        "Insurance product not found with id: " + request.getProductId()));
        Policy policy = new Policy();
        apply(request, policy, customer, product);
        return policyRepository.save(policy);
    }

    public Policy update(Long id, PolicyRequest request) {
        Policy policy = getById(id);
        if (!policy.getPolicyNumber().equals(request.getPolicyNumber())
                && policyRepository.existsByPolicyNumber(request.getPolicyNumber())) {
            throw ApiException.conflict(
                    "Policy number already exists: " + request.getPolicyNumber());
        }
        validateDates(request.getStartDate(), request.getEndDate());
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> ApiException.notFound(
                        "Customer not found with id: " + request.getCustomerId()));
        InsuranceProduct product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> ApiException.notFound(
                        "Insurance product not found with id: " + request.getProductId()));
        apply(request, policy, customer, product);
        return policyRepository.save(policy);
    }

    /**
     * A policy that has claims must never be deleted: claim history is retained.
     * Cancel it instead (policyStatus = CANCELLED).
     */
    public void delete(Long id) {
        Policy policy = getById(id);
        if (claimRepository.existsByPolicyPolicyId(id)) {
            throw ApiException.badRequest(
                    "Cannot delete policy " + policy.getPolicyNumber()
                            + " because claims exist against it. "
                            + "Change its status to CANCELLED instead to retain history.");
        }
        policyRepository.delete(policy);
    }

    private void apply(PolicyRequest request, Policy policy,
                       Customer customer, InsuranceProduct product) {
        policy.setPolicyNumber(request.getPolicyNumber());
        policy.setCustomer(customer);
        policy.setProduct(product);
        policy.setStartDate(request.getStartDate());
        policy.setEndDate(request.getEndDate());
        policy.setPremiumAmount(request.getPremiumAmount());
        policy.setSumInsured(request.getSumInsured());
        policy.setPolicyStatus(request.getPolicyStatus() == null
                ? PolicyStatus.ACTIVE : request.getPolicyStatus());
    }

    private void validateDates(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw ApiException.badRequest(
                    "endDate must be on or after startDate.");
        }
    }

    private PolicyStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return PolicyStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw ApiException.badRequest(
                    "Invalid status '" + status + "'. Allowed values: ACTIVE, EXPIRED, CANCELLED.");
        }
    }
}
