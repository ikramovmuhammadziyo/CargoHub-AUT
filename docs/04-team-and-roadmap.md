# 04 — Team Split, Roadmap & Verification

Team of 6 — **everyone is a developer** (no QA person on the team; QA
deliverables were derived from the real CargoHub project and live in
`docs/06-qa-scenarios.md` and `docs/07-screen-specs.md`). Terminal UI only.

## Module ownership

| Person | Module | Owns (packages) |
|---|---|---|
| **P1** | Core & Auth | `Main`, `model/Person|User|Admin|Logist|ClientUser`, `util/Session`, `util/IdGenerator`, `service/AuthService`, `ui/InputReader`/`TablePrinter`, `ui/screens/LoginScreen`/`MainMenu`, `build.bat`/`run.bat` |
| **P2** | Clients | `model/Client`, `repository/ClientRepository`, `service/ClientService`, `ui/screens/ClientScreen`, `data/clients.txt` |
| **P3** | Shipments | `model/Shipment`, `ShipmentStatusEvent`, `ShipmentStatus`, `repository/ShipmentRepository` + `StatusEventRepository`, `service/ShipmentService`, `ui/screens/ShipmentScreen`, `data/shipments.txt` |
| **P4** | Invoices & Payments | `model/Invoice`, `Payment`, `InvoiceStatus`, `PaymentMethod`, `repository/InvoiceRepository`/`PaymentRepository`, `service/InvoiceService`, `ui/screens/InvoiceScreen`, `data/invoices.txt`+`payments.txt` |
| **P5** | Dashboard & Seed data | `service/DashboardService`, `ui/screens/DashboardScreen`, `util/SeedData`, data-file bootstrap |
| **P6** | Integration & Docs | cross-module wiring, validation/error-handling pass, multi-catch+finally block, `docs/05` coverage gate, README + demo walkthrough, merge coordination |

**Shared files:** `Main.java` (menu registration) — owned by P1; every other
person adds exactly one line for their screen. Contracts
(`Repository`, `Persistable`, model signatures, `Session`) are frozen after Phase 0.

**Reference docs (already written, use them):**
- `docs/05` — every assignment requirement → your classes → your checkbox
- `docs/06` — QA scenarios to run against your module before merging
- `docs/07` — exactly what your terminal screen must show (fields, prompts, tables)

## Phases

### Phase 0 — Setup (everyone together, ~½ day)

1. `git init` at `F:\CargoHub`, `.gitignore` (`out/`, `*.class`, `data/*.txt`, `.idea/`, `*.iml`)
2. Verify JDK: `C:\Users\user\.jdks\ms-21.0.11\bin\javac.exe -version`
   (or add `...\bin` to PATH once)
3. Folder skeleton exactly as in `02-architecture.md` (packages incl. `ui/screens` subpackage)
4. **Freeze contracts together**: `Repository`, `Persistable`,
   `AbstractInMemoryRepository`, `Session`, `InputReader`, `TablePrinter`,
   `AbstractScreen`, model class field lists, file line formats
5. `build.bat` compiles an empty `Main` printing a banner; `run.bat` starts it
6. Confirm the 2 cross-package call sites compile (Main → `AuthService.login`,
   Main → `LoginScreen.render`)
7. Optional: create GitHub remote, push `main` (6-person collaboration)

### Phase 1 — Parallel module build (bulk of the work)

- Each person implements **their own package only**, against the frozen contracts.
- Branch per module: `feature/auth`, `feature/clients`, `feature/shipments`,
  `feature/invoices`, `feature/dashboard`, `feature/integration`.
- **Before merging to `main`:**
  1. `build.bat` — zero compile errors
  2. Run your module's scenarios from `docs/06` — pass
  3. Check your boxes in `docs/05` — every item you own is ✅
- Coordinate menu registration: one-line additions in `Main.java`.

### Phase 2 — Integration

- P6 wires cross-module flows; P5 dashboard aggregates all repositories.
- Full demo flow runs without crashes (see Verification).
- Seed data writes all data files; restart app → data reloads from files.
- All `docs/05` checkboxes for Phases 0–2 ✅.

### Phase 3 — Polish & submission

- Input validation and friendly error messages (no raw exceptions in the UI).
- Aligned table output; consistent date/number formatting.
- Re-run the full `docs/06` scenario suite end-to-end.
- Deliverables: `README.md` (quick start + demo script), `docs/05` fully ✅,
  `docs/architecture` OOP mapping, demo walkthrough for the presentation.

## Verification

Compile gate after every merge:

```bat
build.bat     :: must end with 0 errors
run.bat       :: app starts, login screen appears
```

Manual smoke checklist (full lifecycle — details in `docs/06`):

1. Login as `logist@cargohub.uz` / `Passw0rd!`
2. Create a client (B2B, company name, phone)
3. Create a shipment for that client → reference `CH-00xx` assigned
4. Advance statuses step by step → confirm an **illegal** jump is rejected
5. View the shipment timeline → events listed with note/user/time
6. Login as admin → create invoice for the client, link the shipment, issue it
7. Record a partial payment → invoice shows `partially_paid`
8. Record the rest → invoice shows `paid`, client outstanding balance = 0
9. Dashboard: shipment counts, paid vs outstanding, recent events — all match
10. **Exit and restart the app → all data reloaded from `data/*.txt`**
11. Login as `client@test.com` → sees only own shipments/invoices

## Coverage gate (blocks submission)

`docs/05-course-requirements-coverage.md` must have **every checkbox ✅** —
2 inheritance, 2 abstract, 2 interfaces, 3 overriding, 3 polymorphism, 3 files,
4 try-catch types, 1 multi-catch+finally, packages + cross-package calls.
P6 audits; each owner confirms their own rows at merge time.

## Explicitly out of scope

Telegram bot, staff Android app, Next.js web, Swing GUI (deferred — documented
risk), PostgreSQL/Redis/Docker, Spring Boot/Maven/Gradle, payment gateways
(manual entry only), notifications, CCTV, fleet, warehouse, reports.
