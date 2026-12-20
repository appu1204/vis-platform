# VIS — Verification Integration System

A microservices-based **Customer Onboarding, KYC & Bank Verification Platform** built with **Java 21** and **Spring Boot**.

## How This System Helps

Financial applications (such as **lending/loan platforms** or **digital banks**) must verify a user's identity and bank account ownership before approving loans or disbursing funds. Building and maintaining separate integrations for user rules, document KYC, bank verification, retries, and compliance auditing inside every product slows teams down and creates tight vendor coupling.

**VIS solves this as a plug-and-play verification middleware:**
- **Single Integration Point:** Client apps call one unified REST API and receive async status callbacks (`APPROVED` / `REJECTED`).
- **Fail-Fast Pipeline:** Validates user eligibility before calling paid/external APIs, enforces KYC before bank verification, and prevents duplicate requests via idempotency.
- **Zero Vendor Lock-In:** Provider adapters (`Stripe` / `Mock`) can be swapped for any regional KYC or banking API without changing core business services.

---

## Architecture & Flow

```mermaid
flowchart LR
    C["Finance / Bank App"] -->|"1. POST /v1/verifications"| GW["API Gateway :8080"]
    GW --> ORCH["Orchestrator :8084"]

    ORCH -->|"2. Validate + Customer"| UVS["User Validation :8081"]
    ORCH -->|"3. Create KYC Link"| KYC["KYC Service :8082"]
    ORCH -->|"5. Verify Bank & Name Match"| BANK["Bank Validation :8083"]

    UVS & KYC & BANK -->|"Adapter + Resilience4j"| EXT["Stripe Test API / Mock"]
    EXT -->|"4. Async Webhooks"| WH["Webhook Service :8085"]
    WH -->|"Kafka Events"| ORCH
    ORCH -->|"Kafka Audit Events"| AUD["Audit & Notification :8086"]
    AUD -->|"6. Final Decision Webhook"| C
```

### Verification Flow
1. **User Validation:** Client sends borrower details -> VIS validates rules (age >= 18, country, blocklist, duplicates) -> creates external Customer (`cus_...`).
2. **KYC Verification:** VIS generates a hosted KYC link (`kycUrl`) via Stripe Identity -> user completes ID check -> webhook marks case `KYC_VERIFIED`.
3. **Bank Validation:** Unlocked only after `KYC_VERIFIED` -> verifies bank account & microdeposits via SetupIntent -> checks holder name matches KYC output.
4. **Approval & Audit:** VIS records an immutable audit trail and sends the `APPROVED` / `REJECTED` callback to the client app.

---

## Tech Stack

- **Language & Runtime:** Java 21 (Records, Virtual Threads ready)
- **Framework:** Spring Boot 3.x, Spring Cloud (API Gateway, Netflix Eureka)
- **Database:** MySQL 8 (Database-per-Service)
- **Messaging:** Apache Kafka
- **Resilience:** Resilience4j (`@CircuitBreaker`, `@Retry`)
- **External Sandbox:** Stripe Test Mode (`Customers`, `Identity`, `SetupIntents`) + `Mock` adapters

---

## Microservices

| Service | Port | Database | Role |
|---|---|---|---|
| `eureka-server` | `8761` | — | Service discovery & registry |
| `api-gateway` | `8080` | — | Routing, API key & correlation ID filters |
| `user-validation-service` | `8081` | `vis_user_db` | User rule validation & customer creation |
| `kyc-service` | `8082` | `vis_kyc_db` | KYC adapter (`Stripe Identity` / `Mock`) |
| `bank-validation-service` | `8083` | `vis_bank_db` | Bank verification (`SetupIntent` / `Mock`) & name match |
| `verification-orchestrator-service` | `8084` | `vis_orchestrator_db` | State machine, idempotency & workflow orchestration |
| `webhook-service` | `8085` | `vis_webhook_db` | Webhook signature verification, deduplication & Kafka producer |
| `audit-notification-service` | `8086` | `vis_audit_db` | Compliance audit log & client webhook callbacks |

---

## Quick Start

### Prerequisites
- Java 21 & Maven 3.9+
- Docker & Docker Compose
- Stripe Test API key (`sk_test_...`) & [Stripe CLI](https://docs.stripe.com/stripe-cli) *(or run with `mock` provider mode)*

### 1. Set Environment Variables
```bash
cp .env.example .env
# Add STRIPE_SECRET_KEY and STRIPE_WEBHOOK_SECRET in .env (never commit .env)
```

### 2. Start MySQL & Kafka
```bash
docker compose up -d
```

### 3. Build & Run
```bash
mvn clean compile
```
Start `eureka-server` (`8761`) first, then the core microservices, `verification-orchestrator-service`, and `api-gateway` (`8080`).

### 4. Forward Webhooks Locally
```bash
stripe listen --forward-to localhost:8085/webhooks/stripe
```
