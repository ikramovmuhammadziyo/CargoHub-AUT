# 07 — Screen Specs (terminal)

QA-derived spec: every terminal screen the console app must show, translated
from the **real CargoHub web UI** (`E:\CARGO SYSTEM\web\src\app\(dashboard)\…`).
This doubles as the screen inventory the assignment asks QA to provide, and as
the layout map if Swing is added later (each sketch → one `JPanel`).

Conventions:
- Every screen starts with `printHeader`, ends with `pause()` ("Press ENTER…").
- Tables via `TablePrinter` — columns aligned, `|` separators, ids left-aligned,
  money right-aligned, status column last-but-one.
- Errors print in place as `! message` — **never a stack trace**.
- Pagination: show 10 rows/page with `n) next  p) prev  b) back` when >10 rows.

---

## S-01 · Login (`LoginScreen`)

```
========================================
           CargoHub — Sign in
========================================
Email:    client@test.com
Password: ********

! Invalid email or password.     <- AuthException caught here

Email:    logist@cargohub.uz
Password: ********
> OK
```
Fields: email, password (masked). Placeholders echo reference UI
(`you@cargohub.uz`). Errors: unknown email / wrong password → identical
"Invalid email or password." (no user enumeration); blank → "Email and
password are required."; forced password change (mustChangePassword) →
interstitial form: new password + confirm (min 8 chars, must differ from old).

## S-02 · Main menu (role-based — polymorphism in action)

```
========================================
  CargoHub — LOGIST  (logist@cargohub.uz)
========================================
 1) Clients
 2) Shipments
 3) Dashboard
------------------------
 l) Log out    q) Quit
> _
```
- ADMIN adds: `4) Invoices & Payments`, dashboard shows all blocks.
- LOGIST: Clients, Shipments, Dashboard (no invoices).
- CLIENT: `1) My shipments  2) My invoices` (read-only).
Invalid key → `! Unknown option.`; `q` triggers save via `finally`.

## S-03 · Dashboard (`DashboardScreen`)

```
========================================
  Dashboard — 2026-10-06
========================================
 CLIENTS                    SHIPMENTS
  Total: 10                 in_transit: 4
  Active: 9                 at_customs: 2
  New this month: 3         booked: 3
                            delivered: 4
 FINANCE                    STUCK (> 4 days)
  Invoiced: 12 500.00       CH-0039 in_transit 6d
  Paid:        7 500.00
  Outstanding: 5 000.00     Avg invoice: n/a     <- ArithmeticException caught
  Overdue: 2

 RECENT ACTIVITY (last 10)
  CH-0042  in_transit   by logist   2026-10-06 14:03  "arrived at Tashkent"
  ...
----------------------------------------
Press ENTER to return...
```
Derived from real dashboard stat cards (total shipments, invoices overdue /
outstanding / total, clients this month). `Avg invoice: n/a` when 0 invoices
(try-catch #4 demo), otherwise `= invoiced / invoice count`.

## S-04 · Clients list (`ClientScreen`)

```
========================================
  Clients
========================================
Search: aziz            Filter: [A]ll/[a]ctive/[i]nactive
 [n] New client     [e] Edit     [d] Deactivate     [b] Back

 ID  | Client           | Contact        | Outstanding | Lang | Status | Since
-----+------------------+----------------+-------------+------+--------+----------
 CL1 | Aziz Karimov     | +998 90…       |      500.00 | ru   | active | 2026-09-01
 CL2 | Tashkent Trade…  | +998 71…       |    4 500.00 | uz   | active | 2026-09-12
> _
```
Columns = real UI (Client / Contact / Outstanding / Lang / Status / Since).
Empty states copied from reference: no data → `No clients yet — create your
first one with [n].`; no search hit → `No clients match "aziz".`

## S-05 · Client form (create/edit dialog equivalent)

```
New client
 Full name * : Aziz Karimov          <- "Full name is required."
 Company     : Tashkent Trade LLC
 Phone *     : +998 90 123 45 67     <- "Phone is required."
 Email       : client@example.com
 Language    : [uz|ru|en] -> ru
 Credit limit: 5000                  <- "5000 is not a number." (NumberFormatException)
 B2B/B2C     : [b2b|b2c] -> b2b
 [s] Save    [c] Cancel
```
Placeholders and both required-field errors come straight from the real
create/edit dialog (`clients/page.tsx`).

## S-06 · Shipments list (`ShipmentScreen`)

```
========================================
  Shipments
========================================
Search ref: CH-00    Status: [all|quote_requested|…|delivered]    Mode: [all|road|rail|air]
 [n] New shipment   [v] View detail   [b] Back   [c] Clear filters

 Reference | Client   | Route                  | Mode | Weight | Quoted  | Status     | Created
-----------+----------+------------------------+------+------+---------+------------+----------
 CH-0042   | Aziz K.  | Guangzhou -> Tashkent   | road |  12.5 | 1 200.0 | in_transit | 10-02
 CH-0043   | TT LLC   | Yiwu -> Samarkand       | rail | 40.0 | 3 400.0 | at_customs | 09-28
> _
```
Columns/filters/search = real shipments page (`Reference, Client, Route,
Mode, Weight, Quoted, Status, Created`; search by reference code; status +
mode filters; "Clear filters"). Empty states from reference: with filters →
`Try clearing the filters or search for a different reference code.`; none →
`Create your first shipment to start tracking cargo from China to Uzbekistan.`

## S-07 · Shipment form (create dialog equivalent)

```
New shipment
 Client  * : [ 1) Aziz Karimov   2) Tashkent Trade LLC ] -> 1
 Mode      : [road|rail|air] -> road
 Origin    : Guangzhou
 Destin. * : Tashkent
 Weight kg*: 12.500               <- "Weight must be greater than zero."
 Volume m3 : 0.05
 Decl.value: 500.00
 Quoted $  : 1200.00
 [s] Save   [c] Cancel

! Select a client first.          <- shown if client list empty / none picked
  No clients yet — add one under Clients first.   (hint, from reference)
```

## S-08 · Shipment detail + timeline

```
========================================
  CH-0042 — in_transit
========================================
 Client : Aziz Karimov (CL1)
 Route  : Guangzhou -> Tashkent   [road]
 Weight : 12.500 kg   Volume: 0.050 m3
 Quoted : 1 200.00 USD            Created: 2026-10-02 10:12

 STATUS ACTIONS
 [1] Advance to next state  [x] Cancel shipment  [b] Back

 TIMELINE
  quote_requested  10-02 10:12  by logist   "created"
  quote_confirmed  10-02 11:40  by logist   "price agreed"
  booked           10-03 09:05  by logist   -
  picked_up_china  10-05 16:22  by logist   "pickup done"
  in_transit       10-06 14:03  by logist   "arrived at Tashkent"
```
Legal next actions computed from the state machine; illegal attempt →
`! Illegal transition: booked -> delivered. (in_transit expected)`
(`InvalidTransitionException`). Timeline = `ShipmentStatusEvent` history from
the reference tracking module.

## S-09 · Invoices list (`InvoiceScreen`, ADMIN only)

```
========================================
  Invoices        Overdue: 2   Outstanding: 5 000.00
========================================
Status: [all|draft|issued|partially_paid|paid|overdue|cancelled]   Client: [all|CL1…]
 [n] New invoice   [r] Record payment   [i] Issue   [c] Cancel   [v] View   [b] Back

 Invoice    | Client   | Amount   | Status         | Due      | Issued
------------+----------+----------+----------------+----------+----------
 INV-2026-1 | Aziz K.  | 1 000.00 | partially_paid | 10-15    | 10-04
 INV-2026-2 | TT LLC   | 4 000.00 | overdue        | 09-30    | 09-20
```
Columns = real invoices page (`Invoice, Client, Amount, Status, Due,
Issued`); status + client filters; overdue counter + outstanding total sit at
the top (real page computes overdueCount the same way).

## S-10 · Invoice form + Record-payment form

```
New invoice
 Client  * : [ 1) Aziz Karimov  2) Tashkent Trade LLC ] -> 1
 Shipment  : [none | CH-0042] -> CH-0042       (optional link)
 Amount  * : 1000.00
 Currency  : [USD|UZS] -> USD
 Due date  : 2026-10-15
 Notes     : Internal memo
 [s] Save   [c] Cancel

Record payment — INV-2026-0001 (balance 1 000.00)
 Amount *   : 400.00              <- "> 0" and <= balance enforced
 Method     : [cash|bank_transfer|payme|click] -> cash
 Ref/receipt: TRX-88213           <- placeholder from reference: "Transaction reference, receipt number:"
 [s] Save    [c] Cancel
 ! Cannot record payment on a cancelled invoice.
```
After save: `Payment saved. Invoice -> partially_paid (balance 600.00).`

## S-11 · Client portal (CLIENT role)

```
========================================
  My shipments — Aziz Karimov
========================================
 Reference | Route                 | Status     | Updated
-----------+-----------------------+------------+----------
 CH-0042   | Guangzhou -> Tashkent  | in_transit | 10-06

========================================
  My invoices — outstanding 500.00
========================================
 Invoice    | Amount   | Status         | Due
------------+----------+----------------+----------
 INV-2026-1 | 1 000.00 | partially_paid | 10-15
```
Read-only: no `[n]`, no status actions — mirrors the real client portal
restriction (client sees own records only).

---

## Screen ↔ requirement trace

| Screen | Course hooks |
|---|---|
| S-01 | polymorphism ① (role dispatch), overriding ③ (`canManage`), `AuthException` |
| S-02 | polymorphism ③ (`AbstractScreen.render()`), packages (`cargohub.ui.screens`), cross-package call |
| S-03 | `ArithmeticException` try-catch, wrapper classes, Streams |
| S-04/S-05 | overriding ① (`Client.toString`), `ValidationException`, `NumberFormatException` |
| S-06/S-07/S-08 | overriding ② (`Shipment.toString`), `InvalidTransitionException`, state machine |
| S-09/S-10 | file handling (invoices/payments), `ValidationException` |
| S-11 | polymorphism ① (same screens, restricted data) |
