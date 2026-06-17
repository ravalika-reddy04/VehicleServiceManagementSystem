# Vehicle Service Management System

A production-ready **Vehicle Service Management System** built with Spring Boot 3, Java 21, PostgreSQL, and JWT authentication. Manage customers, vehicles, service records, appointments, and technicians — all secured with Role-Based Access Control.

[![CI/CD Pipeline](https://github.com/ravalika-reddy04/VehicleServiceManagementSystem/actions/workflows/ci.yml/badge.svg)](https://github.com/ravalika-reddy04/VehicleServiceManagementSystem/actions/workflows/ci.yml)
[![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.4-6DB33F?logo=spring)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql)](https://www.postgresql.org/)

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Features](#features)
3. [Architecture](#architecture)
4. [Tech Stack](#tech-stack)
5. [Database Design](#database-design)
6. [API Endpoints](#api-endpoints)
7. [Authentication Flow](#authentication-flow)
8. [Installation & Setup](#installation--setup)
9. [Docker Setup](#docker-setup)
10. [CI/CD Pipeline](#cicd-pipeline)
11. [Future Enhancements](#future-enhancements)

---

## Project Overview

The Vehicle Service Management System (VSMS) is a comprehensive REST API backend for automotive service centers. It handles the complete lifecycle from booking a service appointment through tracking the repair job, assigning technicians, and generating service history reports.

**Key capabilities:**
- Multi-role system: Admin, Manager, Technician, Customer
- Full customer and vehicle registry
- Appointment booking with conflict detection
- Service record lifecycle management (Scheduled → In Progress → Completed)
- Technician availability and assignment
- Paginated, searchable APIs
- RFC 9457 Problem Detail error responses

---

## Features

| Category | Features |
|---|---|
| **Authentication** | JWT login, user registration, stateless sessions |
| **RBAC** | Admin, Manager, Technician, Customer roles |
| **Customers** | CRUD + full-text search |
| **Vehicles** | Register, update mileage, VIN uniqueness enforcement |
| **Appointments** | Book with conflict detection, confirm/cancel lifecycle |
| **Service Records** | Status-machine transitions, technician assignment, cost tracking |
| **Service Types** | Configurable catalog with estimated duration and base price |
| **Technicians** | Specialization management, availability toggling |
| **API Docs** | Interactive Swagger UI |
| **Error Handling** | RFC 9457 ProblemDetail + validation errors |
| **Migrations** | Flyway versioned SQL with seed data |
| **Containerization** | Multi-stage Docker build, non-root user |

---

## Architecture

```
┌───────────────────────────────────────────────────────────┐
│                        Client / Swagger UI                │
└──────────────────────────┬────────────────────────────────┘
                           │ HTTP / JSON
┌──────────────────────────▼────────────────────────────────┐
│                  Spring Security Filter Chain             │
│           JWT Authentication Filter (Stateless)           │
└──────────────────────────┬────────────────────────────────┘
                           │
┌──────────────────────────▼────────────────────────────────┐
│               REST Controllers (7 controllers)             │
│  Auth │ Customer │ Vehicle │ ServiceType │ ServiceRecord   │
│       │          │         │  Technician │  Appointment    │
└──────────────────────────┬────────────────────────────────┘
                           │
┌──────────────────────────▼────────────────────────────────┐
│                    Service Layer (7 services)              │
│  Business logic │ Validation │ Status machine transitions  │
└──────────────────────────┬────────────────────────────────┘
                           │
┌──────────────────────────▼────────────────────────────────┐
│              Repository Layer (Spring Data JPA)            │
│  8 repositories │ Custom JPQL queries │ Pagination support │
└──────────────────────────┬────────────────────────────────┘
                           │
┌──────────────────────────▼────────────────────────────────┐
│              PostgreSQL 16 (Flyway migrations)             │
└───────────────────────────────────────────────────────────┘
```

---

## Tech Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.3.4 |
| Security | Spring Security 6, JWT (JJWT 0.12.6) |
| Persistence | Spring Data JPA, Hibernate 6, PostgreSQL 16 |
| Migrations | Flyway |
| Validation | Bean Validation (Jakarta) |
| Documentation | SpringDoc OpenAPI 2.6.0 (Swagger UI) |
| Build | Maven 3 |
| Testing | JUnit 5, Mockito, H2 (in-memory) |
| Container | Docker, Docker Compose |
| CI/CD | GitHub Actions |
| Utils | Lombok 1.18.34 |

---

## Database Design

```
┌────────────┐       ┌────────────┐       ┌─────────────────┐
│   roles    │◄──────│ user_roles │───────►│     users       │
│ id         │       │ user_id    │       │ id              │
│ name       │       │ role_id    │       │ first_name      │
└────────────┘       └────────────┘       │ last_name       │
                                          │ email (unique)  │
                                          │ password        │
                                          └────────┬────────┘
                                                   │ OneToOne
                                          ┌────────▼────────┐
                                          │   technicians   │
                                          │ id              │
                                          │ user_id         │
                                          │ specializations │
                                          │ available       │
                                          └────────┬────────┘
                                                   │ assigned to
┌────────────┐        ┌────────────┐      ┌────────▼────────┐
│  customers │◄───────│  vehicles  │◄─────│ service_records │
│ id         │        │ id         │      │ id              │
│ first_name │        │ customer_id│      │ vehicle_id      │
│ last_name  │        │ make/model │      │ technician_id   │
│ email      │        │ year / vin │      │ service_type_id │
│ phone      │        │ mileage    │      │ status          │
└────────────┘        └─────┬──────┘      │ scheduled_date  │
                            │             │ labor/parts cost│
                            │             └─────────────────┘
                 ┌──────────▼──────────┐
                 │    appointments     │   ┌─────────────────┐
                 │ vehicle_id          │   │  service_types  │
                 │ service_type_id ────┼──►│ id              │
                 │ scheduled_datetime  │   │ name (unique)   │
                 │ status              │   │ duration_mins   │
                 └─────────────────────┘   │ base_price      │
                                          └─────────────────┘
```

**Service Record Status Machine:**
```
SCHEDULED ──► IN_PROGRESS ──► COMPLETED
    │               │
    └──► CANCELLED  └──► ON_HOLD ──► IN_PROGRESS
                                │
                                └──► CANCELLED
```

---

## API Endpoints

### Authentication

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/api/auth/login` | Login → receive JWT | Public |
| POST | `/api/auth/register` | Register staff user | Public |

### Customers

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/api/customers` | List customers (search support) | Authenticated |
| GET | `/api/customers/{id}` | Get customer by ID | Authenticated |
| POST | `/api/customers` | Create customer | Authenticated |
| PUT | `/api/customers/{id}` | Update customer | Authenticated |
| DELETE | `/api/customers/{id}` | Delete customer | Admin/Manager |

### Vehicles

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/api/vehicles` | List all vehicles | Authenticated |
| GET | `/api/vehicles/{id}` | Get vehicle | Authenticated |
| GET | `/api/vehicles/customer/{id}` | Vehicles by customer | Authenticated |
| POST | `/api/vehicles` | Register vehicle | Authenticated |
| PUT | `/api/vehicles/{id}` | Update vehicle/mileage | Authenticated |
| DELETE | `/api/vehicles/{id}` | Delete vehicle | Admin/Manager |

### Service Records

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/api/service-records` | List records (filter by status) | Authenticated |
| GET | `/api/service-records/{id}` | Get by ID | Authenticated |
| GET | `/api/service-records/vehicle/{id}` | By vehicle | Authenticated |
| GET | `/api/service-records/vehicle/{id}/history` | Full history | Authenticated |
| GET | `/api/service-records/technician/{id}` | By technician | Authenticated |
| POST | `/api/service-records` | Create service record | Authenticated |
| PATCH | `/api/service-records/{id}/status` | Update status | Authenticated |
| PATCH | `/api/service-records/{id}/assign/{tid}` | Assign technician | Admin/Manager |

### Appointments

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/api/appointments` | List appointments | Authenticated |
| GET | `/api/appointments/{id}` | Get by ID | Authenticated |
| GET | `/api/appointments/vehicle/{id}` | By vehicle | Authenticated |
| POST | `/api/appointments` | Book appointment | Authenticated |
| PATCH | `/api/appointments/{id}/confirm` | Confirm | Authenticated |
| PATCH | `/api/appointments/{id}/cancel` | Cancel | Authenticated |

### Service Types

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/api/service-types` | Active types | Authenticated |
| GET | `/api/service-types/all` | All types | Admin/Manager |
| GET | `/api/service-types/{id}` | Get by ID | Authenticated |
| POST | `/api/service-types` | Create | Admin/Manager |
| PUT | `/api/service-types/{id}` | Update | Admin/Manager |
| PATCH | `/api/service-types/{id}/toggle-status` | Toggle active | Admin |

### Technicians

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/api/technicians` | List all | Authenticated |
| GET | `/api/technicians/available` | Available technicians | Authenticated |
| GET | `/api/technicians/{id}` | Get by ID | Authenticated |
| PATCH | `/api/technicians/{id}/specializations` | Update specializations | Admin/Manager |
| PATCH | `/api/technicians/{id}/toggle-availability` | Toggle availability | Admin/Manager |

---

## Authentication Flow

```
Client                          VSMS API
  │                                │
  │── POST /api/auth/login ────────►│
  │   { email, password }          │
  │                                │── Validate credentials
  │                                │── Generate JWT (HS256, 24h)
  │◄── { token, roles, userId } ───│
  │                                │
  │── GET /api/customers ──────────►│
  │   Authorization: Bearer <jwt>  │
  │                                │── Validate JWT signature
  │                                │── Extract email + roles
  │                                │── Check @PreAuthorize
  │◄── 200 OK { customers }  ──────│
  │                                │
  │── GET /api/admin/... ──────────►│
  │   (without ADMIN role)         │
  │                                │── Check: hasRole("ADMIN") → false
  │◄── 403 Forbidden ──────────────│
```

### Test Credentials

| Role | Email | Password |
|---|---|---|
| Admin | `admin@vsms.com` | `password` |
| Manager | `manager@vsms.com` | `password` |
| Technician | `tech1@vsms.com` | `password` |
| Technician | `tech2@vsms.com` | `password` |

---

## Installation & Setup

### Prerequisites

- Java 21+
- Maven 3.9+
- PostgreSQL 16+

### Quick Start

```bash
# 1. Clone the repository
git clone https://github.com/ravalika-reddy04/VehicleServiceManagementSystem.git
cd VehicleServiceManagementSystem

# 2. Create the PostgreSQL database
psql -U postgres -c "CREATE DATABASE vehicle_service;"

# 3. Configure application (optional — defaults work for local PostgreSQL)
export DB_URL=jdbc:postgresql://localhost:5432/vehicle_service
export DB_USERNAME=postgres
export DB_PASSWORD=postgres

# 4. Build and run
mvn spring-boot:run

# 5. Open Swagger UI
open http://localhost:8080/swagger-ui.html
```

### Running Tests

```bash
# All tests (uses H2 in-memory, no PostgreSQL needed)
mvn test

# With coverage report
mvn verify
```

---

## Docker Setup

```bash
# Build and start all services
docker compose up --build

# Detached mode
docker compose up -d

# Check logs
docker compose logs -f app

# Stop
docker compose down

# Stop and remove volumes
docker compose down -v
```

**Service URLs:**
| Service | URL |
|---|---|
| API | http://localhost:8081 |
| Swagger UI | http://localhost:8081/swagger-ui.html |
| PostgreSQL | localhost:5433 |

### Build Image Manually

```bash
docker build -t vsms:latest .
docker run -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/vehicle_service \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=postgres \
  vsms:latest
```

---

## CI/CD Pipeline

```
Push to main / PR
       │
       ▼
┌─────────────────────────────┐
│  Job 1: build-and-test      │
│  ─────────────────────────  │
│  • Setup JDK 21 (Temurin)   │
│  • Maven cache restore      │
│  • mvn clean verify         │
│  • Upload test reports      │
│  • Upload JAR artifact      │
└─────────────┬───────────────┘
              │ success + main branch
              ▼
┌─────────────────────────────┐
│  Job 2: docker-build        │
│  ─────────────────────────  │
│  • Login to GHCR            │
│  • Docker metadata (tags)   │
│  • Build & push image       │
└─────────────────────────────┘
```

GitHub Actions workflow: `.github/workflows/ci.yml`

---

## Test Coverage

| Test Class | Tests | What's Tested |
|---|---|---|
| `AuthControllerTest` | 5 | Login success/failure, registration, validation |
| `CustomerControllerTest` | 4 | List, get, create, validation |
| `CustomerServiceTest` | 5 | Create, duplicate email, get, delete |
| `ServiceTypeServiceTest` | 5 | Create, duplicate, list active, toggle, not found |
| `AppointmentServiceTest` | 5 | Book, past date, conflict, confirm, cancel |
| `ServiceRecordServiceTest` | 5 | Status transitions, invalid transitions, not found |
| `VehicleServiceManagementApplicationTests` | 1 | Context loads |
| **Total** | **30** | |

---

## Future Enhancements

- **Notifications**: Email/SMS alerts on appointment confirmation and service completion
- **Invoicing**: PDF invoice generation with itemized service cost breakdown
- **Parts Inventory**: Stock tracking and low-inventory alerts
- **Customer Portal**: Self-service appointment booking and service history view
- **Analytics Dashboard**: Service revenue reports, technician utilization, popular services
- **Multi-location Support**: Service center branch management
- **OAuth2 / SSO**: Social login and enterprise SSO integration
- **Rate Limiting**: Per-client API throttling to prevent abuse
- **Audit Trail**: Complete audit log of all data changes
- **GraphQL API**: Alternative query interface for flexible client data fetching
