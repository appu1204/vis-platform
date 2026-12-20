# VIS — Verification Integration System

A plug-and-play, microservices-based **Customer Onboarding, KYC & Bank Account Verification Middleware** built with **Java, Spring Boot, MySQL, Apache Kafka, Netflix Eureka, and Resilience4j**.

VIS acts as a decoupled verification layer between client applications (such as a **Finance / Loan App** or **Bank Portal**) and external identity/banking providers (such as **Stripe Identity** and **Stripe SetupIntents** in Test Mode, or swappable mock/regional providers).

---

## Business Problem & Use Case

When a **Finance / Lending Application** wants to approve a loan for a borrower, it cannot disburse funds or auto-debit repayments without verifying:
1. **User Eligibility & Uniqueness:** Valid age (>= 18), supported region, and not duplicate/blocklisted.
2. **Identity Verification (KYC):** Government ID + selfie verification offloaded to a compliant external provider (never storing raw ID images in internal databases).
3. **Bank Account Ownership & Validation:** Confirming the payout/repayment bank account is active and belongs to the KYC-verified user.
4. **Compliance Audit Trail:** Recording an immutable history of every verification step and decision.

Instead of each client app building and maintaining these integrations directly, clients integrate **VIS** via clean REST endpoints and receive asynchronous status callbacks.

---

## High-Level Architecture

```mermaid
flowchart TB
    CLIENT["Finance App / Bank Client\n(or Postman)"] -->|"REST API\n(Idempotency-Key)"| GW["api-gateway :8080"]
    GW -.->|"Service Discovery"| EUR["eureka-server :8761"]

    GW --> ORCH["verification-orchestrator-service :8084\n(Saga State Machine + MySQL)"]

    ORCH -->|"1. Validate User + Create Customer"| UVS["user-validation-service :8081"]
    ORCH -->|"2. Create KYC Session"| KYC["kyc-service :8082"]
    ORCH -->|"3. Verify Bank (only after KYC_VERIFIED)"| BANK["bank-validation-service :8083"]

    UVS -->|"POST /v1/customers"| STRIPE["External Provider\n(Stripe Test Mode / Mock Adapter)"]
    KYC -->|"POST /v1/identity/verification_sessions"| STRIPE
    BANK -->|"POST /v1/setup_intents + verify_microdeposits"| STRIPE

    STRIPE -->|"Async Webhooks"| WH["webhook-service :8085"]
    WH -->|"vis.webhook.events"| KAFKA["Apache Kafka"]
    KAFKA --> ORCH
    ORCH -->|"vis.lifecycle.events"| KAFKA
    KAFKA --> AUD["audit-notification-service :8086"]
    AUD -->|"Final Callback: APPROVED / REJECTED"| CLIENT
```

---

## End-to-End Verification Flow

1. **User Validation (`user-validation-service`):**
   - Validates input format, age (`>= 18`), supported country, blocklist, and duplicates.
   - Creates a Stripe Customer (`POST /v1/customers` -> `cus_...`) via the `CustomerProvider` adapter.
2. **KYC Verification (`kyc-service`):**
   - Creates a Stripe Identity VerificationSession (`POST /v1/identity/verification_sessions` linked with `related_customer=cus_...`).
   - Returns a hosted `kycUrl` (`https://verify.stripe.com/start/...`) for user ID verification.
   - Receives completion via webhook (`identity.verification_session.verified`) or sync endpoint (`GET /v1/identity/verification_sessions/{id}?expand[]=verified_outputs`).
3. **Bank Account Validation (`bank-validation-service`):**
   - Guarded by the orchestrator so it runs **only after `KYC_VERIFIED`**.
   - Creates & confirms a `SetupIntent` (`us_bank_account`) for `cus_...` and verifies microdeposits (`POST /v1/setup_intents/{id}/verify_microdeposits`).
   - Cross-checks account holder name against KYC-verified details.
4. **Approval & Audit (`audit-notification-service`):**
   - Consumes Kafka lifecycle events, persists an immutable audit trail, and notifies the client app with the final `APPROVED` / `REJECTED` decision.

---

## Microservices & Infrastructure Map

| Service / Component | Port | MySQL Schema | Responsibility |
|---|---|---|---|
| **MySQL 8** | `3306` | `vis_*_db` | Isolated schema per microservice |
| **Apache Kafka** | `9092` | — | Async events (`vis.webhook.events`, `vis.lifecycle.events`) |
| `eureka-server` | `8761` | — | Netflix Eureka service registry |
| `api-gateway` | `8080` | — | Spring Cloud Gateway, routing, API key & correlation ID filters |
| `user-validation-service` | `8081` | `vis_user_db` | User validation rules, blocklist, `CustomerProvider` |
| `kyc-service` | `8082` | `vis_kyc_db` | `KycProvider` (`StripeIdentityProvider` / `MockKycProvider`) |
| `bank-validation-service` | `8083` | `vis_bank_db` | `BankVerificationProvider` (`StripeSetupIntentProvider` / `MockBankProvider`) |
| `verification-orchestrator-service` | `8084` | `vis_orchestrator_db` | Saga state machine, idempotency, service orchestration |
| `webhook-service` | `8085` | `vis_webhook_db` | Webhook signature verification, event deduplication, Kafka producer |
| `audit-notification-service` | `8086` | `vis_audit_db` | Compliance audit logs & outbound client callbacks |

---

## Tech Stack & Engineering Patterns

- **Language & Framework:** Java 17+, Spring Boot 3.x, Spring Cloud (Gateway, Netflix Eureka)
- **Database:** MySQL 8 (Database-per-Service pattern with Spring Data JPA)
- **Messaging:** Apache Kafka (Event-driven webhook & audit propagation)
- **Fault Tolerance:** Resilience4j (`@CircuitBreaker`, `@Retry` with exponential backoff, fallbacks)
- **Extensibility:** Strategy / Adapter pattern (`CustomerProvider`, `KycProvider`, `BankVerificationProvider`) controlled via configuration properties (`stripe` vs `mock`), making it easy to plug in regional providers (e.g., Sumsub, Persona, Cashfree, Setu) without modifying core services.

---

## Project Structure

```text
vis-platform/
├── pom.xml
├── docker-compose.yml
├── .env.example
├── infra/mysql/init.sql
├── postman/vis-platform.postman_collection.json
├── vis-common/
├── eureka-server/
├── api-gateway/
├── user-validation-service/
├── kyc-service/
├── bank-validation-service/
├── verification-orchestrator-service/
├── webhook-service/
└── audit-notification-service/
```

---

## Getting Started (Local Development)

### Prerequisites
- Java 21 & Maven 3.9+
- Docker & Docker Compose
- Postman
- *(Optional)* Stripe Test Mode account (`sk_test_...`) & [Stripe CLI](https://docs.stripe.com/stripe-cli) for local webhooks

### 1. Configure Environment Variables
Copy `.env.example` to `.env` (never commit `.env` or real API keys):

```bash
cp .env.example .env
```

Set your Stripe Test Mode keys in `.env` (or switch provider configs to `mock` for offline testing):

```env
STRIPE_SECRET_KEY=sk_test_your_test_key_here
STRIPE_WEBHOOK_SECRET=whsec_your_webhook_secret_here
```

### 2. Start Infrastructure (MySQL & Kafka)
```bash
docker compose up -d
```

### 3. Build & Run Services
Build the multi-module project:
```bash
mvn clean compile
```

Start services in order:
1. `eureka-server` (`8761`) — verify dashboard at `http://localhost:8761`
2. Core services: `user-validation-service` (`8081`), `kyc-service` (`8082`), `bank-validation-service` (`8083`)
3. `webhook-service` (`8085`), `verification-orchestrator-service` (`8084`), `audit-notification-service` (`8086`)
4. `api-gateway` (`8080`)

### 4. Local Webhook Forwarding (Stripe CLI)
```bash
stripe listen --forward-to localhost:8085/webhooks/stripe
```

---

## Testing with Postman

Import the collection from `postman/vis-platform.postman_collection.json` to test:
- **Standalone service tests** (e.g., `POST http://localhost:8081/internal/users/validate`, `POST http://localhost:8082/internal/kyc/sessions`)
- **End-to-end verification flow** via API Gateway (`http://localhost:8080/v1/verifications`)

---

## Git Workflow & Security Practices

- **Branching (GitHub Flow):** Keep `main` clean and buildable; develop each microservice on a dedicated branch (`feat/user-validation-service`, `feat/kyc-service`, etc.) and merge via PR.
- **Secrets Protection:** All API keys are injected via environment variables (`${STRIPE_SECRET_KEY:}`). `.env` and local overrides are excluded via `.gitignore`.
- **PII Hygiene:** Raw government ID images are never persisted internally; audit logs store masked references and provider session IDs only.
