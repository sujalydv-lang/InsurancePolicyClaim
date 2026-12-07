-- ============================================================================
-- InsurePro - Insurance Policy and Claims Administration System
-- Database: insurance_db (MySQL 8, InnoDB)
-- Run:  mysql -u root -p < database.sql
--       (or: mysql -u root -p -e "source database.sql")
-- 5 tables: customers, insurance_products, policies, claims, claim_documents.
-- Claim documents are METADATA ONLY - no file is stored.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS insurance_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE insurance_db;

-- ----------------------------------------------------------------------------
-- customer
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customers (
    customer_id   BIGINT       NOT NULL AUTO_INCREMENT,
    customer_code VARCHAR(20)  NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    date_of_birth DATE         NOT NULL,
    phone         VARCHAR(15)  NOT NULL,
    email         VARCHAR(100) NOT NULL,
    address       VARCHAR(255) NULL,
    PRIMARY KEY (customer_id),
    UNIQUE KEY uk_customer_code (customer_code),
    UNIQUE KEY uk_customer_email (email),
    UNIQUE KEY uk_customer_phone (phone)
) ENGINE = InnoDB;

-- ----------------------------------------------------------------------------
-- insurance_product
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS insurance_products (
    product_id    BIGINT         NOT NULL AUTO_INCREMENT,
    product_code  VARCHAR(20)    NOT NULL,
    product_name  VARCHAR(100)   NOT NULL,
    insurance_type VARCHAR(20)   NOT NULL,
    description   VARCHAR(500)   NULL,
    base_premium  DECIMAL(12, 2) NOT NULL,
    active        TINYINT(1)     NOT NULL DEFAULT 1,
    PRIMARY KEY (product_id),
    UNIQUE KEY uk_product_code (product_code),
    CHECK (insurance_type IN ('Health', 'Motor', 'Life', 'Travel', 'Home')),
    CHECK (base_premium >= 0)
) ENGINE = InnoDB;

-- ----------------------------------------------------------------------------
-- policy (Customer 1--N Policy, InsuranceProduct 1--N Policy)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS policies (
    policy_id      BIGINT         NOT NULL AUTO_INCREMENT,
    policy_number  VARCHAR(20)    NOT NULL,
    customer_id    BIGINT         NOT NULL,
    product_id     BIGINT         NOT NULL,
    start_date     DATE           NOT NULL,
    end_date       DATE           NOT NULL,
    premium_amount DECIMAL(12, 2) NOT NULL,
    sum_insured    DECIMAL(12, 2) NOT NULL,
    policy_status  VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',
    PRIMARY KEY (policy_id),
    UNIQUE KEY uk_policy_number (policy_number),
    CHECK (policy_status IN ('ACTIVE', 'EXPIRED', 'CANCELLED')),
    CHECK (end_date >= start_date),
    CHECK (premium_amount > 0),
    CHECK (sum_insured > 0),
    CONSTRAINT fk_policy_customer FOREIGN KEY (customer_id)
        REFERENCES customers (customer_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_policy_product FOREIGN KEY (product_id)
        REFERENCES insurance_products (product_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

-- ----------------------------------------------------------------------------
-- claim (Policy 1--N Claim)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS claims (
    claim_id        BIGINT         NOT NULL AUTO_INCREMENT,
    claim_number    VARCHAR(20)    NOT NULL,
    policy_id       BIGINT         NOT NULL,
    incident_date   DATE           NOT NULL,
    claim_date      DATE           NOT NULL,
    claimed_amount  DECIMAL(12, 2) NOT NULL,
    approved_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    claim_status    VARCHAR(20)    NOT NULL DEFAULT 'SUBMITTED',
    remarks         VARCHAR(500)   NULL,
    PRIMARY KEY (claim_id),
    UNIQUE KEY uk_claim_number (claim_number),
    CHECK (claim_status IN ('SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'SETTLED')),
    CHECK (claimed_amount > 0),
    CHECK (approved_amount >= 0),
    CONSTRAINT fk_claim_policy FOREIGN KEY (policy_id)
        REFERENCES policies (policy_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

-- ----------------------------------------------------------------------------
-- claim_document (Claim 1--N ClaimDocument, metadata only)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS claim_documents (
    document_id         BIGINT       NOT NULL AUTO_INCREMENT,
    claim_id            BIGINT       NOT NULL,
    document_type       VARCHAR(100) NOT NULL,
    document_reference  VARCHAR(100) NOT NULL,
    received_date       DATE         NOT NULL,
    verification_status VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    remarks             VARCHAR(500) NULL,
    PRIMARY KEY (document_id),
    CHECK (verification_status IN ('PENDING', 'VERIFIED', 'REJECTED')),
    CONSTRAINT fk_document_claim FOREIGN KEY (claim_id)
        REFERENCES claims (claim_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

-- ============================================================================
-- Seed data (canonical sample data)
-- 5 customers, 5 products, 6 policies (5 ACTIVE, 1 EXPIRED),
-- 5 claims (1 SUBMITTED, 1 UNDER_REVIEW, 1 APPROVED, 1 REJECTED, 1 SETTLED),
-- 6 claim documents (4 VERIFIED, 2 PENDING).
-- ============================================================================

INSERT IGNORE INTO customers (customer_id, customer_code, full_name, date_of_birth, phone, email, address) VALUES
(1, 'CUST-001', 'Ramesh Kumar', '1985-03-12', '9845012345', 'ramesh.kumar@gmail.com', 'Jayanagar, Bengaluru'),
(2, 'CUST-002', 'Anitha Rao', '1990-07-25', '9845098765', 'anitha.rao@gmail.com', 'Koramangala, Bengaluru'),
(3, 'CUST-003', 'Suresh Nair', '1978-11-08', '9845551234', 'suresh.nair@gmail.com', 'HSR Layout, Bengaluru'),
(4, 'CUST-004', 'Divya Shetty', '1995-01-30', '9845667890', 'divya.shetty@gmail.com', 'Malleshwaram, Bengaluru'),
(5, 'CUST-005', 'Arjun Mehta', '1988-06-17', '9845778901', 'arjun.mehta@gmail.com', 'Indiranagar, Bengaluru');

INSERT IGNORE INTO insurance_products (product_id, product_code, product_name, insurance_type, description, base_premium, active) VALUES
(1, 'PROD-01', 'Health Shield', 'Health', 'Comprehensive health insurance covering hospitalisation and medical expenses.', 12000.00, 1),
(2, 'PROD-02', 'Motor Secure', 'Motor', 'Motor insurance covering own damage and third-party liability.', 8000.00, 1),
(3, 'PROD-03', 'Life Secure', 'Life', 'Term life insurance providing financial protection to the family.', 20000.00, 1),
(4, 'PROD-04', 'Travel Safe', 'Travel', 'Travel insurance covering trip cancellation, baggage loss and medical emergencies abroad.', 3000.00, 1),
(5, 'PROD-05', 'Home Protect', 'Home', 'Home insurance covering the building and household contents against fire, theft and natural calamities.', 15000.00, 1);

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
