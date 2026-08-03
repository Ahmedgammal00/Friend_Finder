# Friend Finder Operations Runbook

## Required environment variables

| Variable | Purpose |
| --- | --- |
| `ORACLE_JDBC_URL` | Oracle JDBC URL, for example `jdbc:oracle:thin:@//db-host:1521/FREEPDB1` |
| `ORACLE_DB_USERNAME` | Application schema username |
| `ORACLE_DB_PASSWORD` | Application schema password |
| `JWT_SECRET` | Base64 secret that decodes to at least 32 bytes |
| `APP_CORS_ALLOWED_ORIGINS` | Comma-separated browser origins allowed to call the API |
| `MEDIA_STORAGE_DIRECTORY` | Persistent directory used for uploaded media |
| `JWT_EXPIRATION_MINUTES` | Token lifetime, default 120 minutes |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` | SMTP server settings for password reset emails |
| `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS` | SMTP security switches |
| `PASSWORD_RESET_FRONTEND_URL` | Frontend URL included in reset emails |

## Database lifecycle

The default Spring profile uses Oracle, Flyway, and `ddl-auto: validate`. Flyway runs
`backend/src/main/resources/db/migration/V1__initial_schema.sql` and
`V2__password_reset_tokens.sql` before Hibernate validates the mappings. Do not switch
production to `ddl-auto: update`; schema changes belong in a new versioned Flyway migration.

For a schema that already contains the documented V1 tables, Flyway's baseline configuration
records version 1 without recreating those tables. For a new schema, V1 creates all tables,
indexes, constraints, and timestamp triggers.

## Health checks

- API Swagger: `http://localhost:8080/swagger-ui.html`
- API health: `http://localhost:8080/actuator/health`
- Frontend: `http://localhost:4200`
- Auth smoke test: register a user, refresh the page, and confirm the feed loads.
- Media smoke test: upload a PNG from Profile and confirm it renders after refresh.
- Social smoke test: create two users, send and accept a friend request, send a message,
  like a post, comment, and inspect Notifications.

## Deployment checklist

1. Provide a real `JWT_SECRET`; never use the example/local secret.
2. Restrict `APP_CORS_ALLOWED_ORIGINS` to the deployed frontend origins.
3. Put Oracle and media storage on persistent infrastructure with backups.
4. Terminate HTTPS at the reverse proxy and keep the API port private when possible.
5. Run the backend tests and frontend build before deployment.
6. Review Flyway output and JPA validation logs on the first deployment.
7. Monitor storage growth and reject unexpected media types at the edge as well as in the API.

## Current release boundaries

Voice/video calls, online presence, email verification, and object-storage uploads are
intentionally deferred. Password reset is included, and its email delivery depends on SMTP
settings. The direct-message API is included in V1, but messaging requires an accepted friendship.
