package com.insurepro.admin.service;

import com.insurepro.admin.dto.ClaimDocumentRequest;
import com.insurepro.admin.dto.ClaimRequest;
import com.insurepro.admin.entity.Claim;
import com.insurepro.admin.entity.ClaimDocument;
import com.insurepro.admin.entity.ClaimStatus;
import com.insurepro.admin.entity.Policy;
import com.insurepro.admin.entity.VerificationStatus;
import com.insurepro.admin.exception.ApiException;
import com.insurepro.admin.repository.ClaimDocumentRepository;
import com.insurepro.admin.repository.ClaimRepository;
import com.insurepro.admin.repository.CustomerRepository;
import com.insurepro.admin.repository.InsuranceProductRepository;
import com.insurepro.admin.repository.PolicyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the claim rules: policy-period validation, non-existent
 * policy, claim status flow, claim-document metadata, and the rule that a
 * policy with claims cannot be deleted.
 */
@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private ClaimDocumentRepository documentRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private InsuranceProductRepository productRepository;

    private ClaimService claimService;
    private ClaimDocumentService documentService;
    private PolicyService policyService;

    @BeforeEach
    void setUp() {
        claimService = new ClaimService(claimRepository, policyRepository);
        documentService = new ClaimDocumentService(documentRepository, claimRepository);
        policyService = new PolicyService(policyRepository, customerRepository,
                productRepository, claimRepository);
    }

    // ---------- helpers ----------

    /** POL-1001, valid 2026-01-01 to 2027-01-01. */
    private Policy policy() {
        Policy policy = new Policy();
        policy.setPolicyId(1L);
        policy.setPolicyNumber("POL-1001");
        policy.setStartDate(LocalDate.of(2026, 1, 1));
        policy.setEndDate(LocalDate.of(2027, 1, 1));
        return policy;
    }

    private Claim submittedClaim() {
        Claim claim = new Claim();
        claim.setClaimId(1L);
        claim.setClaimNumber("CLM-2001");
        claim.setPolicy(policy());
        claim.setIncidentDate(LocalDate.of(2026, 2, 10));
        claim.setClaimDate(LocalDate.of(2026, 2, 12));
        claim.setClaimedAmount(new BigDecimal("45000"));
        claim.setApprovedAmount(BigDecimal.ZERO);
        claim.setClaimStatus(ClaimStatus.SUBMITTED);
        return claim;
    }

    private ClaimRequest claimRequest(LocalDate incidentDate) {
        ClaimRequest request = new ClaimRequest();
        request.setClaimNumber("CLM-2006");
        request.setPolicyId(1L);
        request.setIncidentDate(incidentDate);
        request.setClaimDate(LocalDate.of(2026, 5, 11));
        request.setClaimedAmount(new BigDecimal("30000"));
        request.setApprovedAmount(BigDecimal.ZERO);
        request.setRemarks("Test claim");
        return request;
    }

    // ---------- claim creation: incident date within the policy period ----------

    @Test
    void createClaim_incidentDateWithinPolicyPeriod_succeeds() {
        when(claimRepository.existsByClaimNumber("CLM-2006")).thenReturn(false);
        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy()));
        when(claimRepository.save(any(Claim.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Claim created = claimService.create(claimRequest(LocalDate.of(2026, 5, 10)));

        assertEquals("CLM-2006", created.getClaimNumber());
        assertEquals(ClaimStatus.SUBMITTED, created.getClaimStatus());
        assertEquals(1L, created.getPolicy().getPolicyId());
        verify(claimRepository).save(any(Claim.class));
    }

    @Test
    void createClaim_incidentDateBeforePolicyStart_rejected() {
        when(claimRepository.existsByClaimNumber("CLM-2006")).thenReturn(false);
        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy()));

        ApiException ex = assertThrows(ApiException.class,
                () -> claimService.create(claimRequest(LocalDate.of(2025, 12, 31))));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(ex.getMessage().contains("must fall within the policy period"));
        verify(claimRepository, never()).save(any(Claim.class));
    }

    @Test
    void createClaim_incidentDateAfterPolicyEnd_rejected() {
        when(claimRepository.existsByClaimNumber("CLM-2006")).thenReturn(false);
        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy()));

        ApiException ex = assertThrows(ApiException.class,
                () -> claimService.create(claimRequest(LocalDate.of(2027, 1, 2))));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(ex.getMessage().contains("must fall within the policy period"));
        verify(claimRepository, never()).save(any(Claim.class));
    }

    @Test
    void createClaim_nonExistentPolicy_rejected() {
        when(claimRepository.existsByClaimNumber("CLM-2006")).thenReturn(false);
        when(policyRepository.findById(1L)).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class,
                () -> claimService.create(claimRequest(LocalDate.of(2026, 5, 10))));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        assertTrue(ex.getMessage().contains("Policy not found"));
        verify(claimRepository, never()).save(any(Claim.class));
    }

    @Test
    void createClaim_duplicateClaimNumber_rejected() {
        when(claimRepository.existsByClaimNumber("CLM-2006")).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class,
                () -> claimService.create(claimRequest(LocalDate.of(2026, 5, 10))));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(claimRepository, never()).save(any(Claim.class));
    }

    // ---------- claim documents: metadata only ----------

    @Test
    void addDocumentMetadata_succeedsAndDefaultsToPending() {
        ClaimDocumentRequest request = new ClaimDocumentRequest();
        request.setClaimId(1L);
        request.setDocumentType("Hospital Bill");
        request.setDocumentReference("HOSP-2026-0999");
        request.setReceivedDate(LocalDate.of(2026, 5, 12));
        request.setRemarks("Test document");

        when(claimRepository.findById(1L)).thenReturn(Optional.of(submittedClaim()));
        when(documentRepository.save(any(ClaimDocument.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ClaimDocument created = documentService.create(request);

        assertEquals("Hospital Bill", created.getDocumentType());
        assertEquals("HOSP-2026-0999", created.getDocumentReference());
        assertEquals(VerificationStatus.PENDING, created.getVerificationStatus());
        verify(documentRepository).save(any(ClaimDocument.class));
    }

    @Test
    void updateDocumentVerificationStatus_pendingToVerified() {
        ClaimDocument document = new ClaimDocument();
        document.setDocumentId(1L);
        document.setClaim(submittedClaim());
        document.setDocumentType("Prescription");
        document.setDocumentReference("RX-2026-091");
        document.setReceivedDate(LocalDate.of(2026, 4, 17));
        document.setVerificationStatus(VerificationStatus.PENDING);

        when(documentRepository.findById(1L)).thenReturn(Optional.of(document));
        when(documentRepository.save(any(ClaimDocument.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ClaimDocument updated = documentService.updateVerificationStatus(
                1L, VerificationStatus.VERIFIED);

        assertEquals(VerificationStatus.VERIFIED, updated.getVerificationStatus());
        verify(documentRepository).save(any(ClaimDocument.class));
    }

    @Test
    void addDocument_forNonExistentClaim_rejected() {
        ClaimDocumentRequest request = new ClaimDocumentRequest();
        request.setClaimId(99L);
        request.setDocumentType("Hospital Bill");
        request.setDocumentReference("HOSP-2026-0999");
        request.setReceivedDate(LocalDate.of(2026, 5, 12));

        when(claimRepository.findById(99L)).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class,
                () -> documentService.create(request));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        verify(documentRepository, never()).save(any(ClaimDocument.class));
    }

    // ---------- claim status flow ----------

    @Test
    void updateClaimStatus_validTransition_succeeds() {
        when(claimRepository.findById(1L)).thenReturn(Optional.of(submittedClaim()));
        when(claimRepository.save(any(Claim.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Claim updated = claimService.updateStatus(1L, ClaimStatus.UNDER_REVIEW);

        assertEquals(ClaimStatus.UNDER_REVIEW, updated.getClaimStatus());
        verify(claimRepository).save(any(Claim.class));
    }

    @Test
    void updateClaimStatus_invalidTransition_rejected() {
        when(claimRepository.findById(1L)).thenReturn(Optional.of(submittedClaim()));

        ApiException ex = assertThrows(ApiException.class,
                () -> claimService.updateStatus(1L, ClaimStatus.SETTLED));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(ex.getMessage().contains("Invalid claim status transition"));
        verify(claimRepository, never()).save(any(Claim.class));
    }

    @Test
    void updateClaimStatus_approvedBackToUnderReview_rejected() {
        Claim approved = submittedClaim();
        approved.setClaimStatus(ClaimStatus.APPROVED);
        when(claimRepository.findById(1L)).thenReturn(Optional.of(approved));

        ApiException ex = assertThrows(ApiException.class,
                () -> claimService.updateStatus(1L, ClaimStatus.UNDER_REVIEW));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(claimRepository, never()).save(any(Claim.class));
    }

    // ---------- policy deletion guard ----------

    @Test
    void deletePolicy_withClaims_rejected() {
        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy()));
        when(claimRepository.existsByPolicyPolicyId(1L)).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class,
                () -> policyService.delete(1L));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(ex.getMessage().contains("Cannot delete policy"));
        verify(policyRepository, never()).delete(any(Policy.class));
    }

    @Test
    void deletePolicy_withoutClaims_succeeds() {
        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy()));
        when(claimRepository.existsByPolicyPolicyId(1L)).thenReturn(false);

        policyService.delete(1L);

        verify(policyRepository).delete(any(Policy.class));
    }
}
