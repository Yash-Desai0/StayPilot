# Requirements and permissions

**Goal.** An incoming receptionist should identify a settled guest balance, an open cash shortage and an unready room within 60 seconds without opening three separate reports. Validate the target with a timed walkthrough. No user study has been completed.

## Access matrix

| Action | Owner | Receptionist | Housekeeping |
|---|---|---|---|
| Switch hotels | Assigned hotels | One assigned hotel | One assigned hotel |
| View rooms and guest stays | Yes | Yes | Room task only |
| Create or cancel reservations, check in or out | Yes | Yes | No |
| Record payments, count cash and hand over | Yes | Yes | No |
| Compare handover and acknowledge items | Yes | Yes | No |
| Submit a reasoned recount | Yes | No | No |
| View change history | Assigned hotels | Assigned desk events | Own task confirmation only |
| Mark room ready | Yes | No | Yes |

Use seeded roles. The owner covers manager duties. After switching properties, clear previous hotel data and ignore late responses from the previous selection.

## Core rules

- **R1 Reservations.** Select a hotel room, synthetic guest display name (1–80 trimmed characters), party size from 1 to room capacity, arrival and departure dates, and expected arrival time. Require departure after arrival. Use the room rate captured at booking. Reject overlaps for confirmed or occupied stays. Cancel only confirmed reservations, keeping the record and releasing availability.
- **R2 Operations.** Confirmed → checked in → checked out. Check in on the arrival date only if ready and unoccupied. A date-adjacent booking can exist even if the previous guest has yet to leave. Checkout requires zero due and creates one dirty-room task atomically. Alert on an unready room from 60 minutes before the next arrival until ready or cancelled.
- **R3 Billing.** Charge booked nights × captured nightly rate. Record cash or UPI on checked-in stays only. UPI requires a reference. Accept positive whole paise up to remaining due. Reject arithmetic overflow. No adjustments, refunds or external transfers. Represent all amounts in INR.
- **R4 Shift close.** One open shift per hotel. Atomically freeze unpaid stays, open room tasks and drawer totals, then create the next shift. Carry the counted amount as opening cash, assuming no drop or withdrawal. A closed snapshot never changes. Prevent stale close submissions by checking the expected shift and receipt revision.
- **R5 Resolution.** Compare frozen items by stay or task ID with current records. Show newly raised items separately. Acknowledgement records actor and time only. Link resolution to the final payment or cleaning event. Only a matching owner recount with a reason clears a shortage in this demo. Preserve the original count and flag any carry-forward adjustment for review. Never rewrite opening balances automatically.
- **R6 Refresh.** Refresh after writes and on explicit refresh. Show last successful refresh time and a visible stale warning on failure. Disable repeat submissions while pending. Retry uncertain payments with the same request key.

## Quality targets

At 360 px, room tasks work without horizontal scrolling and take at most two taps to complete. At desktop width the comparison shows both amounts together. Ensure keyboard focus, text labels for status, field-level errors and readable currency. Restrict housekeeping response bodies as well as screens. A fresh release must run using documented commands and synthetic data without paid services.

Defer staff administration, custom exports, native apps, hostel workflows and external integrations. Validate cash carry-forward, cancellation policy and the 60-minute threshold with hotel staff before expanding scope.
