package com.insurepro.admin.service;

import com.insurepro.admin.dto.ClaimRequest;
import com.insurepro.admin.entity.Claim;
import com.insurepro.admin.entity.ClaimStatus;
import com.insurepro.admin.entity.Policy;
import com.insurepro.admin.exception.ApiException;
import com.insurepro.admin.repository.ClaimRepository;
import com.insurepro.admin.repository.PolicyRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class ClaimService {

    /**
     * Allowed claim status transitions:
     * SUBMITTED -> UNDER_REVIEW -> APPROVED / REJECTED -> SETTLED.
     * REJECTED and SETTLED are terminal.
     */
    private static final Map<ClaimStatus, Set<ClaimStatus>> ALLOWED_TRANSITIONS = Map.of(
            ClaimStatus.SUBMITTED, Set.of(ClaimStatus.UNDER_REVIEW),
            ClaimStatus.UNDER_REVIEW, Set.of(ClaimStatus.APPROVED, ClaimStatus.REJECTED),
            ClaimStatus.APPROVED, Set.of(ClaimStatus.SETTLED),
            ClaimStatus.REJECTED, Set.of(),
            ClaimStatus.SETTLED, Set.of()
    );

    private final ClaimRepository claimRepository;
    private final PolicyRepository policyRepository;

    public ClaimService(ClaimRepository claimRepository,
                        PolicyRepository policyRepository) {
        this.claimRepository = claimRepository;
        this.policyRepository = policyRepository;
    }

    @Transactional(readOnly = true)
    public Page<Claim> list(String search, int page, int size, String status) {
        Pageable pageable = PageRequest.of(page, size);
        ClaimStatus claimStatus = parseStatus(status);
        boolean hasSearch = search != null && !search.isBlank();
        if (hasSearch && claimStatus != null) {
            return claimRepository.searchByStatus(search.trim(), claimStatus, pageable);
        }
        if (hasSearch) {
            return claimRepository.search(search.trim(), pageable);
        }
        if (claimStatus != null) {
            return claimRepository.findByClaimStatus(claimStatus, pageable);
        }
        return claimRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Claim getById(Long id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Claim not found with id: " + id));
    }

    public Claim create(ClaimRequest request) {
        if (claimRepository.existsByClaimNumber(request.getClaimNumber())) {
            throw ApiException.conflict(
                    "Claim number already exists: " + request.getClaimNumber());
        }
        Policy policy = policyRepository.findById(request.getPolicyId())
                .orElseThrow(() -> ApiException.notFound(
                        "Policy not found with id: " + request.getPolicyId()));
        validateIncidentWithinPolicy(request.getIncidentDate(), policy);
        Claim claim = new Claim();
        claim.setClaimNumber(request.getClaimNumber());
        claim.setPolicy(policy);
        claim.setIncidentDate(request.getIncidentDate());
        claim.setClaimDate(request.getClaimDate() == null
                ? LocalDate.now() : request.getClaimDate());
        claim.setClaimedAmount(request.getClaimedAmount());
        claim.setApprovedAmount(request.getApprovedAmount() == null
                ? BigDecimal.ZERO : request.getApprovedAmount());
        // A new claim always starts as SUBMITTED.
        claim.setClaimStatus(ClaimStatus.SUBMITTED);
        claim.setRemarks(request.getRemarks());
        return claimRepository.save(claim);
    }

    public Claim update(Long id, ClaimRequest request) {
        Claim claim = getById(id);
        if (!claim.getClaimNumber().equals(request.getClaimNumber())
                && claimRepository.existsByClaimNumber(request.getClaimNumber())) {
            throw ApiException.conflict(
                    "Claim number already exists: " + request.getClaimNumber());
        }
        Policy policy = claim.getPolicy();
        if (!policy.getPolicyId().equals(request.getPolicyId())) {
            policy = policyRepository.findById(request.getPolicyId())
                    .orElseThrow(() -> ApiException.notFound(
                            "Policy not found with id: " + request.getPolicyId()));
        }
        validateIncidentWithinPolicy(request.getIncidentDate(), policy);
        claim.setClaimNumber(request.getClaimNumber());
        claim.setPolicy(policy);
        claim.setIncidentDate(request.getIncidentDate());
        claim.setClaimDate(request.getClaimDate() == null
                ? claim.getClaimDate() : request.getClaimDate());
        claim.setClaimedAmount(request.getClaimedAmount());
        claim.setApprovedAmount(request.getApprovedAmount() == null
                ? BigDecimal.ZERO : request.getApprovedAmount());
        if (request.getClaimStatus() != null) {
            validateTransition(claim.getClaimStatus(), request.getClaimStatus());
            claim.setClaimStatus(request.getClaimStatus());
        }
        claim.setRemarks(request.getRemarks());
        return claimRepository.save(claim);
    }

    /** Moves a claim to a new status, enforcing the allowed status flow. */
    public Claim updateStatus(Long id, ClaimStatus newStatus) {
        Claim claim = getById(id);
        validateTransition(claim.getClaimStatus(), newStatus);
        claim.setClaimStatus(newStatus);
        return claimRepository.save(claim);
    }

    public void delete(Long id) {
        Claim claim = getById(id);
        claimRepository.delete(claim);
    }

    private void validateTransition(ClaimStatus current, ClaimStatus next) {
        if (next == null || current == next) {
            return;
        }
        Set<ClaimStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());
        if (!allowed.contains(next)) {
            throw ApiException.badRequest(
                    "Invalid claim status transition from " + current + " to " + next
                            + ". Allowed next status(es) from " + current + ": "
                            + (allowed.isEmpty() ? "none (terminal status)" : allowed)
                            + ". Expected flow: SUBMITTED -> UNDER_REVIEW "
                            + "-> APPROVED / REJECTED -> SETTLED.");
        }
    }

    private void validateIncidentWithinPolicy(LocalDate incidentDate, Policy policy) {
        if (incidentDate == null) {
            throw ApiException.badRequest("incidentDate is required.");
        }
        if (incidentDate.isBefore(policy.getStartDate())
                || incidentDate.isAfter(policy.getEndDate())) {
            throw ApiException.badRequest(
                    "Incident date " + incidentDate + " must fall within the policy period "
                            + policy.getStartDate() + " to " + policy.getEndDate()
                            + " for policy " + policy.getPolicyNumber() + ".");
        }
    }

    private ClaimStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return ClaimStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw ApiException.badRequest(
                    "Invalid status '" + status + "'. Allowed values: SUBMITTED, UNDER_REVIEW, "
                            + "APPROVED, REJECTED, SETTLED.");
        }
    }
}
