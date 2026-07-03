# Real-Time Chat Application

Spring Boot 3.x real-time chat backend with JWT authentication, PostgreSQL persistence, private chat, group chat, message history, presence tracking, Swagger docs, and STOMP WebSocket delivery.

## Tech Stack

- Java 17+
- Spring Boot 3.x
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL + Flyway
- WebSocket + STOMP
- Maven
- Swagger/OpenAPI

## Run Locally

Start PostgreSQL:

```bash
docker compose up -d
```

Run the app:

```bash
mvn spring-boot:run
```

Swagger URL:

```text
http://localhost:8080/swagger-ui.html
```

## Configuration

Environment variables:

```text
DB_URL=jdbc:postgresql://localhost:5432/chat_app
DB_USERNAME=postgres
DB_PASSWORD=postgres
JWT_SECRET=change-this-to-a-long-random-secret
JWT_EXPIRATION_MS=86400000
```

## REST APIs

Authentication:

- `POST /api/auth/register`
- `POST /api/auth/login`

Users:

- `GET /api/users`
- `GET /api/users/{id}`
- `GET /api/users/online`

Private chat:

- `GET /api/chat/history/{userId}?page=0&size=20`
- `POST /api/chat/send`

Groups:

- `POST /api/groups`
- `POST /api/groups/{groupId}/members`
- `DELETE /api/groups/{groupId}/members/{userId}`
- `GET /api/groups/{groupId}/messages?page=0&size=20`
- `POST /api/chat/groups/send`

## WebSocket/STOMP

Endpoint:

```text
/ws
```

Connect with header:

```text
Authorization: Bearer <jwt>
```

Send private message:

```text
SEND /app/chat.private
{"receiverId":2,"content":"Hello"}
```

Subscribe to private messages:

```text
/user/queue/messages
```

Send group message:

```text
SEND /app/chat.group
{"groupId":1,"content":"Hello group"}
```

Subscribe to group messages:

```text
/topic/groups/{groupId}
```

Presence is set to `ONLINE` on WebSocket connect and `OFFLINE` on disconnect.

## Message Status

Messages are persisted with:

- sender
- receiver or group
- content
- created timestamp
- status: `SENT`, `DELIVERED`, `READ`

The current implementation creates messages as `SENT`; the enum and schema support later delivery/read acknowledgement endpoints.

## Tests

```bash
mvn test
```

JaCoCo report:

```text
target/site/jacoco/index.html
```

## Deliverables

- Source code: `src/main/java`
- Database script: `src/main/resources/db/migration/V1__init_chat_schema.sql`
- README: `README.md`
- Postman collection: `postman/RealtimeChatApplication.postman_collection.json`
- Swagger URL: `http://localhost:8080/swagger-ui.html`
