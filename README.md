# Vehicle Management System (VMS) — Backend

A RESTful backend application for managing vehicle fleets, drivers, vehicle assignments, documents, and maintenance records. The system also provides dashboard statistics and JWT-based authentication.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot 4.1.2 | Backend framework |
| Spring Web | REST API development |
| Spring Data JPA | Database access and ORM |
| MySQL | Relational database |
| Spring Security | Application security |
| OAuth2 Resource Server | JWT authentication |
| Bean Validation | Request validation |
| Lombok | Boilerplate code reduction |
| Springdoc OpenAPI 3.2.0 | API documentation |
| AWS SDK for Java 2.31.54 | Amazon S3 integration |
| Maven | Dependency and build management |
| JUnit 5 / Spring Boot Test | Testing |

## Features

### 1. Authentication and Security
- User registration and login.
- JWT-based authentication.
- Stateless security configuration.
- Protected API endpoints.
- Configurable JWT settings.

### 2. Vehicle Management
- Create, retrieve, update, and delete vehicles.
- Manage vehicle status:
  - `ACTIVE`
  - `INACTIVE`
  - `MAINTENANCE`
- Prevent duplicate vehicle numbers.
- Server-side filtering using JPA Specifications.
- Pagination and sorting.

### 3. Driver Management
- Create, retrieve, update, and delete drivers.
- Manage driver status.
- Filter driver records.
- Assign drivers to vehicles.

### 4. Driver–Vehicle Assignment
- Assign drivers to vehicles.
- Manage driver–vehicle assignment records.
- Maintain assignment information.

### 5. Vehicle Document Management
- Upload vehicle documents.
- Replace existing documents.
- Download documents.
- Delete documents.
- Maintain issue dates and expiry dates.
- Track document expiry status:
  - Valid
  - Expiring soon
  - Expired
- Support multiple document types, including:
  - Registration
  - Tax Token
  - Insurance
  - Fitness Certificate
  - Other
- Store files using local filesystem or Amazon S3 storage implementations.

### 6. Vehicle Maintenance Management
- Create maintenance records.
- Update maintenance records.
- Retrieve maintenance history.
- Maintain maintenance information such as date, type, cost, workshop/vendor, and notes.

### 7. Dashboard and Summary
- Total vehicle statistics.
- Active vehicle statistics.
- Maintenance vehicle statistics.
- Vehicle document statistics.
- Maintenance statistics.

## Project Structure

The application follows a layered architecture.

```text
com.example.vms
│
├── config
│   ├── security
│   ├── S3Config.java
│   ├── S3StorageProperties.java
│   ├── StorageProperties.java
│   └── SwaggerConfig.java
│
├── exception
│   ├── custom
│   └── GlobalRestApiExceptionHandler.java
│
├── mapper
│   ├── DriverMapper.java
│   ├── VehicleDocumentMapper.java
│   ├── VehicleMaintenanceMapper.java
│   └── VehicleMapper.java
│
├── model
│   ├── domain
│   ├── dto
│   │   ├── assignment
│   │   ├── auth
│   │   ├── dashboard
│   │   ├── document
│   │   ├── driver
│   │   └── maintenance
│   └── enums
│
├── persistence
│   ├── entity
│   ├── repository
│   └── specification
│
├── restController
│
├── security
│
├── service
│   └── files
│
└── VmsApplication.java
```

### Architectural Responsibilities

| Package | Responsibility |
|---|---|
| `config` | Application configuration, storage configuration, Swagger, and security configuration |
| `exception` | Global REST API exception handling and custom exceptions |
| `mapper` | Mapping between domain models, DTOs, and persistence entities |
| `model.domain` | Core domain models |
| `model.dto` | Request and response DTOs |
| `model.enums` | Application enumerations |
| `persistence.entity` | JPA entities |
| `persistence.repository` | Spring Data JPA repositories |
| `persistence.specification` | Dynamic filtering specifications |
| `restController` | REST API endpoints |
| `security` | Authentication-related components and JWT services |
| `service` | Business logic |
| `service.files` | File validation, document management, and storage implementations |

## Prerequisites

Make sure the following are installed:

- JDK 17
- MySQL Server
- Git
- Maven (optional, since the project includes Maven Wrapper)

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/ABRyan313/vms-backend.git
```

Navigate into the project:

```bash
cd vms-backend
```

### 2. Configure Environment Variables

Configure the required environment variables before running the application.

| Variable | Purpose |
|---|---|
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET` | Secret used for JWT signing and verification |

Do not commit actual credentials or secrets to version control.

### 3. Configure the Database

Create the MySQL database:

```sql
CREATE DATABASE vehicle_db;
```

Configure the database connection in the appropriate application profile properties file.

### 4. Run the Application

The project uses Spring profiles.

For local development:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

For the production profile, configure the production environment and use:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
```

### 5. Build the Project

```powershell
.\mvnw.cmd clean install
```

### 6. Run Tests

```powershell
.\mvnw.cmd test
```

## API Documentation

The project uses Springdoc OpenAPI for API documentation.

After starting the application, access Swagger UI at:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI specification:

```text
http://localhost:8080/v3/api-docs
```

Use Swagger UI to explore endpoints, inspect request/response structures, and test API operations.

## Configuration Profiles

The application contains three configuration files:

| File | Purpose |
|---|---|
| `application.properties` | Common application configuration |
| `application-local.properties` | Local development configuration |
| `application-prod.properties` | Production configuration |

Keep sensitive values in environment variables rather than hardcoding them in configuration files.

## File Storage

The application includes two storage implementations:

- `FileSystemStorageService` — local filesystem storage.
- `S3StorageService` — Amazon S3 storage.

Storage configuration is organized under the `config` package, including:

- `StorageProperties`
- `S3StorageProperties`
- `S3Config`

Configure the required storage settings and AWS credentials for the selected storage implementation before using document upload and download functionality.

## Testing

The project uses Spring Boot Test and JUnit for automated testing.

Run the complete test suite:

```powershell
.\mvnw.cmd test
```

## License

This project is developed as a Vehicle Management System application.
