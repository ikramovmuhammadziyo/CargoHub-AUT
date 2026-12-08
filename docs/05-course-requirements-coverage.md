# 05 — Course Requirements Coverage Checklist

Every assignment item → concrete implementation → owner → status.
**Gate: all boxes ✅ before submission (P6 audits).**

Status legend: ☐ not started · 🚧 in progress · ✅ done

---

## Block A — OOP structure (assignment #1)

### A1. Two different examples of inheritance (each with implementation)

| # | Example | Classes | Owner | Status |
|---|---|---|---|---|
| 1 | Domain hierarchy (3 levels) | `Person` → `User` → `Admin` / `Logist` / `ClientUser` | P1 | ☐ |
| 2 | Exception hierarchy | `CargoException extends Exception` → `AuthException`, `ValidationException`, `NotFoundException`, `InvalidTransitionException` | P6 | ☐ |

### A2. Two different abstract classes (each with implemented methods)

| # | Abstract class | Implemented methods | Abstract method(s) | Owner | Status |
|---|---|---|---|---|---|
| 1 | `AbstractInMemoryRepository<T,ID>` | `findById()`, `findAll()`, `save()`, `delete()`, `exists()`, `count()`, `clear()` | `idOf()`, `fileName()`, `load()`, `persist()` | P1 (base) + all repos | ☐ |
| 2 | `AbstractScreen` | `printHeader(String)`, `prompt(String)`, `pause()` | `render()` | P1 (base) + all screens | ☐ |

### A3. Two different interfaces (with implemented methods)

| # | Interface | Methods | Implemented by | Owner | Status |
|---|---|---|---|---|---|
| 1 | `Repository<T,ID>` | `findById`, `findAll`, `save`, `delete` | `AbstractInMemoryRepository` → concrete repos | P1 | ☐ |
| 2 | `Persistable` | `toLine()`, `fromLine(String)`, `fileName()` | `Client` (then `Shipment`, `Invoice`, `Payment`; `User` parsed by `UserRepository`) | each entity owner | ☐ |

### A4. Three examples of method overriding (each with implementation)

| # | Method | Base class | Overridden in | Owner | Status |
|---|---|---|---|---|---|
| 1 | `toString()` | `Object` | `Person` → `User` → `Client` (chain; detail/table text) | P2 | ☐ |
| 2 | `toString()` | `Object` | `Shipment` (row incl. status column) | P3 | ☐ |
| 3 | `canManageClients()` (abstract in `User`) | `User` | `Admin` (true), `Logist` (shipments only), `ClientUser` (false) | P1 | ☐ |

### A5. Three examples of polymorphism (each with implementation)

| # | Example | Where in code | Owner | Status |
|---|---|---|---|---|
| 1 | Role dispatch: `User u = new Admin()/new Logist()/new ClientUser()` — same call, different behavior | Login → role-based menu & permissions | P1 | ☐ |
| 2 | `List<Persistable>` loop calling `toLine()` — different formats → different files | `FileStore.saveAll()` at exit / after mutation | P6 | ☐ |
| 3 | `AbstractScreen s = new ClientScreen()/new ShipmentScreen()/new InvoiceScreen()` — same `render()` | Main menu dispatch | P1 + all | ☐ |

---

## Block B — File handling & exceptions (assignment #2)

### B1. Three different files (class/entity information)

| # | File | Entity | Owner | Status |
|---|---|---|---|---|
| 1 | `data/clients.txt` | `Client` | P2 | ☐ |
| 2 | `data/shipments.txt` | `Shipment` (+ status events) | P3 | ☐ |
| 3 | `data/invoices.txt` | `Invoice` | P4 | ☐ |
| + | `data/users.txt` | `User` (bonus) | P1 | ☐ |
| + | `data/payments.txt` | `Payment` (bonus) | P4 | ☐ |

Format: one entity per line, fields separated by `|` via `Persistable.toLine()/fromLine()`.

### B2. Four different try-catch types (different error types)

| # | Caught exception | Scenario | Where | Owner | Status |
|---|---|---|---|---|---|
| 1 | `NumberFormatException` | Parsing weight/amount/credit-limit/date input | screens (`InputReader` helpers) | each screen owner | ☐ |
| 2 | `FileNotFoundException` / `IOException` | First run (file missing → seed), save failures | `FileStore` | P6 | ☐ |
| 3 | `ValidationException` (custom) | Empty required fields, amount ≤ 0, inactive client | services | each service owner | ☐ |
| 4 | `ArithmeticException` | Average invoice value ÷ 0 when no invoices | `DashboardService` | P5 | ☐ |

### B3. One try-catch with multiple catches AND finally

| # | Location | Shape | Owner | Status |
|---|---|---|---|---|
| 1 | `Main` run loop / `FileStore` | `try { … } catch (IOException \| NumberFormatException e) { … } finally { saveAll(); }` | P6 | ☐ |

---

## Block C — Swing GUI (assignment #3) — ⚠ DEFERRED

| Requirement | Status | Note |
|---|---|---|
| Proper GUI with Swing | ☐ deferred | **Team decision: terminal-only for this milestone.** Risk documented in `docs/01`. `docs/07-screen-specs.md` screens map 1:1 to JFrame/JDialog layouts if Swing is added later. |
| QA demo/sketch of all screens | ✅ | Provided as `docs/07-screen-specs.md` (terminal screens, derived from real CargoHub UI). |

---

## Block D — Packages & cross-package access (assignment #4)

| Requirement | Implementation | Status |
|---|---|---|
| At least two packages | `cargohub` (main) + `cargohub.ui` + siblings (`model`, `repository`, `service`) | ☐ |
| One main package | `cargohub` — contains `Main`, `util/` | ☐ |
| One package containing a subpackage | `cargohub.ui` → subpackage `cargohub.ui.screens` | ☐ |
| Related classes grouped properly | packages per layer/module (see `docs/02`) | ☐ |
| ≥2 method calls across packages, different classes | ① `Main.java:55` → `cargohub.service.AuthService.login()` ② `Main.java:50` → `cargohub.ui.screens.LoginScreen.render()` | ✅ |

---

## Block F — Arrays, Stack, Queue, Deque (Step 3)

| Item | Where | Why this structure | ≥5 operations | Status |
|---|---|---|---|---|
| Static array 1 | `SeedData.SEEDED_EMAILS` | Demo accounts never grow | `length`, index loop, `seededEmailAt`, `isSeededEmail`, `seededCount` | ✅ |
| Static array 2 | `ClientScreen.HEADERS` | Table columns are fixed | `headerCount`, `headerAt`, `headerIndex`, used by `TablePrinter` | ✅ |
| Dynamic array 1 | `AbstractInMemoryRepository.findAll()` → `ArrayList` | Client/user store grows | `add` via `save`, `new ArrayList<>(values)`, `size`/`count`, `remove` via `delete` | ✅ |
| Dynamic array 2 | `ClientService.search()` / `allClients()` | Filtered list grows per query | `add`, `get`, `size`, `isEmpty`, `remove`, `clear` (desk demo) | ✅ |
| Stack 1 | `ClientUndoStack` in `ClientService.update` | Last edit is undone first (LIFO) | `push`, `pop`, `peek`, `empty`, `search` | ✅ |
| Stack 2 | `RecentClientStack` on client View | Last viewed client is reopened first | `push`, `pop`, `peek`, `empty`, `search` | ✅ |
| Queue 1 | `FailedLoginQueue` in `AuthService.login` | Earliest failed attempt reviewed first (FIFO) | `offer`, `poll`, `peek`, `isEmpty`, `size` | ✅ |
| Queue 2 | `WelcomeCallQueue` on client create | First new client is called first (FIFO) | `offer`, `poll`, `peek`, `isEmpty`, `size` | ✅ |
| Deque 1 | `DispatchBoard` on client create | B2B urgent at front, B2C at back | `addFirst`, `addLast`, `removeFirst`, `removeLast`, `peekFirst` | ✅ |
| Deque 2 | `AuditLog` on login/logout/CRUD | Critical events at front, info at back | `addFirst`, `addLast`, `pollFirst`, `peekFirst`, `peekLast` | ✅ |

Demo: staff menu **[o] Operations desk**. Live use: Clients `[u][h][w][x]`, failed logins on bad password.

---

## Block E — Course module bonuses (not quota'd but graded)

| Module | Item | Where | Status |
|---|---|---|---|
| 3 (Finals) | `final` class `Session`/`TablePrinter`/services, `final` fields (`User.role`, `InvalidTransitionException.from/to`), constants (`SeedData.DEFAULT_PASSWORD`) | model/util | ☐ |
| 8 (Wrappers) | explicit `Double` (weight, amounts, balances), `Integer` (counters), `Boolean` (flags) + autoboxing/unboxing | model/dashboard | ☐ |

---

## Sign-off

| Gate | Owner | Status |
|---|---|---|
| Blocks A & B implemented + checkboxes ✅ | each module owner at merge | ☐ |
| Block D verified (compile + call sites) | P6 | ☐ |
| Block C risk acknowledged for submission | team lead | ☐ |
| Full `docs/06` scenario suite passes | P6 | ☐ |
| **Final: everything above ✅** | all | ☐ |
