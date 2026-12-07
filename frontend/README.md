# InsurePro — Frontend

Angular 17 frontend for the **Insurance Policy and Claims Administration System**
(Group 28, L&T EduTech). It calls the Spring Boot backend at
`http://localhost:8080/api`.

## Screens

- **Login** — demo accounts only (client-side check, no server auth):
  `admin@insurepro.in / admin123` (Administrator) and
  `agent@insurepro.in / agent123` (Agent). Empty-field and wrong-credential
  errors are shown on the page.
- **Dashboard** — active policies count, claims by status, pending documents count.
- **Customers** — customer master with search, add, edit and delete.
- **Products** — product master with search, add, edit and delete.
- **Policies** — policy registration form, policy list, and a detail view
  (`/policies/:id`) showing the policy's claims and documents.
- **Claims** — claim registration against an existing policy (the incident date
  must fall within the policy period; amount must be > 0), claim list with a
  status filter, and the status workflow
  SUBMITTED → UNDER_REVIEW → APPROVED / REJECTED → SETTLED.
- **Documents** — claim document checklist per claim, a pending-document view,
  and verification (PENDING → VERIFIED / REJECTED).

## Run

```bash
npm install
npm start        # ng serve — http://localhost:4200
```

Build for production:

```bash
npm run build    # output in dist/insurepro-frontend
```

The backend must be running on `http://localhost:8080` (see `../backend`).
If the backend is unreachable, the screens fall back to the canonical sample
data in `src/app/mock-data.ts` so the UI can still be demonstrated.
