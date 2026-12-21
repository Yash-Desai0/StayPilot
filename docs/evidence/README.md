# StayPilot · Codex evidence pack

### SP-04 · Build and repository separation

The reservation desk covers hotel-scoped availability, room rates, booking conflicts, cancellation and check-in. The first concurrency scenario failed before the API existed. A later test reproduced fractional guest counts being accepted. Strict integer deserialization corrected that case. Before separation, local verification passed 10 Java tests, 4 Angular tests and 8 Playwright journeys. The additional visible Chrome replay repeated one of those journeys.

The requested [repository workflow](../02-plan/branches.md) separates Angular and Spring Boot. Git tree comparisons matched all original file modes and object IDs at SP-02, SP-03 and SP-04. A fresh local checkout restored backend a3b5971 and frontend 17b4d62 using local URL overrides. Original workspace history remains reachable through archive/pre-split-SP-04. Component commit messages identify the source commits. No hosted run is claimed.

Working index for the one-file submission. This is an evolving record. Keep original conversations and unredacted captures separately. Remove local paths, account details, credentials and personal data before export. Check final size against the 10 MB limit.

| Stage | Evidence | State |
|---|---|---|
| Understand | [Research and decisions](../01-understand/evidence.md) | Desk research. Staff validation pending |
| Plan | [Architecture and scope](../02-plan/evidence.md) | Planning baseline c3728ba. Timed walkthrough pending |
| Build | [Foundation](../03-build/SP-02.md), [access](../03-build/SP-03.md), [payments](../../frontend/docs/SP-05-payments.md), [handover](../../frontend/docs/SP-06-handover.md), [turnover](../../frontend/docs/SP-07-room-turnover.md) | Integrated with reservations |
| Test | [Acceptance plan](../02-plan/tests.md) and [SP-08](SP-08.md) | Local coverage of H01–H08 |
| Review | [Defects and retests](SP-08.md) | Pagination and notification fixes |
| Document | [Developer instructions](../../README.md) | Checkout, setup, roles and demo |
| Ship | [Source rehearsal](SP-09.md) and [Windows RC2](SP-10.md) | [Release and installation notes](https://github.com/Yash-Desai0/StayPilot/releases/tag/v0.1.0-rc.2) |
| Automate | [Integration workflow](../../.github/workflows/foundation.yml) | [Hosted runs](https://github.com/Yash-Desai0/StayPilot/actions/workflows/foundation.yml) |

## Session register

### 19 December 2026 · SP-03

> ok during you changes i wanted to learn how can you do things that is usefull at career as well so ok now it is working go ahead with SP-03 authentication and hotel permissions step by step and maintain the codex evidence pack as well

Codex used Git, Java and Angular editing, a failing integration test, Flyway, local shell diagnostics, Playwright and screenshot review. [Implementation log and learning guide](../03-build/SP-03.md) records decisions, commit references, failures and reruns. The register is a summary. Full transcript, model, reasoning setting and token count were not captured here.

19 December 2026 · SP-02 · Build

> ok now go ahead with stage 3 build step by step starting with SP-02 project foundation and maintain the codex evidence pack as well

Codex used workspace inspection, Git, patch editing, dependency installation, shell execution and test diagnosis. The linked record summarizes the response. Full transcript and UI metadata have not been imported. Exact model, reasoning effort and token count were unavailable for this entry.

For each new issue add actual timestamps, goal, user prompt, response reference, tool choices, visible model settings and rationale, verification results, commit references and unresolved limitations. Retain failures as well as passing reruns.

[SP-08 · Integrated review, failures, repairs and test results](SP-08.md)
