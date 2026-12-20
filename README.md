# StayPilot
**Multi-hotel operations · Smart shift handover and operational reconciliation**

When a guest pays after a shift closes, the next receptionist should see the original balance, the new payment and the remaining action. The cash drawer still needs its own reconciliation.

**Stage 3 · SP-04 in review.** The demo supports staff access, room availability, booking, cancellation and check-in. Shift comparison and cleaning actions are future stories.

## Project layout

Open [frontend](frontend/) and [backend](backend/) independently in IntelliJ. Each is a separate Git repository. This workspace owns the plan, evidence, database orchestration and integrated build. Its Git submodules pin a compatible pair of commits. See [the branch workflow](docs/02-plan/branches.md) before changing branches.

## Run on Windows

Start Docker Desktop with Linux containers. Use Java 21 and Node 24 with npm. The local workshop checkout also supports an ignored Node 24 installation in .tools. Maven is supplied by the wrapper. First use needs internet access.

From the StayPilot directory in PowerShell run:

```powershell
.\scripts\run.ps1
```

If a previous attempt left the terminal in frontend or backend, return to the StayPilot root first. Run `.\scripts\test-launcher.ps1` for a quick Node and npm check without starting Docker. The launcher calls the local npm CLI directly when available.

Open [StayPilot](http://127.0.0.1:8080) after startup. Use lowercase usernames and the matching generated value after the equals sign in private-evidence/demo.env. This ignored file contains local demo passwords. Do not share it or include it in evidence exports. Sign out between roles.

| Login | Demo view |
|---|---|
| owner | Ahmedabad Central and Surat Riverside. Compare room 204 in each hotel. |
| ketan or mohan | Ahmedabad reception only |
| nisha | Ahmedabad housekeeping only. Task assignment is planned for SP-07. |

The launcher uses the demo profile and a dedicated staypilot_demo schema. Use only with the project's local database. Demo hashes are renewed from the file on each demo startup. Stop Java with Ctrl+C before rebuilding on Windows. From the project root run `docker compose stop db` to pause PostgreSQL. Keep the generated .env alongside the local volume. Never commit it.

## Repeat the checks

From the root with Node 24 on PATH and a local .env created by the launcher, run each command after the previous one succeeds.

```powershell
docker compose up -d --wait db
$env:STAYPILOT_DB_PASSWORD = (Get-Content .env | Select-String '^STAYPILOT_DB_PASSWORD=').Line.Split('=',2)[1]
Set-Location frontend
npm.cmd ci
npm.cmd test -- --watch=false
npm.cmd run build
Set-Location ../backend
.\mvnw.cmd -B -ntp clean verify
Set-Location ..
node scripts/smoke.mjs
```

Use a dedicated local database. The default is PostgreSQL 16 on loopback port 55432. Flyway applies migrations on startup. The smoke script launches the packaged server on a temporary port, checks the page, script and API, then stops it. Build Angular before Maven so the JAR includes the UI.

For browser checks use Chrome on Windows or install Playwright Chromium on Linux. After the build with the database variable still set, run `npx playwright test` from frontend. The test server uses port 18083 and the staypilot_e2e schema. Use only a local or disposable database.

[Foundation](docs/03-build/SP-02.md) · [Access and learning guide](docs/03-build/SP-03.md) · [Codex evidence pack](docs/evidence/README.md)

[01 Understand](docs/01-understand/README.md) · [02 Plan](docs/02-plan/README.md) · [Contributor instructions](AGENTS.md)

![Desk and mobile workflows](docs/02-plan/screens.svg)

The competition release will use synthetic records, two hotels and a Docker Compose setup. No external integrations are required.
