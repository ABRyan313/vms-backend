# Vehicle Management System (VMS) – Backend

A RESTful backend application for managing vehicles, developed using **Java 17, Spring Boot, Spring Security, and MySQL**.

The application provides vehicle management APIs, JWT-based authentication, request validation, centralized exception handling, and interactive API documentation through Swagger UI.

## Features

- **Vehicle Management** – Create, retrieve, update, and delete vehicles.
- **Pagination** – Retrieve vehicles through paginated endpoints.
- **Authentication** – JWT-based user authentication.
- **User Registration** – Register new user accounts.
- **Authorization** – Secure API access using Spring Security.
- **Validation** – Request validation using Jakarta Bean Validation.
- **Exception Handling** – Centralized REST API exception handling.
- **API Documentation** – Interactive Swagger/OpenAPI documentation.
- **Database Integration** – MySQL with Spring Data JPA.
- **Password Security** – Password hashing using BCrypt.
- **Testing** – Unit and application tests using Spring Boot Test.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot 4.1.2 | Backend framework |
| Spring Web | REST API development |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database persistence |
| MySQL | Relational database |
| Maven | Build and dependency management |
| JWT | Stateless authentication |
| Jakarta Bean Validation | Request validation |
| Springdoc OpenAPI | API documentation |
| JUnit / Spring Boot Test | Testing |

## Project Structure

```text

vms/
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── example/
│   │   │           └── vms/
│   │   │               ├── VmsApplication.java
│   │   │               │
│   │   │               ├── config/
│   │   │               │   ├── SwaggerConfig.java
│   │   │               │   └── security/
│   │   │               │       ├── JwtConfig.java
│   │   │               │       └── SecurityConfig.java
│   │   │               │
│   │   │               ├── exception/
│   │   │               │   ├── GlobalRestApiExceptionHandler.java
│   │   │               │   └── custom/
│   │   │               │       ├── DuplicateResourceException.java
│   │   │               │       ├── InvalidCredentialsException.java
│   │   │               │       └── NotFoundException.java
│   │   │               │
│   │   │               ├── mapper/
│   │   │               │   └── VehicleMapper.java
│   │   │               │
│   │   │               ├── model/
│   │   │               │   ├── domain/
│   │   │               │   │   └── Vehicle.java
│   │   │               │   └── dto/
│   │   │               │       ├── auth/
│   │   │               │       │   ├── AuthRequest.java
│   │   │               │       │   ├── AuthResponse.java
│   │   │               │       │   └── RegisterRequest.java
│   │   │               │       ├── CreateVehicleRequest.java
│   │   │               │       └── UpdateVehicleRequest.java
│   │   │               │
│   │   │               ├── persistence/
│   │   │               │   ├── entity/
│   │   │               │   │   ├── UserEntity.java
│   │   │               │   │   └── VehicleEntity.java
│   │   │               │   └── repository/
│   │   │               │       ├── UserRepository.java
│   │   │               │       └── VehicleRepository.java
│   │   │               │
│   │   │               ├── RestController/
│   │   │               │   ├── AuthController.java
│   │   │               │   └── VehicleController.java
│   │   │               │
│   │   │               ├── security/
│   │   │               │   ├── AuthUser.java
│   │   │               │   ├── AuthUserDetailsService.java
│   │   │               │   └── JwtTokenService.java
│   │   │               │
│   │   │               └── service/
│   │   │                   ├── AuthService.java
│   │   │                   └── VehicleService.java
│   │   │
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-local.properties
│   │       └── application-prod.properties
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── example/
│                   └── vms/
│                       ├── AuthServiceTest.java
│                       ├── VehicleServiceTest.java
│                       └── VmsApplicationTests.java
│
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md

```

## Prerequisites

Ensure the following software is installed:

- Java JDK 17
- MySQL Server
- Git
- Maven (optional when using Maven Wrapper)

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/ABRyan313/vms-backend.git
cd vms-backend
```

### 2. Create the MySQL Database

Create the database using MySQL:

```sql
CREATE DATABASE vehicle_db;
```

### 3. Configure Environment Variables

The application uses environment variables for database credentials and JWT configuration.

Required variables:

| Variable | Description |
|---|---|
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET` | JWT signing secret |
| `DB_URL` | Production database URL |

For local development, the database URL is configured in `application-local.properties`.

Example:

```text
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_secure_jwt_secret
```

Never commit actual credentials or JWT secrets to version control.

### 4. Activate the Local Profile

On Windows PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE="local"
```

The local profile uses:

```text
jdbc:mysql://localhost:3306/vehicle_db
```

### 5. Run the Application

Using Maven Wrapper on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Or using Maven:

```bash
mvn spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

## API Documentation

Swagger UI provides interactive documentation for the REST API.

**Swagger UI:**

http://localhost:8080/swagger-ui/index.html

**OpenAPI JSON:**

http://localhost:8080/v3/api-docs

## REST API Endpoints

### Authentication

Base URL: `/api/auth`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Authenticate and obtain JWT |

### Vehicle Management

Base URL: `/api/vehicles`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/vehicles` | Retrieve paginated vehicles |
| GET | `/api/vehicles/{id}` | Retrieve vehicle by ID |
| POST | `/api/vehicles` | Create a vehicle |
| PUT | `/api/vehicles/{id}` | Update a vehicle |
| DELETE | `/api/vehicles/{id}` | Delete a vehicle |

### Pagination

Example request:

```http
GET /api/vehicles?page=0&size=10
```

Pagination defaults:

- Default page: `0`
- Default page size: `10`
- Maximum page size: `100`

## Authentication

The application uses JWT-based authentication.

To access protected endpoints, include the JWT in the request header:

```http
Authorization: Bearer <your_jwt_token>
```

Obtain the token by logging in through:

```http
POST /api/auth/login
```

## Error Handling

The application uses centralized exception handling to provide consistent REST API error responses.

Common HTTP status codes:

| Status | Description |
|---|---|
| 200 OK | Request successful |
| 201 Created | Resource created |
| 204 No Content | Resource deleted successfully |
| 400 Bad Request | Invalid request or validation failure |
| 401 Unauthorized | Authentication required or invalid |
| 403 Forbidden | Access denied |
| 404 Not Found | Resource not found |
| 409 Conflict | Resource conflict |
| 500 Internal Server Error | Unexpected server error |

## Configuration Profiles

The application supports environment-specific configuration through Spring profiles.

| Profile | Configuration File | Purpose |
|---|---|---|
| `local` | `application-local.properties` | Local development |
| `prod` | `application-prod.properties` | Production environment |

Shared configuration is maintained in `application.properties`.

Sensitive configuration values are supplied through environment variables.

## Testing

Run the test suite using Maven Wrapper:

```powershell
.\mvnw.cmd test
```

The project includes tests for:

- Authentication service
- Vehicle service
- Application context

## Security

- Passwords are hashed using BCrypt.
- JWT secrets are provided through environment variables.
- Database credentials are not stored in source code.
- Protected endpoints are secured through Spring Security.
- Request validation is applied to incoming data.
- Authentication uses JWT tokens.

## License

This project is currently developed for educational and development purposes.

A formal license may be added in the future.

