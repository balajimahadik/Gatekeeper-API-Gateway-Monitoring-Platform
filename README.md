# GateKeeper — API Gateway & Real-Time Monitoring Platform

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-20232A?style=flat-square&logo=react&logoColor=61DAFB)
![Kafka](https://img.shields.io/badge/Apache_Kafka-231F20?style=flat-square&logo=apachekafka)
![Redis](https://img.shields.io/badge/Redis-DC382D?style=flat-square&logo=redis&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-47A248?style=flat-square&logo=mongodb&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=flat-square&logo=mysql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white)

GateKeeper is a multi-tenant API gateway and real-time monitoring platform built using Java, Spring Boot, and React. It enables organizations to manage APIs, secure incoming requests, enforce traffic policies, and monitor API performance through a centralized dashboard.

The project follows a microservices architecture with event-driven communication, distributed caching, and role-based access control.

## 🌐 Live Demo

**[🚀 Launch GateKeeper](https://majestic-sunburst-cf235e.netlify.app/)**

Explore the interactive dashboard with sample data. No login or installation required.

- **Platform Admin** — Manage organizations and tenant administrators.
- **Tenant Admin** — Configure API routes, manage policies, and monitor API traffic.

> The hosted demo uses simulated data. Follow the local setup instructions to run the complete backend and frontend.

## Key Features

- Multi-tenant API management
- Dynamic API routing and reverse proxy
- JWT authentication and role-based authorization
- API key validation
- Redis-based rate limiting
- Idempotency for duplicate POST requests
- Request and response header transformation
- Kafka-based event-driven communication
- Real-time API traffic monitoring
- Request correlation and audit logging
- Route configuration version history
- Dark and light mode with persistent preferences

## Technology Stack

| Category | Technologies |
|----------|-------------|
| Backend | Java 21, Spring Boot, Spring Security |
| Frontend | React.js, Vite, Bootstrap |
| Data Access | Spring Data JPA, Hibernate |
| Databases | MySQL, MongoDB |
| Caching & Rate Limiting | Redis |
| Event Streaming | Apache Kafka |
| Authentication | JWT, API Keys, BCrypt |
| Database Migration | Flyway |
| Build Tools | Maven, npm |
| Development Tools | Docker, Git, Postman, IntelliJ IDEA |

## System Architecture

```mermaid
flowchart TD
    A[API Client] -->|HTTP Request| B[Smart Gateway]
    B -->|Forward Request| C[Backend APIs]
    B <-->|Rate Limiting and Idempotency| D[(Redis)]
    B -->|Traffic Events| E[Apache Kafka]
    E --> F[Analytics Service]
    F --> G[(MongoDB)]
    H[React Dashboard] --> I[API Management Service]
    I --> J[(MySQL)]
    I -->|Configuration Events| E
    E -->|Route Updates| B
    B -->|Fetch Routes| I
    H -->|Traffic Analytics| F
```

## Microservices

| Service | Port | Responsibility |
|---------|------|----------------|
| Smart Gateway | 8080 | Request routing, security and traffic control |
| API Management | 8081 | Authentication, organizations and route management |
| Analytics Service | 8082 | Event processing and traffic analytics |
| React Dashboard | 5173 | Administration and monitoring |

## How It Works

1. A client sends an API request to the Smart Gateway.
2. The gateway identifies the organization and matching route.
3. API key validation, rate limiting, and configured policies are applied.
4. The gateway forwards eligible requests to the target backend.
5. Traffic events are published to Apache Kafka.
6. The Analytics Service processes events and stores access logs in MongoDB.
7. The React dashboard displays updated traffic metrics.

## Project Structure

```text
Gatekeeper-API-Gateway-Monitoring-Platform/
├── api-management-service/
│   ├── frontend/
│   ├── src/
│   └── pom.xml
├── smart-gateway-service/
│   ├── src/
│   └── pom.xml
├── analytics-service/
│   ├── src/
│   └── pom.xml
└── README.md
```

## Getting Started

Follow these steps to run the complete application locally.

### 1. Prerequisites

- Java JDK 21
- Node.js 22 and npm
- MySQL 8.x
- Apache Kafka
- Docker Desktop
- Git

Maven Wrapper is included with each microservice.

### 2. Clone the Repository

```bash
git clone https://github.com/balajimahadik/Gatekeeper-API-Gateway-Monitoring-Platform.git
cd Gatekeeper-API-Gateway-Monitoring-Platform
```

Alternatively, download the repository as a ZIP file, extract it, and open the project in IntelliJ IDEA.

### 3. Configure MySQL

Start MySQL and create the management database.

```sql
CREATE DATABASE IF NOT EXISTS gatekeeper_management;
```

Flyway automatically manages database schema migrations during application startup.

### 4. Start Redis and MongoDB

Open Docker Desktop and execute the following commands.

**Redis**

```bash
docker run -d --name gatekeeper-redis -p 127.0.0.1:6379:6379 -v gatekeeper-redis-data:/data redis:7-alpine
```

**MongoDB**

```bash
docker run -d --name gatekeeper-mongodb -p 127.0.0.1:27017:27017 -v gatekeeper-mongo-data:/data/db mongo:7
```

For subsequent runs, start the existing containers.

```bash
docker start gatekeeper-redis gatekeeper-mongodb
```

### 5. Start Apache Kafka

Start your local Kafka broker and ensure it is accessible at `localhost:9092`.

Verify connectivity using Windows PowerShell.

```powershell
Test-NetConnection localhost -Port 9092
```

### 6. Configure Environment Variables

Configure the following environment variables through IntelliJ IDEA under **Run → Edit Configurations → Environment Variables**, or set them in the corresponding terminal.

| Service | Environment Variable | Description |
|---------|----------------------|-------------|
| API Management | `DB_USERNAME` | MySQL username |
| API Management | `DB_PASSWORD` | MySQL password |
| API Management | `JWT_SECRET` | JWT signing secret |
| Analytics | `JWT_SECRET` | Same JWT secret as API Management |
| Smart Gateway | `GATEKEEPER_GATEWAY_PASSWORD` | Gateway service account password |
| Smart Gateway | `GATEKEEPER_KEYS` | Organization-specific API keys |
| Smart Gateway | `GATEKEEPER_ORIGINS` | Allowed backend origins |

Generate a random secret using PowerShell.

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```

Generate separate values for JWT signing and API keys.

Example gateway configuration for an organization with ID 1.

```properties
GATEKEEPER_KEYS=1=<generated-api-key>
GATEKEEPER_ORIGINS=http://localhost:8093
```

> Keep all passwords, API keys, and JWT secrets outside source control.

### 7. Start Backend Microservices

Open separate terminals from the repository root and run the following commands.

**Terminal 1 — API Management Service**

```powershell
cd api-management-service
.\mvnw.cmd spring-boot:run
```

On a fresh database, configure unique passwords for the seeded `platform-admin` and `gateway-service` accounts by updating their BCrypt password hashes in the `management_users` table.

Ensure `GATEKEEPER_GATEWAY_PASSWORD` matches the configured gateway service account password.

**Terminal 2 — Analytics Service**

```powershell
cd analytics-service
.\mvnw.cmd spring-boot:run
```

**Terminal 3 — Smart Gateway Service**

```powershell
cd smart-gateway-service
.\mvnw.cmd spring-boot:run
```

Alternatively, run each Spring Boot application directly from IntelliJ IDEA using its configured environment variables.

### 8. Start the Frontend

Open another terminal from the repository root.

```bash
cd api-management-service/frontend
npm install
npm run dev
```

Access the dashboard at [http://localhost:5173](http://localhost:5173).

### 9. Verify Application Health

| Service | Health Endpoint |
|---------|-----------------|
| Smart Gateway | [localhost:8080/health](http://localhost:8080/health) |
| API Management | [localhost:8081/health](http://localhost:8081/health) |
| Analytics Service | [localhost:8082/health](http://localhost:8082/health) |

Verify that all backend services report an `UP` status.

## API Testing

### Start a Sample Backend API

Run the following command in a separate terminal to create a lightweight test API.

```bash
node -e "require('http').createServer((req,res)=>{res.setHeader('Content-Type','application/json');res.end(JSON.stringify({message:'FoodFast API Working',path:req.url,id:Date.now()}))}).listen(8093)"
```

### Configure a Sample Route

Create an organization and assign a Tenant Admin through the Platform Admin dashboard. Ensure its organization ID matches the configured API key mapping.

Log in as the Tenant Admin and create the following route.

| Configuration | Value |
|---------------|-------|
| Organization | FoodFast |
| Organization Slug | `foodfest` |
| Route ID | `orders` |
| Path Pattern | `/foodfest/orders/**` |
| Target Base URL | `http://localhost:8093` |
| Target Path Prefix | `/orders` |
| Allowed Methods | GET, POST |
| Rate Limit | 5 requests/minute |
| Timeout | 3000 ms |
| Idempotency | Enabled |

### Example GET Request

```http
GET http://localhost:8080/foodfest/orders/test
X-API-Key: <your-api-key>
```

**Example Response**

```json
{
  "message": "FoodFast API Working",
  "path": "/orders/test",
  "id": 1798378750449
}
```

### Example POST Request

```http
POST http://localhost:8080/foodfest/orders/create
Content-Type: application/json
X-API-Key: <your-api-key>
Idempotency-Key: order-101
```

```json
{
  "product": "Pizza",
  "quantity": 2,
  "amount": 500
}
```

Repeating the same request with the same idempotency key returns the stored response with the `Idempotency-Replayed: true` header.

### Expected API Behavior

| Scenario | Expected Response |
|----------|------------------|
| Valid API request | 200 OK |
| Invalid API key | 401 Unauthorized |
| Rate limit exceeded | 429 Too Many Requests |
| Identical POST retry | Stored response |
| Conflicting idempotency key | 409 Conflict |

## Monitoring Dashboard

The analytics dashboard provides tenant-specific insights into API activity and refreshes every five seconds.

- Total API requests
- Successful responses
- Client and server errors
- Rate-limited requests
- Replayed POST requests
- Average response latency
- Route-wise traffic distribution

## Application Roles

| Role | Responsibilities |
|------|-----------------|
| Platform Admin | Manage organizations, tenant accounts and organization status |
| Tenant Admin | Manage routes, traffic policies, analytics and audit records |
| Gateway Service | Retrieve active route configurations from the management service |

## Future Enhancements

- Distributed tracing
- Circuit breaker integration
- Load balancing
- Prometheus and Grafana monitoring
- Automated CI/CD pipelines
- Full-stack cloud deployment

## Author

**Balaji Mahadik**

Java Developer | Full Stack Developer

[GitHub](https://github.com/balajimahadik) • [Live Demo](https://majestic-sunburst-cf235e.netlify.app/)

---

## Copyright

© 2026 Balaji Anantrao Mahadik. All Rights Reserved.

GateKeeper — API Gateway & Real-Time Monitoring Platform

Designed and developed by Balaji Anantrao Mahadik.

If you find this project useful, consider giving it a ⭐ on GitHub.
