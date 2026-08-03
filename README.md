# Friend Finder

Friend Finder is a Facebook-style social network built as an Angular 17 single-page app and
a Spring Boot 3 REST API. The first release includes registration/login, password reset,
profiles, posts, images and videos, likes, comments, friend requests, friendships,
notifications, and direct messages between accepted friends.

## Project layout

- `frontend/` Angular UI and dev proxy
- `backend/` Spring Boot API, JWT security, JPA entities, Flyway migration
- `docs/database/` ERD and Oracle schema documentation
- `docs/operations/` runbook for local and Oracle setup
- `output/pdf/` project details and ERD PDFs
- `output/uploads/` local media storage during development

## Run locally without Oracle

Start the API from `backend`:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

Start the Angular app from `frontend`:

```powershell
pnpm install
pnpm start
```

Open [http://localhost:4200](http://localhost:4200). The Angular dev proxy forwards `/api`
to Spring Boot on port 8080.

## Run with Oracle

1. Copy `.env.example` to `.env` and replace the Oracle password and `JWT_SECRET`.
2. Confirm the Oracle service is reachable from the backend.
3. Start Spring Boot with the default profile.

Flyway applies `V1__initial_schema.sql` and `V2__password_reset_tokens.sql` on a new schema.
If the schema was created previously from `docs/database/schema-oracle.sql`, Flyway baselines
it at version 1 and applies V2 before validating the JPA mappings. Oracle is a separate database
service and requires its own installation and credentials.

Forgot Password uses `MAIL_*` variables to send a reset link. When `MAIL_HOST` is empty during
local development, the backend logs the reset link so the flow can still be tested safely.

## Verification

```powershell
cd backend
.\mvnw.cmd test
cd ..\frontend
pnpm run build
pnpm exec ng test --watch=false --browsers=ChromeHeadless
```

See `docs/operations/runbook.md` for environment variables, health checks, media storage,
and the deployment checklist.
