# StayPilot
**Multi-hotel operations · Smart shift handover and operational reconciliation**

When a guest pays after a shift closes, the next receptionist should see the original balance, the new payment and the remaining action. The cash drawer still needs its own reconciliation.

**Windows release candidate 2.** The synthetic demo covers reservations, payments, shift handover, checkout, cleaning and an activity log. It records cash and UPI payments without transferring money.

## Run the packaged demo

Use the [RC2 release page](https://github.com/Yash-Desai0/StayPilot/releases/tag/v0.1.0-rc.2) to download the named Windows ZIP. GitHub's automatic source archives omit the packaged JAR and the two component checkouts.

With Java 21, PowerShell 7 and Docker Desktop running Linux containers, extract the complete `StayPilot-Windows-RC2.zip`. Open PowerShell in the extracted folder, run `.\Start-StayPilot.ps1` and open [the packaged application](http://127.0.0.1:18090). See [the release instructions](docs/release/README.txt) for account setup, the handover walkthrough and shutdown. The source checkout below uses different ports.

To build a new candidate from verified source, run the full verification below and then `.\scripts\package.ps1` in that same checkout. The package script expects the compiled Angular license file and the integrated Maven JAR. It writes a new archive under the ignored `private-evidence/release` directory and refuses to overwrite an existing archive. Keep locally generated passwords and data out of releases.

## Get the complete source

Clone the coordination repository and both components together.

```sh
git clone --recurse-submodules https://github.com/Yash-Desai0/StayPilot.git
```

For an existing clone, run `git submodule update --init --recursive`. The workspace pins the [Angular frontend](https://github.com/Yash-Desai0/staypilot-web) and [Spring Boot backend](https://github.com/Yash-Desai0/staypilot-api) to the tested revisions.

## Project layout

Open [frontend](frontend/) in WebStorm and [backend](backend/) in IntelliJ. The workspace pins compatible commits and owns the integrated build. Angular 21 is served by one Spring Boot JAR. Docker Compose runs PostgreSQL 16 only. See [the branch workflow](docs/02-plan/branches.md) before changing branches.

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
| nisha | Ahmedabad cleaning queue and room readiness confirmation |

The launcher uses the demo profile and a dedicated staypilot_demo schema. Use only with the project's local database. Demo hashes are renewed from the file on each demo startup. Stop Java with Ctrl+C before rebuilding on Windows. From the project root run `docker compose stop db` to pause PostgreSQL. Keep the generated .env alongside the local volume. Never commit it.

## Repeat the checks

Run the following in a separate checkout with Chrome installed. The verification mode reinstalls frontend dependencies, runs Angular and Java tests, starts the packaged demo on a temporary port, checks database readiness and runs the browser suite. Keep port 18083 free. Choose an unused database port and a unique Compose project for each concurrent checkout.

```powershell
$env:COMPOSE_PROJECT_NAME = 'staypilot-check'
try {
    .\scripts\run.ps1 -VerifyOnly -DbPort 55439
    node scripts/check-links.mjs
    if ($LASTEXITCODE) { throw 'Documentation links failed' }
} finally {
    docker compose stop db
    Remove-Item Env:COMPOSE_PROJECT_NAME
}
```

The database volume persists after stopping. Playwright uses a new schema per run. Keep the checkout's ignored credentials for future starts. If startup fails, check Docker Desktop, available ports, the Java version and Node 24. After changing the lockfile, rerun verification to refresh dependencies.

## Rehearse the handover

Use the owner account to reserve a ready room for today and check in. Record a partial cash payment, then close the shift with ₹50 less than the expected drawer. Pay the remaining guest balance by UPI with a synthetic reference. Compare the original handover with the live amount. The cash shortage should remain. Check out, open the cleaning queue as Nisha in a separate browser session and mark the room ready. Refresh the owner's view to see the change and inspect the activity log.

## Continuous integration

The [integration workflow](.github/workflows/foundation.yml) runs on pushes, pull requests and manual dispatch. View [GitHub Actions runs](https://github.com/Yash-Desai0/StayPilot/actions/workflows/foundation.yml) for the result of each revision. Publish component commits before pushing a workspace pin. Private sibling repositories require a read-only secret named `STAYPILOT_READ_TOKEN` with contents access to all three repositories. Fork pull requests cannot use this secret.

[Foundation](docs/03-build/SP-02.md) · [Access and learning guide](docs/03-build/SP-03.md) · [Codex evidence pack](docs/evidence/README.md)

[01 Understand](docs/01-understand/README.md) · [02 Plan](docs/02-plan/README.md) · [Contributor instructions](AGENTS.md)

![Desk and mobile workflows](docs/02-plan/screens.svg)

The [source rehearsal](docs/evidence/SP-09.md) and [release checks](docs/evidence/SP-10.md) cover the clean checkout, packaged demo and publication status.
