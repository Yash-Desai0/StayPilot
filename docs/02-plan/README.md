# Stage 2 · Plan
19 December 2026 · Solo build · Target submission 10 January 2027

**Approved** — StayPilot, Smart Shift Handover and Operational Reconciliation, and the [technology stack](../01-understand/decisions.md). The following operational rules are design assumptions for the demo. Staff feedback remains pending.

| Step | Planning artifact | Decision |
|---|---|---|
| 1 | [Requirements and permissions](requirements.md) | Who can do what and when |
| 2 | [Desktop and mobile wireframes](screens.svg) | What the incoming shift sees |
| 3 | [Architecture and database model](design.md) | Where each rule is enforced |
| 4 | [REST contracts](api.md) | Requests, responses and conflicts |
| 5 | [User stories and test plan](tests.md) | How to prove the workflow |
| 6 | [Milestones and issue backlog](delivery.md) | Build order and release gates |
| 7 | [Evidence record](evidence.md) | Decisions and checks to retain |

## Demo in three minutes

1. **0–45 seconds.** Start from a seeded room 204 stay. Record ₹2,000 cash against ₹3,200. Close with ₹1,950 counted and no opening cash.
2. **45–90 seconds.** Record ₹1,200 UPI in the new shift. Compare closing and live balances. Ask which amount still needs investigation.
3. **90–135 seconds.** Check out. Attempt the next check-in while the room is dirty. Mark it ready on a phone, then retry.
4. **135–180 seconds.** Show the cleaning event and the unresolved ₹50 shortage. Switch to the second property and show that its room 204 never changed.

Use a fixture with a one-night stay ending today and the next arrival due in 30 minutes. Keep the demo clock configurable in tests only.
