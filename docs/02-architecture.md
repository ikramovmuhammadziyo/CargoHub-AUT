# 02 — Architecture

## Layering

Classic 3-layer design — **UI never touches repositories directly**:

```
ui (terminal screens)
   └─▶ service (business rules, validation, transitions)
          └─▶ repository (in-memory storage + file persistence)
                 └─▶ model (plain entities, Persistable)
```

## Package structure

Satisfies the assignment rule: **one main package + one package containing a
subpackage**, related classes grouped together.

```
cargohub                     ← MAIN package (entry point + shared utils)
├─ Main.java                     entry point, wires the main menu
├─ util/
│   ├─ IdGenerator.java
│   ├─ Session.java
│   ├─ FileStore.java             generic file read/write helpers
│   ├─ TimeUtil.java              timestamp formatting helper
│   └─ SeedData.java
│
├─ model/                     ← subpackage of main
│   ├─ Person.java  User.java  Admin.java  Logist.java  ClientUser.java   (inheritance ex. 1)
│   ├─ Client.java  Shipment.java  ShipmentStatusEvent.java
│   ├─ Invoice.java  Payment.java
│   ├─ Role.java  ShipmentStatus.java  InvoiceStatus.java  PaymentMethod.java  Mode.java  Language.java  CustomerType.java
│   └─ exception/
│       ├─ CargoException.java  AuthException.java  ValidationException.java
│       ├─ NotFoundException.java  InvalidTransitionException.java        (inheritance ex. 2)
│
├─ repository/                ← subpackage of main
│   ├─ Repository.java            INTERFACE  (req: interface #1)
│   ├─ Persistable.java           INTERFACE  (req: interface #2, file handling)
│   ├─ AbstractInMemoryRepository.java   ABSTRACT CLASS (req: abstract #1)
│   ├─ ClientRepository.java  ShipmentRepository.java  InvoiceRepository.java
│   ├─ PaymentRepository.java  StatusEventRepository.java  UserRepository.java
│
├─ service/                   ← subpackage of main
│   ├─ AuthService.java  ClientService.java  ShipmentService.java
│   ├─ InvoiceService.java  DashboardService.java
│
└─ ui/                       ← package that CONTAINS A SUBPACKAGE (req: packages)
    ├─ InputReader.java  TablePrinter.java
    ├─ AbstractScreen.java        ABSTRACT CLASS (req: abstract #2)
    └─ screens/                ← THE SUBPACKAGE (cargohub.ui.screens)
        ├─ LoginScreen.java  MainMenu.java
        ├─ ClientScreen.java  ShipmentScreen.java
        ├─ InvoiceScreen.java  DashboardScreen.java
```

**Filesystem layout** maps packages 1:1:

```
F:\CargoHub\
├─ src/cargohub/...        (packages above)
├─ data/                   clients.txt, shipments.txt, invoices.txt, users.txt, payments.txt
├─ out/                    compiled classes (gitignored)
├─ docs/
├─ build.bat   run.bat   .gitignore   README.md
```

## Cross-package method calls (assignment requirement: ≥2, different classes, different packages)

`cargohub.Main` must call at least:

1. `cargohub.service.AuthService.login(email, password)` — class in `cargohub.service`
2. `cargohub.ui.screens.LoginScreen.render()` — class in `cargohub.ui.screens`

Plus organically: every screen calls `cargohub.service.*` methods, every service
calls `cargohub.repository.*` methods, services call `cargohub.util.FileStore`.
All recorded in `docs/05` with the exact call sites.

## Key contracts (frozen in Phase 0 — everyone builds against these)

```java
// repository/Repository.java  (INTERFACE — implemented by all repos)
public interface Repository<T, ID> {
    T findById(ID id);
    List<T> findAll();
    void save(T entity);
    void delete(ID id);
}

// repository/Persistable.java  (INTERFACE — entity↔file bridge)
public interface Persistable {
    String toLine();                 // entity -> one file line
    void fromLine(String line);      // file line -> entity fields
    String fileName();               // which data file owns this entity
}

// util/Session.java
public final class Session {
    private static User currentUser;   // null = logged out
    public static boolean isLoggedIn();
    public static boolean hasRole(Role... roles);
}
```

Model class signatures (fields + constructors + getters) are agreed in Phase 0
and **not changed unilaterally** afterwards — a change proposal goes through
the team before merge.

## File persistence (course Module 5)

- **3 required files**: `data/clients.txt`, `data/shipments.txt`,
  `data/invoices.txt` — each holds records of a different class
  (+ bonus: `data/users.txt`, `data/payments.txt`).
- Format: one entity per line, fields separated by `|` (e.g.
  `CH-0007|c1|road|Guangzhou|Tashkent|12.5|in_transit`).
- Entities implement `Persistable` (`toLine`/`fromLine`) — this same interface
  powers **polymorphism example #2** (loop over mixed entity types).
- `FileStore.load(fileName)` at startup (missing file → treated as first run,
  triggers `FileNotFoundException` handling); `FileStore.save(...)` after every
  mutation and on exit (`finally` block in `Main`).
- ID/sequence counters are restored from loaded data (no duplicate `CH-0042`).

## OOP / course-requirement mapping (graded)

| Requirement | Classes |
|---|---|
| **Inheritance ①** | `Person` → `User` → `Admin` / `Logist` / `ClientUser` |
| **Inheritance ②** | `CargoException extends Exception` → `AuthException`, `ValidationException`, `NotFoundException`, `InvalidTransitionException` |
| **Abstract ①** (implemented methods) | `AbstractInMemoryRepository<T,ID>` — implemented `findById/findAll/save/delete/exists/count/clear`; abstract `idOf()/fileName()/load()/persist()` |
| **Abstract ②** (implemented methods) | `AbstractScreen` — implemented `printHeader/prompt/pause`; abstract `render()` |
| **Interface ①** | `Repository<T,ID>` — implemented by `AbstractInMemoryRepository` |
| **Interface ②** | `Persistable` — implemented by `Client` (then `Shipment`, `Invoice`, `Payment`; `User` line format parsed by `UserRepository`) |
| **Overriding ①** | `Client.toString()` over `User.toString()` over `Person.toString()` |
| **Overriding ②** | `Shipment.toString()` (Phase 1) |
| **Overriding ③** | `Admin.canManageClients()` / `Logist.canManageClients()` / `ClientUser.canManageClients()` over abstract `User.canManageClients()` |
| **Polymorphism ①** | `User u = new Admin()` / `new Logist()` / `new ClientUser()` — same call, different menu/permissions |
| **Polymorphism ②** | `List<Persistable>` loop → `toLine()` writes different formats to different files |
| **Polymorphism ③** | `AbstractScreen s = new ClientScreen()` / `new ShipmentScreen()` / `new InvoiceScreen()` — same `render()`, different screen |
| **4× try-catch types** | `NumberFormatException` (input parsing), `FileNotFoundException`/`IOException` (file I/O), `ValidationException` (field rules), `ArithmeticException` (dashboard ÷ 0) |
| **Multi-catch + finally** | `catch (IOException \| NumberFormatException e) { … } finally { save }` in `Main`/`FileStore` |
| **Wrapper classes** | `Double creditLimit`, `Integer` counters, `Boolean` flags — explicit autoboxing/unboxing |
| **final** | `final` class `Session`/`TablePrinter`/services, `final` fields (`User.role`, `InvalidTransitionException.from/to`), `final` constants (`SeedData.DEFAULT_PASSWORD`) |

Per-module placement of these items: `docs/03`. Checkbox tracking: `docs/05`.

## Shipment state machine (from reference `modules/shipment-tracking.md`)

```
quote_requested → quote_confirmed → booked → picked_up_china → in_transit
   → at_customs → cleared → out_for_delivery → delivered

cancelled   (reachable from any state before delivered)
```

- Every transition appends a `ShipmentStatusEvent` (source of truth for the
  timeline view); `Shipment.status` is the denormalized current state.
- Role rules: LOGIST moves operational states; ADMIN confirms `cancelled`.
- Illegal transitions throw `InvalidTransitionException` (caught in the screen
  → readable message, never a stack trace).

## Invoice ↔ payment linkage

- `Invoice.status`: `draft → issued → partially_paid → paid` (also `overdue`, `cancelled`)
- Recording a `Payment` recalculates: sum of confirmed payments vs invoice amount
  → invoice status; and the client's `outstandingBalance` (`Double`, wrapper-class demo).
