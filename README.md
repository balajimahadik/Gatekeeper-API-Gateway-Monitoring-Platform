
# 🛡️ Gatekeeper – API Gateway & Real-Time API Monitoring Platform

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-green)
![Microservices](https://img.shields.io/badge/Architecture-Microservices-blue)
![React](https://img.shields.io/badge/React.js-Frontend-61DAFB)
![MySQL](https://img.shields.io/badge/Database-MySQL-blue)
![JWT](https://img.shields.io/badge/Security-JWT-black)
![Maven](https://img.shields.io/badge/Build-Maven-red)

## 📌 Project Overview

Gatekeeper is a multi-tenant API Gateway and Real-Time API Monitoring Platform designed to centralize API management, secure API communication, manage traffic, and monitor API performance.

Built using Java, Spring Boot, Microservices Architecture, and React.js, the platform provides a centralized interface for organizations to manage API routes, authentication, access control, and API traffic.

The project demonstrates practical backend engineering, distributed system design, REST API development, database integration, and full-stack application development.

---

## 🚀 Key Features

- Centralized API Gateway
- Microservices-based architecture
- Multi-tenant organization management
- Dynamic API routing
- JWT-based authentication
- Role-based access control
- API key management
- API rate limiting
- Request idempotency
- API monitoring and analytics
- Organization and tenant management
- Interactive React.js dashboard
- RESTful API integration
- Database migration using Flyway

---

## 🏗️ System Architecture

```mermaid
flowchart TD
    A[Client Applications] --> B[Smart Gateway Service]
    B --> C[Backend APIs]
    B --> D[Analytics Service]
    E[React Admin Dashboard] --> F[API Management Service]
    F --> G[(MySQL Database)]
    F -. Route Configuration .-> B
    D --> H[API Monitoring and Analytics]
```

Gatekeeper follows a modular microservices architecture, separating API traffic handling, administrative operations, and analytics into independent services.

---

## 🧩 Microservices

### 1. Smart Gateway Service

Responsible for managing incoming API requests and forwarding them to configured backend services.

- Dynamic request routing
- API traffic management
- Rate limiting
- API key validation
- Request idempotency

### 2. API Management Service

Responsible for administrative operations and platform configuration.

- Organization management
- Tenant management
- User authentication
- JWT token generation
- Role-based authorization
- API route configuration
- Database management

### 3. Analytics Service

Designed to handle API monitoring and analytics.

- API usage monitoring
- Request metrics
- Performance analytics
- Traffic insights

### 4. React Admin Dashboard

Provides a centralized interface for interacting with the platform.

- Organization management
- API configuration
- Administrative operations
- Monitoring dashboard
- Responsive user interface

---

## 🛠️ Technology Stack

| Category | Technologies |
|----------|-------------|
| Programming Language | Java 21, JavaScript |
| Backend | Spring Boot, Spring MVC |
| Architecture | Microservices |
| Security | Spring Security, JWT, BCrypt |
| Frontend | React.js, Bootstrap, HTML5, CSS3 |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Database Migration | Flyway |
| API Communication | REST APIs |
| Build Tools | Maven, Vite, npm |
| API Testing | Postman |
| Version Control | Git, GitHub |
| IDE | IntelliJ IDEA |

---

## 📂 Project Structure

```text
Gatekeeper/
│
├── analytics-service/
│   ├── src/
│   └── pom.xml
│
├── api-management-service/
│   ├── src/
│   ├── frontend/
│   │   ├── src/
│   │   ├── package.json
│   │   └── vite.config.js
│   └── pom.xml
│
├── smart-gateway-service/
│   ├── src/
│   └── pom.xml
│
├── .gitignore
└── README.md
```

---

## 🔐 Security Architecture

Gatekeeper uses Spring Security and JWT-based authentication to secure administrative operations and manage authorized access.

Security mechanisms include:

- Stateless authentication
- JWT token validation
- BCrypt password encryption (password hashing)
- Role-based authorization
- API key validation
- Tenant-based access management

Sensitive credentials should be configured through environment variables and must not be committed to version control.

---

## ⚙️ Getting Started

### Prerequisites

Ensure the following tools are installed:

- Java JDK 21
- Maven
- Node.js and npm
- MySQL
- Git
- IntelliJ IDEA
- Postman

### 1. Clone the Repository

```bash
git clone https://github.com/balajimahadik/Gatekeeper-API-Gateway-Monitoring-Platform.git
```

```bash
cd Gatekeeper-API-Gateway-Monitoring-Platform
```

### 2. Configure MySQL Database

Create the management database:

```sql
CREATE DATABASE gatekeeper_management;
```

Configure database credentials and other required settings in the respective service configuration files.

Configure JWT secrets and API keys securely using environment variables.

### 3. Run API Management Service

```bash
cd api-management-service
mvn spring-boot:run
```

### 4. Run Smart Gateway Service

Open a separate terminal from the project root:

```bash
cd smart-gateway-service
mvn spring-boot:run
```

### 5. Run Analytics Service

Open another terminal from the project root:

```bash
cd analytics-service
mvn spring-boot:run
```

### 6. Run React Frontend

From the project root:

```bash
cd api-management-service/frontend
npm install
npm run dev
```

Open the frontend in your browser:

```text
http://localhost:5173
```

Ensure that all required backend services are running before using the dashboard.

---

## 📡 API Authentication

The platform provides JWT-based authentication for administrative operations.

### Login Endpoint

```http
POST /api/auth/login
```

Example request:

```json
{
  "username": "your-username",
  "password": "your-password"
}
```

After successful authentication, use the generated JWT token for protected API requests.

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

Refer to the controller classes and service configuration files for the exact request fields, available endpoints, and port numbers.

---

## 🔄 Application Workflow

1. Platform administrator authenticates.
2. The platform generates a JWT access token.
3. Administrator creates and manages organizations.
4. API routes and access policies are configured.
5. Client applications send requests through the API Gateway.
6. Gateway validates requests and applies configured policies.
7. Valid requests are forwarded to backend services.
8. API metrics can be processed by the analytics service.

---

## 🌍 Real-World Use Cases

- SaaS platforms
- Enterprise API management
- Multi-tenant applications
- E-commerce platforms
- Microservices-based applications
- Centralized API traffic management
- Backend service monitoring
- API access control

---

## 💡 Engineering Highlights

This project demonstrates practical knowledge of:

- Java backend development
- Microservices architecture
- Distributed system fundamentals
- RESTful API design
- Authentication and authorization
- API gateway architecture
- Relational database management
- Request routing and traffic control
- Frontend and backend integration
- Modular application development
- Git-based version control

---

## 🧪 Testing

The REST APIs can be tested using Postman.

Testing scenarios include:

- User authentication
- Organization creation
- JWT token validation
- Protected API access
- API route configuration
- Rate limit validation
- Unauthorized request handling
- Request forwarding

---

## 🔮 Future Enhancements

- Apache Kafka integration for event-driven analytics
- Redis-based distributed rate limiting
- Docker containerization
- Kubernetes deployment
- Prometheus and Grafana integration
- Automated CI/CD pipelines
- Distributed tracing
- OpenAPI and Swagger documentation
- Cloud deployment using AWS
- Advanced API performance dashboards

---

## 👨‍💻 Author

**Balaji Mahadik**

Computer Science & Engineering Graduate

Java Developer | Backend Developer | Full-Stack Developer

GitHub: [balajimahadik](https://github.com/balajimahadik)

---

## ⭐ Support

If you find this project useful or interesting, consider giving the repository a star.

---

**Gatekeeper — Centralize. Secure. Monitor. Scale.**
