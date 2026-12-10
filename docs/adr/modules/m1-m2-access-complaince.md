# M1 and M2 User Access and Compliance
## Purpose
M1 controls who can sign in and what they may do. M2 lets an assessor check a 
framework requirement by requirement and records the gaps that need fixing.
## Use cases- Manage Users and Roles: invite, activate and deactivate users.- Manage Assessments: create an assessment for a framework and fill in its 
checklist.- Identify Gaps: every failed checklist item opens exactly one gap; passing 
it later closes the gap

## CRUD table
| Action | Endpoint | Who can do it |
|---|---|---|
| Create assessment | POST /api/assessments | Security Manager, Security 
Officer, Internal Assessor |
| Read checklist | GET /api/assessments/{id}/checklist | Any signed-in user |
| Record PASS or FAIL | PUT 
/api/assessments/{assessmentId}/checklist/{itemId} | Security Manager, 
Security Officer, Internal Assessor |
| Read open gaps | GET /api/assessments/gaps/open | Any signed-in user |