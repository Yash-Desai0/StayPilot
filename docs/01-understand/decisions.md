# Confirmed technology stack

Use one Spring Boot application with a responsive Angular interface. Package the compiled frontend with the backend for a single origin. PostgreSQL stores the hotel, stay, payment and shift records. A runnable Docker Compose release is the zero-hosting-cost delivery target. Verify it from a clean checkout before submission.

| Layer | Selection | Reason |
|---|---|---|
| Server | Java 21, Spring Boot 4.0.x, Maven wrapper, Spring MVC | Existing JDK and Maven. One deployable service. |
| Access | Spring Security sessions, CSRF protection, property membership checks | Shared origin and explicit hotel scope. |
| Persistence | PostgreSQL, Flyway, Spring Data JPA | Transactions, reproducible schema and enforced booking constraints. |
| Interface | Angular 21, TypeScript, Angular Material, Node 24 for builds | Responsive forms, reusable controls and locally pinned CLI. |
| Verification | JUnit, Mockito, Spring integration tests with PostgreSQL via Testcontainers, Vitest, Playwright, GitHub Actions | Test money, overlapping dates, permissions and the full handover. |

Local inspection found Java 21, Maven 3.9.16, Node 20.16.0, global Angular CLI 18.1.4 and Docker CLI. Docker engine readiness is unverified. [Angular compatibility](https://angular.dev/reference/versions) excludes that Node version for Angular 21. Use a project-specific runtime or container. [Spring Boot requirements](https://docs.spring.io/spring-boot/4.0/system-requirements.html) support Java 21. Check patch versions when scaffolding.

Use REST endpoints documented with OpenAPI and Swagger UI, Hibernate for persistence, and SCSS with CSS Grid and Flexbox for responsive layouts. IntelliJ IDEA and Codex are the development tools.

## Minimum schedule

17 December through 10 January inclusive gives 17 weekdays and eight weekend days, or 41–66 hours at the stated pace. Plan against 41.

| Dates | Hours | Outcome |
|---|---:|---|
| Dec 17–20 | 8 | Understand and plan. Validate assumptions, sketch screens, define schema, prepare AGENTS.md and repository. |
| Dec 21–27 | 11 | Build login, hotel scoping, rooms and reservation checks. |
| Dec 28–Jan 3 | 11 | Build payments, snapshot comparison, checkout and mobile cleaning. |
| Jan 4–10 | 11 | Complete integration tests, review and fixes, documentation, clean release rehearsal, evidence and submission. |

Start tests with each feature and CI with the first runnable commit. Save evidence each session. If ahead, add a manager view and printable summary after acceptance checks pass.
