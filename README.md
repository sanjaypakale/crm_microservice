# CRM Microservices — Learning Project

A simple CRM system built with **Java 21**, **Spring Boot 3**, **Spring Cloud**, **PostgreSQL**, **Kafka**, and **Docker** to demonstrate core microservices patterns.

## High-Level Architecture

```mermaid
flowchart TB
    Client[Client / Postman] --> GW[API Gateway :8080]
    GW -->|Rate Limited| LS[Lead Service :8082]
    GW --> CS[Customer Service :8081]
    GW --> OS[Opportunity Service :8083]
    GW --> NS[Notification Service :8084]

    LS -->|OpenFeign + Circuit Breaker| CS
    OS -->|OpenFeign + Circuit Breaker| CS

    LS -->|LeadCreated| K[(Kafka)]
    CS -->|CustomerCreated| K
    OS -->|OpportunityCreated| K
    K -->|Consume Events| NS

    LS --> PDB1[(lead_db :5433)]
    CS --> PDB2[(customer_db :5432)]
    OS --> PDB3[(opportunity_db :5434)]
    NS --> PDB4[(notification_db :5435)]

    GW --> Redis[(Redis :6379)]
    GW --> Eureka[Eureka :8761]
    CS --> Eureka
    LS --> Eureka
    OS --> Eureka
    NS --> Eureka
    GW --> Config[Config Server :8888]
    CS --> Config
    LS --> Config
    OS --> Config
    NS --> Config
```

## Patterns Implemented

| Pattern | Implementation |
|---------|----------------|
| API Gateway | Spring Cloud Gateway routes all `/api/**` traffic |
| Service Discovery | Netflix Eureka — services register and discover each other |
| Centralized Config | Spring Cloud Config Server with native file repo |
| Database Per Service | Separate PostgreSQL instance per service |
| Circuit Breaker | Resilience4j on Feign calls to Customer Service |
| Retry | Resilience4j retry (3 attempts, exponential backoff) |
| Rate Limiting | Redis-backed `RequestRateLimiter` at Gateway (10 req/s, burst 20) |
| Event-Driven Architecture | Kafka topics for domain events |

## Project Structure

```
crm_microservice/
├── pom.xml                          # Parent Maven POM
├── docker-compose.yml               # PostgreSQL, Kafka, Redis, Zookeeper
├── config-repo/                     # Centralized configuration files
│   ├── application.yml
│   ├── api-gateway.yml
│   ├── customer-service.yml
│   ├── lead-service.yml
│   ├── opportunity-service.yml
│   └── notification-service.yml
├── eureka-server/                   # Service registry (8761)
├── config-server/                   # Config server (8888)
├── api-gateway/                     # API Gateway (8080)
├── customer-service/                # Customer CRUD (8081)
├── lead-service/                    # Lead management + conversion (8082)
├── opportunity-service/             # Sales opportunities (8083)
└── notification-service/            # Kafka consumer + notification log (8084)
```

## Database Schema

### customer_db — `customers`

| Column | Type | Notes |
|--------|------|-------|
| id | BIGSERIAL | PK |
| name | VARCHAR | NOT NULL |
| email | VARCHAR | UNIQUE, NOT NULL |
| phone | VARCHAR | |
| company | VARCHAR | |
| converted_from_lead_id | BIGINT | Set when converted from lead |
| created_at | TIMESTAMP | |

### lead_db — `leads`

| Column | Type | Notes |
|--------|------|-------|
| id | BIGSERIAL | PK |
| name | VARCHAR | NOT NULL |
| email | VARCHAR | NOT NULL |
| phone | VARCHAR | |
| company | VARCHAR | |
| source | VARCHAR | e.g. website, referral |
| status | VARCHAR | NEW, CONTACTED, CONVERTED |
| customer_id | BIGINT | Set after conversion |
| created_at | TIMESTAMP | |

### opportunity_db — `opportunities`

| Column | Type | Notes |
|--------|------|-------|
| id | BIGSERIAL | PK |
| title | VARCHAR | NOT NULL |
| description | TEXT | |
| amount | DECIMAL | NOT NULL |
| stage | VARCHAR | PROSPECTING … CLOSED_LOST |
| customer_id | BIGINT | NOT NULL |
| expected_close_date | TIMESTAMP | |
| created_at | TIMESTAMP | |

### notification_db — `notifications`

| Column | Type | Notes |
|--------|------|-------|
| id | BIGSERIAL | PK |
| event_type | VARCHAR | LeadCreated, CustomerCreated, etc. |
| message | VARCHAR | Human-readable notification text |
| recipient_email | VARCHAR | |
| entity_id | BIGINT | Related lead/customer/opportunity ID |
| status | VARCHAR | SENT, FAILED |
| created_at | TIMESTAMP | |

## Kafka Topics

| Topic | Publisher | Consumer | Event Payload |
|-------|-----------|----------|---------------|
| `lead-created` | Lead Service | Notification Service | leadId, name, email, source |
| `customer-created` | Customer Service | Notification Service | customerId, name, email, convertedFromLeadId |
| `opportunity-created` | Opportunity Service | Notification Service | opportunityId, title, amount, customerId |

## REST APIs (via Gateway :8080)

### Lead Service — `/api/leads`

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/leads` | Create a new lead |
| POST | `/api/leads/{id}/convert` | Convert lead to customer |
| GET | `/api/leads/{id}` | Get lead by ID |
| GET | `/api/leads` | List all leads |

### Customer Service — `/api/customers`

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/customers` | Create customer |
| GET | `/api/customers/{id}` | Get customer by ID |
| GET | `/api/customers` | List all customers |

### Opportunity Service — `/api/opportunities`

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/opportunities` | Create opportunity for customer |
| GET | `/api/opportunities/{id}` | Get opportunity by ID |
| GET | `/api/opportunities` | List all (optional `?customerId=`) |

### Notification Service — `/api/notifications`

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/notifications` | List all notifications |
| GET | `/api/notifications/{id}` | Get notification by ID |

## Service-to-Service Communication Flow

```
1. CREATE LEAD
   Client → Gateway → Lead Service → lead_db
                                  → Kafka (lead-created) → Notification Service

2. CONVERT LEAD TO CUSTOMER
   Client → Gateway → Lead Service
                    → OpenFeign → Customer Service → customer_db
                                              → Kafka (customer-created) → Notification Service
                    → Update lead status = CONVERTED

3. CREATE OPPORTUNITY
   Client → Gateway → Opportunity Service
                    → OpenFeign → Customer Service (validate customer exists)
                    → opportunity_db
                    → Kafka (opportunity-created) → Notification Service

4. VIEW NOTIFICATIONS
   Client → Gateway → Notification Service → notification_db
```

## Getting Started

### Prerequisites

- Java 21
- Maven 3.9+
- Docker & Docker Compose

### Step 1 — Start Infrastructure

```bash
docker compose up -d
```

This starts 4 PostgreSQL databases, Kafka, Zookeeper, and Redis.

### Step 2 — Build All Services

```bash
mvn clean install -DskipTests
```

### Step 3 — Start Services (in order)

```bash
# Terminal 1 — Eureka
cd eureka-server && mvn spring-boot:run

# Terminal 2 — Config Server (from project root so config-repo is found)
cd config-server && mvn spring-boot:run

# Terminal 3 — Customer Service
cd customer-service && mvn spring-boot:run

# Terminal 4 — Lead Service
cd lead-service && mvn spring-boot:run

# Terminal 5 — Opportunity Service
cd opportunity-service && mvn spring-boot:run

# Terminal 6 — Notification Service
cd notification-service && mvn spring-boot:run

# Terminal 7 — API Gateway
cd api-gateway && mvn spring-boot:run
```

### Step 4 — Test the Business Flow

```bash
# 1. Create Lead
curl -X POST http://localhost:8080/api/leads \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","email":"john@example.com","phone":"555-0100","company":"Acme Corp","source":"website"}'

# 2. Convert Lead to Customer (use lead id from step 1)
curl -X POST http://localhost:8080/api/leads/1/convert

# 3. Create Opportunity (use customer id from conversion)
curl -X POST http://localhost:8080/api/opportunities \
  -H "Content-Type: application/json" \
  -d '{"title":"Enterprise License","description":"Annual subscription","amount":50000,"customerId":1}'

# 4. View Notifications
curl http://localhost:8080/api/notifications
```

## Service Ports

| Service | Port |
|---------|------|
| API Gateway | 8080 |
| Customer Service | 8081 |
| Lead Service | 8082 |
| Opportunity Service | 8083 |
| Notification Service | 8084 |
| Eureka Server | 8761 |
| Config Server | 8888 |

## Monitoring Endpoints

- Eureka Dashboard: http://localhost:8761
- Actuator health: `http://localhost:<port>/actuator/health`
- Circuit breakers: `http://localhost:8082/actuator/circuitbreakers`

## Learning Notes

- **Feign + Resilience4j**: Circuit breaker and retry are on `CustomerIntegrationService` (separate bean so Spring AOP proxies work).
- **Config Server**: Run `config-server` from project root; it reads `./config-repo`.
- **Rate Limiting**: Gateway uses Redis token bucket — 10 requests/second per client IP with burst of 20.
- **Eventual Consistency**: Notifications are async via Kafka; the API returns before notifications are persisted.
