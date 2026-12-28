# M3 Control Library

Owner: Madhusanka (Yeshan)

## Purpose

The Control Library is the list of security controls an organization uses to meet ISO/IEC 27001. A control is a concrete safeguard, for example "Multi-factor authentication for admins". The module keeps every control in one place, with a code, a name, a category, an owner and a status, so the team can see which controls exist, who is responsible for each one, and whether it is working.

## Use cases

**1. Manage Controls**
A Security Manager or Security Officer adds a new control, edits it or removes it. Every signed-in user can view the list. Deleting a control is a soft delete: the control is hidden from the list but kept in the database, so past assessments that point to it stay valid.

**2. Map Controls to Requirements**
Each control is linked to the ISO 27001 requirements (clauses) it helps to meet. One control can cover several requirements, and one requirement can be covered by several controls. The database table for this (`control_requirement`) is already in place. A control's links are read with `GET /api/controls/{id}/requirements` (any signed-in user) and replaced with `PUT /api/controls/{id}/requirements` (Security Manager, Security Officer). The list sent replaces all existing links, and an empty list clears them.

**3. Assess Effectiveness**
Each control has a status that shows how well it works: `PLANNED`, `EFFECTIVE`, `NEEDS_REVIEW` or `INEFFECTIVE`. A new control starts as `PLANNED`. A Security Manager or Security Officer changes the status through the update endpoint after reviewing the control.

## What a control contains

| Field | Rule |
|---|---|
| code | Unique, format like `ISO-A512` (2-5 capital letters, a dash, 3-8 capital letters or digits). It cannot be changed after creation. |
| name | Required, up to 150 characters |
| category | `ORGANIZATIONAL`, `PEOPLE`, `PHYSICAL` or `TECHNOLOGICAL` |
| status | `PLANNED` (default), `EFFECTIVE`, `NEEDS_REVIEW` or `INEFFECTIVE` |
| owner | Optional, must be an existing user |
| description | Optional, up to 1000 characters |
| test frequency | `MONTHLY`, `QUARTERLY` (default), `SEMI_ANNUALLY` or `ANNUALLY`. The database also enforces these values. |


## CRUD endpoints and roles

Source: `ControlController.java`. Write access is checked on the server with `@PreAuthorize`, not only in the UI.

| Action | Endpoint | Allowed roles |
|---|---|---|
| List controls | `GET /api/controls` | Any signed-in user |
| View one control | `GET /api/controls/{id}` | Any signed-in user |
| Suggest the next control code | `GET /api/controls/next-code` | Any signed-in user |
| List every control-requirement pair (for the matrix) | `GET /api/controls/mappings` | Any signed-in user |
| Create a control | `POST /api/controls` | Security Manager, Security Officer |
| Update a control (incl. status) | `PUT /api/controls/{id}` | Security Manager, Security Officer |
| Delete a control (soft delete) | `DELETE /api/controls/{id}` | Security Manager, Security Officer |

The list endpoint is paged (`limit` and `offset`) and shows each control's owner name and number of linked requirements. Saving a requirement mapping writes an audit event.

Delete does not remove the row. It sets `deleted_at`, so past assessments that reference the control stay valid, and deleted controls no longer appear in the list.

What the server answers:
- Not signed in: **401 Unauthorized**
- Signed in, but with a role that cannot write (for example Internal Assessor): **403 Forbidden**
- Code already used: **409 Conflict**
- Invalid input, such as a wrong category, a wrong test frequency, a description over 1000 characters or an unknown owner: **400 Bad Request**
- Control does not exist or was deleted: **404 Not Found**

## How to demo

1. **Sign in as a Security Officer and create a control.** "I send a new control, MFA for admins, in the Technological category. The server answers 201 Created, and the control now appears in the list with status Planned."
2. **Sign in as an Internal Assessor and try the same.** "The assessor can read the list but cannot create a control. The server answers 403 Forbidden, because the role check runs on the backend, not just in the screen."
3. **As the Security Officer, update the status, then delete.** "I change the status to Effective, which is how we record an assessment. Then I delete the control. It disappears from the list but stays in the database for the audit trail."
