# 03 — MVP Modules & Features

Core MVP per the milestone scope: **Auth, Clients, Shipments, Invoices/Payments,
Dashboard**. Fields simplified from `E:\CARGO SYSTEM\04-data-model.md`.
Every module owner also owns their module's terminal screen(s)
(specs: `docs/07-screen-specs.md`) and their QA scenarios run against
`docs/06-qa-scenarios.md`.

## 1. Auth — Owner: Person 1

- Seeded users (from `SeedData`, persisted to `data/users.txt`):

  | Email | Password | Role |
  |---|---|---|
  | `admin@cargohub.uz` | `Passw0rd!` | ADMIN |
  | `logist@cargohub.uz` | `Passw0rd!` | LOGIST |
  | `client@test.com` | `Passw0rd!` | CLIENT |

- Login / logout; wrong password and unknown email → `AuthException` (caught in
  `LoginScreen`, clear error, no crash).
- Role-based menu visibility (**polymorphism ①**):
  - **ADMIN** — everything (clients, shipments, invoices, dashboard)
  - **LOGIST** — shipments + clients (read), dashboard
  - **CLIENT** — own shipments + own invoices (read-only)
- `mustChangePassword` honored on first login (forced password change).
- `Session` (final class) holds the current user; every screen checks it.
- **Overriding ③**: `User.canManage(...)` overridden in `Admin` (true) /
  `Logist` (shipments only) / `ClientUser` (false).
- **Files**: `data/users.txt` (via `Persistable` on `User`).
- **Exceptions used**: `AuthException`, `ValidationException` (empty fields).

### Model: `User`
`id, email, password (plain — documented limitation), fullName, role, mustChangePassword (Boolean wrapper), createdAt`

## 2. Clients — Owner: Person 2

- Create / list / view / update / deactivate (soft delete via `isActive=false`).
- Search by name, phone; filter active/inactive; filter B2B/B2C.
- Model: `Client` (implements `Persistable`)
  `id, fullName, companyName?, customerType (B2B|B2C), phone, email?, language (uz|ru|en), isActive (Boolean), creditLimit (Double wrapper), outstandingBalance (Double), createdAt`
- **Overriding ①**: `Client.toString()` → aligned table row / detail view.
- **Files**: `data/clients.txt`.
- **Exceptions used**: `ValidationException` (full name/phone required —
  try-catch #3), `NumberFormatException` (credit limit parsing — try-catch #1),
  `NotFoundException` (id not found).
- `outstandingBalance` is updated by `InvoiceService` (Person 4) via a setter.

## 3. Shipments — Owner: Person 3 (largest module)

- Create shipment: pick client, mode (`road|rail|air`), origin city, destination
  city, weight kg (`Double`), volume?, declared value?, quoted price — auto
  reference code `CH-0042` (Factory pattern, sequential via `IdGenerator`).
- Status transitions per the state machine (see `02-architecture.md`); role rules:
  - LOGIST moves operational states; ADMIN confirms cancellation.
  - Illegal transition → `InvalidTransitionException` (caught in screen → message).
- **Timeline view**: full `ShipmentStatusEvent` history (status, note, by whom, when).
- List with filter by status/client; detail view; search by reference code.
- Model: `Shipment` (implements `Persistable`)
  `id, referenceCode, clientId, mode, originCity, destinationCity, weightKg (Double), volumeCbm?, declaredValue?, status, quotedPrice (Double), currency, createdAt`
- Model: `ShipmentStatusEvent`
  `id, shipmentId, status, note?, createdBy, createdAt`
- **Overriding ②**: `Shipment.toString()` → table row with status column.
- **Files**: `data/shipments.txt` (+ status events inside the same file as a
  trailing history section, or `data/status_events.txt` as a 4th bonus file —
  decide in Phase 0).
- **Exceptions used**: `InvalidTransitionException`, `NotFoundException`,
  `NumberFormatException` (weight/volume parsing), `ValidationException`.

## 4. Invoices & Payments — Owner: Person 4

- Create invoice: pick client (+ optional link to a shipment), amount, currency,
  due date, notes → status `draft`. Number `INV-YYYY-NNNN`.
- Actions: `issue` (draft→issued), `record payment`, `cancel`.
- Payment: amount (`Double`), method (`cash|bank_transfer|payme|click` — manual
  entry only), paidAt, recordedBy.
- Automatic recalculation on confirmed payment:
  - `sum(payments) == amount` → `paid`; `0 < sum < amount` → `partially_paid`
  - past due date with outstanding balance → `overdue` (display flag).
- List invoices by status/client; detail shows payment history.
- Model: `Invoice` (implements `Persistable`)
  `id, invoiceNumber, clientId, shipmentId?, amount (Double), currency, status, dueDate, notes?, createdAt`
- Model: `Payment` (implements `Persistable`)
  `id, invoiceId, amount (Double), currency, method, status (pending|confirmed|failed), paidAt, recordedBy, createdAt`
- **Files**: `data/invoices.txt`, `data/payments.txt`.
- **Exceptions used**: `ValidationException` (amount ≤ 0, cancelled invoice
  cannot take payments), `NotFoundException`, `NumberFormatException` (amount/date),
  `ArithmeticException` guard when computing paid-ratio (division by zero).

## 5. Dashboard — Owner: Person 5

- Aggregates (Streams over repositories):
  - Total clients (active/inactive), new this month
  - Shipments by status (counts), stuck shipments (no status change > 4 days)
  - Finance: total invoiced, total paid, outstanding, overdue count
  - **Average invoice value** — divides by count → **`ArithmeticException`
    (try-catch #4) caught when 0 invoices, shows "n/a"**
  - Recent activity: last 10 status events across shipments
- **SeedData**: ~10 clients, ~15 shipments across all statuses, ~12 invoices in
  mixed states + payments — enough for a convincing demo; writes the data files
  on first run.
- Rendered as aligned text tables via `TablePrinter`.
- **Files**: reads all; owns `data/` bootstrap.

## 6. Integration — Owner: Person 6

- Cross-module flows end-to-end: create client → create shipment → advance
  statuses → issue invoice linked to shipment → record payment → dashboard totals
  correct (mirrors QA scenarios in `docs/06`).
- Global input validation & error-handling pass — no stack traces reach the UI.
- **Multi-catch + finally**: `Main`/`FileStore` wraps the run loop:
  `try { … } catch (IOException | NumberFormatException e) { … } finally { save all data }`.
- `build.bat` / `run.bat` / `.gitignore`.
- Maintains `docs/05-course-requirements-coverage.md` — every checkbox ✅ before
  Phase 3 ends; verifies the ≥2 cross-package call sites exist.
- README quick start + demo walkthrough for the presentation.
