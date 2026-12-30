# M5 Evidence Management

## Purpose
Stores the proof that a security control works (reports, logs, configuration files), checks it, and tracks how long it stays valid.

## Use cases
- Upload Evidence: attach evidence to a control with the date it was collected and how long it is valid.
- Review and Validate: an assessor or security manager approves or rejects a piece of evidence.
- Map to Controls: each piece of evidence belongs to one control.
- Link to Policy: evidence can be linked to a policy when it is submitted (optional).
- Track Validity: expired evidence stops counting.

## Endpoints

| Action | Endpoint | Who can do it |
|---|---|---|
| Submit | POST /api/evidence | Security Manager, Security Officer |
| List and detail | GET /api/evidence, GET /api/evidence/{id}, GET /api/evidence/control/{controlId} | Any signed-in user |
| Upload file | POST /api/evidence/{id}/file | Security Manager, Security Officer |
| Download file | GET /api/evidence/{id}/file | Any signed-in user |
| Review | PUT /api/evidence/{id}/review | Internal Assessor, Security Manager (not their own evidence) |

## Status rules
- SUBMITTED: waiting for review. REJECTED: refused by the reviewer.
- APPROVED: accepted and valid for more than 30 days.
- EXPIRING: approved, valid for 30 days or less.
- EXPIRED: approved, but the valid-until date has passed.
- Uploading a new file sends the evidence back to SUBMITTED.

## File rules
- Allowed types: PDF, PNG, CSV, XLSX, DOCX. Maximum size: 25 MB.
- The file content is checked, not only the extension. A wrong type returns 415.
- Files are stored outside the source code folder.

## Why files are stored under a random name
- A user's file name could contain "../" and try to reach other folders.
- Two users could upload files with the same name, and one would overwrite the other.
- The original name is kept in the database only for display and download.

## Demo steps
1. As Security Officer, submit evidence for a control, choose a policy and add a PDF. Expected: status SUBMITTED, file and policy shown.
2. Rename a text file to .pdf and upload it. Expected: it is refused.
3. As Internal Assessor, approve the evidence. Expected: status APPROVED, or EXPIRING if it is valid for 30 days or less.
4. Download the file. Expected: the same PDF opens.
