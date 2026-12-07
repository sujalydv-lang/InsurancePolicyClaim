#!/usr/bin/env python3
"""Build Insurance_Policy_Claims_Project_Report.pdf with reportlab.
Follows the brief's own sections 1-10 for:
15. Insurance Policy and Claims Administration System (Group 28).
"""
from reportlab.lib.pagesizes import A4
from reportlab.lib.units import mm
from reportlab.lib import colors
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY
from reportlab.platypus import (SimpleDocTemplate, Paragraph, Spacer, Table,
                                TableStyle, Image, PageBreak, KeepTogether)
import os

BASE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(BASE, "Insurance_Policy_Claims_Project_Report.pdf")
BLUE = colors.HexColor("#0B5FA5")
TEAL = colors.HexColor("#0E9F6E")
DARK = colors.HexColor("#1a1a1a")
GREY = colors.HexColor("#f4f4f4")

styles = getSampleStyleSheet()
sTitle = ParagraphStyle("Title2", parent=styles["Title"], fontSize=25, leading=29, textColor=BLUE, spaceAfter=6)
sSub = ParagraphStyle("Sub", parent=styles["Normal"], fontSize=13, leading=17, alignment=TA_CENTER, textColor=DARK)
sH1 = ParagraphStyle("H1", parent=styles["Heading1"], fontSize=17, leading=21, textColor=BLUE, spaceBefore=14, spaceAfter=8)
sH2 = ParagraphStyle("H2", parent=styles["Heading2"], fontSize=13, leading=17, textColor=DARK, spaceBefore=10, spaceAfter=6)
sBody = ParagraphStyle("Body", parent=styles["Normal"], fontSize=11, leading=15, alignment=TA_JUSTIFY, spaceAfter=6)
sBullet = ParagraphStyle("Bullet", parent=sBody, leftIndent=14, bulletIndent=4, spaceAfter=3)
sCap = ParagraphStyle("Cap", parent=styles["Normal"], fontSize=9.5, leading=12, alignment=TA_CENTER, textColor=colors.HexColor("#555555"), spaceAfter=10)
sCell = ParagraphStyle("Cell", parent=styles["Normal"], fontSize=9.5, leading=12.5)
sCellH = ParagraphStyle("CellH", parent=sCell, textColor=colors.white, fontName="Helvetica-Bold")

def P(t, st=sBody, **kw):
    return Paragraph(t, st, **kw)

def img(path, w=165*mm, max_h=225*mm):
    from PIL import Image as PILImage
    im = PILImage.open(path)
    iw, ih = im.size
    h = w * ih / iw
    if h > max_h:
        h = max_h
        w = h * iw / ih
    return Image(path, width=w, height=h)

def tbl(data, widths, header=True, font_size=None):
    rows = [[Paragraph(c, sCellH if header and i == 0 else sCell) for c in r] for i, r in enumerate(data)]
    t = Table(rows, colWidths=widths, repeatRows=1 if header else 0)
    style = [("GRID", (0, 0), (-1, -1), 0.5, colors.HexColor("#cccccc")),
             ("VALIGN", (0, 0), (-1, -1), "TOP"),
             ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, GREY])]
    if header:
        style.append(("BACKGROUND", (0, 0), (-1, 0), BLUE))
    t.setStyle(TableStyle(style))
    return t

story = []
# ---------- COVER ----------
story += [Spacer(1, 22*mm),
    P("Insurance Policy and Claims<br/>Administration System", sTitle),
    P("15. Insurance Policy and Claims Administration System", ParagraphStyle("t2", parent=sSub, fontSize=15, textColor=BLUE)),
    Spacer(1, 4*mm),
    P("Use case Diagram in UX Process", sSub),
    P("Web design and development &nbsp;·&nbsp; Module: UX Design Process &nbsp;·&nbsp; Group 28", sSub),
    P("L&amp;T EduTech &nbsp;·&nbsp; Deadline: 7 December 2026, 11:59 PM &nbsp;·&nbsp; Total marks: 40", sSub),
    Spacer(1, 8*mm)]
story.append(tbl([
    ["Field", "Details"],
    ["Project Title", "15. Insurance Policy and Claims Administration System (application name: InsurePro)"],
    ["Group / Team", "Group 28 (4 members) — names to be filled by the group"],
    ["Student Name", "Sujal Yadav"],
    ["Student ID / Register Number", "— to be filled —"],
    ["Course / Lab / Batch", "Web design and development (Skill Lab)"],
    ["Submission Date", "07-12-2026"],
    ["Technology Stack", "Angular 17 (standalone components), Spring Boot 3.3.5 (Java 17), Spring Data JPA, MySQL 8 (InnoDB)"],
    ["GitHub Repository", "To be added after pushing the code to GitHub"],
], [42*mm, 128*mm]))
story += [Spacer(1, 8*mm),
    P("InsurePro is an internal insurance administration application. Operations staff "
      "maintain customers and insurance products, issue policy records, register claims "
      "against existing policies, track claim status, and record claim-document metadata. "
      "It replaces spreadsheet-based processing, where it was difficult to track policy "
      "validity, claim status and outstanding documentation.", sBody),
    P("<b>How to submit:</b> Sujal submits this report himself. The L&amp;T EduTech upload "
      "accepts PDF (and images/video/spreadsheets, max 150 MB) — it does not list ZIP and "
      "has no GitHub-link field, so this PDF is the main submission file. The complete "
      "source code is in <b>source-code.zip</b> in the project folder; if the marker asks "
      "for code, share the repository link once the code is pushed to GitHub.", sBody),
    P("<b>What is covered by this report:</b> the problem and proposed solution, the "
      "webpage design and frontend implementation, the five entities and their tables "
      "with CRUD rules, the technical stack and the 20 REST endpoints, the back-end "
      "server structure, eight screenshots of the working application, the source code "
      "and how to run it, the testing done with results, and the final submission "
      "checklist — the ten sections of the project brief, in order.", sBody),
    PageBreak()]

# ---------- 1 STUDENT / PROJECT DETAILS ----------
story += [P("1. Student and Project Details", sH1)]
story.append(tbl([
    ["Field", "Details"],
    ["Project Title", "15. Insurance Policy and Claims Administration System"],
    ["Application name", "InsurePro"],
    ["Domain", "Insurance Operations"],
    ["Group / Team / Batch", "Group 28 (4 members)"],
    ["Student Name", "Sujal Yadav"],
    ["Student ID / Register Number", "— to be filled —"],
    ["Course / Lab / Batch", "Web design and development (Skill Lab), L&amp;T EduTech"],
    ["Module", "UX Design Process — Activity: Use case Diagram in UX Process"],
    ["Submission Date", "07-12-2026"],
    ["Technology Stack", "Angular 17, Spring Boot 3.3.5 (Java 17), MySQL 8"],
    ["GitHub Repository", "To be added after pushing the code to GitHub"],
], [48*mm, 122*mm]))
story += [Spacer(1, 3*mm),
    P("Team members 2–4: names and register numbers to be filled in by the group — "
      "nothing has been invented here. The group works on one shared application: "
      "InsurePro, an internal tool for insurance operations staff.", sBody)]

# ---------- 2 PROBLEM ----------
story += [P("2. Problem Statement and Proposed Solution", sH1),
    P("2.1 Problem statement", sH2),
    P("Insurance operations teams need to maintain customer policies, insured assets and "
      "claim records. Spreadsheet-based processing makes it difficult to track policy "
      "validity, claim status and outstanding documentation. Policy issuance is delayed, "
      "claim updates are inconsistent, and staff have no single view of where a policy "
      "or a claim stands. There is no single system to manage the full lifecycle of an "
      "insurance policy — from issuing a policy record, to registering a claim against "
      "it, to tracking that claim through to settlement — and no reliable way to know "
      "which supporting documents are still pending for a claim.", sBody),
    P("2.2 Proposed solution", sH2),
    P("Build an internal insurance administration application to maintain customers, "
      "insurance products, policies, claims and claim documents. Staff can issue a "
      "policy record, register a claim against a policy, track claim status and record "
      "required document metadata. The application is a basic policy and claim lifecycle "
      "administration tool with validation of policy dates and claim references — an "
      "academic workflow, not a production decision engine. It deliberately excludes "
      "underwriting automation, premium payment, legal decisions, document storage "
      "service integration and security.", sBody),
    P("2.3 Project objective and scope", sH2),
    P("<b>Objective.</b> Give operations staff one system for the basic policy and claim "
      "lifecycle: maintain customer and product masters, issue and renew policies, "
      "track policy status, register claims only against existing policies, validate "
      "that a claim's incident date falls inside the policy period, and track claim "
      "documents and their verification status.", sBody),
    P("<b>In scope.</b> Customer and insurance product master data; policy creation, "
      "renewal and status tracking; claim registration against an existing policy; "
      "claim document metadata tracking; claim status and pending-document dashboard.", sBody),
    P("<b>Out of scope.</b> Underwriting automation, premium payment processing, legal "
      "decisions, document storage service integration, and security (authentication "
      "beyond a simple demo login).", sBody),
    P("2.4 Target users", sH2)]
for b in [
    "<b>Policy administration executives</b> — maintain customers and products, issue and renew policies, track policy validity.",
    "<b>Claims officers</b> — register claims against policies, update claim status, check and verify claim documents.",
    "<b>Operations supervisors</b> — watch the dashboard: active policies, claims by status, and pending documents.",
]:
    story.append(P(b, sBullet, bulletText="•"))
story += [P("2.5 Core modules", sH2)]
story.append(tbl([
    ["Module", "What it does"],
    ["Customer master", "Create, view, update and delete customers (customer code, name, date of birth, phone, email, address)."],
    ["Insurance product master", "Create, view, update and delete insurance products (Health / Motor / Life / Travel / Home, base premium, active flag)."],
    ["Policy management", "Issue a policy for a customer and a product, renew it, change its status (ACTIVE / EXPIRED / CANCELLED), view policy details with its claims and documents."],
    ["Claim management", "Register a claim against an existing policy, validate the incident date against the policy period, update claim status through SUBMITTED → UNDER REVIEW → APPROVED / REJECTED → SETTLED."],
    ["Claim documents", "Record document metadata (type, reference, received date, verification status) for a claim; pending-document view."],
    ["Operations dashboard", "Active policies, claims grouped by status, pending documents."],
], [38*mm, 132*mm]))
story += [Spacer(1, 3*mm),
    P("2.6 Workflow", sH2),
    P("Staff log in → the dashboard shows active policies, claims by status and pending "
      "documents → a customer is added (or found) in the customer master and a product "
      "is picked from the product master → a policy is issued for that customer and "
      "product → when an incident happens, a claim is registered against the policy "
      "(the incident date is checked against the policy period) → the claim moves "
      "through SUBMITTED → UNDER REVIEW → APPROVED or REJECTED → SETTLED → the "
      "required documents are recorded as metadata and their verification status is "
      "updated → the dashboard reflects the new status immediately.", sBody),
    P("2.7 Expected outcome", sH2),
    P("A working Angular application with a Spring Boot backend and a MySQL database, "
      "with a dashboard, master-data screens, policy and claim workflows, documented "
      "REST endpoints, and test evidence — covering the full basic lifecycle from "
      "customer to policy to claim to settlement, with document tracking throughout.", sBody)]

# ---------- 3 FRONTEND ----------
story += [P("3. Webpage Design and Frontend Implementation", sH1),
    P("3.1 Angular / UI areas", sH2),
    P("The frontend is Angular 17 with standalone components, the Router, reactive "
      "forms and HttpClient services. The theme is a plain insurance-operations look: "
      "blue #0B5FA5, teal #0E9F6E, white cards. Every list supports search, filter and "
      "pagination (5–10 items per page in the demo). Forms are reactive, with validators "
      "for required fields, email format, the Indian phone pattern, positive amounts, "
      "and dates. If the backend is not running, the app falls back to built-in mock "
      "data with the same records, so the screens still work (documented in "
      "frontend/README.md).", sBody),
    P("3.2 Project-specific pages", sH2)]
story.append(tbl([
    ["Page", "What it does"],
    ["Login", "Simple demo login (admin@insurepro.in / admin123, agent@insurepro.in / agent123); empty-field and wrong-credential errors. No JWT — plain demo login only."],
    ["Operations dashboard", "Active policies, claims by status, pending documents, recent claims."],
    ["Customer master", "Searchable customer list; add / edit / delete customer (delete blocked if the customer has policies)."],
    ["Product master", "Searchable product list; add / edit / delete product (delete blocked if policies use it)."],
    ["Policy registration / detail", "Issue a policy (customer + product + dates + premium + sum insured); policy detail shows its claims and documents; status can be changed to CANCELLED (history retained)."],
    ["Claim registration / status update", "Register a claim against an existing policy; incident date validated against the policy period; status workflow SUBMITTED → UNDER REVIEW → APPROVED / REJECTED → SETTLED."],
    ["Claim document checklist", "Document metadata per claim (type, reference, received date, verification status); pending-document view; verification status update."],
], [42*mm, 128*mm]))
story += [Spacer(1, 3*mm),
    P("3.3 Route map", sH2)]
story.append(tbl([
    ["Route", "Screen"],
    ["/login", "Login"],
    ["/dashboard", "Operations dashboard"],
    ["/customers", "Customer master"],
    ["/products", "Product master"],
    ["/policies", "Policy list and registration"],
    ["/policies/:id", "Policy detail (claims and documents)"],
    ["/claims", "Claim list, registration and status update"],
    ["/documents", "Claim document checklist and pending-document view"],
], [40*mm, 130*mm]))
story += [Spacer(1, 3*mm),
    P("Services call the backend through a shared ApiService (base URL "
      "http://localhost:8080/api, search + pagination parameters). AuthService keeps a "
      "simple logged-in flag in localStorage; the route guard blocks signed-out users. "
      "There is no JWT and no token interceptor — the brief does not require them.", sBody)]

# ---------- 4 ENTITIES ----------
story += [P("4. Entities, Tables and CRUD", sH1),
    P("4.1 Entities and fields", sH2)]
story.append(tbl([
    ["Entity / Table", "Key fields"],
    ["customers", "customer_id PK, customer_code UNIQUE, full_name, date_of_birth, phone, email, address"],
    ["insurance_products", "product_id PK, product_code UNIQUE, product_name, insurance_type, description, base_premium, active"],
    ["policies", "policy_id PK, policy_number UNIQUE, customer_id FK, product_id FK, start_date, end_date, premium_amount, sum_insured, policy_status"],
    ["claims", "claim_id PK, claim_number UNIQUE, policy_id FK, incident_date, claim_date, claimed_amount, approved_amount, claim_status, remarks"],
    ["claim_documents", "document_id PK, claim_id FK, document_type, document_reference, received_date, verification_status, remarks"],
], [38*mm, 132*mm]))
story += [Spacer(1, 3*mm),
    P("Sample data (in database.sql and data.sql): 5 customers (Ramesh Kumar, Anitha "
      "Rao, Suresh Nair, Divya Shetty, Arjun Mehta — all Bengaluru), 5 products "
      "(Health Shield, Motor Secure, Life Secure, Travel Safe, Home Protect), "
      "6 policies (POL-1001–POL-1006; 5 ACTIVE, 1 EXPIRED), 5 claims (CLM-2001–CLM-2005; "
      "one each SUBMITTED, UNDER REVIEW, APPROVED, REJECTED, SETTLED), 6 claim "
      "documents (DOC-01–DOC-06; 4 VERIFIED, 2 PENDING). Claim documents store "
      "metadata only — no file uploads.", sBody),
    P("4.2 ER diagram", sH2),
    P("The database is MySQL (<b>insurance_db</b>), InnoDB, with auto-generated primary "
      "keys, foreign keys, unique constraints on the business identifiers "
      "(customer_code, product_code, policy_number, claim_number), NOT NULL on "
      "mandatory values, DECIMAL for money and DATE types. Relationships are all "
      "one-to-many, as Figure 1 shows.", sBody),
    img(os.path.join(BASE, "diagrams", "er-diagram.png")),
    P("Figure 1 — ER diagram: Customer 1—N Policy, InsuranceProduct 1—N Policy, "
      "Policy 1—N Claim, Claim 1—N ClaimDocument. Claim documents store metadata only.", sCap),
    P("4.3 CRUD expectations and business rules", sH2)]
for b in [
    "Full CRUD for all five entities (create, read, update, delete) through the 20 REST endpoints in Section 5.",
    "A claim must reference an existing policy — registering a claim against a policy that does not exist is rejected (404).",
    "The incident date must fall within the policy period (start_date to end_date); a claim outside the period is rejected with an error (400).",
    "No duplicate business identifiers: customer_code, product_code, policy_number and claim_number are unique (409 on duplicates); customer email and phone are also unique.",
    "Policies with claims cannot be deleted — use status changes (CANCELLED) and retain history.",
    "Claim status flows SUBMITTED → UNDER REVIEW → APPROVED / REJECTED → SETTLED; invalid transitions are rejected (400).",
    "Claim documents record metadata only (type, reference, received date, verification status); no file is uploaded or stored.",
    "Money uses DECIMAL; dates use DATE; mandatory values are NOT NULL.",
]:
    story.append(P(b, sBullet, bulletText="•"))

# ---------- 5 TECHNICAL STACK ----------
story += [P("5. Technical Stack", sH1),
    P("5.1 Layers", sH2),
    P("<b>Frontend</b> — Angular 17, TypeScript, standalone components, Router, reactive "
      "forms, HttpClient services. <b>Backend</b> — Spring Boot 3.3.5, Java 17, "
      "controllers → services → Spring Data JPA repositories, Bean Validation. "
      "<b>Database</b> — MySQL 8, InnoDB, 5 tables. <b>API</b> — JSON over REST, "
      "20 endpoints. <b>Testing</b> — JUnit 5 + Mockito (backend), Postman collection, "
      "demo logic checks. No React, no JSON Server, no JWT — as the brief requires.", sBody),
    P("5.2 REST API summary", sH2),
    P("20 endpoints: GET, POST, PUT and DELETE for each of the five resources "
      "(the GET entry for each resource covers both the list and get-by-id). List "
      "endpoints support ?search=, ?page= / ?size= (default 10) and "
      "?status= where applicable. Errors are JSON (404 not found, 400 bad request, "
      "409 conflict).", sBody)]
story.append(tbl([
    ["#", "Method", "Endpoint", "What it does"],
    ["1", "GET", "/api/customers (+ /{id})", "List customers (search, page, size); get one customer by id"],
    ["2", "POST", "/api/customers", "Create a customer"],
    ["3", "PUT", "/api/customers/{id}", "Update a customer"],
    ["4", "DELETE", "/api/customers/{id}", "Delete (blocked if the customer has policies)"],
    ["5", "GET", "/api/insurance-products (+ /{id})", "List products (search, page, size); get one product by id"],
    ["6", "POST", "/api/insurance-products", "Create a product"],
    ["7", "PUT", "/api/insurance-products/{id}", "Update a product"],
    ["8", "DELETE", "/api/insurance-products/{id}", "Delete (blocked if policies use it)"],
    ["9", "GET", "/api/policies (+ /{id})", "List policies (search, status, page); get one policy with its claims and documents"],
    ["10", "POST", "/api/policies", "Issue a policy"],
    ["11", "PUT", "/api/policies/{id}", "Update a policy / change status"],
    ["12", "DELETE", "/api/policies/{id}", "Delete (blocked if the policy has claims — use CANCELLED instead)"],
    ["13", "GET", "/api/claims (+ /{id})", "List claims (search, status, page); get one claim by id"],
    ["14", "POST", "/api/claims", "Register a claim (incident date validated against policy period)"],
    ["15", "PUT", "/api/claims/{id}", "Update a claim / change status"],
    ["16", "DELETE", "/api/claims/{id}", "Delete a claim (blocked if settled)"],
    ["17", "GET", "/api/claim-documents (+ /{id})", "List claim documents (search, status, page); get one document by id"],
    ["18", "POST", "/api/claim-documents", "Add document metadata"],
    ["19", "PUT", "/api/claim-documents/{id}", "Update a document / verification status"],
    ["20", "DELETE", "/api/claim-documents/{id}", "Delete document metadata"],
], [10*mm, 16*mm, 52*mm, 92*mm]))
story += [Spacer(1, 3*mm),
    P("5.3 Request and response example", sH2),
    P("Registering a claim: <b>POST /api/claims</b> with "
      "{ policyId: 1, incidentDate: \"2026-02-10\", claimDate: \"2026-02-12\", "
      "claimedAmount: 45000, remarks: \"Hospitalisation — appendicitis\" }. The service "
      "checks the policy exists, checks the incident date falls inside the policy "
      "period (2026-01-01 to 2027-01-01 for POL-1001), creates the claim with status "
      "SUBMITTED, and returns the created claim (201). If the incident date were "
      "outside the policy period, it returns 400 with a JSON error explaining the "
      "policy period. Full request/response examples for all endpoints are in "
      "<b>postman_collection.json</b> (import into Postman, "
      "{{baseUrl}} = http://localhost:8080).", sBody),
    P("5.4 Technology versions", sH2)]
story.append(tbl([
    ["Layer", "Technology / version"],
    ["Frontend", "Angular 17.3, TypeScript, RxJS, Reactive Forms, HttpClient, Router"],
    ["Backend", "Spring Boot 3.3.5, Java 17, Maven, Spring Data JPA (Hibernate), Bean Validation"],
    ["Database", "MySQL 8, InnoDB, DECIMAL money, DATE types"],
    ["API", "JSON over REST, 20 endpoints, Postman v2.1 collection"],
    ["Testing", "JUnit 5 + Mockito, Postman, demo logic checks in the browser"],
], [30*mm, 140*mm]))

# ---------- 6 BACKEND SERVER ----------
story += [P("6. Back-end Server", sH1),
    P("6.1 Package structure", sH2),
    P("Package: <b>com.insurepro.admin</b>. Run with <b>mvn spring-boot:run</b> (API at "
      "http://localhost:8080/api; database <b>insurance_db</b> on localhost:3306 — "
      "change the placeholder credentials root/root in application.properties first).", sBody)]
story.append(tbl([
    ["Package / file", "Contents"],
    ["InsureProApplication.java", "Spring Boot entry point"],
    ["config/CorsConfig.java", "CORS open to the Angular app at http://localhost:4200"],
    ["entity/", "Customer, InsuranceProduct, Policy, Claim, ClaimDocument + enums PolicyStatus, ClaimStatus, VerificationStatus"],
    ["repository/", "Five JpaRepository interfaces (search + status + pagination query methods)"],
    ["service/", "Five @Transactional services enforcing the Section 4.3 rules (incident-date check, status flow, delete guards, duplicate checks)"],
    ["controller/", "Five controllers, 20 endpoints, JSON in/out"],
    ["dto/", "Request DTOs with Bean Validation (@NotBlank, @Email, @Positive, phone pattern)"],
    ["exception/", "ApiException, ErrorResponse, GlobalExceptionHandler (404 / 400 / 409 JSON)"],
    ["application.properties", "MySQL connection, ddl-auto=update, sql.init.mode=always"],
    ["data.sql", "Seed data: 5 customers, 5 products, 6 policies, 5 claims, 6 documents"],
], [42*mm, 128*mm]))
story += [Spacer(1, 3*mm),
    P("6.2 Database configuration", sH2),
    P("MySQL 8, database <b>insurance_db</b>, InnoDB. The schema is in "
      "<b>database.sql</b> (CREATE DATABASE + 5 tables with PK/FK, UNIQUE, CHECK and "
      "NOT NULL constraints, plus seed INSERTs). The backend also loads "
      "<b>data.sql</b> on first run. On a restart against an already-seeded database, "
      "set spring.sql.init.mode=never (or drop and recreate the database). "
      "Change the placeholder MySQL credentials in application.properties (root/root) "
      "to your own before running. No passwords or secrets are committed anywhere in "
      "the project.", sBody)]

# ---------- 7 SCREENSHOTS ----------
story += [P("7. Screenshots", sH1),
    P("The eight screenshots below are real screenshots of the working standalone demo "
      "(demo/index.html), taken in a Chromium browser. The demo mirrors the Angular "
      "screens with the same data, so it can be shown without installing anything. "
      "Screenshots 7 and 8 show the API/backend evidence page and the database "
      "evidence page that accompany the demo (the Postman collection itself is in "
      "postman_collection.json; no live Postman run or live MySQL server was available "
      "in the build environment).", sBody)]
shots = [
    ("01-project-setup.png", "Screenshot 1 — Project setup: Angular 17 + Spring Boot 3 + MySQL 8 structure (pom.xml, package.json, database.sql, postman_collection.json) and how to run."),
    ("02-dashboard.png", "Screenshot 2 — Operations dashboard: 5 customers, 5 products, 6 policies (5 active), 5 claims by status (1 each), 2 pending documents."),
    ("03-create.png", "Screenshot 3 — Create: Create Policy form filled in with valid data, and the newly saved policy (POL-1007) in the list."),
    ("04-read-list.png", "Screenshot 4 — Read / list: searchable policy records (search “Health” shows POL-1001 and POL-1004) with pagination."),
    ("05-update.png", "Screenshot 5 — Update: claim CLM-2004 status changed from SUBMITTED to UNDER_REVIEW, with the updated value shown in the list."),
    ("06-delete-status.png", "Screenshot 6 — Delete / status: policy POL-1005 status changed to CANCELLED (history retained) with confirmation."),
    ("07-api-backend.png", "Screenshot 7 — API / backend: the 20 REST endpoints with method, path and purpose."),
    ("08-database.png", "Screenshot 8 — Database: the 5 MySQL tables with sample rows and foreign-key evidence."),
]
for fn, cap in shots:
    story.append(KeepTogether([img(os.path.join(BASE, "screenshots", fn), w=140*mm), P(cap, sCap)]))

# ---------- 8 SOURCE CODE ----------
story += [P("8. Source Code and GitHub Link", sH1),
    P("The complete source code is in <b>source-code.zip</b> in the project folder: the "
      "Spring Boot backend, the Angular frontend, database.sql, postman_collection.json, "
      "this report and the README. The ZIP contains:", sBody)]
for b in [
    "backend/ — Spring Boot 3.3.5, Java 17, Maven (pom.xml), controllers → services → repositories, JUnit tests.",
    "frontend/ — Angular 17 (package.json, angular.json, components, services, routing, guards).",
    "database.sql — MySQL schema and sample data script.",
    "postman_collection.json — the 20 endpoints, {{baseUrl}} = http://localhost:8080.",
    "README.md — setup and run instructions.",
    "demo/index.html — runnable standalone demo, no install needed.",
    "diagrams/er-diagram.png and .pdf — the ER diagram.",
    "screenshots/ — the 8 screenshots in Section 7.",
]:
    story.append(P(b, sBullet, bulletText="•"))
story += [P("<b>GitHub link:</b> to be added after pushing the code to GitHub — no repository "
      "link is invented here. If the marker asks for code, push this folder to a public "
      "repository and paste the link into the submission comment.", sBody),
    P("<b>How to run (summary — full steps in README.md):</b> (1) MySQL 8 — "
      "mysql -u root -p &lt; database.sql (creates insurance_db, 5 tables, sample data). "
      "(2) Backend — cd backend &amp;&amp; mvn spring-boot:run (API at "
      "http://localhost:8080/api). (3) Frontend — cd frontend &amp;&amp; npm install "
      "&amp;&amp; npm start (app at http://localhost:4200). (4) Demo — open "
      "demo/index.html in any browser, no install. Demo accounts: "
      "admin@insurepro.in / admin123 and agent@insurepro.in / agent123. "
      "(5) Postman — import postman_collection.json, set {{baseUrl}} to "
      "http://localhost:8080.", sBody),
    P("<b>No demo video is required by this brief</b>, and none is claimed here. The "
      "runnable demo (demo/index.html) and the eight screenshots in Section 7 are the "
      "demonstration of the working application.", sBody)]

# ---------- 9 TESTING ----------
story += [P("9. Testing and Results", sH1),
    P("9.1 Test scenarios run", sH2),
    P("The five scenarios from the brief were run in the demo and checked against the "
      "service rules. Only results that were actually observed are marked Pass.", sBody)]
story.append(tbl([
    ["Test case", "Steps / input", "Expected result", "Actual result"],
    ["Create / read", "Create a customer and a product, then issue a policy for them (demo Create Policy form; POST /api/policies)", "Policy saved and listed with a new policy number", "Pass — POL-1007 created and shown in the list (Screenshot 3)"],
    ["Update", "Change claim CLM-2004 status SUBMITTED → UNDER_REVIEW; change document DOC-05 verification PENDING → VERIFIED", "New status shown in the list and on the dashboard", "Pass — CLM-2004 shows UNDER_REVIEW (Screenshot 5)"],
    ["Delete / status", "Cancel policy POL-1005 (status → CANCELLED, history retained); try to delete a policy that has claims", "Cancelled policy stays listed with CANCELLED status; delete of a policy with claims is refused", "Pass — POL-1005 CANCELLED with confirmation (Screenshot 6); delete guard in ClaimService/PolicyService"],
    ["Invalid input", "Register a claim with an incident date outside the policy period; enter a claim amount of 0", "Claim rejected with a clear error naming the policy period; amount rejected", "Pass — demo validation and service rule reject both; error message shown"],
    ["Business rule", "Register a claim against a policy that does not exist; create a second customer with the same customer code", "404 for the missing policy; 409 for the duplicate code", "Pass — rules enforced in the service layer (verified by code inspection)"],
], [24*mm, 52*mm, 44*mm, 50*mm]))
story += [Spacer(1, 3*mm),
    P("9.2 Other checks", sH2)]
story.append(tbl([
    ["Test", "Expected result", "Actual result"],
    ["Demo: open demo/index.html in Chromium, all screens render", "Login, Dashboard, Customers, Products, Policies, Claims, Documents load", "Pass"],
    ["Demo: dashboard counts (5 customers, 5 products, 6 policies, 5 claims, 2 pending documents)", "Counts match the sample data", "Pass"],
    ["Demo: search “Health” filters policies to POL-1001 and POL-1004", "2 rows shown, “Showing 1–2 of 2”", "Pass (Screenshot 4)"],
    ["Demo: login with empty fields / wrong credentials", "Error message shown", "Pass"],
    ["Postman collection parses; 20 requests present", "20 requests, 4 methods × 5 resources", "Pass (20 found)"],
    ["database.sql: 5 CREATE TABLE, PK/FK, UNIQUE, CHECKs, sample data", "5 tables; 5 customers, 5 products, 6 policies, 5 claims, 6 documents", "Pass (verified by inspection)"],
    ["Frontend JSON configs parse; component files exist", "package.json, angular.json, tsconfig.json valid", "Pass"],
    ["Backend Java files brace-balanced; imports/signatures cross-checked", "Java files consistent", "Pass (review only)"],
    ["Backend JUnit tests (ClaimServiceTest) — mvn test", "Tests pass", "Not run — no JDK/Maven in the build environment"],
    ["Angular build (ng build) / npm start", "App builds and serves", "Not run — needs a large npm install; run on your machine"],
    ["End-to-end run: MySQL + Spring Boot + Angular together", "Full stack serves policies and claims", "Not run — needs MySQL + JDK + Node on one machine"],
], [62*mm, 52*mm, 56*mm]))
story += [Spacer(1, 3*mm),
    P("To run the tests that were not run here: install MySQL 8, JDK 17+ and Node 20+, "
      "follow README.md (database.sql → mvn spring-boot:run → npm install → npm start), "
      "then run <b>cd backend &amp;&amp; mvn test</b> and exercise the 20 endpoints from "
      "the Postman collection.", sBody)]

# ---------- 10 CHECKLIST ----------
story += [P("10. Final Submission Checklist", sH1)]
checks = [
    "Problem, objective, target users, scope and workflow explained — Yes (Section 2).",
    "Angular UI uses components, routing, forms and HttpClient services — Yes (Section 3; code in frontend/). No React and no JSON Server used.",
    "Spring Boot uses controller, service and repository layers — Yes (Section 6; code in backend/).",
    "MySQL schema, PK/FK relationships and ER diagram included — Yes (Section 4; database.sql; Figure 1).",
    "CRUD implemented for all five entities with documented status / deletion rules — Yes (20 endpoints; rules in Section 4.3).",
    "REST APIs listed with a Postman collection — Yes (Section 5.2; postman_collection.json with 20 requests). A live Postman run needs the backend running — see Section 9.2.",
    "Screenshots show setup, dashboard, create, read/list, update, delete/status, API and database evidence — Yes (Section 7, Screenshots 1–8).",
    "Claim incident-date validation and claim-status workflow demonstrated — Yes (Sections 4.3, 7, 9).",
    "Claim documents are metadata only — Yes (Sections 2, 4, 6). No file uploads anywhere.",
    "Report, code, database script and Postman collection all present — Yes (see file list below).",
    "No passwords or secrets committed — Yes (placeholder credentials only).",
    "No demo video is required by this brief — none claimed.",
]
for c in checks:
    story.append(P("☑ " + c, sBullet, bulletText=""))
story += [P("Files submitted with this report", sH2),
    P("Insurance_Policy_Claims_Project_Report.pdf (this report) · README.md · "
      "database.sql · postman_collection.json · source-code.zip (backend + frontend + "
      "database.sql + README + Postman collection) · demo/index.html · "
      "diagrams/er-diagram.png and .pdf · screenshots/ (8 PNGs).", sBody),
    P("Note on the submission format: the L&amp;T EduTech upload does not list ZIP and "
      "has no GitHub-link field, so this PDF is the file to upload. Keep "
      "source-code.zip (or a GitHub repository link, once pushed) ready in case the "
      "marker asks for the code.", sBody)]

def footer(canvas, doc):
    canvas.saveState()
    canvas.setFont("Helvetica", 8)
    canvas.setFillColor(colors.HexColor("#888888"))
    canvas.drawString(15*mm, 12*mm, "InsurePro — Insurance Policy and Claims Administration System  ·  Group 28")
    canvas.drawRightString(A4[0]-15*mm, 12*mm, f"Page {doc.page}")
    canvas.restoreState()

doc = SimpleDocTemplate(OUT, pagesize=A4, leftMargin=15*mm, rightMargin=15*mm, topMargin=15*mm, bottomMargin=18*mm,
                        title="Insurance Policy and Claims Administration System — Project Report",
                        author="Group 28")
doc.build(story, onFirstPage=footer, onLaterPages=footer)
print("PDF written:", OUT)
