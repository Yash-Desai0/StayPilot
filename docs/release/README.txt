StayPilot | Windows release candidate 2
Smart shift handover for two hotels

Requirements
Windows, PowerShell 7, Java 21 on PATH and Docker Desktop with Linux
containers and Docker Compose v2. Start Docker Desktop first. The first
database start needs internet access unless postgres:16-alpine is cached.
Keep port 18090 available. Docker selects the database port on loopback.
Node and Maven are not required.

Launch
1. Extract the entire ZIP into a new writable folder.
2. Open PowerShell 7 in that folder. Review the scripts before running them.
3. Run .\Start-StayPilot.ps1
4. When startup completes, open http://127.0.0.1:18090
5. Sign in as owner with the DEMO_OWNER value from private-evidence/demo.env.
   Use the text after the equals sign. Other logins are ketan and mohan at
   reception and nisha for housekeeping. Use a separate browser profile
   to keep a second session open.

Walkthrough
In Ahmedabad, choose a ready room for today, reserve it and check in.
Pay part of the bill in cash. Close the shift with INR 50 below the expected
cash. Pay the remaining bill by UPI with a unique simulated reference.
The guest balance clears while the cash discrepancy stays open. Check out,
mark the room ready as nisha, then refresh the owner view and inspect the log.
Switch to Surat and check that its records are separate.

Stop and check
Stop Java with Ctrl+C. Run .\Start-StayPilot.ps1 -Stop to pause PostgreSQL.
The database volume persists. Keep .env and private-evidence/demo.env private
and in place. Do not share the extracted folder after running the app.
For a self-check with Java stopped, run .\Start-StayPilot.ps1 -Check.
It checks startup, the page and owner sign-in, then closes Java. Use -Stop
afterwards. If startup fails, check java -version, docker compose version
and port 18090. Use synthetic data only. No payment is transferred.

Components
Frontend be75b7f and backend 53ac565. Angular license notices accompany the
JAR. Java dependency notices are retained in the packaged libraries.
