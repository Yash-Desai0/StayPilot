# Architecture and data design

One Spring Boot deployment serves the Angular build and same-origin REST endpoints. Use session cookies, Spring Security and CSRF protection. Separate the code by feature, with controllers validating requests, services owning transactions and repositories enforcing scoped lookups.

```mermaid
flowchart TD
  Desk[Angular desktop] --> Web[Spring Boot web and REST]
  Mobile[Angular mobile tasks] --> Web
  Web --> Auth[Session, role and hotel membership]
  Auth --> Stay[Reservations and stays]
  Auth --> Money[Payments and drawer]
  Auth --> Rooms[Housekeeping]
  Auth --> Compare[Handover and history]
  Stay --> DB[(PostgreSQL)]
  Money --> DB
  Rooms --> DB
  Compare --> DB
  Flyway[Flyway migrations] --> DB
```

## Logical ER diagram

```mermaid
erDiagram
  APP_USER ||--o{ MEMBERSHIP : holds
  HOTEL ||--o{ MEMBERSHIP : scopes
  HOTEL ||--o{ ROOM : contains
  HOTEL ||--o{ SHIFT : runs
  ROOM ||--o{ STAY : allocates
  STAY ||--o{ PAYMENT : receives
  SHIFT ||--o{ PAYMENT : records
  STAY ||--o| CLEANING_TASK : triggers
  SHIFT ||--o{ SNAPSHOT_ITEM : freezes
  SNAPSHOT_ITEM ||--o{ REVIEW : receives
  HOTEL ||--o{ EVENT : records
  APP_USER ||--o{ EVENT : performs
```

## Database decisions

Use UUID primary keys and hotel_id on every property record. Include hotel_id in foreign keys between scoped records. Use timestamptz for events, DATE for stay dates, Asia/Kolkata for display, BIGINT for paise and version columns for edits.

| Entity | Essential fields and constraints |
|---|---|
| app_user, membership | Unique login, password hash, active flag. Unique user and hotel pair with role |
| hotel, room | Hotel name, zone. Unique room number within hotel, capacity, nightly rate, readiness |
| stay | Room, guest display name, guests, arrival, departure, arrival time, captured rate, state. No separate guest directory |
| payment | Stay, shift, method, amount, reference, request key, request fingerprint. Unique hotel and request key |
| shift | Opened and closed timestamps, opening, expected and counted cash, revision, closing actor. Unique open shift per hotel |
| cleaning_task | Unique departing stay, opened time, completion event. Derive room from stay |
| snapshot_item | Shift, kind, stay or cleaning task reference where relevant, original amount or status, captured timestamp. Drawer item refers to its shift |
| review | Snapshot item, actor, acknowledgement or recount, reason, count, timestamp. Append only |
| event | Actor, resource type and ID, action, recorded time, shift, minimal change summary. Append only. Exclude guest names |

**Concurrency.** Use a PostgreSQL exclusion constraint with btree_gist on room UUID and half-open date ranges for active stays. Also enforce one checked-in stay per room. Lock hotel first for shift-sensitive mutations, then room or stay in consistent order. Serialize payment, checkout and close. Assign event times after locking. Use shift ID for membership and a monotonic event sequence to break timestamp ties. Replay matching payment retries before rechecking mutable state.

**Example.** 320000 − 200000 = 120000 paise due at close. Counted 195000 − expected 200000 = −5000 paise. A later 120000 UPI receipt changes due to zero. It cannot change cash. Use the original stay ID if another guest later occupies the same room.
