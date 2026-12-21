# Stories and test plan

See the [SP-08 verification record](../evidence/SP-08.md) for actual coverage and limitations. Each row connects to [Stage 1](../01-understand/scope.md). Use Hotel A and B, both with room 204, one owner assigned to both, two desk users and a cleaner assigned to A.

| ID | Story | Acceptance test | Primary tool |
|---|---|---|---|
| H01 | Desk reserves an available room | Race two overlapping requests. Exactly one succeeds. Adjacent dates and cancelled slots are reusable. Reject zero nights and excess guests | Testcontainers |
| H02 | Owner compares hotels while staff stay scoped | A-only user cannot read or change B. Owner switching to B sees its own 204. Reject stale A responses | Spring MVC and Playwright |
| H03 | Desk can retry safely | Send identical payment twice, including simultaneous retries. One receipt. Reject changed payload, zero, negative and one paise above due. Accept exact due | JUnit and PostgreSQL |
| H04 | Incoming desk knows what changed | Close at ₹1,200 due, settle via UPI, refresh. Original still ₹1,200. Live zero links to receipt. Reusing room 204 leaves historical item intact | Playwright |
| H05 | Owner distinguishes a shortage from guest debt | Count ₹1,950 against ₹2,000. UPI and acknowledgement leave −₹50. Reject unauthorized recount. Matching owner recount preserves original | JUnit and integration |
| H06 | Desk requires a ready room | Check 61, 60 and 0 minutes to arrival. Dirty blocks check-in even outside alert window. Ready clears alert. Duplicate checkout creates no second task | Integration |
| H07 | Desk closes a shift across midnight | Inject a fixed clock. Test before, at and after cutoff. Concurrent close and payment count once. Reject stale close and double close | PostgreSQL |
| H08 | Cleaner can mark ready from mobile | At 360 × 800 verify two taps or fewer, no overflow, no guest or payment fields in response, accessible labels and retry on failure | Playwright and manual |

## Verification sequence

1. Use JUnit for money and state rules, Mockito only for isolated dependencies. Use Vitest for comparison rendering and field errors.
2. Run Flyway on empty PostgreSQL in Testcontainers. Verify rollback leaves no orphan payment, task or audit event.
3. Run the three-minute demo in separate browser contexts. Test keyboard operation, session expiry and refresh failure. Confirm an offline submission never shows false success.
4. For every defect, record steps, expected and observed behavior, failing test, repair commit and passing rerun. Review changes independently of the original prompt.
5. Release when H01–H08 pass, no known blocking data or access issue remains, and a fresh checkout passes the documented setup. Save test counts and actual timings.
