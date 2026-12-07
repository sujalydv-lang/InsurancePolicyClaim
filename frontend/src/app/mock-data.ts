// Canonical sample data for InsurePro (used as demo fallback when the
// backend at http://localhost:8080/api is not reachable).
import { Customer, InsuranceProduct, Policy, Claim, ClaimDocument } from './models';

export const MOCK_CUSTOMERS: Customer[] = [
  { customerId: 'CUST-001', name: 'Ramesh Kumar', email: 'ramesh.kumar@gmail.com', phone: '9845012345', address: 'Jayanagar, Bengaluru', dateOfBirth: '1985-03-12' },
  { customerId: 'CUST-002', name: 'Anitha Rao', email: 'anitha.rao@gmail.com', phone: '9845098765', address: 'Koramangala, Bengaluru', dateOfBirth: '1990-07-25' },
  { customerId: 'CUST-003', name: 'Suresh Nair', email: 'suresh.nair@gmail.com', phone: '9845551234', address: 'HSR Layout, Bengaluru', dateOfBirth: '1978-11-08' },
  { customerId: 'CUST-004', name: 'Divya Shetty', email: 'divya.shetty@gmail.com', phone: '9845667890', address: 'Malleshwaram, Bengaluru', dateOfBirth: '1995-01-30' },
  { customerId: 'CUST-005', name: 'Arjun Mehta', email: 'arjun.mehta@gmail.com', phone: '9845778901', address: 'Indiranagar, Bengaluru', dateOfBirth: '1988-06-17' }
];

export const MOCK_PRODUCTS: InsuranceProduct[] = [
  { productId: 'PROD-01', productName: 'Health Shield', category: 'Health', basePremium: 12000, active: true },
  { productId: 'PROD-02', productName: 'Motor Secure', category: 'Motor', basePremium: 8000, active: true },
  { productId: 'PROD-03', productName: 'Life Secure', category: 'Life', basePremium: 20000, active: true },
  { productId: 'PROD-04', productName: 'Travel Safe', category: 'Travel', basePremium: 3000, active: true },
  { productId: 'PROD-05', productName: 'Home Protect', category: 'Home', basePremium: 15000, active: true }
];

export const MOCK_POLICIES: Policy[] = [
  { policyId: 'POL-1001', customerId: 'CUST-001', productId: 'PROD-01', startDate: '2026-01-01', endDate: '2027-01-01', premium: 12500, sumInsured: 500000, status: 'ACTIVE' },
  { policyId: 'POL-1002', customerId: 'CUST-001', productId: 'PROD-02', startDate: '2026-02-01', endDate: '2027-02-01', premium: 8500, sumInsured: 800000, status: 'ACTIVE' },
  { policyId: 'POL-1003', customerId: 'CUST-002', productId: 'PROD-03', startDate: '2026-01-15', endDate: '2027-01-15', premium: 24000, sumInsured: 1000000, status: 'ACTIVE' },
  { policyId: 'POL-1004', customerId: 'CUST-003', productId: 'PROD-01', startDate: '2026-03-01', endDate: '2027-03-01', premium: 15000, sumInsured: 500000, status: 'ACTIVE' },
  { policyId: 'POL-1005', customerId: 'CUST-004', productId: 'PROD-02', startDate: '2026-02-15', endDate: '2027-02-15', premium: 7200, sumInsured: 600000, status: 'ACTIVE' },
  { policyId: 'POL-1006', customerId: 'CUST-005', productId: 'PROD-04', startDate: '2025-01-01', endDate: '2026-01-01', premium: 3500, sumInsured: 300000, status: 'EXPIRED' }
];

export const MOCK_CLAIMS: Claim[] = [
  { claimId: 'CLM-2001', policyId: 'POL-1001', incidentDate: '2026-02-10', claimedAmount: 45000, approvedAmount: 40000, status: 'APPROVED' },
  { claimId: 'CLM-2002', policyId: 'POL-1002', incidentDate: '2026-03-05', claimedAmount: 120000, approvedAmount: 120000, status: 'SETTLED' },
  { claimId: 'CLM-2003', policyId: 'POL-1004', incidentDate: '2026-04-15', claimedAmount: 25000, approvedAmount: 0, status: 'UNDER_REVIEW' },
  { claimId: 'CLM-2004', policyId: 'POL-1003', incidentDate: '2026-05-20', claimedAmount: 500000, approvedAmount: 0, status: 'SUBMITTED' },
  { claimId: 'CLM-2005', policyId: 'POL-1005', incidentDate: '2026-06-01', claimedAmount: 15000, approvedAmount: 0, status: 'REJECTED' }
];

export const MOCK_DOCUMENTS: ClaimDocument[] = [
  { documentId: 'DOC-01', claimId: 'CLM-2001', documentName: 'Hospital Bill', documentNumber: 'HOSP-2026-0112', status: 'VERIFIED' },
  { documentId: 'DOC-02', claimId: 'CLM-2001', documentName: 'Discharge Summary', documentNumber: 'DS-2026-045', status: 'VERIFIED' },
  { documentId: 'DOC-03', claimId: 'CLM-2002', documentName: 'Police FIR', documentNumber: 'FIR-2026-7781', status: 'VERIFIED' },
  { documentId: 'DOC-04', claimId: 'CLM-2002', documentName: 'Repair Estimate', documentNumber: 'REP-2026-220', status: 'VERIFIED' },
  { documentId: 'DOC-05', claimId: 'CLM-2003', documentName: 'Prescription', documentNumber: 'RX-2026-091', status: 'PENDING' },
  { documentId: 'DOC-06', claimId: 'CLM-2004', documentName: 'Death Certificate', documentNumber: 'DC-2026-332', status: 'PENDING' }
];
