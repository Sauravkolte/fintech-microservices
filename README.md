# 🏦 Fintech Microservices Platform

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.0-brightgreen?style=for-the-badge&logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue?style=for-the-badge&logo=postgresql)
![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-3.8-black?style=for-the-badge&logo=apachekafka)
![Redis](https://img.shields.io/badge/Redis-7-red?style=for-the-badge&logo=redis)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker)

**A production-grade, event-driven banking platform built with Spring Boot microservices.**

[Architecture](#-architecture) • [Services](#-services) • [Getting Started](#-getting-started) • [API Reference](#-api-reference) • [Tech Stack](#-tech-stack)

</div>

---

## 📐 Architecture

```
                        ┌─────────────────────────────────────────────────────┐
                        │                  CLIENT (Postman / App)              │
                        └────────────────────────┬────────────────────────────┘
                                                 │ HTTPS
                        ┌────────────────────────▼────────────────────────────┐
                        │              API GATEWAY  :8080                      │
                        │   JWT Validation · Routing · Circuit Breaker         │
                        │   Request Logging · Rate Limiting (Redis)            │
                        └──┬──────┬──────┬──────┬──────┬──────┬──────┬───────┘
                           │      │      │      │      │      │      │
              ┌────────────▼─┐ ┌──▼──┐ ┌▼────┐ ┌▼───┐ ┌▼───┐ ┌▼──┐ ┌▼──────┐
              │ Auth :8081   │ │Acct │ │ Txn │ │KYC │ │Lend│ │Ntf│ │Audit │
              │              │ │8082 │ │8083 │ │8086│ │8087│ │8085│ │8089  │
              └──────────────┘ └──┬──┘ └──┬──┘ └────┘ └────┘ └───┘ └──────┘
                                  │       │
                        ┌─────────▼───────▼──────────────────────────────────┐
                        │                  Apache Kafka                        │
                        │  account-events · txn-events · kyc-events · loan-events │
                        └────────────────────────────────────────────────────┘
                                  │
                        ┌─────────▼──────────────────────────────────────────┐
                        │           PostgreSQL (Database per Service)          │
                        │  auth_db · account_db · transaction_db · kyc_db     │
                        │  lending_db · audit_db                               │
                        └────────────────────────────────────────────────────┘
```

---

## 🔧 Services

| Service | Port | Description | Database | Pattern |
|---|---|---|---|---|
| **API Gateway** | 8080 | JWT validation, routing, circuit breaker | Redis | Gateway |
| **Auth Service** | 8081 | Registration, login, JWT issuance | auth_db | Stateless JWT |
| **Account Service** | 8082 | Bank account management, balance | account_db | Event-driven |
| **Transaction Service** | 8083 | Fund transfers, idempotency | transaction_db | Saga |
| **Notification Service** | 8085 | SMS/Email alerts via Kafka | — | Event Consumer |
| **KYC Service** | 8086 | Identity verification, compliance | kyc_db | Workflow |
| **Lending Service** | 8087 | Loan applications, EMI calculation | lending_db | Domain |
| **Audit Service** | 8089 | Immutable audit logs, compliance | audit_db | Event Sourcing |

---

## 🚀 Getting Started

### Prerequisites

| Tool | Version | Download |
|---|---|---|
| Java JDK | 17+ | [adoptium.net](https://adoptium.net) |
| Apache Maven | 3.9+ | [maven.apache.org](https://maven.apache.org) |
| Docker Desktop | Latest | [docker.com](https://docker.com) |
| Git | Latest | [git-scm.com](https://git-scm.com) |

### 1. Clone the Repository

```bash
git clone https://github.com/Sauravkolte/fintech-microservices.git
cd fintech-microservices
```

### 2. Start Infrastructure

```bash
# Start PostgreSQL, Redis, Kafka, Zookeeper, Kafka UI
docker compose -f docker-compose.infra.yml up -d

# Verify all containers are running
docker compose -f docker-compose.infra.yml ps
```

Expected output:
```
fintech-postgres    Up (healthy)   0.0.0.0:5435->5432/tcp
fintech-redis       Up (healthy)   0.0.0.0:6379->6379/tcp
fintech-zookeeper   Up             2181/tcp
fintech-kafka       Up             0.0.0.0:9092->9092/tcp
fintech-kafka-ui    Up             0.0.0.0:8090->8080/tcp
```

### 3. Configure Environment

```bash
cp .env.example .env
# Edit .env and fill in your values
```

### 4. Build All Services

```bash
mvn clean install -DskipTests
```

### 5. Start Services

Open a separate terminal for each service:

```bash
# Terminal 1
cd api-gateway && mvn spring-boot:run

# Terminal 2
cd auth-service && mvn spring-boot:run

# Terminal 3
cd account-service && mvn spring-boot:run

# Terminal 4
cd transaction-service && mvn spring-boot:run

# Terminal 5
cd notification-service && mvn spring-boot:run

# Terminal 6
cd kyc-service && mvn spring-boot:run

# Terminal 7
cd lending-service && mvn spring-boot:run

# Terminal 8
cd audit-service && mvn spring-boot:run
```

### 6. Verify All Services

```bash
curl http://localhost:8080/actuator/health   # API Gateway
curl http://localhost:8081/actuator/health   # Auth
curl http://localhost:8082/actuator/health   # Account
curl http://localhost:8083/actuator/health   # Transaction
curl http://localhost:8085/actuator/health   # Notification
curl http://localhost:8086/actuator/health   # KYC
curl http://localhost:8087/actuator/health   # Lending
curl http://localhost:8089/actuator/health   # Audit
```

---

## 📡 API Reference

All requests go through the **API Gateway on port 8080**.

### Authentication

#### Register
```http
POST /v1/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePass@123",
  "fullName": "John Doe"
}
```

#### Login
```http
POST /v1/auth/token
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePass@123"
}
```

Response:
```json
{
  "status": 200,
  "data": {
    "accessToken": "eyJhbGci...",
    "refreshToken": "eyJhbGci...",
    "expiresIn": 900,
    "userId": "uuid"
  }
}
```

### Accounts

> All account endpoints require `Authorization: Bearer <token>` header.

```http
POST   /v1/accounts                    # Create account
GET    /v1/accounts                    # List my accounts
GET    /v1/accounts/{id}               # Get account details
GET    /v1/accounts/{id}/balance       # Get balance
DELETE /v1/accounts/{id}               # Close account
```

### Transactions

> Requires `Idempotency-Key` header to prevent duplicate transfers.

```http
POST /v1/transactions
Authorization: Bearer <token>
Idempotency-Key: unique-key-123
Content-Type: application/json

{
  "sourceAccountId": "uuid",
  "destinationAccountId": "uuid",
  "amount": 500.00,
  "currency": "INR",
  "description": "Rent payment"
}
```

### KYC

```http
POST /v1/kyc          # Submit KYC documents
GET  /v1/kyc/status   # Check KYC status
```

### Loans

```http
POST /v1/loans        # Apply for loan
GET  /v1/loans        # My loan applications
GET  /v1/loans/{id}   # Loan details
```

### Audit

```http
GET /v1/audit/entity/{entityId}   # Audit trail by entity
GET /v1/audit/user/{userId}       # Audit trail by user
```

---

## 🏗️ Tech Stack

### Core
| Technology | Version | Purpose |
|---|---|---|
| Java | 17 LTS | Primary language |
| Spring Boot | 3.4.0 | Application framework |
| Spring Cloud Gateway | 2024.0.0 | API Gateway, routing |
| Spring Security | 6.x | Authentication |
| Spring Data JPA | 3.4.0 | Database ORM |

### Data & Messaging
| Technology | Version | Purpose |
|---|---|---|
| PostgreSQL | 15 | Primary database (per service) |
| Redis | 7 | Token blacklist, rate limiting |
| Apache Kafka | 3.8 | Event streaming |
| Flyway | Latest | Database migrations |

### Security
| Technology | Purpose |
|---|---|
| JWT (jjwt 0.12.3) | Stateless authentication |
| BCrypt | Password hashing |
| Spring Security | Authorization |

### DevOps
| Technology | Purpose |
|---|---|
| Docker Compose | Local infrastructure |
| Maven | Build tool |
| Lombok | Boilerplate reduction |

---

## 🏛️ Design Patterns

### Saga Pattern (Transaction Service)
Distributed fund transfers use the Saga orchestration pattern with compensation:

```
1. Create PENDING transaction record
2. Debit source account
3. Credit destination account
   ↓ if credit fails
4. COMPENSATE: Credit source back
5. Mark FAILED
   ↓ if success
5. Mark COMPLETED
6. Publish Kafka event
```

### Database per Service
Each service owns its own isolated database — no shared schemas, no cross-service joins.

```
auth_db        → User accounts, roles
account_db     → Bank accounts, balances
transaction_db → Transaction history
kyc_db         → KYC verification records
lending_db     → Loan applications
audit_db       → Immutable audit logs
```

### Event-Driven Architecture
Services communicate asynchronously via Kafka topics:

| Topic | Producer | Consumers |
|---|---|---|
| `account-events` | Account Service | Notification, Audit |
| `txn-events` | Transaction Service | Notification, Audit |
| `kyc-events` | KYC Service | Audit |
| `loan-events` | Lending Service | Audit |

### Idempotency
Every fund transfer requires a unique `Idempotency-Key` header. Duplicate requests return the cached result — preventing double charges even on network retries.

---

## 🔒 Security

- **JWT tokens** with 15-minute expiry (access) + 7-day refresh tokens
- **BCrypt** password hashing (cost factor 10)
- **Token blacklisting** via Redis on logout
- **X-User-Id injection** — Gateway validates JWT and injects user identity; downstream services never trust request bodies for user identity
- **mTLS-ready** service mesh configuration
- **PCI-DSS 4.0.1** compliant architecture
- **GDPR** — each service owns only the data it needs

---

## 📁 Project Structure

```
fintech-microservices/
├── api-gateway/                    # Spring Cloud Gateway
│   └── src/main/java/com/fintech/gateway/
│       ├── config/RouteConfig.java
│       ├── filter/AuthenticationFilter.java
│       ├── filter/RequestLoggingFilter.java
│       └── util/JwtUtil.java
├── auth-service/                   # Authentication & JWT
├── account-service/                # Bank Account Management
├── transaction-service/            # Fund Transfers (Saga)
├── notification-service/           # Event-driven Notifications
├── kyc-service/                    # KYC Verification
├── lending-service/                # Loan Management
├── audit-service/                  # Immutable Audit Logs
├── common/                         # Shared utilities
├── scripts/
│   └── db/init.sql                 # Database initialization
├── docker-compose.infra.yml        # Infrastructure setup
├── pom.xml                         # Root Maven POM
└── .env.example                    # Environment template
```

---

## 🐳 Docker Infrastructure

```yaml
Services:
  postgres:   PostgreSQL 15    → localhost:5435
  redis:      Redis 7          → localhost:6379
  zookeeper:  CP Zookeeper 7.5 → localhost:2181
  kafka:      CP Kafka 7.5     → localhost:9092
  kafka-ui:   Kafka UI         → localhost:8090
```

**Kafka UI Dashboard:** [http://localhost:8090](http://localhost:8090)

### Useful Commands

```bash
# Start infrastructure
docker compose -f docker-compose.infra.yml up -d

# Stop infrastructure
docker compose -f docker-compose.infra.yml down

# Stop and wipe all data (fresh start)
docker compose -f docker-compose.infra.yml down -v

# View logs
docker logs fintech-kafka -f
docker logs fintech-postgres -f

# Connect to PostgreSQL
docker exec -it fintech-postgres psql -U fintech -c "\l"

# Ping Redis
docker exec -it fintech-redis redis-cli -a devpassword123 ping
```

---

## 🌿 Git Branching Strategy

```
main          ← production-ready code only
develop       ← integration branch
feature/*     ← individual service branches
  └── feature/api-gateway
  └── feature/auth-service
  └── feature/account-service
  └── ...
```

**Commit convention:**
```
feat(service-name): description    # new feature
fix(service-name): description     # bug fix
chore: description                 # tooling/config
```

---

## 🗺️ Roadmap

- [ ] Fraud Detection Service (ML-based scoring)
- [ ] Credit Scoring Service
- [ ] Kubernetes deployment manifests
- [ ] GitHub Actions CI/CD pipeline
- [ ] Swagger / OpenAPI 3.0 documentation
- [ ] Distributed tracing (OpenTelemetry + Jaeger)
- [ ] Centralized logging (ELK Stack)
- [ ] Service mesh (Istio)

---

## 📋 Compliance

This architecture is designed with the following regulatory frameworks in mind:

- **PCI-DSS 4.0.1** — Network segmentation, encryption, secure coding
- **DORA** — Resilience, incident response, third-party oversight
- **GDPR** — Data minimization, purpose limitation, erasure workflows
- **AML/KYC** — FATF recommendations, transaction monitoring
- **BSA** — Bank Secrecy Act compliance for US operations

---

## 👤 Author

**Saurav Kolte**

[![GitHub](https://img.shields.io/badge/GitHub-Sauravkolte-black?style=flat&logo=github)](https://github.com/Sauravkolte)

---

<div align="center">

⭐ **Star this repo if you found it useful!** ⭐

Built with ☕ Java and Spring Boot

</div>
