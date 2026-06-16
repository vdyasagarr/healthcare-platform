# Project Structure Documentation

## Root Level Files

```
healthcare-platform/
├── pom.xml                          # Parent POM - Centralized dependency management
├── docker-compose.yml               # Local development environment with all services
├── .gitignore                       # Git ignore patterns
├── .env.example                     # Environment configuration template
├── README.md                        # Main documentation
└── QUICKSTART.md                    # Quick start guide
```

## User Service Structure

```
user-service/
├── pom.xml                          # Service-specific dependencies
├── Dockerfile                       # Multi-stage Docker build
├── src/main/
│   ├── java/com/healthcare/userservice/
│   │   ├── UserServiceApplication.java         # Spring Boot entry point
│   │   ├── controller/
│   │   │   ├── UserController.java             # REST endpoints for user management
│   │   │   └── AuthenticationController.java   # Authentication endpoints
│   │   ├── service/
│   │   │   ├── UserService.java                # User business logic interface
│   │   │   ├── AuthenticationService.java      # Authentication logic interface
│   │   │   └── impl/
│   │   │       ├── UserServiceImpl.java         # User service implementation
│   │   │       └── AuthenticationServiceImpl.java  # Auth service implementation
│   │   ├── repository/
│   │   │   └── UserRepository.java             # JPA repository for User entity
│   │   ├── entity/
│   │   │   ├── User.java                       # User JPA entity
│   │   │   └── UserRole.java                   # Role enumeration (ADMIN, DOCTOR, PATIENT)
│   │   ├── dto/
│   │   │   ├── UserDto.java                    # User data transfer object
│   │   │   ├── CreateUserRequestDto.java       # User creation request
│   │   │   ├── AuthenticationRequestDto.java   # Login request
│   │   │   └── JwtResponseDto.java             # JWT response object
│   │   ├── security/
│   │   │   ├── JwtTokenProvider.java           # JWT token generation/validation
│   │   │   ├── JwtAuthenticationFilter.java    # JWT request filter
│   │   │   └── CustomUserDetailsService.java   # Spring Security UserDetailsService
│   │   ├── config/
│   │   │   └── SecurityConfig.java             # Spring Security configuration
│   │   └── exception/
│   │       ├── ResourceNotFoundException.java  # Custom exception
│   │       ├── DuplicateResourceException.java # Custom exception
│   │       ├── GlobalExceptionHandler.java     # Global exception handler
│   │       └── ErrorResponse.java              # Error response DTO
│   └── resources/
│       └── application.yml                     # Service configuration
```

## Appointment Service Structure

```
appointment-service/
├── pom.xml                          # Service-specific dependencies (includes Feign)
├── Dockerfile                       # Multi-stage Docker build
├── src/main/
│   ├── java/com/healthcare/appointmentservice/
│   │   ├── AppointmentServiceApplication.java  # Spring Boot entry point
│   │   ├── controller/
│   │   │   └── AppointmentController.java      # REST endpoints for appointments
│   │   ├── service/
│   │   │   ├── AppointmentService.java         # Appointment business logic interface
│   │   │   └── impl/
│   │   │       └── AppointmentServiceImpl.java  # Appointment service implementation
│   │   ├── repository/
│   │   │   └── AppointmentRepository.java      # JPA repository for Appointment
│   │   ├── entity/
│   │   │   ├── Appointment.java                # Appointment JPA entity
│   │   │   └── AppointmentStatus.java          # Status enumeration
│   │   ├── dto/
│   │   │   ├── AppointmentDto.java             # Appointment data transfer object
│   │   │   └── CreateAppointmentRequestDto.java  # Creation request
│   │   ├── client/
│   │   │   └── UserServiceClient.java          # Feign client for User Service
│   │   ├── security/
│   │   │   ├── JwtTokenProvider.java           # JWT token handling
│   │   │   ├── JwtAuthenticationFilter.java    # JWT request filter
│   │   │   └── CustomUserDetailsService.java   # Spring Security UserDetailsService
│   │   ├── config/
│   │   │   └── SecurityConfig.java             # Spring Security configuration
│   │   └── exception/
│   │       ├── ResourceNotFoundException.java  # Custom exception
│   │       ├── GlobalExceptionHandler.java     # Global exception handler
│   │       └── ErrorResponse.java              # Error response DTO
│   └── resources/
│       └── application.yml                     # Service configuration
```

## Report Service Structure

```
report-service/
├── pom.xml                          # Service-specific dependencies (includes PDF library)
├── Dockerfile                       # Multi-stage Docker build
├── src/main/
│   ├── java/com/healthcare/reportservice/
│   │   ├── ReportServiceApplication.java       # Spring Boot entry point
│   │   ├── controller/
│   │   │   └── ReportController.java           # REST endpoints for reports
│   │   ├── service/
│   │   │   ├── ReportService.java              # Report business logic interface
│   │   │   └── impl/
│   │   │       └── ReportServiceImpl.java       # Report service implementation
│   │   ├── repository/
│   │   │   └── ReportRepository.java           # JPA repository for Report
│   │   ├── entity/
│   │   │   ├── Report.java                     # Report JPA entity
│   │   │   └── ReportStatus.java               # Status enumeration
│   │   ├── dto/
│   │   │   ├── ReportDto.java                  # Report data transfer object
│   │   │   └── CreateReportRequestDto.java     # Creation request
│   │   ├── client/
│   │   │   ├── UserServiceClient.java          # Feign client for User Service
│   │   │   └── AppointmentServiceClient.java   # Feign client for Appointment Service
│   │   ├── security/
│   │   │   ├── JwtTokenProvider.java           # JWT token handling
│   │   │   ├── JwtAuthenticationFilter.java    # JWT request filter
│   │   │   └── CustomUserDetailsService.java   # Spring Security UserDetailsService
│   │   ├── config/
│   │   │   └── SecurityConfig.java             # Spring Security configuration
│   │   └── exception/
│   │       ├── ResourceNotFoundException.java  # Custom exception
│   │       ├── GlobalExceptionHandler.java     # Global exception handler
│   │       └── ErrorResponse.java              # Error response DTO
│   └── resources/
│       └── application.yml                     # Service configuration
```

## Configuration Files Summary

### application.yml Configuration
Each service includes:
- Spring application name and profile
- Database connection settings
- JPA/Hibernate configuration
- Server port and servlet context path
- Management endpoints (Actuator)
- Eureka client settings
- JWT secret and expiration
- AWS S3 configuration (Report Service only)
- Logging configuration

### Docker Configuration
- Multi-stage builds for optimization
- Health checks on all services
- Environment variable support
- Volume mapping for databases
- Network communication between services

## Layered Architecture Pattern

### Controller Layer
- REST API endpoints
- Request validation (@Valid)
- Authorization (@PreAuthorize)
- Response formatting

### Service Layer
- Business logic interfaces
- Service implementations
- Transaction management (@Transactional)
- Inter-service communication (Feign clients)

### Repository Layer
- Data access via Spring Data JPA
- Custom query methods
- Database abstraction

### Entity Layer
- JPA entities with annotations
- Database table mapping
- Relationships and constraints
- Lifecycle hooks (@PrePersist, @PreUpdate)

### DTO Layer
- Data transfer objects for API
- Separation of concerns
- Request/Response models

### Security Layer
- JWT token generation/validation
- Authentication filters
- User details service
- Password encryption

### Config Layer
- Spring configuration classes
- Bean definitions
- Security configuration

### Exception Layer
- Custom exception classes
- Global exception handler
- Error response formatting

## Build and Dependency Management

### Parent POM (Root pom.xml)
- Spring Boot 3.2.0 parent
- Spring Cloud 2023.0.0 BOM
- AWS SDK BOM
- Centralized dependency versions
- Common plugins configuration
- Compiler settings for Java 17
- Annotation processors for Lombok and MapStruct

### Service POMs
- Inherit from parent POM
- Add service-specific dependencies
- Override versions if needed
- Configure service-specific plugins

## Database Schema Pattern

Each microservice has its own database:
- `healthcare_users` - User Service
- `healthcare_appointments` - Appointment Service
- `healthcare_reports` - Report Service

This follows the Database per Service pattern for microservices independence.

## Docker Architecture

### Multi-Stage Docker Builds
1. Builder stage: Compile and package with Maven
2. Runtime stage: Lightweight JRE Alpine image
3. Optimized final image size

### Container Network
- Services communicate via internal Docker network
- Eureka server for service discovery
- Health checks for each service
- Volume mapping for database persistence

## Key Design Decisions

1. **Layered Architecture**: Clear separation of concerns
2. **Database per Service**: Independent data management
3. **JWT Authentication**: Stateless, scalable security
4. **Feign Clients**: Declarative HTTP communication
5. **Spring Cloud**: Service discovery and configuration
6. **Docker**: Containerization and deployment
7. **Maven**: Standard build tool and dependency management
8. **Lombok**: Reduced boilerplate code
9. **MapStruct**: Type-safe DTO mapping
10. **Global Exception Handling**: Centralized error management

## Future Structure Additions

When implementation is done, consider adding:
- `src/test/java` - Unit and integration tests
- `src/main/resources/db/migration` - Flyway migrations
- `docs/` - API documentation
- `logs/` - Application logs (Docker volumes)
- `scripts/` - Database setup and utility scripts
- `.github/workflows/` - CI/CD pipelines
- `kubernetes/` - Kubernetes manifests
