# InsurePro — Insurance Policy and Claims Administration System

**Project:** 15. Insurance Policy and Claims Administration System
**Course:** Web design and development (L&T EduTech) · Module: UX Design Process · Group 28
**Deadline:** 7 Dec 2026, 11:59 PM · **Marks:** 40

An internal insurance administration application for insurance operations
staff: maintain customers and insurance products, issue policy records,
register claims against existing policies, track claim status, and record
claim-document metadata. It replaces spreadsheet-based processing, where it
was difficult to track policy validity, claim status and outstanding
documentation.

**Out of scope (as the brief requires):** underwriting automation, premium
payment, legal decisions, document storage service integration, security.
Claim documents store **metadata only** — no file is uploaded or stored.

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | Angular 17+, TypeScript, Reactive Forms, HttpClient, Routing, Guards |
| Backend | Spring Boot 3.3.5, Java 17+, Maven, Spring Data JPA, Bean Validation |
| Database | MySQL 8 — 5 tables, PK/FK, UNIQUE + CHECK constraints |
| API | JSON over REST — 20 endpoints |
| Testing | JUnit 5 + Mockito (backend), Postman collection, demo logic tests |

## Project structure

```
insurance-policy-claims-project/
├── README.md                          ← this file
├── Insurance_Policy_Claims_Project_Report.pdf
├── database.sql                       ← MySQL schema + sample data
├── postman_collection.json            ← 20 endpoints, {{baseUrl}}=http://localhost:8080
├── source-code.zip                    ← backend + frontend + database.sql + README + Postman
├── backend/                           ← Spring Boot (Maven)
│   ├── pom.xml
│   └── src/main/java/com/insurepro/admin/
│       ├── entity/        Customer, InsuranceProduct, Policy, Claim, ClaimDocument (+ enums)
│       ├── repository/    JpaRepository × 5
│       ├── service/       5 @Transactional services (business rules)
│       ├── controller/    5 controllers, 20 endpoints
│       ├── dto/           request DTOs with Bean Validation
│       └── exception/     ApiException, ErrorResponse, GlobalExceptionHandler
├── frontend/                          ← Angular 17 (see frontend/README.md)
│   └── src/app/  components (login, dashboard, customers, products,
│                  policies, policy-detail, claims, documents),
│                  services, guards, models, mock-data (fallback when backend is down)
├── demo/                              ← runnable standalone demo, no install needed
│   ├── index.html         open in any browser — same screens/data as the Angular app
│   ├── setup.html         project setup: Angular + Spring Boot structure
│   └── api-database.html  20 endpoints + 5 database tables overview
├── diagrams/                          ← PNG + PDF: ER diagram
└── screenshots/                       ← 8 real screenshots of the working demo
```

## The 5 entities / tables

| Table | Key fields |
|---|---|
| `customers` | customer_id PK, customer_code UNIQUE, full_name, date_of_birth, phone, email, address |
| `insurance_products` | product_id PK, product_code UNIQUE, product_name, insurance_type, description, base_premium, active |
| `policies` | policy_id PK, policy_number UNIQUE, customer_id FK, product_id FK, start_date, end_date, premium_amount, sum_insured, policy_status |
| `claims` | claim_id PK, claim_number UNIQUE, policy_id FK, incident_date, claim_date, claimed_amount, approved_amount, claim_status, remarks |
| `claim_documents` | document_id PK, claim_id FK, document_type, document_reference, received_date, verification_status, remarks |

**Business rules enforced:** full CRUD for all five entities; a claim must
reference an existing policy; the incident date must fall within the policy
period (start_date–end_date) or the claim is rejected; policies with claims
cannot be deleted — use status changes (CANCELLED) and retain history; claim
status flows SUBMITTED → UNDER_REVIEW → APPROVED / REJECTED → SETTLED;
no duplicate customer code / product code / policy number / claim number;
no duplicate customer email or phone.

## The 20 REST endpoints

```
GET    /api/customers (+ /{id})         POST   /api/customers
PUT    /api/customers/{id}              DELETE /api/customers/{id}
GET    /api/insurance-products (+ /{id}) POST  /api/insurance-products
PUT    /api/insurance-products/{id}     DELETE /api/insurance-products/{id}
GET    /api/policies (+ /{id})          POST   /api/policies
PUT    /api/policies/{id}               DELETE /api/policies/{id}
GET    /api/claims (+ /{id})            POST   /api/claims
PUT    /api/claims/{id}                 DELETE /api/claims/{id}
GET    /api/claim-documents (+ /{id})   POST   /api/claim-documents
PUT    /api/claim-documents/{id}        DELETE /api/claim-documents/{id}
```
(The GET entry for each resource covers both the list and get-by-id.)
List endpoints support `?search=`, `?page=` / `?size=` (default 10) and
`?status=` where applicable. Errors are JSON (404 / 400 / 409).

## Screens (7, role-based)

Login (simple demo login) · Operations dashboard (active policies, claims by
status, pending documents) · Customer master · Product master · Policy
registration / detail · Claim registration and status update · Claim
document checklist and pending-document view. Every list has search, filter
and pagination.

**Demo accounts (demo + frontend mock mode):**
admin@insurepro.in / admin123 · agent@insurepro.in / agent123

## How to run

### 1. Database (MySQL 8)
```sql
mysql -u root -p < database.sql
-- creates insurance_db, 5 tables, sample data:
-- 5 customers, 5 products, 6 policies, 5 claims, 6 claim documents
```

### 2. Backend
```bash
cd backend
# edit src/main/resources/application.properties if your MySQL user/password
# is not root / root
mvn spring-boot:run
# API at http://localhost:8080/api
```

### 3. Frontend
```bash
cd frontend
npm install
npm start
# app at http://localhost:4200
```
Without the backend running, the frontend falls back to built-in mock data
(see `frontend/README.md`).

### 4. Demo (no install at all)
Open `demo/index.html` in any browser. It mirrors the Angular screens with
the same data — Login, Dashboard, Customers, Products, Policies, Claims,
Documents.

### 5. Postman
Import `postman_collection.json` into Postman, set `{{baseUrl}}` to
`http://localhost:8080`, run the 20 requests in order.

### 6. Tests
```bash
cd backend && mvn test   # JUnit/Mockito tests for ClaimService (13 tests)
```
Demo logic checks (incident-date validation, claim status flow, delete
guards, document verification) were run in the browser during development —
see the report, section "Testing and Results".

## How to submit (for Sujal — not done by Muse)

The L&T EduTech upload accepts JPEG, PNG, PDF, MP4, MOV, XLS, XLSX, CSV
(max 150 MB) — it does **not** list ZIP and has no GitHub-link field.
So submit the **report PDF**
(`Insurance_Policy_Claims_Project_Report.pdf`) as the main file. If the
marker asks for code, put the code on GitHub and paste the repository link
into the submission comment, or attach `source-code.zip` if the portal
accepts it — the ZIP in this folder contains the complete source.
No demo video is required by this brief.

## Honest build notes

- The Spring Boot code and the Angular code were **not compiled in the
  build environment** (no JDK/Maven install there, and the Angular build
  needs a large `npm install`). Both were written complete and
  cross-checked by review (matching imports, annotations, signatures,
  template bindings; JSON configs parse; Postman collection parses with
  20 requests; database.sql verified by inspection). Run `mvn test` and
  `npm start` on a machine with JDK 17+ / Node 20+ before presenting, and
  fix any toolchain differences if they appear.
- `backend/src/main/resources/data.sql` seeds an **empty** database on first
  run; on a restart against an already-seeded DB set
  `spring.sql.init.mode=never` (or drop/recreate the database).
- Change the placeholder MySQL credentials in `application.properties`
  (`root` / `root`) to your own before running.
- No passwords or secrets are committed anywhere in this project.
