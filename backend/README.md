# Friend Finder Backend

Spring Boot 3 backend for the Friend Finder project.

## Local setup

1. Create an Oracle user/schema with permission to run the migration.
2. Set `ORACLE_DB_USERNAME`, `ORACLE_DB_PASSWORD`, and `ORACLE_JDBC_URL` when needed.
3. Set `JWT_SECRET` to a Base64-encoded secret with at least 256 bits.
4. On Windows, run `.\mvnw.cmd spring-boot:run` from this directory.
   On macOS/Linux, run `./mvnw spring-boot:run`.

The API listens on `http://localhost:8080`.

For a database-free local smoke test, run with the `local` profile. It uses an in-memory
H2 database and creates the mapped tables automatically:

`.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"`

## First endpoints

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `GET /api/v1/users/me`
- `PATCH /api/v1/users/me`
- `GET /api/v1/posts/feed`
- `POST /api/v1/posts`
- `GET /api/v1/posts/{postId}/comments`
- `POST /api/v1/posts/{postId}/comments`
- `DELETE /api/v1/comments/{commentId}`
- `POST /api/v1/posts/{postId}/like`
- `DELETE /api/v1/posts/{postId}/like`
- `POST /api/v1/friend-requests`
- `GET /api/v1/friend-requests/received`
- `GET /api/v1/friends`
- `POST /api/v1/friend-requests/{requestId}/accept`
- `POST /api/v1/friend-requests/{requestId}/reject`
- `GET /api/v1/notifications`
- `POST /api/v1/notifications/{notificationId}/read`
- `POST /api/v1/notifications/read-all`
- `GET /api/v1/messages/thread/{otherUserId}`
- `POST /api/v1/messages/{receiverId}`
- `GET /actuator/health`
- `GET /swagger-ui.html`

The default profile uses Oracle, runs Flyway migrations from
`src/main/resources/db/migration`, and then validates the JPA mappings. The first migration
is also documented at `../docs/database/schema-oracle.sql`. Existing manually-created schemas
are baselined at version 1; new schemas receive V1 automatically.

Tests use an in-memory H2 database through the `test` profile. The local profile is also H2
and disables Flyway because Hibernate creates the smoke-test schema automatically.
