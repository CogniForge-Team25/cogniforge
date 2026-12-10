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
| Read | GET /api/evidence, GET /api/evidence/{id}, GET /api/evidence/control/{controlId} | Any signed-in user |
| Upload file | POST /api/evidence/{id}/file | Security Manager, Security Officer |
| Review (approve or reject) | PUT /api/evidence/{id}/review | Internal Assessor, Security Manager |






## Demo steps

1. Show how evidence is linked to a security control.
2. Explain how an assessor reviews and approves or rejects evidence.
3. Show how the system tracks the evidence validity date.
