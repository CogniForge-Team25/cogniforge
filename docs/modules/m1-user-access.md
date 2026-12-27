# M1 User and Access

## Purpose
Controls who can sign in to CogniForge and what they can do. It covers sessions, personal accounts and user administration.

## Use cases
- Sign in and stay signed in
- Invite a user, who then activates the account
- Manage users (IT Administrator)
- Manage my own profile, password and sessions

## Endpoints
| Method and path | Who | Success | Purpose |
|---|---|---|---|
| POST /api/auth/login | Public | 200 | Sign in |
| POST /api/auth/activate | Public | 204 | Activate an invited account |
| POST /api/auth/refresh | Refresh cookie | 200 | Get a new access token |
| POST /api/auth/logout | Public | 204 | End this session |
| GET, PUT /api/auth/me | Signed in | 200 | View or update my profile |
| PUT /api/auth/password | Signed in | 204 | Change my password |
| GET /api/auth/sessions | Signed in | 200 | List my sessions |
| DELETE /api/auth/sessions/{id} | Signed in | 204 | End one session |
| POST /api/auth/logout-all | Signed in | 204 | End all sessions |
| GET /api/users | Signed in | 200 | Names for pickers |
| GET /api/admin/users | IT Administrator | 200 | List users |
| POST /api/admin/users | IT Administrator | 201 | Invite a user |
| POST /api/admin/users/{id}/deactivate | IT Administrator | 200 | Deactivate a user |
| POST /api/admin/users/{id}/activate | IT Administrator | 200 | Reactivate a user |

An expired or invalid session on refresh returns 401.

## Demo
1. Sign in as the administrator and reload the page.
2. Invite a user and activate the account through the link.
3. Deactivate the user and show that sign-in fails.
4. Reactivate the user.

## Token security
Each refresh token is replaced when it is used. If an old token is used again, it may have been copied, so its whole token family is revoked. Only a SHA-256 hash is stored, so a database leak does not reveal usable tokens.