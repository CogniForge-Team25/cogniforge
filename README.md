# CogniForge

Business Assurance and Security Readiness Platform: a web app that helps small and medium
organizations prepare for ISO/IEC 27001 audits.

University of Moratuwa, IN2901, Group 25.
Repository: https://github.com/CogniForge-Team25/cogniforge

## Team and modules

| Member | GitHub | Modules |
|---|---|---|
| Adithya | Jalindu-TA | M1 User and Access, M2 Compliance |
| Yeshan Madhusanka | yeshan24 | M3 Control Library, M7 Dashboard |
| Sandaruwan | | M4 Policy |
| Rathnayaka | TUR2004 | M5 Evidence |
| Kaluarachchi | | M6 Actions |

Module notes are in `docs/modules/`.

## Stack
- Frontend: React, TypeScript, Vite, Tailwind CSS
- Backend: Java 21, Spring Boot, Spring Security, Flyway
- Database: PostgreSQL 16
- Infrastructure: Docker Compose, GitHub Actions

## Run it locally
1. Copy `infra/.env.example` to `infra/.env` and set real values.
2. Start the database: `cd infra && docker compose --env-file .env up -d db`
3. Backend: `cd backend && ./mvnw spring-boot:run`
4. Frontend: `cd frontend && npm install && npm run dev`
5. Backend tests: `cd backend && ./mvnw test` needs the database running and `DB_PASSWORD` and `JWT_SECRET` set in your shell (`DB_PASSWORD` is the same value as in `infra/.env`; `JWT_SECRET` is any long random text, 40+ characters).

## Working rules
- Never push to `main`. Create a branch, then open a pull request.
- Commit messages follow Conventional Commits, for example `feat(auth): add login endpoint`.
- Every pull request needs one approving review.