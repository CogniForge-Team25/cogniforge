# M5 Evidence Management
## Purpose
Stores the proof that a security control works (reports, logs, configuration files), checks it, and tracks how long it stays valid.

## Use cases
- Upload Evidence: attach evidence to a control with the date it was collected and how long it is valid.
- Review and Validate: an assessor approves or rejects a piece of evidence.
- Map to Controls: each piece of evidence belongs to one control.
- Track Validity: evidence that has passed its valid-until date stops counting.


## CRUD table

| Action | Endpoint | Who can do it |
|---|---|---|
| Create / Submit | POST /api/evidence | Security Manager, Security Officer |
| Read (by control) | GET /api/evidence/control/{controlId} | Any signed-in user |
| Review (approve or reject) | PUT /api/evidence/{id}/review | Internal Assessor, Security Manager |
| Supported count | GET /api/evidence/supported-count | Any signed-in user |

File upload and download endpoints will be added later, with the evidence screens.






## Demo steps

1. Sign in as a Security Officer and submit evidence for a control, with a collection date and a valid-until date.
2. Sign in as an Internal Assessor and approve or reject that evidence. Show that you cannot review evidence you submitted yourself.
3. Open the control's evidence list to see the review status, then show the supported-controls count, which only counts approved evidence that has not expired.
