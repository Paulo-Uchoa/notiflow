# Notiflow

> Event-driven **notification service** built with **Spring Boot 3** and **RabbitMQ**.

![CI](https://github.com/Paulo-Uchoa/notiflow/actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-17-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen.svg)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-message%20broker-ff6600.svg)

Notiflow accepts notification requests over REST and delivers them **asynchronously** through
RabbitMQ, fanning out to per-channel workers (email, SMS, push). It is built to show the patterns
that matter in real messaging systems: **routing per channel, retries with backoff, a dead-letter
queue, idempotent consumers and full delivery-status tracking** — not just "publish and forget".

## Why it's interesting

- **Asynchronous & decoupled** — the API returns immediately; delivery happens in the background.
- **Resilient** — failed deliveries are retried with exponential backoff and, once exhausted, land
  in a **dead-letter queue** and are marked `DEAD` for inspection / manual retry.
- **Idempotent consumers** — a redelivered message that was already sent is skipped.
- **Observable** — every notification has a status (`PENDING → SENT / FAILED / DEAD`), attempt
  count and last error, queryable via the API.
- **Cloud-ready** — the broker connection is environment-driven, so the same image runs against a
  local RabbitMQ or a managed one (e.g. **CloudAMQP**) with no code change.

## Architecture

```mermaid
flowchart LR
    Client -->|POST /api/notifications| API[Notiflow API]
    API -->|persist PENDING| DB[(PostgreSQL)]
    API -->|publish routingKey=channel| X{{notifications.exchange}}
    X --> QE[notifications.EMAIL]
    X --> QS[notifications.SMS]
    X --> QP[notifications.PUSH]
    QE --> CE[Email worker]
    QS --> CS[SMS worker]
    QP --> CP[Push worker]
    CE -. retries exhausted .-> DLX{{notifications.dlx}}
    CS -. retries exhausted .-> DLX
    CP -. retries exhausted .-> DLX
    DLX --> DLQ[notifications.dlq] --> DEAD[mark DEAD]
```

A direct exchange routes each message to its channel queue by routing key. Each channel queue is
configured with a dead-letter exchange; after the configured number of failed attempts the message
is dead-lettered to `notifications.dlq`, where a listener marks it `DEAD`.

## Tech stack

| Concern    | Technology                                              |
|------------|---------------------------------------------------------|
| Backend    | Java 17, Spring Boot 3.3                                 |
| Messaging  | RabbitMQ, Spring AMQP (retry + dead-letter)             |
| Persistence| PostgreSQL, Spring Data JPA, Flyway                     |
| Docs       | springdoc-openapi (Swagger UI)                         |
| Testing    | JUnit 5, Mockito, Testcontainers (RabbitMQ + Postgres), Awaitility |
| Tooling    | Maven, Docker, GitHub Actions                          |

## Getting started

### Option 1 — Docker (everything)

```bash
docker compose up --build
```

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- RabbitMQ management UI: http://localhost:15672 (guest / guest)

### Option 2 — Run locally (in-memory DB + a broker)

Uses an in-memory H2 database (no PostgreSQL needed). Point `RABBITMQ_ADDRESSES` at any broker —
a local RabbitMQ, or a free managed one such as **CloudAMQP**:

```bash
export RABBITMQ_ADDRESSES="amqps://user:pass@host/vhost"   # e.g. CloudAMQP
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

## Try it

Submit a notification (delivered almost instantly):

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{"channel":"EMAIL","recipient":"user@example.com","subject":"Welcome","body":"Hello!"}'
```

Trigger the failure path — a recipient containing `fail` makes the worker fail, exhausting retries
and landing in the dead-letter queue:

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{"channel":"SMS","recipient":"fail@example.com","subject":"Alert","body":"This will fail"}'
```

Check status, list, and re-publish:

```bash
curl http://localhost:8080/api/notifications/1
curl "http://localhost:8080/api/notifications?status=DEAD"
curl -X POST http://localhost:8080/api/notifications/1/retry
```

## API overview

| Method | Endpoint                          | Description                                  |
|--------|-----------------------------------|----------------------------------------------|
| POST   | `/api/notifications`              | Submit a notification for async delivery     |
| GET    | `/api/notifications/{id}`         | Get a notification and its delivery status   |
| GET    | `/api/notifications`              | List notifications (filter by channel/status, paginated) |
| POST   | `/api/notifications/{id}/retry`   | Re-publish a failed / dead-lettered notification |

## Testing

```bash
./mvnw verify
```

Unit tests run anywhere. Integration tests spin up real RabbitMQ and PostgreSQL via Testcontainers
and assert the full async flow (success → `SENT`, failure → retries → `DEAD`). They are **skipped
automatically when no Docker daemon is available**, so the build stays green locally and runs the
full suite in CI.

## Project structure

```
notiflow/
└── src/main/java/com/paulouchoa/notiflow
    ├── notification/      # REST API, entity, service, repository, DTOs
    ├── messaging/         # RabbitMQ topology, publisher, consumers
    │   └── sender/        # per-channel senders (email, SMS, push)
    ├── common/            # error handling, pagination
    └── config/            # OpenAPI
```

## Roadmap

- [ ] Scheduled re-drive of the dead-letter queue
- [ ] Real channel integrations (SMTP, Twilio, FCM) behind the sender interface
- [ ] Delivery metrics (Micrometer / Prometheus)
- [ ] Webhook callbacks on delivery status change
