# Friend Finder

A social network with a Spring Boot REST API and an Angular client. Two users can exchange messages once they accept a friend request. The same rule applies when reading an existing conversation.

[Backend checks](https://github.com/Ahmedgammal00/Friend_Finder/actions/workflows/java.yml) · [Data model](docs/database/erd.md) · [API endpoints](backend/README.md#first-endpoints) · [Sign-in screen](docs/sign-in.png)

## Follow a request through the API

| Step | Endpoint | What changes |
| --- | --- | --- |
| 1 | `POST /api/v1/friend-requests` | A user sends a request to another account. |
| 2 | `POST /api/v1/friend-requests/{requestId}/accept` | The recipient accepts the request. |
| 3 | `POST /api/v1/messages/{receiverId}` | The service checks the friendship before saving the message. |
| 4 | `GET /api/v1/messages/thread/{otherUserId}` | Either friend can retrieve the conversation. |

Inspect the [message service](backend/src/main/java/com/friendfinder/message/service/MessageServiceImpl.java) and the [MockMvc integration tests](backend/src/test/java/com/friendfinder/FriendFinderApplicationTests.java). The tests also cover password resets, rejected uploads, and the health endpoint.

## Architecture

```mermaid
flowchart LR
  A[Angular 17] -->|REST| B[Spring Security and JWT]
  B --> C[Spring Boot services]
  C --> D[Spring Data JPA]
  D --> E[(Oracle or local H2)]
  C --> F[Media storage]
```

The backend uses Java 21 and Spring Boot 3.3. The default profile runs Flyway migrations on Oracle. The local and test profiles use in-memory H2. Uploaded media is stored separately from database records.

## Run locally with H2

Install JDK 21 and Node.js 22 with Corepack. The frontend pins pnpm 11 in `package.json`. Open two terminals at the repository root.

**Terminal 1 · Spring Boot API**

```sh
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

On Windows, run `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"` from the backend folder instead.

**Terminal 2 · Angular client**

```sh
cd frontend
corepack pnpm install --frozen-lockfile
corepack pnpm start
```

Open [Friend Finder](http://localhost:4200). The development proxy forwards API calls to port 8080. You can check [service health](http://localhost:8080/actuator/health) and browse [Swagger UI](http://localhost:8080/swagger-ui.html).

Use two test accounts in separate browser sessions to try the friend request flow. Restarting the local backend resets the H2 database.

## Oracle and email configuration

Copy `.env.example` to `.env`, supply your own Oracle credentials and JWT secret, and start the API without the local profile. Keep `.env` outside version control. For password reset emails, configure the mail settings in the [operations guide](docs/operations/runbook.md). A local run without a mail host logs reset links, so treat those logs as sensitive.

## Verify the build

```sh
cd backend
./mvnw test
cd ../frontend
corepack pnpm run build
corepack pnpm exec ng test --watch=false --browsers=ChromeHeadless
```

Use `.\mvnw.cmd test` on Windows. Frontend tests require Chrome.

[Ahmed Gammal](https://github.com/Ahmedgammal00)
