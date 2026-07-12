# Vehicle Service Management System

A production-ready REST API for managing vehicle service requests and tracking at service centers.

**Stack:** Java 21 | Spring Boot 3 | PostgreSQL | Docker | JWT Auth | CI/CD

## What This Does

- Customers submit vehicle service requests (maintenance, repair, inspection)
- Service center staff track and update service status
- Real-time status notifications (registered, in-progress, completed)
- Parts inventory management
- Payment tracking and invoicing
- Built with proper authentication and authorization

## Key Features

✅ JWT Authentication and Role-Based Access Control  
✅ Vehicle tracking with service history  
✅ Service request workflow (submitted → in-progress → completed)  
✅ Parts inventory management  
✅ Cost estimation and invoice generation  
✅ Payment integration (simulated)  
✅ PostgreSQL with Flyway migrations  
✅ Docker containerization  
✅ GitHub Actions CI/CD pipeline  
✅ Comprehensive API documentation  

## Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Java 21 |
| Framework | Spring Boot 3 |
| Database | PostgreSQL 16 |
| Security | JWT Authentication |
| Migrations | Flyway |
| Containerization | Docker |
| CI/CD | GitHub Actions |

## Quick Start

### Using Docker
```bash
git clone https://github.com/ravalika-reddy04/VehicleServiceManagementSystem.git
cd VehicleServiceManagementSystem
docker-compose up --build
```

### Using Maven
```bash
export DB_URL=jdbc:postgresql://localhost:5432/vehicle_service
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
mvn spring-boot:run
```

App runs on `http://localhost:8080`

## Core API Flows

### Submit Service Request
```bash
POST /api/service-requests
{
  "vehicleId": 1,
  "serviceType": "MAINTENANCE",
  "description": "Regular oil change and filter replacement",
  "requestedDate": "2026-07-20"
}
```

### Update Service Status (Staff)
```bash
PATCH /api/service-requests/{id}/status
{
  "status": "IN_PROGRESS",
  "notes": "Service started"
}
```

### View Service History
```bash
GET /api/vehicles/{vehicleId}/service-history
```

## Data Model

- **Vehicles** — Owner, registration, model, year
- **ServiceRequests** — Vehicle, type, status, cost, timeline
- **ServiceItems** — Parts used, labor time, costs
- **Invoices** — Cost breakdown, payment status
- **Users** — Customers, staff, admins with role-based permissions

## What I Built This To Learn

- Microservices patterns in a monolithic service
- Complex business workflows (request lifecycle management)
- Inventory management logic
- Payment integration patterns
- Real-time status tracking
- Advanced query optimization for service history

## Deployment

Runs in Docker with PostgreSQL. GitHub Actions runs tests and builds image on every commit.

## License

MIT License
