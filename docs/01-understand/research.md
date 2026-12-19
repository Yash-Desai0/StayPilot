# What existing systems already cover

These findings come from vendor documentation reviewed on 17 December 2026. They describe published functionality. No product trials or interviews were conducted.

| System and source | Documented behavior | Design implication |
|---|---|---|
| [Oracle OPERA Cloud](https://docs.oracle.com/en/industries/hospitality/opera-cloud/26.5/ocsuh/t_housekeeping_viewing_room_discrepancies.htm) | Housekeeping can report a mismatch with front desk occupancy, including from mobile. | Keep cleaning readiness separate from booking status. |
| [Oracle end of day](https://docs.oracle.com/en/industries/hospitality/opera-cloud/26.2/ocsuh/c_endofday_procedures.htm) | End-of-day processing includes departure checks and ledger balancing. | Capture shift boundaries explicitly. A shift may cross midnight. |
| [Cloudbeds](https://myfrontdesk.cloudbeds.com/hc/en-us/articles/25931992998683-Cashier-Report) | Cashier reporting compares expected and counted cash. | Separate unpaid guest balances from drawer shortages. |
| [Mews](https://help.mews.com/s/article/what-is-the-suggested-operations-checklist) | Shift guidance includes cashier handover and room status reports. | Give incoming staff a short action list linked to the underlying records. |
| [Hotelogix](https://www.hotelogix.com/faq) | Integrates reservations, front desk, housekeeping and multiple locations. | Demonstrate two properties and one complete workflow before expanding breadth. |

## Proposed differentiation

Combine a frozen handover, a live comparison and a record of the event that resolved each issue. Show who should act next and what would clear the alert. Acknowledging an item cannot remove the underlying discrepancy. These sources do not establish that this combination is exclusive.

## Validate with a receptionist and a manager

Ask each person to describe their last handover without revealing guest information.

- What do you recheck first? Where do you find the latest payment or cleaning update?
- When did a note last become outdated? How did the next shift discover it?
- Which unresolved items may carry forward? Who can confirm resolution?
- If a shift crosses midnight, which work belongs in the outgoing summary?

Give each a synthetic handover with a paid balance, an unready room and a cash shortage. Ask for the next action without hints. Record elapsed time, mistakes and feedback anonymously. Target correct identification of all three within 60 seconds. This target has yet to be tested.

If stale notes are uncommon, use the most frequent verified handover issue to revise priorities.
