# PROJECT 1: Real-Time Notification Service
## Step 1: Requirements & Scope

---

## 🎯 What Are We Building?

A microservice-based notification system that:
- Accepts notification requests via REST API
- Publishes events to Kafka topics
- Multiple consumer services process and "deliver" notifications
- Real-time dashboard shows notifications as they flow through the system
- Failed notifications are retried via Dead Letter Queue

---

## 📋 FUNCTIONAL REQUIREMENTS

### FR-1: Notification API
- POST /api/notifications — Send a new notification
- GET /api/notifications — List all notifications (with pagination)
- GET /api/notifications/{id} — Get notification details + delivery status
- GET /api/notifications/user/{userId} — Get all notifications for a user

### FR-2: Notification Types
- EMAIL — Contains: to, subject, body
- SMS — Contains: phoneNumber, message
- IN_APP — Contains: userId, title, message, link

### FR-3: Priority Levels
- HIGH — Processed immediately (e.g., OTP, payment alerts)
- MEDIUM — Processed within seconds (e.g., order updates)
- LOW — Processed in batch (e.g., promotional)

### FR-4: Event Processing (Kafka)
- Producer: API service publishes notification events to Kafka
- Consumers: Separate consumers for EMAIL, SMS, IN_APP
- Each consumer simulates delivery (no real email/SMS — just logs + status update)

### FR-5: Delivery Status Tracking
- PENDING → PROCESSING → DELIVERED / FAILED
- Track timestamps at each stage
- Retry failed notifications (max 3 attempts)

### FR-6: Dead Letter Queue (DLQ)
- Notifications that fail 3 times → moved to DLQ topic
- DLQ dashboard shows failed notifications with error reason

### FR-7: Real-Time Dashboard (Angular + WebSocket)
- Live feed of notifications as they're processed
- Filter by type (EMAIL/SMS/IN_APP) and status
- Stats: total sent, delivered, failed, pending (counters)

---

## 📋 NON-FUNCTIONAL REQUIREMENTS

| Requirement | Target |
|-------------|--------|
| Throughput | Handle 100+ notifications/second |
| Latency | < 2 seconds from API call to "delivered" status |
| Retry | Max 3 retries with exponential backoff |
| Durability | No message loss (Kafka persistence) |
| Observability | Health checks via Spring Actuator |
| Containerized | Docker Compose — single command startup |

---

## 🚫 OUT OF SCOPE (Keeping it achievable)

- ❌ Actual email/SMS sending (we simulate delivery)
- ❌ User authentication (no login — open APIs for now)
- ❌ Multi-tenant / multi-org support
- ❌ Template engine for notification content
- ❌ Scheduling (send later) — can add as enhancement

---

## 🏗️ HIGH-LEVEL ARCHITECTURE

```
┌─────────────┐     ┌──────────────────┐     ┌─────────────────────────┐
│   Angular   │────▶│  Notification    │────▶│      Apache Kafka       │
│  Dashboard  │◀────│  API Service     │     │                         │
│  (WebSocket)│     │  (Spring Boot)   │     │  Topics:                │
└─────────────┘     └──────────────────┘     │  - notifications.high   │
                                              │  - notifications.medium │
                                              │  - notifications.low    │
                                              │  - notifications.dlq    │
                                              └───────────┬─────────────┘
                                                          │
                                    ┌─────────────────────┼──────────────────────┐
                                    ▼                     ▼                      ▼
                          ┌──────────────┐    ┌──────────────────┐   ┌──────────────┐
                          │ Email Consumer│    │  SMS Consumer    │   │InApp Consumer│
                          │ (simulated)  │    │  (simulated)     │   │(WebSocket)   │
                          └──────┬───────┘    └────────┬─────────┘   └──────┬───────┘
                                 │                     │                     │
                                 └─────────────────────┼─────────────────────┘
                                                       ▼
                                              ┌──────────────────┐
                                              │     MySQL DB     │
                                              │ (status tracking)│
                                              └──────────────────┘
```

---

## 🛠️ TECH STACK

| Layer | Technology |
|-------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 3.x |
| Messaging | Apache Kafka |
| Database | MySQL 8 |
| Real-time | WebSocket (STOMP) |
| Frontend | Angular 16+ |
| Containerization | Docker + Docker Compose |
| Build | Maven |
| API Docs | Swagger / SpringDoc OpenAPI |
| Monitoring | Spring Boot Actuator |

---

## 📂 PROJECT STRUCTURE (Microservices)

```
notification-service/
├── notification-api/          ← REST API + Kafka Producer
│   └── src/main/java/
├── notification-consumer/     ← Kafka Consumers (email, sms, in-app)
│   └── src/main/java/
├── notification-dashboard/    ← Angular frontend
│   └── src/app/
├── docker-compose.yml         ← Kafka + Zookeeper + MySQL + Services
└── README.md
```

---

## ✅ ACCEPTANCE CRITERIA (How we know it's DONE)

1. [ ] Can send a notification via POST API and see it appear in Kafka
2. [ ] Consumer picks it up, updates status to DELIVERED in DB
3. [ ] If consumer throws error, notification retries up to 3 times
4. [ ] After 3 failures, notification lands in DLQ
5. [ ] Angular dashboard shows live notification feed via WebSocket
6. [ ] Dashboard shows stats: total, delivered, failed, pending
7. [ ] `docker-compose up` starts everything with zero manual setup
8. [ ] Swagger UI available at /swagger-ui.html
9. [ ] README has architecture diagram + setup instructions

---

## 🗓️ BUILD PLAN (Step by Step)

| Step | What We Build | Estimated Time |
|------|---------------|---------------|
| Step 2 | Architecture decisions + detailed design | 30 min |
| Step 3 | Project setup (Spring Initializr + Docker Compose base) | 1 hr |
| Step 4 | Database schema design | 30 min |
| Step 5 | REST API (CRUD for notifications) | 2 hrs |
| Step 6 | Kafka Producer integration | 1.5 hrs |
| Step 7 | Kafka Consumers (email, sms, in-app) | 2 hrs |
| Step 8 | Retry logic + Dead Letter Queue | 1.5 hrs |
| Step 9 | WebSocket integration | 1 hr |
| Step 10 | Angular Dashboard | 2-3 hrs |
| Step 11 | Docker Compose (full stack) | 1 hr |
| Step 12 | Swagger + README + Resume bullet | 1 hr |

**Total: ~14 hours**

---

## 🎤 INTERVIEW TALKING POINTS (Prepare These)

After building this project, you'll be able to answer:

1. "Explain Kafka producer-consumer architecture"
2. "How do you handle failed messages? What's a DLQ?"
3. "How would you scale this to handle 10,000 notifications/sec?"
4. "Why Kafka over RabbitMQ for this use case?"
5. "How does WebSocket work for real-time updates?"
6. "Walk me through what happens when a notification is sent"

---

## NEXT STEP

→ Proceed to **Step 2: Architecture & Detailed Design**

When you're ready, say "let's go to step 2" and I'll walk you through:
- Kafka topic design decisions
- Database schema (ER diagram)
- API contract (request/response formats)
- Consumer error handling strategy
