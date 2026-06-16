# Healthcare Platform - Setup & Testing Guide

## Project Overview
Multi-module microservices healthcare platform built with Spring Boot 3.2 and Spring Cloud 2023, featuring:
- User Service (Authentication & User Management)
- Appointment Service (Appointment Management with inter-service communication)
- Report Service (Medical Reports with PDF generation and S3 storage)

## Fixed Issues

### 1. **JWT Security Implementation** ✅
- Implemented complete `JwtAuthenticationFilter` for all services
- Implemented `JwtTokenProvider` with token generation and validation
- Fixed `CustomUserDetailsService` for proper user loading
- Spring Security 6 compatibility ensured

### 2. **Configuration Issues** ✅
- Fixed duplicate `spring` section in user-service `application.yml`
- Created local development profiles (`application-local.yml`) for all services
- Configured services to run without Eureka and Config Server locally

### 3. **Dependency Issues** ✅
- Fixed Spring Cloud Sleuth version in parent POM
- Removed unavailable OpenTelemetry Instrumentation dependency
- All dependencies now properly resolved

### 4. **Compilation Fixes** ✅
- Fixed `CorrelationIdFeignInterceptor` - replaced deprecated `getUrl()` method
- Updated Feign clients to use `Map<String, Object>` instead of `Object`
- Added proper validation annotations to all DTOs

### 5. **Build Status** ✅
- `mvn clean package` - **SUCCESS**
- All JAR files generated successfully

## Prerequisites

### Required Software
- Java 17+
- Maven 3.8+
- MySQL 8.0+
- Git

### Optional (for full deployment)
- Docker & Docker Compose
- AWS S3 Account (for Report Service)

## Local Development Setup

### Step 1: Setup MySQL Databases

```bash
# Create databases
mysql -u root -p

# Execute:
CREATE DATABASE healthcare_users;
CREATE DATABASE healthcare_appointments;
CREATE DATABASE healthcare_reports;
```

### Step 2: Start Services Locally (Without Docker)

Each service can be run independently with the `local` profile.

**Terminal 1 - User Service:**
```bash
cd user-service
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=local"
# Runs on http://localhost:8081/api/v1
```

**Terminal 2 - Appointment Service:**
```bash
cd appointment-service
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=local"
# Runs on http://localhost:8082/api/v1
```

**Terminal 3 - Report Service:**
```bash
cd report-service
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=local"
# Runs on http://localhost:8083/api/v1
```

### Alternative: Run with JAR Files

```bash
# Build
mvn clean package

# User Service
java -jar user-service/target/user-service-1.0.0.jar --spring.profiles.active=local

# Appointment Service  
java -jar appointment-service/target/appointment-service-1.0.0.jar --spring.profiles.active=local

# Report Service
java -jar report-service/target/report-service-1.0.0.jar --spring.profiles.active=local
```

## API Testing with Postman

### Step 1: Import Collection
1. Open Postman
2. Click **Import**
3. Select `Healthcare_Platform_Postman_Collection.json`
4. Collection is now available with all endpoints

### Step 2: Configure Variables
Collection variables are pre-configured:
- `jwt_token`: Set after login
- `base_url`: http://localhost:8081/api/v1
- `appointment_base_url`: http://localhost:8082/api/v1
- `report_base_url`: http://localhost:8083/api/v1

### Step 3: Authentication Flow

#### Create a New User
**POST** `http://localhost:8081/api/v1/auth/users`
```json
{
  "email": "testuser@healthcare.com",
  "password": "TestPassword123!",
  "firstName": "Test",
  "lastName": "User",
  "phone": "+1-555-0001"
}
```

#### Login to Get JWT Token
**POST** `http://localhost:8081/api/v1/auth/login`
```json
{
  "email": "testuser@healthcare.com",
  "password": "TestPassword123!"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "type": "Bearer",
  "expiresIn": 86400,
  "user": {
    "id": 1,
    "email": "testuser@healthcare.com",
    "firstName": "Test",
    "lastName": "User",
    "phone": "+1-555-0001",
    "role": "PATIENT",
    "isActive": true,
    "createdAt": "2026-06-11T10:30:00",
    "updatedAt": "2026-06-11T10:30:00"
  }
}
```

**Store token in Postman variable:**
- Copy the `token` value
- In Postman collection, set `{{jwt_token}}` to the token value

### Step 4: Test Complete Flow

1. **Create Appointment** → **POST** `/api/v1/appointments`
2. **Get Appointment** → **GET** `/api/v1/appointments/1`
3. **Create Report** → **POST** `/api/v1/reports`
4. **Publish Report** → **PATCH** `/api/v1/reports/1/publish`
5. **Download PDF** → **GET** `/api/v1/reports/1/pdf`

## Sample Test Data

### User 1 - Patient
```json
{
  "email": "patient@healthcare.com",
  "password": "PatientPass123!",
  "firstName": "Jane",
  "lastName": "Patient",
  "phone": "+1-555-1111"
}
```

### User 2 - Doctor
```json
{
  "email": "doctor@healthcare.com",
  "password": "DoctorPass123!",
  "firstName": "John",
  "lastName": "Doctor",
  "phone": "+1-555-2222"
}
```

### User 3 - Admin
```json
{
  "email": "admin@healthcare.com",
  "password": "AdminPass123!",
  "firstName": "Admin",
  "lastName": "User",
  "phone": "+1-555-3333"
}
```

## Endpoints Summary

### User Service (Port 8081)
| Method | Endpoint | Auth Required | Description |
|--------|----------|---------------|-------------|
| POST | `/auth/users` | No | Register user |
| POST | `/auth/login` | No | Login & get token |
| POST | `/auth/validate` | Yes | Validate token |
| GET | `/users/{id}` | Yes | Get user by ID |
| GET | `/users` | Yes (ADMIN) | List all users |
| PUT | `/users/{id}` | Yes | Update user |
| DELETE | `/users/{id}` | Yes (ADMIN) | Delete user |

### Appointment Service (Port 8082)
| Method | Endpoint | Auth Required | Description |
|--------|----------|---------------|-------------|
| POST | `/appointments` | Yes | Create appointment |
| GET | `/appointments/{id}` | Yes | Get appointment |
| GET | `/appointments/patient/{id}` | Yes | Get patient appointments |
| GET | `/appointments/doctor/{id}` | Yes | Get doctor appointments |
| GET | `/appointments/date-range` | Yes (ADMIN) | Get appointments by date |
| PUT | `/appointments/{id}` | Yes | Update appointment |
| PATCH | `/appointments/{id}/cancel` | Yes | Cancel appointment |
| DELETE | `/appointments/{id}` | Yes (ADMIN) | Delete appointment |

### Report Service (Port 8083)
| Method | Endpoint | Auth Required | Description |
|--------|----------|---------------|-------------|
| POST | `/reports` | Yes (DOCTOR) | Create report |
| GET | `/reports/{id}` | Yes | Get report |
| GET | `/reports/patient/{id}` | Yes | Get patient reports |
| GET | `/reports/doctor/{id}` | Yes | Get doctor reports |
| GET | `/reports/date-range` | Yes (ADMIN) | Get reports by date |
| PUT | `/reports/{id}` | Yes (DOCTOR) | Update report (DRAFT only) |
| PATCH | `/reports/{id}/publish` | Yes (DOCTOR) | Publish & generate PDF |
| GET | `/reports/{id}/pdf` | Yes | Download PDF |
| DELETE | `/reports/{id}` | Yes (ADMIN) | Delete report |

## Health Check Endpoints

```bash
# User Service
curl http://localhost:8081/actuator/health

# Appointment Service
curl http://localhost:8082/actuator/health

# Report Service
curl http://localhost:8083/actuator/health
```

## Request Headers

All authenticated requests should include:
```
Authorization: Bearer {jwt_token}
X-Correlation-ID: {uuid} (optional, auto-generated)
Content-Type: application/json
```

## Error Handling

### 401 Unauthorized
```json
{
  "timestamp": "2026-06-11T10:30:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid JWT token"
}
```

### 403 Forbidden
```json
{
  "timestamp": "2026-06-11T10:30:00",
  "status": 403,
  "error": "Forbidden",
  "message": "Access denied for this resource"
}
```

### 404 Not Found
```json
{
  "timestamp": "2026-06-11T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Resource not found"
}
```

### 400 Bad Request
```json
{
  "timestamp": "2026-06-11T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed: Email format is invalid"
}
```

## Configuration

### Local Profile (`application-local.yml`)
- Disables Eureka discovery
- Uses `create-drop` for database initialization
- Enhanced SQL logging
- Local URLs for inter-service communication

### Dev Profile (`application.yml`)
- Eureka enabled
- Uses `validate` for database
- Production-ready configuration

## Troubleshooting

### Service Won't Start
**Issue:** `Port already in use`
```bash
# Find and kill process
# Linux/Mac:
lsof -i :8081
kill -9 <PID>

# Windows:
netstat -ano | findstr :8081
taskkill /PID <PID> /F
```

### JWT Token Expired
- Login again to get a new token
- Default expiration: 24 hours

### Database Connection Failed
- Ensure MySQL is running
- Verify database credentials in `application-local.yml`
- Create databases: `healthcare_users`, `healthcare_appointments`, `healthcare_reports`

### Feign Client Connection Failed
- Ensure all services are running on correct ports
- Check service URLs in configuration files

## Performance & Monitoring

### View Application Logs
```bash
# All services log to: logs/{service-name}.log
tail -f logs/user-service.log
```

### Correlation IDs
All requests are tracked with correlation IDs for distributed tracing:
```
X-Correlation-ID: a1b2c3d4-e5f6-g7h8-i9j0-k1l2m3n4o5p6
```

## Security Notes

1. **JWT Secret** - Change in production
2. **Database Credentials** - Use environment variables in production
3. **HTTPS** - Use in production
4. **CORS** - Configure as needed
5. **Password Policy** - Minimum 6 characters (consider improving)

## Deployment

### With Docker Compose
```bash
# All services with MySQL
docker-compose up -d

# Services will be available at:
# User: http://localhost:8081/api/v1
# Appointment: http://localhost:8082/api/v1
# Report: http://localhost:8083/api/v1
```

### Manual Build & Deploy
```bash
mvn clean package
java -jar service-name/target/service-name-1.0.0.jar
```

## Support & Documentation

- Spring Boot 3.2: https://spring.io/projects/spring-boot
- Spring Security: https://spring.io/projects/spring-security
- Spring Cloud: https://spring.io/projects/spring-cloud
- OpenFeign: https://spring.io/projects/spring-cloud-openfeign
