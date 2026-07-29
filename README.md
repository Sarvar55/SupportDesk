# 🎫 SupportDesk

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4+-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Architecture](https://img.shields.io/badge/Architecture-Hexagonal%20%2F%20Clean-blue.svg)](https://en.wikipedia.org/wiki/Hexagonal_architecture_(software))
[![Database](https://img.shields.io/badge/PostgreSQL-17-blue.svg)](https://www.postgresql.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

**SupportDesk** is a modern, enterprise-grade RESTful Support Ticket System built with Java 17, Spring Boot, PostgreSQL, and strict **Hexagonal Architecture (Ports and Adapters)** principles. 

Designed for high reliability, maintainability, and clean separation of concerns, the core business domain operates completely isolated from external frameworks, persistence layers, and HTTP controllers.

---

## 🌟 Key Features

- 🏗️ **Hexagonal Architecture (Clean Architecture)**: Complete decoupling of business logic from infrastructure using Inbound & Outbound Ports.
- 🎟️ **Support Ticket Lifecycle Management**: Strict state transition validation (`OPEN` ➔ `IN_PROGRESS` ➔ `WAITING_CUSTOMER` ➔ `RESOLVED` ➔ `CLOSED`).
- ⏱️ **SLA & Automated Escalations**: Priority-based resolution deadlines (Urgent, High, Medium, Low) backed by background scheduled jobs.
- 🤖 **Smart Assignment Strategy**: Pluggable agent workload distribution pattern (Default: *Least-Loaded Agent* strategy).
- 🔐 **Stateless Security & RBAC**: JWT-based authentication with fine-grained Role-Based Access Control (`CUSTOMER`, `AGENT`, `ADMIN`).
- 📌 **Header-Based API Versioning**: Native Spring framework header versioning via `X-VERSION-API`.
- 🛡️ **Hardened Containerization**: Non-root Alpine JRE execution, multi-stage build, and Compose orchestration.

---

## 🏛️ System Architecture

The domain layer contains zero framework dependencies (`jakarta.*`, `org.springframework.*`, `org.hibernate.*`). All interaction with external tools happens through ports.

```
       ┌─────────────────────────────────────────────────────────────┐
       │                 Inbound Adapters (Driving)                  │
       │     REST Controllers   │   JWT Auth   │   SLA Cron Job      │
       └──────────────────────────────┬──────────────────────────────┘
                                      │
                                      ▼
                        ┌───────────────────────────┐
                        │   Inbound Ports (Use Case)│
                        └─────────────┬─────────────┘
                                      │
                                      ▼
       ┌─────────────────────────────────────────────────────────────┐
       │                       CORE DOMAIN                           │
       │    Entities (Ticket, User, Comment) │ Domain Services       │
       └──────────────────────────────┬──────────────────────────────┘
                                      │
                                      ▼
                        ┌───────────────────────────┐
                        │ Output Ports (Repository) │
                        └─────────────┬─────────────┘
                                      │
                                      ▼
       ┌─────────────────────────────────────────────────────────────┐
       │                Outbound Adapters (Driven)                   │
       │   PostgreSQL / JPA   │   BCrypt Password  │  Assignment     │
       └──────────────────────────────┴──────────────────────────────┘
```

---

## 🛠️ Tech Stack & Dependencies

| Layer | Technology / Tool |
|---|---|
| **Language & SDK** | Java 17 (OpenJDK) |
| **Framework** | Spring Boot 3.4+, Spring Security 6+ |
| **Database & Migration** | PostgreSQL 17, Flyway Database Migrations |
| **Security & Auth** | JJWT (JSON Web Token), BCrypt Password Encoder |
| **Containerization** | Docker, Docker Compose (Multi-stage build) |
| **Documentation & Quality** | OpenAPI 3.0 (Swagger UI), ArchUnit, JUnit 5, Mockito |

---

## 🚀 Quick Start (Docker Compose)

The easiest way to run SupportDesk with a pre-configured PostgreSQL instance:

### 1. Clone & Setup Environment
```bash
git clone git@github.com:Sarvar55/SupportDesk.git
cd SupportDesk/supportdesk
cp .env.example .env
```

### 2. Start Application
```bash
docker compose up --build -d
```

Access the service endpoints:
- **Swagger API Docs**: `http://localhost:8080/swagger-ui.html`
- **Health Check**: `http://localhost:8080/actuator/health`

### 3. Stop Application
```bash
docker compose down
```

---

## 💻 Local Development

Ensure PostgreSQL is running locally (or start via `docker compose up -d postgres`), then execute:

```bash
export JWT_SECRET="your-32-byte-secret-key-minimum-length-here"
export SUPPORTDESK_BOOTSTRAP_ADMIN_EMAIL="admin@supportdesk.com"
export SUPPORTDESK_BOOTSTRAP_ADMIN_PASSWORD="AdminSecurePassword123!"

./mvnw spring-boot:run
```

---

## 📡 API Endpoints Overview

| Method | Endpoint | Version | Auth Required | Description |
|---|---|---|---|---|
| `POST` | `/api/auth/register` | 1.0 | Public | Register a new customer user |
| `POST` | `/api/auth/login` | 1.0 | Public | Authenticate user & get JWT token |
| `POST` | `/api/tickets` | 1.0 | Customer/Admin | Create a support ticket |
| `GET` | `/api/tickets` | 1.0 | Authenticated | List tickets (filtered by user role) |
| `PATCH` | `/api/tickets/{id}/assignment/automatic` | 1.0 | Agent/Admin | Auto-assign ticket using least-loaded algorithm |
| `PATCH` | `/api/tickets/{id}/status` | 1.0 | Agent/Admin | Update ticket lifecycle status |
| `POST` | `/api/tickets/{id}/comments` | 1.0 | Authenticated | Add a comment to ticket thread |
| `PATCH` | `/api/admin/users/{id}/role` | 1.0 | Admin | Upgrade user roles (`CUSTOMER` ➔ `AGENT` / `ADMIN`) |

> **Header Note**: All requests accept optional `X-VERSION-API: 1.0` and require `Authorization: Bearer <token>` for protected routes.

---

## ⚙️ Environment Variables

| Variable | Description | Default Value |
|---|---|---|
| `DB_URL` | PostgreSQL JDBC Connection URL | `jdbc:postgresql://localhost:5432/supportdesk` |
| `DB_USERNAME` | PostgreSQL User | `supportdesk` |
| `DB_PASSWORD` | PostgreSQL Password | `supportdesk` |
| `JWT_SECRET` | Secret key for signing JWT tokens | *Required in Prod* |
| `JWT_EXPIRATION` | Expiration time for JWT tokens | `PT2H` (2 Hours) |
| `SUPPORTDESK_BOOTSTRAP_ADMIN_EMAIL` | Auto-bootstrapped Admin Email | `admin@supportdesk.com` |
| `SUPPORTDESK_BOOTSTRAP_ADMIN_PASSWORD` | Auto-bootstrapped Admin Password | `AdminSecurePassword123!` |

---

## 🧪 Testing & Validation

SupportDesk includes domain unit tests and **ArchUnit** architecture boundary enforcement tests:

```bash
./mvnw clean verify
```

---

## 📜 License

Distributed under the MIT License. See `LICENSE` for more information.
