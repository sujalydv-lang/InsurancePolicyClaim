package com.insurepro.admin.dto;

import com.insurepro.admin.entity.VerificationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class ClaimDocumentRequest {

    @NotNull(message = "claimId is required")
    private Long claimId;

    @NotBlank(message = "documentType is required")
    private String documentType;

    @NotBlank(message = "documentReference is required")
    private String documentReference;

    @NotNull(message = "receivedDate is required")
    private LocalDate receivedDate;

    /** Defaults to PENDING when omitted. */
    private VerificationStatus verificationStatus;

    private String remarks;

    public Long getClaimId() {
        return claimId;
    }

    public void setClaimId(Long claimId) {
        this.claimId = claimId;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public String getDocumentReference() {
        return documentReference;
    }

    public void setDocumentReference(String documentReference) {
        this.documentReference = documentReference;
    }

    public LocalDate getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(LocalDate receivedDate) {
        this.receivedDate = receivedDate;
    }

    public VerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(VerificationStatus verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
