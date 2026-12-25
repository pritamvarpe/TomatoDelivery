# Tomato Delivery Backend

Real-time food delivery backend built with Spring Boot 3.2, PostgreSQL, Redis, and RabbitMQ.

## Tech Stack

- **Java 17** + Spring Boot 3.2.5
- **PostgreSQL** — primary database with Flyway migrations
- **Redis** — idempotency cache + GEO-based rider discovery + live location
- **RabbitMQ** — async dispatch messaging with DLQ
- **Spring AI** — AI-powered customer support chat
- **JWT** — stateless authentication
- **Docker Compose** — local infrastructure

## Architecture

```
Customer → Place Order → Payment Webhook → RabbitMQ → Dispatch Worker
                                                            ↓
                                                   Redis GEO (find rider)
                                                            ↓
                                                   Rider Offer (30s expiry)
                                                            ↓
                                                   Rider Accepts → SSE Tracking
```

## Getting Started

### Prerequisites
- Java 17
- Docker Desktop

### Run locally

```bash
# Start infrastructure
docker compose up -d

# Run application
mvn spring-boot:run
```

### Swagger UI
```
http://localhost:8080/docs
```

## Environment Variables

| Variable | Description | Default |
|---|---|---|
| `DATABASE_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/tomato` |
| `REDIS_HOST` | Redis host | `localhost` |
| `RABBITMQ_HOST` | RabbitMQ host | `localhost` |
| `JWT_SECRET` | JWT signing secret | (dev default) |
| `WEBHOOK_SECRET` | Payment webhook HMAC secret | (dev default) |
| `ENABLE_EVAL_ENDPOINTS` | Enable admin eval endpoints | `false` |
| `AI_API_KEY` | OpenAI API key | `dummy-key` |

## API Overview

| Module | Endpoints |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me` |
| Orders | `POST /api/orders`, `GET /api/orders/{id}`, `GET /api/orders/my`, `PATCH /api/orders/{id}/status` |
| Payments | `POST /api/payments/webhook` |
| Riders | `POST /api/riders/location`, `GET /api/riders/offers/pending`, `POST /api/riders/offers/{id}/accept` |
| Tracking | `GET /api/orders/{id}/track` (SSE) |
| Support | `POST /api/support/chat` |
| Eval | `GET /api/eval/orders`, `POST /api/eval/dispatch/{id}`, `POST /api/eval/simulate` |

## Key Features

- **Idempotency** — duplicate order prevention via `Idempotency-Key` header + Redis cache
- **HMAC Webhook** — payment webhook signature verification (HMAC-SHA256)
- **Replay Protection** — duplicate webhook event IDs are silently skipped
- **Redis GEO** — nearest rider search within configurable radius
- **Pessimistic Locking** — prevents concurrent rider double-assignment
- **SSE Tracking** — real-time order tracking with ETA
- **State Machine** — strict order status transition validation
- **AI Support** — Spring AI chat with order context injection

## Running Tests

```bash
mvn test
```

Tests use Testcontainers — Docker must be running.
