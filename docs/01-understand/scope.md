# The handover demonstration

Two seeded hotels share room number 204. An owner can switch hotels. A receptionist works at one property. Housekeeping sees room tasks on a phone without guest names or payment details. The owner covers manager review in the minimum version.

## Three-minute walkthrough

1. At Hotel A create a one-night stay for ₹3,200, check in and record ₹2,000 cash. Freeze the shift summary with ₹1,200 due. Count ₹1,950 against zero opening cash.
2. The next receptionist records ₹1,200 UPI. Compare the snapshot and current state. Show the payment reference and zero due. The separate ₹50 cash shortage remains open.
3. Check out the guest. A new arrival is due in 30 minutes. The dirty room blocks check-in. Housekeeping marks it ready on mobile. The incoming desk sees who cleared the issue and when.
4. Switch to Hotel B. Room 204 there is unchanged. Show the history at Hotel A and rerun the same example using a resettable demo dataset.

## Acceptance checks

| ID | Condition | Required outcome |
|---|---|---|
| H01 | Another booking overlaps an active stay in the same room | Reject even if submitted concurrently. Allow an adjacent stay on the departure date. |
| H02 | Two hotels use the same room number | Allow both. Enforce assigned hotel access on the server for reads and writes. |
| H03 | Payment submitted twice with the same request ID | Record once. Reject negative amounts and overpayments. |
| H04 | Payment arrives after handover | Preserve previous balance and link the new payment to the cleared issue. |
| H05 | UPI payment settles a guest bill | Leave expected cash unchanged. Acknowledgement alone cannot clear a shortage. |
| H06 | Arrival due within 60 minutes and room dirty | Flag it, block check-in and clear readiness alert after cleaning. |
| H07 | Shift crosses midnight | Count events once using start inclusive and end exclusive. Use Asia/Kolkata for display. |
| H08 | Housekeeping opens tasks at 360 px width | No horizontal scrolling or financial details. Update readiness in two taps or fewer. |

Use integer paise. Guest due equals accommodation charges less recorded payments. Expected drawer equals opening cash plus cash receipts in this simplified demo. Variance equals counted cash less expected drawer. No cash payouts, refunds, taxes or discounts in this version. Preserve the initial count and any authorized recount with a reason.

## Scope boundaries

Include seeded accounts, a room list, reservations and cancellation before check-in, manual payments, checkout, a mobile cleaning queue and handover history. Defer staff administration, custom reports, native apps, external integrations, hostel workflows and automated messaging. If time runs short, use preconfigured rooms and a fixed nightly rate. Preserve the end-to-end demonstration.
