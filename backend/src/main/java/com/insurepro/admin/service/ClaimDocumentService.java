package com.insurepro.admin.service;

import com.insurepro.admin.dto.ClaimDocumentRequest;
import com.insurepro.admin.entity.Claim;
import com.insurepro.admin.entity.ClaimDocument;
import com.insurepro.admin.entity.VerificationStatus;
import com.insurepro.admin.exception.ApiException;
import com.insurepro.admin.repository.ClaimDocumentRepository;
import com.insurepro.admin.repository.ClaimRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Claim documents are METADATA ONLY - no file is uploaded or stored.
 * Only the document type, reference, received date and verification status
 * are recorded.
 */
@Service
@Transactional
public class ClaimDocumentService {

    private final ClaimDocumentRepository documentRepository;
    private final ClaimRepository claimRepository;

    public ClaimDocumentService(ClaimDocumentRepository documentRepository,
                                ClaimRepository claimRepository) {
        this.documentRepository = documentRepository;
        this.claimRepository = claimRepository;
    }

    @Transactional(readOnly = true)
    public Page<ClaimDocument> list(String search, int page, int size,
                                    String status, Long claimId) {
        Pageable pageable = PageRequest.of(page, size);
        VerificationStatus verificationStatus = parseStatus(status);
        boolean hasSearch = search != null && !search.isBlank();
        if (claimId != null && !hasSearch && verificationStatus == null) {
            return documentRepository.findByClaimClaimId(claimId, pageable);
        }
        if (hasSearch && verificationStatus != null) {
            return documentRepository.searchByStatus(search.trim(), verificationStatus, pageable);
        }
        if (hasSearch) {
            return documentRepository.search(search.trim(), pageable);
        }
        if (verificationStatus != null) {
            return documentRepository.findByVerificationStatus(verificationStatus, pageable);
        }
        return documentRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public ClaimDocument getById(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound(
                        "Claim document not found with id: " + id));
    }

    public ClaimDocument create(ClaimDocumentRequest request) {
        Claim claim = claimRepository.findById(request.getClaimId())
                .orElseThrow(() -> ApiException.notFound(
                        "Claim not found with id: " + request.getClaimId()));
        ClaimDocument document = new ClaimDocument();
        document.setClaim(claim);
        document.setDocumentType(request.getDocumentType());
        document.setDocumentReference(request.getDocumentReference());
        document.setReceivedDate(request.getReceivedDate());
        document.setVerificationStatus(request.getVerificationStatus() == null
                ? VerificationStatus.PENDING : request.getVerificationStatus());
        document.setRemarks(request.getRemarks());
        return documentRepository.save(document);
    }

    public ClaimDocument update(Long id, ClaimDocumentRequest request) {
        ClaimDocument document = getById(id);
        Claim claim = document.getClaim();
        if (!claim.getClaimId().equals(request.getClaimId())) {
            claim = claimRepository.findById(request.getClaimId())
                    .orElseThrow(() -> ApiException.notFound(
                            "Claim not found with id: " + request.getClaimId()));
        }
        document.setClaim(claim);
        document.setDocumentType(request.getDocumentType());
        document.setDocumentReference(request.getDocumentReference());
        document.setReceivedDate(request.getReceivedDate());
        if (request.getVerificationStatus() != null) {
            document.setVerificationStatus(request.getVerificationStatus());
        }
        document.setRemarks(request.getRemarks());
        return documentRepository.save(document);
    }

    /** Updates only the verification status of a document (PENDING / VERIFIED / REJECTED). */
    public ClaimDocument updateVerificationStatus(Long id, VerificationStatus status) {
        ClaimDocument document = getById(id);
        document.setVerificationStatus(status);
        return documentRepository.save(document);
    }

    public void delete(Long id) {
        ClaimDocument document = getById(id);
        documentRepository.delete(document);
    }

    private VerificationStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return VerificationStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw ApiException.badRequest(
                    "Invalid status '" + status + "'. Allowed values: PENDING, VERIFIED, REJECTED.");
        }
    }
}
