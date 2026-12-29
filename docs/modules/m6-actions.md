# Actions Module (SCRUM-62)

Tracks corrective actions raised from open compliance gaps and updates gap resolution once all linked actions finish.

## Database Schema (`V50__actions_schema.sql`)
- `corrective_actions` links to `compliance_gaps (id)` (`gap_id`), `users (id)` (`assignee_id`, `created_by`), and stores `title` (`VARCHAR(150)`), `description`, `due_date`, `status`, `created_at`, and `completed_at`.
- `status` defaults to `OPEN` and allows `OPEN`, `IN_PROGRESS`, or `DONE`.
- `chk_action_completed` requires `completed_at` to be non-null if and only if `status = 'DONE'`.
- Indexes `idx_actions_gap` and `idx_actions_status` support gap lookups and status filtering.

## Endpoints & Rules
- `POST /api/actions` — Creates an action after checking gap existence (404), open gap status (409), non-past `dueDate` (400), title length (up to 150 chars), and optional `assigneeId` (400).
- `GET /api/actions?gapId=` — Lists actions for one gap.
- `GET /api/actions` — Lists paged action details with joined gap, clause, and user fields; supports `?mine=true` to filter by the current user's assignments.
- `GET /api/actions/{id}` — Returns full detail for one action including computed `overdue` (404 if missing).
- `PUT /api/actions/{id}/status` — Advances status (400 for unknown status, 404 if missing, 409 for disallowed transitions).

## Status Transitions & Audit Logging
- Allowed transitions: `OPEN` -> `IN_PROGRESS` or `DONE`; `IN_PROGRESS` -> `DONE`. `DONE` is final (409 on reversal).
- Completing an action sets `completed_at`; when no non-`DONE` actions remain on its `gap_id`, the linked gap moves to `RESOLVED`.
- Creates and status changes record audit entries via `AuditService`.
