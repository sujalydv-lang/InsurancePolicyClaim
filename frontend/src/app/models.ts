// InsurePro data models — matches the Spring Boot backend entities exactly.
// Entities: Customer, InsuranceProduct, Policy, Claim, ClaimDocument.

export type PolicyStatus = 'ACTIVE' | 'EXPIRED' | 'CANCELLED';
export type ClaimStatus = 'SUBMITTED' | 'UNDER_REVIEW' | 'APPROVED' | 'REJECTED' | 'SETTLED';
export type DocumentStatus = 'PENDING' | 'VERIFIED' | 'REJECTED';

export interface Customer {
  customerId: string;
  name: string;
  email: string;
  phone: string;
  address: string;
  dateOfBirth: string; // yyyy-MM-dd
}

export interface InsuranceProduct {
  productId: string;
  productName: string;
  category: string; // Health | Motor | Life | Travel | Home
  basePremium: number;
  active: boolean;
}

export interface Policy {
  policyId: string;
  customerId: string;
  productId: string;
  startDate: string; // yyyy-MM-dd
  endDate: string;   // yyyy-MM-dd
  premium: number;
  sumInsured: number;
  status: PolicyStatus;
}

export interface Claim {
  claimId: string;
  policyId: string;
  incidentDate: string; // yyyy-MM-dd, must fall within the policy period
  claimedAmount: number;
  approvedAmount: number;
  status: ClaimStatus;
}

export interface ClaimDocument {
  documentId: string;
  claimId: string;
  documentName: string;
  documentNumber: string;
  status: DocumentStatus;
}
