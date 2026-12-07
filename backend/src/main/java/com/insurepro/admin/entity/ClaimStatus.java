package com.insurepro.admin.entity;

/**
 * Claim workflow: SUBMITTED -> UNDER_REVIEW -> APPROVED / REJECTED -> SETTLED.
 * A REJECTED or SETTLED claim is terminal.
 */
public enum ClaimStatus {
    SUBMITTED,
    UNDER_REVIEW,
    APPROVED,
    REJECTED,
    SETTLED
}
