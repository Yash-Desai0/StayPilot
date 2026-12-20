# StayPilot repository workflow

| Repository | Responsibility |
| --- | --- |
| staypilot-web | Angular, unit tests and browser journeys |
| staypilot-api | Spring Boot, Flyway migrations and PostgreSQL tests |
| StayPilot | Component versions, Docker Compose, integrated CI, scripts and lifecycle evidence |

The checkout keeps the component directories named frontend and backend so existing scripts continue to work. Each directory has its own Git history. The backend can build without a frontend distribution. The integrated build bundles Angular when its distribution is present. Browser journeys require the combined build.

## Branch rules

1. Start from a clean, current develop in each affected repository. Use one branch per ticket. Examples include `feature/SP-05-housekeeping`, `bugfix/SP-XX-room-conflict` and `enhancement/SP-XX-room-filter`. Replace XX with the assigned number.
2. Commit work and tests inside each component. Review changes against develop. Record the tested pair on a workspace ticket branch using `git add frontend backend` from the workspace, staging only changed pins.
3. Merge reviewed component branches into develop first. Update the workspace pins to those merged commits, rerun integration checks and merge the workspace ticket into develop. Keep unfinished tickets isolated.
4. Promote tested develop revisions to main at release time. Publish component commits before publishing the workspace that references them. Never force-push shared history.

Switching the workspace branch alone does not switch either component branch. Check `git status -sb` in each root before changing branches. On a clean checkout, `git submodule update --init` restores pinned versions in detached HEAD mode. Switch to the intended component branch before editing.

## Local and hosted setup

The initial workspace uses local component URLs in untracked Git configuration. The relative URLs in .gitmodules assume sibling repositories named staypilot-web and staypilot-api under the same Git host and owner. Once published, clone the workspace using `git clone --recurse-submodules <workspace-url>`. Private hosted CI needs read access to both components. Set develop as the default review target and protect main and develop when hosting is configured.
