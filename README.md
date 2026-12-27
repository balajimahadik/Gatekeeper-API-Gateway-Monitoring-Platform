# 🛡️ Gatekeeper – API Gateway & Real-Time API Monitoring Platform

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React.js-19-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![MySQL](https://img.shields.io/badge/MySQL-Database-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-DC382D?style=for-the-badge&logo=redis&logoColor=white)
![Kafka](https://img.shields.io/badge/Apache_Kafka-231F20?style=for-the-badge&logo=apachekafka&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-Authentication-black?style=for-the-badge)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Status](https://img.shields.io/badge/Status-Active_Development-blue?style=for-the-badge)

## 📌 Overview

Gatekeeper is a multi-tenant API Gateway and Real-Time API Monitoring Platform designed to centralize API management, control API traffic, enforce security policies, and provide insights into API performance.

Built using Java 21, Spring Boot, React.js, and Microservices Architecture, Gatekeeper enables organizations to independently manage their API configurations through a centralized administrative platform.

The project focuses on practical backend engineering, distributed systems, event-driven architecture, authentication, authorization, and full-stack application development.

## 🚧 Development Status

Gatekeeper is currently under active development.

The API Management Service and React Admin Dashboard have been implemented. Development is currently focused on completing the Smart Gateway Service and Analytics Service.

| Module | Status |
|--------|--------|
| API Management Service | ✅ Implemented |
| React Admin Dashboard | ✅ Implemented |
| Authentication & Authorization | ✅ Implemented |
| Multi-Tenant Management | ✅ Implemented |
| Route Configuration Management | ✅ Implemented |
| Route Versioning & Audit Logging | ✅ Implemented |
| Smart Gateway Service | 🟡 In Development |
| Apache Kafka Integration | 🟡 In Development |
| Analytics Service | 🟡 In Development |
| Real-Time API Monitoring | 🔵 Planned |

---

## 🎯 Project Objectives

- Centralize API management across multiple organizations.
- Provide secure, role-based administrative access.
- Enable dynamic API route configuration.
- Manage API traffic through configurable policies.
- Prevent excessive API requests using distributed rate limiting.
- Maintain configuration history and audit records.
- Enable event-driven communication between microservices.
- Provide real-time API usage and performance analytics.

---

## 🏗️ System Architecture

The following diagram represents the target architecture of Gatekeeper.

```mermaid
flowchart TD
    A["Client Applications"] --> B["Smart Gateway Service"]

    B --> C["Backend APIs"]
    B --> D[("Redis")]
    B --> E["Apache Kafka"]

    E --> F["Analytics Service"]
    F --> G[("MongoDB")]

    H["React Admin Dashboard"] --> I["API Management Service"]
    I --> J[("MySQL")]

    I --> E
    E -->|"Configuration Events"| B
    B -->|"Fetch Active Routes"| I

    H -->|"Performance Analytics"| F
```

Gatekeeper follows a microservices-based architecture that separates administrative operations, API traffic processing, and analytics into independent services.

---

## 🧩 Microservices

### 1. API Management Service

**Status:** ✅ Implemented  
**Port:** `8081`

The API Management Service acts as the control plane of Gatekeeper. It manages organizations, tenant administrators, authentication, API routes, and gateway configurations.

#### Features

- JWT-based authentication
- Role-based access control (RBAC)
- BCrypt password hashing
- Multi-tenant organization management
- Tenant administrator management
- Organization lifecycle management
- API route CRUD operations
- Route activation and deactivation
- Route configuration versioning
- Request and response header rule configuration
- Rate limit configuration
- Idempotency configuration
- Audit logging
- Correlation ID tracking
- Global exception handling
- Request validation
- Database health checks
- Flyway database migrations

---

### 2. Smart Gateway Service

**Status:** 🟡 In Development  
**Port:** `8080`

The Smart Gateway Service is designed to act as a centralized entry point for incoming API requests and enforce configurable traffic management policies.

#### Implemented Components

- Dynamic route loading
- Route registry management
- Path pattern matching
- Route specificity comparison
- HTTP method validation
- Redis-based rate limiting logic
- Lua scripting for atomic rate limit operations
- Service-to-service authentication
- JWT token renewal
- Kafka configuration event consumer
- Correlation ID generation
- Rate limit response headers

#### Currently in Development

- Backend request forwarding
- Request and response header transformations
- Idempotency enforcement
- API key validation
- Response timeout handling
- Gateway access event publishing
- End-to-end Kafka configuration synchronization
- Gateway error handling improvements

---

### 3. Analytics Service

**Status:** 🟡 In Development  
**Port:** `8082`

The Analytics Service is designed to collect, process, store, and analyze API traffic generated through the Smart Gateway Service.

#### Planned Features

- Kafka-based access event consumption
- MongoDB integration
- Real-time API request monitoring
- API usage statistics
- Request and response latency analysis
- HTTP status code distribution
- API success and failure rates
- Rate-limited request tracking
- Tenant-specific analytics
- Route-specific performance metrics
- Historical traffic analysis
- Interactive monitoring dashboards

---

### 4. React Admin Dashboard

**Status:** ✅ Implemented  
**Port:** `5173`

A responsive web-based administrative dashboard developed using React.js, Bootstrap, and Vite.

The dashboard provides separate workspaces for platform administrators and tenant administrators.

#### Platform Administrator

- Dashboard overview
- Organization creation and management
- Organization status management
- Tenant administrator management
- Organization search and filtering
- Organization status visualization
- Organization soft deletion

#### Tenant Administrator

- Tenant dashboard overview
- API route management
- Route activation and deactivation
- Rate limit configuration
- Header transformation configuration
- Route configuration history
- JSON configuration snapshots
- Organization profile management
- Audit record management

#### User Interface Features

- Responsive design
- Light and dark mode
- Search and filtering
- Pagination
- Interactive charts
- Toast notifications
- Form validation
- Session management
- Error handling

---

## 🛠️ Technology Stack

| Category | Technologies |
|----------|-------------|
| Programming Languages | Java 21, JavaScript |
| Backend Framework | Spring Boot 4.2.1 |
| Architecture | Microservices |
| Backend Development | Spring MVC, RESTful APIs |
| Security | Spring Security, JWT, BCrypt, OAuth2 Resource Server |
| Frontend | React.js 19, Bootstrap 5, HTML5, CSS3 |
| Frontend Build Tool | Vite |
| Relational Database | MySQL |
| NoSQL Database | MongoDB (Planned Integration) |
| ORM | Spring Data JPA, Hibernate |
| Database Migration | Flyway |
| Distributed Rate Limiting | Redis, Lua |
| Event Streaming | Apache Kafka |
| Service Communication | Spring RestClient |
| Build Tools | Maven, npm |
| Testing | JUnit 5, Node.js Test Runner, Postman |
| Development Tools | IntelliJ IDEA, VS Code, MySQL Workbench |
| Version Control | Git, GitHub |

---

## 🔐 Security Architecture

Gatekeeper uses Spring Security and JWT-based authentication to manage administrative access.

### Security Mechanisms

- Stateless authentication
- JWT token generation and validation
- HMAC-SHA256 token signing
- BCrypt password hashing
- Role-based authorization
- Tenant-specific data access
- Organization status validation
- Service-to-service authentication
- Token expiration management
- Request payload validation

### User Roles

| Role | Responsibilities |
|------|------------------|
| `PLATFORM_ADMIN` | Manages organizations and tenant administrators |
| `TENANT_ADMIN` | Manages organization-specific routes and policies |
| `GATEWAY_SERVICE` | Retrieves active gateway configurations |

### Authorization Structure

| API Pattern | Required Role |
|-------------|---------------|
| `/api/auth/login` | Public |
| `/health` | Public on Management Service |
| `/api/platform/**` | PLATFORM_ADMIN |
| `/api/tenant/**` | TENANT_ADMIN |
| `/api/gateway/**` | GATEWAY_SERVICE |

---

## 🏢 Multi-Tenant Architecture

Gatekeeper allows multiple organizations to manage their API configurations independently within a shared platform.

Each organization has its own:

- Unique organization identifier
- Unique URL slug
- Tenant administrator
- API routes
- Traffic policies
- Configuration history
- Audit records

### Example

| Organization | URL Slug | API Route |
|-------------|----------|-----------|
| FoodFast | foodfast | `/foodfast/orders/**` |
| ShopEase | shopease | `/shopease/products/**` |
| TravelGo | travelgo | `/travelgo/bookings/**` |

Tenant identity is derived from authenticated JWT claims, and management operations are scoped to the corresponding organization.

---

## 🚦 API Rate Limiting

The Smart Gateway includes Redis-based rate limiting logic using Lua scripting to perform atomic counter operations.

### Implementation Highlights

- Fixed-window rate limiting
- Configurable requests per minute
- Organization-specific rate limits
- Route-specific rate limits
- Client IP-based request tracking
- Automatic counter expiration
- HTTP 429 handling
- Retry interval calculation

### Response Headers

```http
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 75
Retry-After: 30
```

The `Retry-After` header is included when the configured request limit is exceeded.

---

## 📜 Route Configuration Versioning

Gatekeeper maintains historical snapshots of API route configurations.

Every supported route modification generates a new configuration version.

| Operation | Version | Change Type |
|-----------|---------|-------------|
| Route Creation | v1 | CREATED |
| Route Update | v2 | UPDATED |
| Route Activation | v3 | ACTIVATED |
| Route Deactivation | v4 | DEACTIVATED |
| Route Deletion | v5 | DELETED |

Configuration snapshots are stored in JSON format, allowing tenant administrators to inspect previous configurations and track changes.

---

## 📝 Audit Logging

Gatekeeper records successful administrative operations to improve traceability and accountability.

Each audit record contains:

- Actor
- Action
- Resource type
- Resource identifier
- Correlation ID
- Execution duration
- Operation result
- Additional details
- Timestamp

### Example Audit Record

```json
{
  "actor": "foodfast-admin",
  "action": "CREATE_ROUTE",
  "resourceType": "API_ROUTE",
  "resourceId": "orders",
  "correlationId": "abc-123-xyz",
  "durationMs": 25,
  "result": "SUCCESS",
  "details": "Route configuration version 1 created"
}
```

---

## 📂 Project Structure

```text
Gatekeeper/
│
├── api-management-service/
│   ├── frontend/
│   │   ├── src/
│   │   │   ├── api.js
│   │   │   ├── App.jsx
│   │   │   ├── forms.jsx
│   │   │   ├── main.jsx
│   │   │   ├── styles.css
│   │   │   └── ui.jsx
│   │   ├── tests/
│   │   ├── package.json
│   │   └── vite.config.js
│   │
│   ├── src/main/java/gatekeeper/management/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   └── service/
│   │
│   ├── src/main/resources/
│   │   ├── db/migration/
│   │   └── application.properties
│   └── pom.xml
│
├── smart-gateway-service/
│   ├── src/main/java/gatekeeper/gateway/
│   │   ├── client/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── event/
│   │   ├── exception/
│   │   ├── model/
│   │   └── service/
│   └── pom.xml
│
├── analytics-service/
│   ├── src/main/java/gatekeeper/analytics/
│   │   ├── config/
│   │   ├── controller/
│   │   └── dto/
│   └── pom.xml
│
└── README.md
```

---

## 🗄️ Database Design

The API Management Service uses MySQL for relational data storage and Flyway for database schema migrations.

### Database Tables

| Table | Purpose |
|-------|---------|
| `organizations` | Stores organization details |
| `roles` | Stores authorization roles |
| `management_users` | Stores management user accounts |
| `api_routes` | Stores API route configurations |
| `route_allowed_methods` | Stores permitted HTTP methods |
| `route_header_rules` | Stores header transformation rules |
| `route_configuration_versions` | Stores historical route configurations |
| `control_plane_audit_records` | Stores administrative audit logs |

### Database Relationships

```mermaid
erDiagram
    ORGANIZATIONS ||--o| MANAGEMENT_USERS : manages
    ROLES ||--o{ MANAGEMENT_USERS : assigns
    ORGANIZATIONS ||--o{ API_ROUTES : owns
    API_ROUTES ||--o{ ROUTE_ALLOWED_METHODS : allows
    API_ROUTES ||--o{ ROUTE_HEADER_RULES : contains
    ORGANIZATIONS ||--o{ ROUTE_CONFIGURATION_VERSIONS : maintains
    ORGANIZATIONS ||--o{ CONTROL_PLANE_AUDIT_RECORDS : records
```

### Flyway Migrations

| Migration | Description |
|-----------|-------------|
| V1 | Create API management database schema |
| V2 | Initialize management roles |
| V3 | Initialize platform service accounts |

---

## ⚙️ Getting Started

### Prerequisites

- Java JDK 21
- Maven or Maven Wrapper
- Node.js and npm
- MySQL
- Apache Kafka
- Redis for gateway rate limiting
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/balajimahadik/Gatekeeper-API-Gateway-Monitoring-Platform.git
```

```bash
cd Gatekeeper-API-Gateway-Monitoring-Platform
```

### 2. Create MySQL Database

```sql
CREATE DATABASE IF NOT EXISTS gatekeeper_management;
```

### 3. Configure Environment Variables

Configure the required environment variables before starting the application.

| Environment Variable | Description |
|---------------------|-------------|
| `SPRING_DATASOURCE_USERNAME` | MySQL username |
| `SPRING_DATASOURCE_PASSWORD` | MySQL password |
| `JWT_SECRET` | Secure JWT signing secret |
| `GATEKEEPER_GATEWAY_USERNAME` | Gateway service username |
| `GATEKEEPER_GATEWAY_PASSWORD` | Gateway service password |
| `GATEKEEPER_MANAGEMENT_URL` | Management service base URL |
| `GATEKEEPER_KAFKA_SERVERS` | Gateway Kafka broker address |

Keep sensitive credentials outside version control.

### 4. Run API Management Service

Start MySQL and Apache Kafka, then run:

```bash
cd api-management-service
mvn spring-boot:run
```

Alternatively, use the Maven Wrapper on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Management service:

```text
http://localhost:8081
```

Health check:

```text
http://localhost:8081/health
```

### 5. Run React Frontend

Open a separate terminal from the project root.

```bash
cd api-management-service/frontend
npm install
npm run dev
```

Open the dashboard:

```text
http://localhost:5173
```

The API Management Service and React Dashboard can be explored independently while development continues on the Smart Gateway and Analytics services.

---

## 🌐 Service Ports

| Service | Port |
|---------|------|
| Smart Gateway Service | 8080 |
| API Management Service | 8081 |
| Analytics Service | 8082 |
| React Dashboard | 5173 |
| MySQL | 3306 |
| Redis | 6379 |
| Apache Kafka | 9092 |
| MongoDB (Planned) | 27017 |

---

## 📡 REST API Endpoints

### Authentication

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | Authenticate user |
| GET | `/health` | Check service and database health |

### Platform Administrator APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/platform/organizations` | Create organization |
| GET | `/api/platform/organizations` | Get all organizations |
| GET | `/api/platform/organizations/{id}` | Get organization by ID |
| PUT | `/api/platform/organizations/{id}` | Update organization |
| PATCH | `/api/platform/organizations/{id}/status` | Update organization status |
| DELETE | `/api/platform/organizations/{id}` | Soft-delete organization |

### Tenant Administrator Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/platform/organizations/{id}/tenant-admin` | Create tenant administrator |
| GET | `/api/platform/organizations/{id}/tenant-admin` | Get tenant administrator |
| PUT | `/api/platform/organizations/{id}/tenant-admin` | Update tenant administrator |
| DELETE | `/api/platform/organizations/{id}/tenant-admin` | Delete tenant administrator |

### Tenant APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/tenant/organization` | Get organization profile |
| PUT | `/api/tenant/organization` | Update organization profile |
| POST | `/api/tenant/routes` | Create API route |
| GET | `/api/tenant/routes` | Get all tenant routes |
| GET | `/api/tenant/routes/{id}` | Get route by ID |
| PUT | `/api/tenant/routes/{id}` | Update API route |
| PATCH | `/api/tenant/routes/{id}/status` | Activate or deactivate route |
| DELETE | `/api/tenant/routes/{id}` | Delete route |
| GET | `/api/tenant/route-versions/{routeId}` | Get route version history |
| GET | `/api/tenant/audit-records` | Get audit records |

### Gateway Service API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/gateway/routes` | Retrieve active gateway routes |

---

## 🔑 API Request Examples

### User Authentication

```http
POST http://localhost:8081/api/auth/login
Content-Type: application/json
```

```json
{
  "username": "your-username",
  "password": "your-password"
}
```

### Example Response

```json
{
  "token": "YOUR_JWT_ACCESS_TOKEN",
  "tokenType": "Bearer",
  "expiresInSeconds": 3600,
  "role": "PLATFORM_ADMIN",
  "organizationId": null
}
```

Use the generated token for protected endpoints.

```http
Authorization: Bearer YOUR_JWT_ACCESS_TOKEN
```

### Create Organization

```http
POST /api/platform/organizations
```

```json
{
  "name": "FoodFast",
  "slug": "foodfast"
}
```

### Activate Organization

```http
PATCH /api/platform/organizations/1/status
```

```json
{
  "status": "ACTIVE"
}
```

### Create API Route

Authenticate as the tenant administrator before creating a route.

```http
POST /api/tenant/routes
```

```json
{
  "routeId": "orders",
  "name": "FoodFast Orders API",
  "pathPattern": "/foodfast/orders/**",
  "targetBaseUrl": "http://localhost:8093",
  "targetPathPrefix": "/orders",
  "requestsPerMinute": 100,
  "responseTimeoutMs": 3000,
  "idempotencyEnabled": true,
  "active": true,
  "allowedMethods": [
    "GET",
    "POST"
  ],
  "headerRules": [
    {
      "direction": "REQUEST",
      "action": "ADD",
      "headerName": "X-Gateway",
      "headerValue": "Gatekeeper"
    }
  ]
}
```

Route policy configuration is available through the management service. Runtime enforcement of selected policies is under development.

---

## 🔄 Application Workflow

1. Platform administrator authenticates using management credentials.
2. The authentication service generates a JWT access token.
3. The administrator creates an organization.
4. The organization is activated.
5. A tenant administrator account is created.
6. The tenant administrator signs in.
7. API routes and traffic policies are configured.
8. Configuration versions and audit records are stored.
9. The gateway retrieves active route configurations.
10. The planned gateway processing pipeline applies policies and forwards requests.
11. The planned analytics pipeline processes API access events.

---

## 🧪 Testing

### Frontend Testing

```bash
cd api-management-service/frontend
npm test
```

### Frontend Production Build

```bash
npm run build
```

### Backend Testing

Run the following command inside an individual backend service directory after configuring its dependencies.

```bash
mvn test
```

### Testing Scenarios

- User authentication
- Invalid credential handling
- JWT authorization
- Role-based endpoint access
- Organization creation and activation
- Duplicate organization validation
- Tenant isolation
- Route configuration validation
- Route activation and deactivation
- Configuration version tracking
- Audit record generation
- Rate limit enforcement
- Request forwarding and analytics integration

---

## 🗺️ Development Roadmap

### Phase 1 – API Management Service

- [x] Microservices project structure
- [x] MySQL database integration
- [x] Flyway database migrations
- [x] JWT authentication
- [x] Role-based authorization
- [x] Organization management
- [x] Tenant administrator management
- [x] API route management
- [x] Route configuration versioning
- [x] Audit logging
- [x] Global exception handling
- [x] Request validation

### Phase 2 – React Admin Dashboard

- [x] Authentication interface
- [x] Platform administrator dashboard
- [x] Tenant administrator dashboard
- [x] Organization management interface
- [x] API route configuration interface
- [x] Configuration history
- [x] Audit record interface
- [x] Responsive design
- [x] Dark mode

### Phase 3 – Smart Gateway Service

- [x] Route configuration loader
- [x] Route registry
- [x] Path pattern matching
- [x] HTTP method validation
- [x] Redis rate limiting logic
- [x] Kafka configuration consumer
- [ ] Dynamic request forwarding
- [ ] Header transformation execution
- [ ] Idempotency enforcement
- [ ] API key validation
- [ ] Timeout management
- [ ] Kafka event publishing
- [ ] End-to-end gateway testing

### Phase 4 – Analytics Service

- [ ] MongoDB integration
- [ ] Kafka access event consumer
- [ ] API traffic event storage
- [ ] Request latency monitoring
- [ ] API usage analytics
- [ ] Error rate monitoring
- [ ] Real-time analytics dashboard
- [ ] Tenant-specific analytics

### Phase 5 – Deployment & Infrastructure

- [ ] Docker containerization
- [ ] Docker Compose
- [ ] Swagger and OpenAPI documentation
- [ ] GitHub Actions CI/CD
- [ ] Prometheus and Grafana integration
- [ ] Distributed tracing
- [ ] Kubernetes deployment
- [ ] AWS cloud deployment
- [ ] Performance and load testing

---

## 💡 Engineering Concepts

This project explores practical software engineering concepts including:

- Object-Oriented Programming
- Microservices Architecture
- System Design
- Distributed Systems
- Multi-Tenant Architecture
- Event-Driven Architecture
- RESTful API Design
- Authentication and Authorization
- Dependency Injection
- Separation of Concerns
- Database Relationships
- Transaction Management
- Repository Pattern
- Data Transfer Objects
- Distributed Rate Limiting
- Atomic Operations
- Thread-Safe Route Management
- Configuration Versioning
- Exception Handling
- Frontend and Backend Integration

---

## 🌍 Potential Use Cases

- SaaS-based applications
- Enterprise API management
- E-commerce platforms
- FinTech applications
- Food delivery platforms
- Multi-tenant applications
- Microservices-based systems
- Centralized API traffic management

---

## 👨‍💻 Author

### Balaji Mahadik

**B.Tech – Computer Science & Engineering**

Java Developer | Backend Developer | Full-Stack Developer

Passionate about backend engineering, distributed systems, microservices architecture, and building reliable software solutions.

[![GitHub](https://img.shields.io/badge/GitHub-balajimahadik-181717?style=for-the-badge&logo=github)](https://github.com/balajimahadik)

---

## ⭐ Support

If you find this project interesting or useful, consider giving this repository a star.

Feedback, suggestions, and contributions are welcome.

---

<div align="center">

### 🛡️ Gatekeeper

**Centralize. Secure. Route. Monitor.**

Built with Java, Spring Boot, and React.js

🚀 Actively under development

</div>
