# StayPilot
**Multi-hotel operations · Smart shift handover and operational reconciliation**

When a guest pays after a shift closes, the next receptionist should see the original balance, the new payment and the remaining action. The cash drawer still needs its own reconciliation.

**Stage 3 · SP-02 foundation.** The current application serves a connection check. The shift screens below are design proposals. Authentication and hotel workflows are scheduled for later stories.

## Run on Windows

Start Docker Desktop with Linux containers. Use Java 21 and Node 24 with npm. The local workshop checkout also supports an ignored Node 24 installation in .tools. Maven is supplied by the wrapper. First use needs internet access.

From the StayPilot directory in PowerShell run:

```powershell
.\scripts\run.ps1
```

If a previous attempt left the terminal in frontend or backend, return to the StayPilot root first. Run `.\scripts\test-launcher.ps1` for a quick Node and npm check without starting Docker. The launcher calls the local npm CLI directly when available.

Open [StayPilot](http://127.0.0.1:8080) after startup. Expect **System connected**. Press Ctrl+C to stop Java. From the project root run `docker compose stop db` to pause PostgreSQL. Keep the generated .env alongside the local database volume. Do not commit or share it.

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

[Build evidence](docs/03-build/SP-02.md) · [Codex evidence pack](docs/evidence/README.md)

[01 Understand](docs/01-understand/README.md) · [02 Plan](docs/02-plan/README.md) · [Contributor instructions](AGENTS.md)

![Desk and mobile workflows](docs/02-plan/screens.svg)

The competition release will use synthetic records, two hotels and a Docker Compose setup. No external integrations are required.
