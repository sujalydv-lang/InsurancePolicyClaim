package com.insurepro.admin.dto;

import com.insurepro.admin.entity.ClaimStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ClaimRequest {

    @NotBlank(message = "claimNumber is required")
    private String claimNumber;

    @NotNull(message = "policyId is required")
    private Long policyId;

    @NotNull(message = "incidentDate is required")
    private LocalDate incidentDate;

    /** Defaults to today when omitted. */
    private LocalDate claimDate;

    @NotNull(message = "claimedAmount is required")
    @Positive(message = "claimedAmount must be greater than 0")
    private BigDecimal claimedAmount;

    /** Defaults to 0 when omitted. */
    @PositiveOrZero(message = "approvedAmount must be 0 or more")
    private BigDecimal approvedAmount;

    private ClaimStatus claimStatus;

    private String remarks;

    public String getClaimNumber() {
        return claimNumber;
    }

    public void setClaimNumber(String claimNumber) {
        this.claimNumber = claimNumber;
    }

    public Long getPolicyId() {
        return policyId;
    }

    public void setPolicyId(Long policyId) {
        this.policyId = policyId;
    }

    public LocalDate getIncidentDate() {
        return incidentDate;
    }

    public void setIncidentDate(LocalDate incidentDate) {
        this.incidentDate = incidentDate;
    }

    public LocalDate getClaimDate() {
        return claimDate;
    }

    public void setClaimDate(LocalDate claimDate) {
        this.claimDate = claimDate;
    }

    public BigDecimal getClaimedAmount() {
        return claimedAmount;
    }

    public void setClaimedAmount(BigDecimal claimedAmount) {
        this.claimedAmount = claimedAmount;
    }

    public BigDecimal getApprovedAmount() {
        return approvedAmount;
    }

    public void setApprovedAmount(BigDecimal approvedAmount) {
        this.approvedAmount = approvedAmount;
    }

    public ClaimStatus getClaimStatus() {
        return claimStatus;
    }

    public void setClaimStatus(ClaimStatus claimStatus) {
        this.claimStatus = claimStatus;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
