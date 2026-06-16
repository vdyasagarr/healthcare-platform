# Healthcare Platform - Microservices Architecture

Production-grade healthcare platform built with Spring Boot 3.2 and Java 17.

## Project Structure

```
healthcare-platform/
├── user-service/           # User Management Service (Port 8081)
├── appointment-service/    # Appointment Management Service (Port 8082)
├── report-service/         # Medical Report Service (Port 8083)
├── pom.xml                # Parent POM - Dependency Management
├── docker-compose.yml     # Local Development Environment
└── .gitignore
```

## Services Overview

### 1. User Service (Port 8081)
Handles user management, authentication, and JWT token generation.

**Database:** `healthcare_users`
**Key Entities:** User, UserRole

**Features:**
- User registration and management
- JWT-based authentication
- Role-based access control (ADMIN, DOCTOR, PATIENT)
- Profile picture management (AWS S3)

**API Endpoints:**
```
POST   /api/v1/auth/login              # Authenticate user
POST   /api/v1/auth/validate           # Validate JWT token
GET    /api/v1/users/{id}              # Get user details
GET    /api/v1/users                   # List all users (ADMIN only)
POST   /api/v1/users                   # Create new user
PUT    /api/v1/users/{id}              # Update user
DELETE /api/v1/users/{id}              # Delete user (ADMIN only)
```

### 2. Appointment Service (Port 8082)
Manages doctor-patient appointments and scheduling.

**Database:** `healthcare_appointments`
**Key Entities:** Appointment, AppointmentStatus

**Features:**
- Appointment booking and management
- Status tracking (SCHEDULED, CONFIRMED, COMPLETED, CANCELLED, etc.)
- Patient and doctor-specific queries
- Date range filtering
- Inter-service communication with User Service

**API Endpoints:**
```
POST   /api/v1/appointments                    # Create appointment
GET    /api/v1/appointments/{id}               # Get appointment details
GET    /api/v1/appointments/patient/{patientId}    # Patient appointments
GET    /api/v1/appointments/doctor/{doctorId}     # Doctor appointments
GET    /api/v1/appointments/date-range         # Date range query
PUT    /api/v1/appointments/{id}               # Update appointment
PATCH  /api/v1/appointments/{id}/cancel        # Cancel appointment
DELETE /api/v1/appointments/{id}               # Delete appointment (ADMIN)
```

### 3. Report Service (Port 8083)
Manages medical reports and generates PDF documents.

**Database:** `healthcare_reports`
**Key Entities:** Report, ReportStatus

**Features:**
- Medical report creation and management
- Report status lifecycle (DRAFT → COMPLETED → SENT_TO_PATIENT → ARCHIVED)
- PDF generation and download
- S3 storage integration
- Cross-service communication with User and Appointment services

**API Endpoints:**
```
POST   /api/v1/reports                      # Create report
GET    /api/v1/reports/{id}                 # Get report details
GET    /api/v1/reports/patient/{patientId}  # Patient reports
GET    /api/v1/reports/doctor/{doctorId}    # Doctor reports
GET    /api/v1/reports/date-range           # Date range query
PUT    /api/v1/reports/{id}                 # Update report
PATCH  /api/v1/reports/{id}/publish         # Publish report
GET    /api/v1/reports/{id}/pdf             # Download PDF report
DELETE /api/v1/reports/{id}                 # Delete report (ADMIN)
```

## Technology Stack

### Core Framework
- **Java 17** - Latest LTS version
- **Spring Boot 3.2.0** - Application framework
- **Spring Cloud 2023.0.0** - Microservices framework
- **Maven 3.9** - Build and dependency management

### Data & Persistence
- **Spring Data JPA** - ORM layer
- **MySQL 8.0** - Database
- **Hibernate** - JPA implementation

### Security
- **Spring Security 6.x** - Authentication/Authorization
- **JWT (JJWT 0.12.3)** - Token-based authentication
- **BCrypt** - Password encryption

### Cloud & Integration
- **AWS SDK 2.20.0** - S3 integration
- **Spring Cloud Eureka** - Service registry
- **Spring Cloud OpenFeign** - REST client for inter-service communication

### Utilities
- **Lombok** - Boilerplate code reduction
- **MapStruct** - DTO mapping
- **iText PDF 5.5.13** - PDF generation (Report Service)
- **Validation API** - Bean validation

### Monitoring
- **Spring Boot Actuator** - Health checks and metrics
- **Prometheus** - Metrics export

## Directory Structure

### Service Structure (Layered Architecture)
Each microservice follows this structure:

```
service-name/
├── src/main/java/com/healthcare/service/
│   ├── controller/          # REST API endpoints
│   ├── service/             # Business logic interfaces
│   │   └── impl/           # Service implementations
│   ├── repository/          # Data access layer
│   ├── entity/              # JPA entities
│   ├── dto/                 # Data Transfer Objects
│   ├── security/            # JWT, authentication filters
│   ├── config/              # Spring configuration
│   ├── exception/           # Custom exceptions & handlers
│   └── client/              # Feign clients (inter-service)
├── src/main/resources/
│   └── application.yml      # Configuration
├── Dockerfile               # Container image
└── pom.xml                  # Service dependencies
```

## Configuration

### Environment Variables

```
# Database
DB_USERNAME=root
DB_PASSWORD=password

# Service Discovery (Eureka)
EUREKA_URI=http://localhost:8761/eureka

# JWT
JWT_SECRET=your-secret-key-change-in-production
JWT_EXPIRATION=86400000  # 24 hours

# AWS (Report Service only)
AWS_S3_BUCKET=healthcare-bucket
AWS_REGION=us-east-1
AWS_ACCESS_KEY=xxx
AWS_SECRET_KEY=xxx
```

### application.yml Structure

```yaml
spring:
  application:
    name: service-name
  datasource:
    url: jdbc:mysql://localhost:3306/healthcare_service
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: validate

server:
  port: 808X
  servlet:
    context-path: /api/v1

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
```

## Building & Running

### Prerequisites
- Java 17+
- Maven 3.9+
- Docker & Docker Compose (for containerized deployment)
- MySQL 8.0 (or use Docker Compose)

### Local Development (IDE)

1. **Build all services:**
   ```bash
   mvn clean install
   ```

2. **Run individual services:**
   ```bash
   # User Service
   cd user-service && mvn spring-boot:run
   
   # Appointment Service
   cd appointment-service && mvn spring-boot:run
   
   # Report Service
   cd report-service && mvn spring-boot:run
   ```

### Docker Development

1. **Build and run all services:**
   ```bash
   docker-compose up -d
   ```

2. **View logs:**
   ```bash
   docker-compose logs -f [service-name]
   ```

3. **Stop services:**
   ```bash
   docker-compose down
   ```

## Database Schema

Each service manages its own database (Database per service pattern):

- **healthcare_users** - Users, Roles, Authentication
- **healthcare_appointments** - Appointments, Scheduling
- **healthcare_reports** - Medical Reports, Documents

## API Authentication

All endpoints (except `/auth/**` and `/actuator/**`) require JWT token:

```
Authorization: Bearer <jwt-token>
```

### Getting a Token

```bash
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password"}'
```

## Service Discovery

Services register with Eureka Server (port 8761):

```
http://localhost:8761
```

All services can discover each other dynamically.

## Inter-Service Communication

Services communicate via Feign clients:

- **Appointment Service** → User Service (user validation)
- **Report Service** → User Service (user details)
- **Report Service** → Appointment Service (appointment info)

## Health Checks

Check service health:

```bash
curl http://localhost:808X/api/v1/actuator/health
```

## Metrics

Prometheus metrics available at:

```
http://localhost:808X/api/v1/actuator/prometheus
```

## Security Features

1. **JWT Authentication** - Stateless token-based security
2. **Role-Based Access Control** - ADMIN, DOCTOR, PATIENT roles
3. **Method-level Security** - @PreAuthorize annotations
4. **Password Encryption** - BCrypt hashing
5. **CORS Protection** - CSRF disabled for APIs
6. **Stateless Sessions** - No session storage

## Naming Conventions

### Packages
- Controllers: `*.controller`
- Services: `*.service`, `*.service.impl`
- Repositories: `*.repository`
- Entities: `*.entity`
- DTOs: `*.dto`
- Configuration: `*.config`
- Security: `*.security`
- Exceptions: `*.exception`

### Classes
- Controllers: `*Controller`
- Services: `*Service`, `*ServiceImpl`
- Repositories: `*Repository`
- Entities: `*Entity` (often omitted)
- DTOs: `*Dto`, `*RequestDto`, `*ResponseDto`
- Exceptions: `*Exception`, `*GlobalExceptionHandler`

### Methods
- Getters: `get*`, `find*`
- Setters: `set*`, `create*`, `update*`
- Deleters: `delete*`, `remove*`
- Validators: `is*`, `validate*`

## Testing

```bash
# Run tests
mvn test

# Run tests with coverage
mvn test jacoco:report

# Run specific test class
mvn test -Dtest=UserServiceTest
```

## Logging

Log level configuration in `application.yml`:

```yaml
logging:
  level:
    root: INFO
    com.healthcare: DEBUG
```

## Deployment

### Docker
Services are Docker-ready. Build images:

```bash
docker build -t user-service:1.0.0 -f user-service/Dockerfile .
docker build -t appointment-service:1.0.0 -f appointment-service/Dockerfile .
docker build -t report-service:1.0.0 -f report-service/Dockerfile .
```

### Kubernetes
Services can be deployed to Kubernetes with minimal changes to configuration.

## Production Checklist

- [ ] Change JWT secret
- [ ] Configure real database credentials
- [ ] Enable HTTPS
- [ ] Set up proper logging and monitoring
- [ ] Configure AWS credentials securely
- [ ] Enable rate limiting
- [ ] Set up CI/CD pipeline
- [ ] Configure service replicas
- [ ] Set up load balancer
- [ ] Enable database backups

## Performance Tuning

- Connection pooling: HikariCP (default)
- Query optimization: Add indexes on frequently queried columns
- Caching: Consider adding Redis
- Database: Use read replicas for high-traffic services

## Troubleshooting

### Service won't start
```bash
# Check if port is already in use
lsof -i :8081
# Kill process if needed
kill -9 <PID>
```

### Database connection errors
- Verify MySQL is running
- Check DB_USERNAME and DB_PASSWORD environment variables
- Ensure database exists

### Eureka registration issues
- Verify Eureka server is running on port 8761
- Check EUREKA_URI environment variable

## Future Enhancements

- [ ] Add caching layer (Redis)
- [ ] Implement event-driven architecture (Kafka/RabbitMQ)
- [ ] Add API Gateway (Spring Cloud Gateway)
- [ ] Implement distributed tracing (Sleuth + Zipkin)
- [ ] Add Config Server for centralized configuration
- [ ] Implement message queue for async operations
- [ ] Add comprehensive API documentation (Swagger/OpenAPI)
- [ ] Circuit breaker pattern (Resilience4j)

## Contributing

1. Create feature branch
2. Follow code conventions
3. Write tests
4. Submit PR

## License

[Your License Here]
