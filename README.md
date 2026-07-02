# Real-Time Notification Service

A microservice-based notification system built with **Spring Boot**, **Apache Kafka**, **MySQL**, and **Angular**.

## Architecture

```
┌─────────────┐     ┌──────────────────┐     ┌─────────────────────────┐
│   Angular   │────▶│  Notification    │────▶│      Apache Kafka       │
│  Dashboard  │◀────│  API Service     │     │                         │
│  (WebSocket)│     │  (port 8080)     │     │  Topics:                │
└─────────────┘     └──────────────────┘     │  - notifications.high   │
                                              │  - notifications.medium │
                                              │  - notifications.low    │
                                              │  - notifications.dlq    │
                                              └───────────┬─────────────┘
                                                          │
                              ┌───────────────────────────┤
                              ▼                           ▼
                    ┌──────────────────────────────────────────┐
                    │       Notification Consumer Service      │
                    │              (port 8081)                 │
                    │  - EmailConsumer                         │
                    │  - SmsConsumer                           │
                    │  - InAppConsumer                         │
                    └──────────────────┬───────────────────────┘
                                       ▼
                              ┌──────────────────┐
                              │     MySQL DB     │
                              │ (port 3306)      │
                              └──────────────────┘
```

## Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Messaging | Apache Kafka 7.5 |
| Database | MySQL 8.0 |
| Real-time | WebSocket (STOMP) |
| Frontend | Angular 16+ |
| Build | Maven (Multi-module) |
| Container | Docker + Docker Compose |
| API Docs | Swagger UI |

## Prerequisites

- Docker Desktop
- Java 17+
- Maven 3.8+
- Node.js 18+ (for Angular dashboard)

## Quick Start

```bash
# 1. Start infrastructure (Kafka + MySQL)
docker-compose up -d zookeeper kafka mysql

# 2. Run notification-api
cd notification-api
mvn spring-boot:run

# 3. Run notification-consumer (new terminal)
cd notification-consumer
mvn spring-boot:run

# 4. Full stack (after building JARs)
docker-compose up -d
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/notifications | Send a notification |
| GET | /api/notifications | List all (paginated) |
| GET | /api/notifications/{id} | Get by ID |
| GET | /api/notifications/user/{userId} | Get by user |

Swagger UI: http://localhost:8080/swagger-ui.html

## Kafka Topics

| Topic | Purpose | Priority |
|-------|---------|---------|
| notifications.high | OTP, payment alerts | Immediate |
| notifications.medium | Order updates | Seconds |
| notifications.low | Promotions | Batch |
| notifications.dlq | Failed after 3 retries | Manual review |

## Build Log

| Day | What was built |
|-----|---------------|
| Day 1 | Project structure, Maven multi-module setup, Docker Compose, Git |
| Day 2 | Database schema, JPA Entities, Enums |
| Day 3 | REST API controllers, Service layer, Repository |
| Day 4 | Kafka Producer integration |
| Day 5 | Kafka Consumers (Email, SMS, InApp) |
| Day 6 | Retry logic + Dead Letter Queue |
| Day 7 | WebSocket real-time updates |
| Day 8 | Angular Dashboard |
| Day 9 | Full Docker Compose + testing |
| Day 10 | Swagger docs + README polish |
