# REST contract draft

Base /api/v1. JSON except form-encoded login. Use UUID identifiers, ISO dates, offset timestamps and integer paise. Session cookies and CSRF tokens apply to browser writes. Obtain the token with GET /csrf before writes and send X-CSRF-TOKEN. GET /me returns the user's name, assigned hotels with roles, and selected hotel ID or null. POST /session accepts form fields login and password and returns 200 or 401. DELETE /session returns 204.

SP-03 adds POST /hotels/{id}/select for a session preference and GET /hotels/{id}/directory for room IDs, numbers and labels. The latter requires owner or receptionist permission at that hotel. Reservation, payment, handover, checkout, housekeeping and activity routes are implemented.

All paths below follow /hotels/{hotelId}. Owner and receptionist have desk access. Housekeeping has task access only. Validate every ID within the selected hotel.

| Method and route | Input | Success |
|---|---|---|
| GET /rooms | arrival, departure, guests | 200 room ID, number, capacity, rate, availability and readiness |
| GET /stays | date, optional status | 200 scoped stays and balances |
| POST /stays | roomId, guestName, guests, arrival, departure, arrivalTime | 201 stayId, state, ratePaise, totalPaise |
| POST /stays/{id}/cancel | version, reason | 200 cancelled |
| POST /stays/{id}/check-in | version | 200 checked in |
| GET /stays/{id}/payments | Owner or receptionist at this hotel | 200 totalPaise, duePaise and receipts ordered by descending eventId |
| POST /stays/{id}/payments | Idempotency-Key header, positive integer amountPaise, CASH or UPI method, reference required for UPI | 201 receipt including eventId, shiftId and duePaise at payment. Identical replay returns 200 with original receipt |
| POST /stays/{id}/check-out | Current stay version, owner or receptionist | 200 state CHECKED_OUT and taskId. Returns 409 for outstanding debt, repeat checkout or a stale stay |
| GET /tasks | Open cycles, owner or housekeeping | 200 taskId, roomNumber, state, dueAt and room version only. Null dueAt means no confirmed arrival |
| POST /tasks/{id}/ready | Current room version, owner or housekeeping | 200 state READY and eventId. Returns 409 for a closed cycle, maintenance hold, occupied room or stale version |
| GET /shifts/current | none | 200 drawer (shiftId, revision, openedAt, openingPaise, cashPaise, upiPaise, expectedPaise), pending and asOf |
| POST /shifts/{id}/close | revision, countedPaise | 201 closedId, nextId, variancePaise |
| GET /handovers | optional cursor equal to the last closeEvent | 200 up to 20 summaries in descending event order |
| GET /handovers/{id} | closed shift ID | 200 snapshot, items, raised and asOf |
| POST /items/{id}/acknowledge | none | 200 actor, recordedAt |
| POST /items/{id}/recounts | countedPaise, reason | 201 review and remaining variance. Owner only |
| GET /events | Optional resourceId and exclusive event ID cursor | 200 up to 30 entries newest first. X-Next-Cursor is present only when more matching entries exist. Owners see hotel events, reception sees desk events, housekeeping receives 403 |

Room availability and task responses use the next confirmed arrival in Asia/Kolkata for dueAt. The UI warns from 60 minutes before arrival. The check-in restriction applies until the room is ready, even outside the warning window. Confirming readiness resolves only the selected cleaning cycle. No check-out is retried automatically.

### Comparison item excerpt

Items use STAY, CLEANING or CASH. The frozen amountPaise remains unchanged. A non-null resolutionEvent identifies the payment, readiness event or owner recount. Acknowledgement alone never resolves an item. A 409 on close requires another review of current figures.

```json
{
  "kind": "STAY",
  "roomNumber": "204",
  "amountPaise": 120000,
  "currentPaise": 0,
  "resolutionEvent": 42,
  "receiptId": "827437c3-c044-49e4-a216-7ba68834aa83",
  "method": "UPI",
  "reference": "DEMO-104"
}
```

Return 400 for malformed input, 401 for expired sessions, 403 for denied roles or hotel membership, 404 for unknown resources within scope, 409 for overlaps, stale versions, invalid transitions or changed retry payloads, and 422 for invalid dates or amounts. Include code, safe message and optional field errors. On conflict refresh affected data and preserve the operator's draft for review.
