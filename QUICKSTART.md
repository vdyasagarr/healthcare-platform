# Quick Start Guide

## Prerequisites
- Java 17+
- Maven 3.9+
- Docker & Docker Compose (recommended)
- MySQL 8.0 (or use Docker)

## Option 1: Docker Compose (Recommended)

### Quick Start
```bash
# 1. Clone and navigate to project
cd healthcare-platform

# 2. Start all services (including databases)
docker-compose up -d

# 3. Wait for services to be healthy (1-2 minutes)
docker-compose logs -f

# 4. Verify all services are running
curl http://localhost:8761  # Eureka Server

# 5. Create a test user
curl -X POST http://localhost:8081/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "email": "doctor@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "123-456-7890"
  }'

# 6. Login to get JWT token
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "doctor@example.com",
    "password": "password123"
  }'
```

### Stopping Services
```bash
docker-compose down        # Stop services
docker-compose down -v     # Stop and remove volumes
```

### Viewing Logs
```bash
docker-compose logs -f                      # All services
docker-compose logs -f user-service         # Specific service
docker-compose logs -f --tail=100           # Last 100 lines
```

## Option 2: Local Maven Development

### Setup

1. **Create databases:**
   ```sql
   CREATE DATABASE healthcare_users;
   CREATE DATABASE healthcare_appointments;
   CREATE DATABASE healthcare_reports;
   ```

2. **Build all services:**
   ```bash
   mvn clean install -DskipTests
   ```

3. **Run services in separate terminals:**
   ```bash
   # Terminal 1 - User Service
   cd user-service && mvn spring-boot:run
   
   # Terminal 2 - Appointment Service
   cd appointment-service && mvn spring-boot:run
   
   # Terminal 3 - Report Service
   cd report-service && mvn spring-boot:run
   ```

## Testing the API

### 1. Create User (User Service)
```bash
curl -X POST http://localhost:8081/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "email": "patient@example.com",
    "password": "password123",
    "firstName": "Jane",
    "lastName": "Smith",
    "phone": "098-765-4321"
  }'
```

### 2. Login
```bash
TOKEN=$(curl -s -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "patient@example.com",
    "password": "password123"
  }' | jq -r '.token')

echo $TOKEN
```

### 3. Create Appointment (Appointment Service)
```bash
curl -X POST http://localhost:8082/api/v1/appointments \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "patientId": 1,
    "doctorId": 2,
    "appointmentDateTime": "2024-06-15T14:30:00",
    "notes": "Regular checkup"
  }'
```

### 4. Create Report (Report Service)
```bash
curl -X POST http://localhost:8083/api/v1/reports \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "appointmentId": 1,
    "patientId": 1,
    "doctorId": 2,
    "diagnosis": "Hypertension",
    "prescription": "Lisinopril 10mg daily",
    "notes": "Patient to follow up in 3 months"
  }'
```

## Service URLs

| Service | Port | Base URL | Health |
|---------|------|----------|--------|
| Eureka Server | 8761 | http://localhost:8761 | N/A |
| User Service | 8081 | http://localhost:8081/api/v1 | http://localhost:8081/actuator/health |
| Appointment Service | 8082 | http://localhost:8082/api/v1 | http://localhost:8082/actuator/health |
| Report Service | 8083 | http://localhost:8083/api/v1 | http://localhost:8083/actuator/health |

## Database Ports

| Service | Port |
|---------|------|
| MySQL Users | 3306 |
| MySQL Appointments | 3307 |
| MySQL Reports | 3308 |

## Environment Configuration

Copy `.env.example` to `.env` and update values:

```bash
cp .env.example .env
```

Configure important variables:
- `DB_USERNAME` - Database username
- `DB_PASSWORD` - Database password
- `JWT_SECRET` - JWT signing key
- `AWS_*` - AWS credentials for S3

## Common Issues

### Port Already in Use
```bash
# Find process using port
lsof -i :8081

# Kill process
kill -9 <PID>
```

### Database Connection Failed
- Verify MySQL is running
- Check DB credentials in `.env`
- Ensure databases exist

### Services Not Registering in Eureka
- Wait 30 seconds for registration
- Check Eureka logs
- Verify EUREKA_URI is correct

### JWT Token Expired
- Generate new token
- Default expiration is 24 hours
- Check `JWT_EXPIRATION` environment variable

## Development Tools

### IDE Setup (IntelliJ IDEA)

1. Open project as Maven project
2. Import all modules
3. Set Project SDK to Java 17
4. Enable annotation processing (Lombok)
5. Mark `src/main/java` as Sources Root

### VS Code Setup

1. Install extensions:
   - Extension Pack for Java
   - Spring Boot Extension Pack
   - REST Client (optional)

2. Create `.vscode/launch.json` for debugging

### Using REST Client Extension

Create `test.http` file:

```http
@host = http://localhost:8081
@token = your-jwt-token-here

### Create User
POST {{host}}/api/v1/users
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "password123",
  "firstName": "Test",
  "lastName": "User",
  "phone": "123-456-7890"
}

### Login
POST {{host}}/api/v1/auth/login
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "password123"
}

### Get User
GET {{host}}/api/v1/users/1
Authorization: Bearer {{token}}
```

## Monitoring & Logs

### Health Checks
```bash
# Check service health
curl http://localhost:8081/api/v1/actuator/health | jq

# All services
for port in 8081 8082 8083; do
  echo "Service on port $port:"
  curl http://localhost:$port/api/v1/actuator/health | jq '.status'
done
```

### View Metrics
```bash
curl http://localhost:8081/api/v1/actuator/prometheus | head -20
```

### Check Application Info
```bash
curl http://localhost:8081/api/v1/actuator/info | jq
```

## Next Steps

1. Implement business logic in service classes
2. Add database migration scripts (Flyway/Liquibase)
3. Write unit and integration tests
4. Set up CI/CD pipeline
5. Configure API documentation (Swagger/OpenAPI)
6. Add API rate limiting
7. Implement caching strategy
8. Set up monitoring and alerting
9. Configure production database
10. Set up backup and disaster recovery

## Help & Support

- Check logs: `docker-compose logs -f [service-name]`
- Read main README.md for detailed documentation
- Check service-specific Dockerfiles
- Review application.yml configurations

## Useful Commands

```bash
# Build all services
mvn clean install

# Run tests
mvn test

# Check code quality
mvn jacoco:report

# Generate documentation
mvn javadoc:javadoc

# Create executable JAR
mvn package

# Clean up
mvn clean
```
