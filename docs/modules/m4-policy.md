# M4 Policy Management

Owner: Sandaruwan

## Purpose

The Policy module keeps the company's written security policies in one place. Each policy has versions, and a new version must be reviewed by a different person before it is published. This way the company can show who wrote a policy, who approved it, and which version was valid at any time. A policy can also be linked to the controls it supports.

## Use cases

**1. Write a policy**
A Security Manager or Security Officer creates a policy with a title, a category and effective and expiry dates. The system creates version 1.0 as a DRAFT.

**2. Review and approve**
The author submits a draft. A Security Manager or Executive Reviewer approves it or asks for changes with a comment. The author of a version cannot review it.

**3. Publish and replace**
An approved version is published. The version that was published before becomes SUPERSEDED, so there is only one published version at a time.

**4. Link to controls**
A policy is linked to the controls it supports. The list sent replaces all existing links.

## The three tables

| Table | What it holds |
|---|---|
| `policies` | One row per policy: title (unique), category, owner |
| `policy_versions` | One row per version: label, change note, author, status, dates, reviewer and review comment. A policy cannot have two versions with the same label, and the expiry date must be after the effective date. |
| `policy_control` | Links between a policy and a control. One policy can support many controls and one control can be supported by many policies. |

## Endpoints and roles

Source: `PolicyController.java`. Roles are checked on the server with `@PreAuthorize`.

| Action | Endpoint | Who can do it | Rules and errors |
|---|---|---|---|
| Create a policy | `POST /api/policies` | Security Manager, Security Officer | Title must be unique (409). Expiry must be after effective date (400). Creates version 1.0 as DRAFT. |
| List, counts, one policy | `GET /api/policies`, `/summary`, `/{id}` | Any signed-in user | The list is paged. The counts cover draft, in review, approved and expiring. Unknown id: 404. |
| Approval queues | `GET /api/policies/approvals?view=` | Any signed-in user | `pending`, `approved` or `rejected`. Any other value: 400. |
| Add a version | `POST /api/policies/{id}/versions` | Security Manager, Security Officer | 404 if the policy is missing. 409 if another version is still open or the label already exists. |
| Submit | `POST /api/policies/versions/{id}/submit` | Security Manager, Security Officer | Only a draft, or a version with requested changes, can be submitted (409). |
| Review | `POST /api/policies/versions/{id}/review` | Security Manager, Executive Reviewer | Decision is `APPROVE` or `REQUEST_CHANGES` (400 otherwise). Changes need a comment (400). The author cannot review their own version (403). |
| Publish | `POST /api/policies/versions/{id}/publish` | Security Manager, Executive Reviewer | Only an approved version (409). The previous published version becomes SUPERSEDED. |
| Link controls | `PUT /api/policies/{id}/controls` | Security Manager, Security Officer | An unknown control is 400. |

Not signed in: **401**. Signed in with a role that is not allowed: **403**.

There is no delete endpoint. A policy is a controlled document, so old versions are kept and marked SUPERSEDED.

## Version states

| State | Meaning | Who moves it on |
|---|---|---|
| DRAFT | Being written | Security Manager or Security Officer submits it |
| IN_REVIEW | Waiting for a reviewer | Security Manager or Executive Reviewer approves it or asks for changes (not the author) |
| CHANGES_REQUESTED | Sent back with a comment | The author fixes it and submits again |
| APPROVED | Accepted by a reviewer | Security Manager or Executive Reviewer publishes it |
| PUBLISHED | The current valid version | Becomes SUPERSEDED when a newer version is published |
| SUPERSEDED | Replaced by a newer version | Final |

Approved and published versions also show as EXPIRING (within 30 days of the expiry date) or EXPIRED in the list.

Submitting, reviewing and publishing each write an audit event, and saving the control links writes one as well.
