# 06 — QA Test Scenarios

Derived from the **real CargoHub project** (`E:\CARGO SYSTEM`):
- `AGENTS.md` — smoke test flow (quote → shipment → invoice → payment → RBAC)
- `modules/shipment-tracking.md` — status state machine + permissions
- `modules/invoicing-and-payments.md` — invoice/payment lifecycle
- `07-roles-and-permissions.md` — role matrix

No QA person on the team — each module owner runs **their module's scenarios
before merging**; P6 runs the whole suite before Phase 3 ends.
Run after every `build.bat`. Expected results assume seed data from `docs/03`.

Legend: `SA` = smoke (run on every merge) · `FULL` = full suite (run at Phase 2/3)

---

## S1. Auth & RBAC (from AGENTS smoke flow) — P1

| ID | Step | Expected | Type |
|---|---|---|---|
| S1.1 | Login `logist@cargohub.uz` / `Passw0rd!` | Success; LOGIST menu (no invoice/dashboard-admin actions) | SA |
| S1.2 | Login `admin@cargohub.uz` / `Passw0rd!` | Success; full menu | SA |
| S1.3 | Login `client@test.com` / `Passw0rd!` | Success; only own shipments/invoices visible | SA |
| S1.4 | Wrong password (any user) | `AuthException` → friendly message, no stack trace, stay on login | SA |
| S1.5 | Unknown email | Same as S1.4 (email vs password not revealed) | FULL |
| S1.6 | Blank email or password submitted | Validation message, no exception thrown to UI | FULL |
| S1.7 | LOGIST opens invoice menu item (if reachable) | Hidden; if forced → "access denied" message | FULL |
| S1.8 | CLIENT tries to create a shipment | Not offered / denied | FULL |
| S1.9 | Logout then try a menu action | Redirected to login; `Session.currentUser == null` | FULL |
| S1.10 | First login with `mustChangePassword=true` | Forced password change before any other action | FULL |

## S2. Clients CRUD — P2

| ID | Step | Expected | Type |
|---|---|---|---|
| S2.1 | Create B2B client (full name, company, phone) | Saved; appears in list; `data/clients.txt` line appended | SA |
| S2.2 | Create client without full name | `ValidationException` → "Full name is required." | SA |
| S2.3 | Create client without phone | `ValidationException` → "Phone is required." | SA |
| S2.4 | Enter non-numeric credit limit | `NumberFormatException` caught → field ignored/0, app survives | FULL |
| S2.5 | Search by partial name | Matching rows only | SA |
| S2.6 | Filter active / inactive | Correct subsets; `isActive` toggles on deactivate | FULL |
| S2.7 | Update client, view detail | New values persist after restart (file reload) | SA |
| S2.8 | Deactivate client, then select it for a new shipment | Inactive client not offered / rejected | FULL |
| S2.9 | Open unknown client id (e.g. after manual file edit) | `NotFoundException` → friendly message | FULL |

## S3. Shipment lifecycle (state machine) — P3

| ID | Step | Expected | Type |
|---|---|---|---|
| S3.1 | Create shipment for a client | Reference `CH-00xx` assigned; status `quote_requested`; file line written | SA |
| S3.2 | Advance `quote_requested → quote_confirmed → booked → picked_up_china → in_transit → at_customs → cleared → out_for_delivery → delivered` | Each step allowed; status updated | SA |
| S3.3 | Jump `booked → delivered` (skip states) | `InvalidTransitionException` → "Illegal transition", status unchanged | SA |
| S3.4 | After `delivered`, try `cancelled` | Rejected (no transitions out of `delivered`) | FULL |
| S3.5 | Cancel a shipment before delivered | Status `cancelled`; note recorded | FULL |
| S3.6 | LOGIST performs operational transitions | Allowed per role rules | FULL |
| S3.7 | CLIENT attempts any transition | Denied (read-only) | FULL |
| S3.8 | View timeline on a shipment with 3+ transitions | Events listed newest-first/chronological with status, note, user, timestamp | SA |
| S3.9 | Search by reference code (exact + partial) | Matching shipment(s) | FULL |
| S3.10 | Create shipment without selecting client | Validation error "Select a client first." | FULL |
| S3.11 | Enter weight `0` or negative | Rejected: "Weight must be greater than zero." | FULL |
| S3.12 | Enter weight `abc` | `NumberFormatException` caught, no crash | FULL |
| S3.13 | Shipment stuck > 4 days (seeded old event) | Appears in dashboard "stuck shipments" | FULL |

## S4. Invoices & Payments — P4

| ID | Step | Expected | Type |
|---|---|---|---|
| S4.1 | Create invoice for client, amount 1000, due date | Status `draft`, number `INV-YYYY-NNNN`, file written | SA |
| S4.2 | Issue invoice | `draft → issued` | SA |
| S4.3 | Record payment 400 (partial) | Invoice → `partially_paid`; balance 600; payment `confirmed` | SA |
| S4.4 | Record payment 600 (rest) | Invoice → `paid`; balance 0 | SA |
| S4.5 | Generate invoice from shipment (amount = quoted price + charges) | Invoice linked to shipment (`shipmentId` set) | FULL |
| S4.6 | Record payment on `cancelled` invoice | `ValidationException` → rejected, no payment saved | FULL |
| S4.7 | Record payment with amount ≤ 0 | Validation error | FULL |
| S4.8 | Payment amount exceeds outstanding | Rejected or explicit warning (decide in Phase 0) | FULL |
| S4.9 | Invoice past due date with outstanding balance | Shown/flagged `overdue` | FULL |
| S4.10 | Cancel invoice with confirmed payments | Rejected (must refund first — refund out of scope, so admin-only cancel with 0 payments) | FULL |
| S4.11 | List/filter invoices by status and by client | Correct subsets | SA |
| S4.12 | Payment recorded → client `outstandingBalance` decreases | Client detail shows updated balance | FULL |
| S4.13 | Non-numeric amount entered | `NumberFormatException` caught, no crash | FULL |

## S5. Dashboard — P5

| ID | Step | Expected | Type |
|---|---|---|---|
| S5.1 | Open dashboard (admin, seed data) | Counts: clients, shipments per status, invoices, paid/outstanding/overdue | SA |
| S5.2 | Average invoice value with 0 invoices (fresh DB) | `ArithmeticException` caught → shows `n/a`, no crash | SA |
| S5.3 | Recent activity (last 10 status events) | Matches latest transitions across shipments | FULL |
| S5.4 | After S3/S4 changes, reopen dashboard | Totals reflect the changes (same session) | FULL |

## S6. Persistence & files — P6

| ID | Step | Expected | Type |
|---|---|---|---|
| S6.1 | Create client+shipment+invoice, exit app, restart | All three reload with same data (`data/*.txt`) | SA |
| S6.2 | Delete/rename `data/clients.txt`, start app | `FileNotFoundException` handled → seed/bootstrap, no crash | FULL |
| S6.3 | Corrupt one line in `data/shipments.txt` | Line skipped or friendly error; other records load; app starts | FULL |
| S6.4 | Restart app twice in a row | No duplicate IDs / no duplicated seed data | FULL |
| S6.5 | Kill app mid-session (worst case) | On restart: last successful save intact (document save-on-mutation behavior) | FULL |
| S6.6 | Inspect all data files | Line format `field|field|...` matches `Persistable` contract | FULL |

## S7. Full E2E smoke (AGENTS.md flow, terminal version) — P6

Run end-to-end before every release merge; ~10 minutes.

1. SA — Login as `logist@cargohub.uz` (S1.1)
2. SA — Create a client (S2.1)
3. SA — Create a shipment for that client (S3.1)
4. SA — Advance statuses step by step; verify one illegal jump rejected (S3.2, S3.3)
5. SA — View timeline (S3.8)
6. SA — Login as admin; create + issue invoice linked to the shipment (S4.1, S4.2)
7. SA — Record partial payment → `partially_paid` (S4.3)
8. SA — Record remainder → `paid`, balance 0 (S4.4)
9. SA — Dashboard totals correct (S5.1)
10. SA — Exit, restart, verify reload (S6.1)
11. SA — Login as `client@test.com` → only own data visible (S1.3)

**Pass criteria:** all SA scenarios green, no stack traces anywhere in the UI,
`build.bat` → 0 errors.

## Traceability to course requirements

| Scenario group | Exercises |
|---|---|
| S1 | inheritance (roles), polymorphism (role dispatch), overriding (`canManage`), custom exceptions |
| S2/S3/S4 | validation exceptions, `NumberFormatException` |
| S5 | `ArithmeticException` (try-catch #4) |
| S6 | file handling (3 files), `FileNotFoundException`/`IOException`, multi-catch + `finally` |
