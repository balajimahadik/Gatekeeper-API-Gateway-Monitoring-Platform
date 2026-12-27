# GateKeeper — API Gateway & Real-Time Monitoring Platform

[![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square)](https://www.java.com/)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-20232A?style=flat-square&logo=react&logoColor=61DAFB)
![Kafka](https://img.shields.io/badge/Apache_Kafka-231F20?style=flat-square&logo=apachekafka)
![Redis](https://img.shields.io/badge/Redis-DC382D?style=flat-square&logo=redis&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white)

GateKeeper is a multi-tenant API gateway and monitoring platform built using Java, Spring Boot, and React. It provides centralized API management, secure request routing, traffic control, and real-time analytics through a microservices architecture.

## 🌐 Live Demo

https://majestic-sunburst-cf235e.netlify.app/

Explore the interactive dashboard with sample data. No login required.

- **Platform Admin** — Manage organizations and tenant administrators.
- **Tenant Admin** — Configure API routes, monitor traffic, and manage policies.

## Key Features

- Dynamic API routing and reverse proxy
- Multi-tenant architecture
- JWT authentication and role-based access control
- API key validation
- Redis-based rate limiting
- Idempotency for duplicate POST requests
- Request and response header transformation
- Kafka-based event processing
- Real-time API traffic dashboard
- Audit logging and route version history
- Dark and light mode support

## Technology Stack

| Category | Technologies |
|----------|-------------|
| Backend | Java 21, Spring Boot, Spring Security |
| Frontend | React.js, Vite, Bootstrap |
| Databases | MySQL, MongoDB |
| Caching & Rate Limiting | Redis |
| Event Streaming | Apache Kafka |
| Authentication | JWT, API Keys, BCrypt |
| Database Migration | Flyway |
| Development Tools | Docker, Maven, Git, Postman |

## System Architecture

```mermaid
flowchart TD
    A[API Client] --> B[Smart Gateway]
    B --> C[Backend APIs]
    B <--> D[(Redis)]
    B --> E[Apache Kafka]
    E --> F[Analytics Service]
    F --> G[(MongoDB)]
    H[React Dashboard] --> I[API Management Service]
    I --> J[(MySQL)]
    I --> E
    E --> B
    B --> I
    H --> F
```

## Microservices

| Service | Port | Responsibility |
|---------|------|----------------|
| Smart Gateway | 8080 | Routing, security and traffic control |
| API Management | 8081 | Organizations, authentication and route management |
| Analytics Service | 8082 | Event processing and traffic analytics |
| React Dashboard | 5173 | Administration and monitoring |

## Getting Started

### Prerequisites

- Java 21
- Node.js and npm
- MySQL
- MongoDB
- Redis
- Apache Kafka
- Docker Desktop

### Clone the Repository

```bash
git clone https://github.com/balajimahadik/Gatekeeper-API-Gateway-Monitoring-Platform.git
cd Gatekeeper-API-Gateway-Monitoring-Platform
```

### Run the Application

1. Start MySQL, MongoDB, Redis, and Kafka.
2. Configure the required environment variables for database credentials, JWT secrets, and gateway API keys.
3. Start all three Spring Boot microservices.
4. Start the frontend using the following commands.

```bash
cd api-management-service/frontend
npm install
npm run dev
```

Access the dashboard at **http://localhost:5173**

## API Testing

GateKeeper supports the following request scenarios.

| Scenario | Expected Response |
|----------|------------------|
| Valid API Request | 200 OK |
| Invalid API Key | 401 Unauthorized |
| Rate Limit Exceeded | 429 Too Many Requests |
| Duplicate POST Request | Cached Response |
| Conflicting Idempotency Key | 409 Conflict |

## Future Enhancements

- Distributed tracing
- Load balancing
- Circuit breaker integration
- Prometheus and Grafana monitoring
- Cloud deployment and CI/CD automation

## Author

**Balaji Mahadik**

Java Developer | Full Stack Developer

[GitHub](https://github.com/balajimahadik) • [Live Demo]([https://gatekeeper-balaji-demo.freshmonkey1024.chatgpt.site](https://majestic-sunburst-cf235e.netlify.app/))
