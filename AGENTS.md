# StayPilot contributor instructions

Follow [the branch workflow](docs/02-plan/branches.md). Use separate frontend and backend Git roots. Branch each ticket from develop in affected repositories only. Never commit ticket work directly to main or develop. Record reviewed component pins in the workspace. Keep a single integrated release available.

Work inside StayPilot only. Read [the plan](docs/02-plan/README.md) and the relevant story before changing code. Use Java 21, Spring Boot, Maven wrapper, Angular 21, PostgreSQL and Flyway. Keep one deployable application. Use the project Node 24 runtime for Angular.

- Start a change with a story ID, expected behavior and one repeatable check. Preserve H01–H08. For a bug, reproduce it and add a failing test before fixing it.
- Derive user identity from the session. Enforce role and hotel membership on every operation. Return only necessary fields. Use synthetic fixtures and keep secrets, raw transcripts and local exports outside version control.
- Use integer paise, hotel-local stay dates and server timestamps. Record changes and their audit events in one transaction. Never edit a closed handover.
- Keep applied migrations immutable. Test concurrent writes against PostgreSQL. Never reset a shared database. Limit seed/reset commands to isolated demo or test profiles.
- Planned checks after scaffolding are Maven wrapper verify in backend, npm ci and npm test -- --watch=false in frontend, then Playwright for affected journeys. Document the exact working commands when added.
- Review the diff for unexpected files, access scope and mobile privacy. Report checks run, failures and omissions. Update acceptance links and the evidence log. Never infer model settings, token usage or test outcomes.
- Keep commits small and meaningful. Do not publish a release, push externally or change repository visibility without authorization.
