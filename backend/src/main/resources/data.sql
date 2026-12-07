-- InsurePro seed data (canonical sample data).
-- Runs on every application start; INSERT IGNORE keeps it idempotent.
-- 5 customers, 5 products, 6 policies (5 ACTIVE, 1 EXPIRED),
-- 5 claims (1 SUBMITTED, 1 UNDER_REVIEW, 1 APPROVED, 1 REJECTED, 1 SETTLED),
-- 6 claim documents (4 VERIFIED, 2 PENDING).

INSERT IGNORE INTO customers (customer_id, customer_code, full_name, date_of_birth, phone, email, address) VALUES
(1, 'CUST-001', 'Ramesh Kumar', '1985-03-12', '9845012345', 'ramesh.kumar@gmail.com', 'Jayanagar, Bengaluru'),
(2, 'CUST-002', 'Anitha Rao', '1990-07-25', '9845098765', 'anitha.rao@gmail.com', 'Koramangala, Bengaluru'),
(3, 'CUST-003', 'Suresh Nair', '1978-11-08', '9845551234', 'suresh.nair@gmail.com', 'HSR Layout, Bengaluru'),
(4, 'CUST-004', 'Divya Shetty', '1995-01-30', '9845667890', 'divya.shetty@gmail.com', 'Malleshwaram, Bengaluru'),
(5, 'CUST-005', 'Arjun Mehta', '1988-06-17', '9845778901', 'arjun.mehta@gmail.com', 'Indiranagar, Bengaluru');

INSERT IGNORE INTO insurance_products (product_id, product_code, product_name, insurance_type, description, base_premium, active) VALUES
(1, 'PROD-01', 'Health Shield', 'Health', 'Comprehensive health insurance covering hospitalisation and medical expenses.', 12000.00, true),
(2, 'PROD-02', 'Motor Secure', 'Motor', 'Motor insurance covering own damage and third-party liability.', 8000.00, true),
(3, 'PROD-03', 'Life Secure', 'Life', 'Term life insurance providing financial protection to the family.', 20000.00, true),
(4, 'PROD-04', 'Travel Safe', 'Travel', 'Travel insurance covering trip cancellation, baggage loss and medical emergencies abroad.', 3000.00, true),
(5, 'PROD-05', 'Home Protect', 'Home', 'Home insurance covering the building and household contents against fire, theft and natural calamities.', 15000.00, true);

INSERT IGNORE INTO policies (policy_id, policy_number, customer_id, product_id, start_date, end_date, premium_amount, sum_insured, policy_status) VALUES
(1, 'POL-1001', 1, 1, '2026-01-01', '2027-01-01', 12500.00, 500000.00, 'ACTIVE'),
(2, 'POL-1002', 1, 2, '2026-02-01', '2027-02-01', 8500.00, 800000.00, 'ACTIVE'),
(3, 'POL-1003', 2, 3, '2026-01-15', '2027-01-15', 24000.00, 1000000.00, 'ACTIVE'),
(4, 'POL-1004', 3, 1, '2026-03-01', '2027-03-01', 15000.00, 500000.00, 'ACTIVE'),
(5, 'POL-1005', 4, 2, '2026-02-15', '2027-02-15', 7200.00, 600000.00, 'ACTIVE'),
(6, 'POL-1006', 5, 4, '2025-01-01', '2026-01-01', 3500.00, 300000.00, 'EXPIRED');

INSERT IGNORE INTO claims (claim_id, claim_number, policy_id, incident_date, claim_date, claimed_amount, approved_amount, claim_status, remarks) VALUES
(1, 'CLM-2001', 1, '2026-02-10', '2026-02-12', 45000.00, 40000.00, 'APPROVED', 'Hospitalisation expenses for surgery.'),
(2, 'CLM-2002', 2, '2026-03-05', '2026-03-06', 120000.00, 120000.00, 'SETTLED', 'Motor accident repair claim, fully settled.'),
(3, 'CLM-2003', 4, '2026-04-15', '2026-04-16', 25000.00, 0.00, 'UNDER_REVIEW', 'Health claim under review by the claims team.'),
(4, 'CLM-2004', 3, '2026-05-20', '2026-05-21', 500000.00, 0.00, 'SUBMITTED', 'Life insurance claim submitted, documents pending.'),
(5, 'CLM-2005', 5, '2026-06-01', '2026-06-02', 15000.00, 0.00, 'REJECTED', 'Motor claim rejected: damage not covered under the policy.');

INSERT IGNORE INTO claim_documents (document_id, claim_id, document_type, document_reference, received_date, verification_status, remarks) VALUES
(1, 1, 'Hospital Bill', 'HOSP-2026-0112', '2026-02-13', 'VERIFIED', 'Final hospital bill for the surgery.'),
(2, 1, 'Discharge Summary', 'DS-2026-045', '2026-02-14', 'VERIFIED', 'Discharge summary from the hospital.'),
(3, 2, 'Police FIR', 'FIR-2026-7781', '2026-03-07', 'VERIFIED', 'FIR copy for the motor accident.'),
(4, 2, 'Repair Estimate', 'REP-2026-220', '2026-03-08', 'VERIFIED', 'Authorised garage repair estimate.'),
(5, 3, 'Prescription', 'RX-2026-091', '2026-04-17', 'PENDING', 'Doctor prescription, verification pending.'),
(6, 4, 'Death Certificate', 'DC-2026-332', '2026-05-22', 'PENDING', 'Death certificate, verification pending.');
