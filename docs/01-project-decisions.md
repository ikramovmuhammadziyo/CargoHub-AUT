# 01 — Project Decisions (confirmed)

Date: 2026-10-06
Confirmed with the team lead for the until-OOP milestone.

## What we are building

A **plain Java SE console application** that manages a China→Uzbekistan cargo
forwarding business: clients, shipments, invoices, payments — with a **terminal
menu as the only interface**.

## Decisions

| # | Decision | Rationale |
|---|---|---|
| 1 | **Plain Java SE, no Spring Boot** | Class has not covered databases/build tools; Spring requires Maven + a DB. OOP fundamentals are the graded target. |
| 2 | **No Maven/Gradle** | Compile/run with `javac`/`java` through `build.bat` / `run.bat`. |
| 3 | **No database** | In-memory repositories (`HashMap`/`ArrayList`) + **text-file persistence** (see decision 5). |
| 4 | **Terminal UI only** | Menu-driven console screens. The assignment's Swing GUI requirement is **consciously deferred** — see risk note below. |
| 5 | **File persistence for 3+ entities** | Course Module 5 (File Handling) hard requirement: 3 different files holding class/entity data. |
| 6 | **Core MVP scope** | Auth/login, Clients, Shipments, Invoices/Payments, Dashboard stats. |
| 7 | **New repo at `F:\CargoHub`** | Fresh start; `E:\CARGO SYSTEM` remains read-only reference. |
| 8 | **6 developers, no QA person** | QA deliverables (test scenarios, screen specs) are **derived from the real CargoHub project** and committed under `docs/06` and `docs/07`. |
| 9 | **JDK 21** | Installed at `C:\Users\user\.jdks\ms-21.0.11` (Microsoft OpenJDK 21). Not on PATH — `build.bat`/`run.bat` reference it explicitly. |

## Course modules covered (grading basis)

| Module | Topic | Where it lands in this project |
|---|---|---|
| 1 | Classes and Inheritance | `User` role hierarchy; `CargoException` hierarchy |
| 2 | Abstract and Interface | `AbstractInMemoryRepository`, `AbstractScreen`; `Repository`, `Persistable` |
| 3 | Interfaces and Finals | the 2 interfaces above; `final` fields/methods/constants throughout the model |
| 4 | Polymorphism | role dispatch at login, `Persistable` loop, `AbstractScreen` references |
| 5 | File Handling | `data/clients.txt`, `data/shipments.txt`, `data/invoices.txt` (+ `users.txt`, `payments.txt`) |
| 6 | Exception Handling | 4 distinct try-catch types + one multi-catch with `finally`; custom exceptions |
| 8 | Package and Wrapper Class | `cargohub` main package + `cargohub.ui` ⊃ `cargohub.ui.screens`; explicit `Integer`/`Double`/`Boolean` |

## Assignment hard requirements

Full checklist with concrete class assignments: **`docs/05-course-requirements-coverage.md`**.
Summary:

- 2× inheritance examples (implemented)
- 2× abstract classes with implemented methods
- 2× interfaces with implemented methods
- 3× method overriding (implemented)
- 3× polymorphism examples (implemented)
- 3× different files containing class/entity data
- 4× different try-catch types + 1 multi-catch with `finally`
- ≥2 packages (one main, one containing a subpackage) + ≥2 cross-package method calls
- QA scenarios + screen sketches → provided as `docs/06` / `docs/07` (derived from real CargoHub)
- **Swing GUI — deferred by team decision** (see risk below)

## In scope (until-OOP milestone)

- Login with seeded roles (admin, logist, client) and role-based menu visibility
- Client CRUD + search
- Shipment creation, legal status transitions (state machine), status history timeline
- Invoice lifecycle + payment recording with automatic status/balance recalculation
- Terminal dashboard with aggregate stats
- File persistence for entities
- Docs: coverage checklist, QA scenarios, screen specs, architecture, README

## Explicitly out of scope

| Excluded | Where it lives |
|---|---|
| Telegram bot | `E:\CARGO SYSTEM\telegrambot\` + `backend\app\bot\` |
| Staff Android app | `E:\CARGO SYSTEM\staff-app\` |
| Next.js web frontend | `E:\CARGO SYSTEM\web\` |
| Swing GUI | deferred (see risk note) |
| PostgreSQL / Redis / Docker | `E:\CARGO SYSTEM\docker-compose.yml` |
| Spring Boot / Maven / Gradle | — |
| Payment gateways (Payme/Click) | manual payment entry only |
| Notifications, CCTV, fleet, warehouse, reports | later milestones |

## Risks & notes

1. **Swing deferred = assignment gap** — the assignment text explicitly requires
   "a proper GUI … using Swing". Terminal-only was chosen deliberately; if points
   for Swing are needed later, `docs/07-screen-specs.md` screens translate
   directly into JFrame/JDialog layouts.
2. **JDK not on PATH** — resolve in Phase 0 (scripts use the full path, or add
   `C:\Users\user\.jdks\ms-21.0.11\bin` to PATH once).
3. **Spring flag** — if the professor explicitly requires Spring Boot, this plan
   must be reworked (forces Maven + an embedded DB). Confirm before Phase 1.
4. **Merge conflicts on `Main.java`** — menu registration is the only shared
   file; owned by Person 1, others append a single line per module.
5. **Every merge must compile** — run `build.bat` before pushing.
