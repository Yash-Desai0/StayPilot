# Issue backlog and delivery plan

19 December through 10 January inclusive offers 15 weekdays and eight weekend days. At the stated pace this gives 39–62 hours before subtracting time already spent today. The first allocation includes this planning session. Target 39 hours. Reforecast after each milestone.

| Issue | Dates | Hours | Depends on | Exit check |
|---|---|---:|---|---|
| SP-01 | Dec 19–20 | 2 | Stage 1 | Review the plan and record a timed paper walkthrough |
| SP-02 | Dec 19–20 | 4 | 01 | Initialize standalone Git history, scaffold backend and frontend, migrate PostgreSQL, run first CI smoke test |
| SP-03 | Dec 21–23 | 3 | 02 | Seed two hotels and roles. Verify login, hotel switching and H02 |
| SP-04 | Dec 24–26 | 5 | 03 | Create and cancel reservations. Check in safely. Pass H01 |
| SP-05 | Dec 27 | 3 | 04 | Record payments with retry handling. Pass H03 |
| SP-06 | Dec 28–Jan 2 | 7 | 05 | Close, compare, acknowledge and recount. Pass H04, H05 and H07 |
| SP-07 | Jan 2–3 | 4 | 04, 05 | Checkout, mobile tasks and readiness. Pass H06 and H08 |
| SP-08 | Jan 4–6 | 3 | 06, 07 | Full demo, review changes and retest defects |
| SP-09 | Jan 7–9 | 5 | 08 | Complete CI, document Compose startup, rehearse clean release, verify evidence links |
| SP-10 | Jan 10 | 3 | 09 | Review public files, verify release access, finalize evidence and submit |

Dates are targets. These are local planning IDs. No remote issues exist from this step.

## Repository layout after scaffolding

```text
StayPilot/
  AGENTS.md
  README.md
  backend/src/main/java/.../  auth, hotels, stays, payments, shifts, housekeeping
  backend/src/main/resources/db/migration/
  backend/src/test/
  frontend/src/app/          desk, handover, housekeeping, shared
  e2e/
  docs/                      stage records and release guide
  .github/workflows/
  compose.yaml
```

Create the repository at StayPilot only. Preserve the planning baseline before scaffolding. Use focused commits with issue IDs. Pull requests should link decisions, tests and review fixes. Keep raw evidence outside the repository.

## Risks and release gates

- Test Docker and Node compatibility first. If Docker is unavailable locally, verify PostgreSQL and the container release on a clean CI runner.
- If behind schedule, drop new dashboards, exports and customization. Keep property switching, immutability, privacy and the full demo.
- Run backend and frontend checks from the first build, then add browser smoke checks. Capture successful and failed runs accurately.
- During review check authorization, money, time boundaries, concurrency and mobile privacy. Record fixes or remaining limitations.
- Before submission confirm a public source repository including tests and AGENTS.md, a runnable release with setup and synthetic data, and one redacted evidence file under 10 MB. Verify public links independently. The [organizer](https://www.geeksforgeeks.org/build-with-codex-access-code) specifies one month from attendance. Target 10 January ahead of the inferred 14 January deadline.
