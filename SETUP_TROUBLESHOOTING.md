# Healthcare Platform - Setup & Troubleshooting Guide

## Quick Start Setup

### Prerequisites
- Java 17 or higher
- Maven 3.9+
- MySQL 8.0+
- Docker & Docker Compose (optional)
- AWS Account with S3 bucket (for file uploads)

### 1. Database Setup

```bash
# Connect to MySQL
mysql -u root -p

# Create databases
CREATE DATABASE healthcare_users;
CREATE DATABASE healthcare_appointments;
CREATE DATABASE healthcare_reports;

# Verify
SHOW DATABASES;
```

### 2. Environment Configuration

Create `.env` file in project root:
```bash
# Database Configuration
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
DB_HOST=localhost

# JWT Configuration
JWT_SECRET=your-super-secret-key-change-in-production-minimum-32-chars
JWT_EXPIRATION=86400000  # 24 hours in milliseconds

# AWS S3 Configuration
AWS_REGION=us-east-1
AWS_S3_BUCKET=your-bucket-name
AWS_ACCESS_KEY_ID=your_aws_access_key
AWS_SECRET_ACCESS_KEY=your_aws_secret_key

# Service Discovery
EUREKA_URI=http://localhost:8761/eureka
```

### 3. Build the Project

```bash
# Full build with tests
mvn clean install

# Build without tests (faster)
mvn clean install -DskipTests

# Compile only
mvn clean compile

# Success indicator:
# [INFO] BUILD SUCCESS
```

### 4. Start Services

#### Option A: Docker Compose (Recommended)
```bash
docker-compose up -d
```

#### Option B: Individual Maven Run
```bash
# Terminal 1 - User Service
cd user-service
mvn spring-boot:run

# Terminal 2 - Appointment Service
cd appointment-service
mvn spring-boot:run

# Terminal 3 - Report Service
cd report-service
mvn spring-boot:run
```

#### Option C: Packaged JAR
```bash
mvn clean package

# Run User Service
java -jar user-service/target/user-service-1.0.0.jar

# Run Appointment Service
java -jar appointment-service/target/appointment-service-1.0.0.jar

# Run Report Service
java -jar report-service/target/report-service-1.0.0.jar
```

### 5. Verify Services

```bash
# Check if services are running
curl -s http://localhost:8081/api/v1/users
curl -s http://localhost:8082/api/v1/appointments
curl -s http://localhost:8083/api/v1/reports

# Expected response (401 Unauthorized):
# {"timestamp":"...","status":401,"error":"Unauthorized",...}
```

---

## Common Issues & Solutions

### Issue 1: MySQL Connection Failed
```
Error: Communications link failure
```

**Solution:**
```bash
# Check MySQL is running
mysql -u root -p -e "SELECT 1;"

# Verify database exists
mysql -u root -p -e "SHOW DATABASES;"

# Check connection string in application.yml
# Should be: jdbc:mysql://localhost:3306/healthcare_users

# Ensure credentials in .env match MySQL
DB_USERNAME=root
DB_PASSWORD=your_password
```

### Issue 2: Port Already in Use
```
Error: Bind exception: Address already in use
```

**Solution:**
```bash
# Find process using port
# On Windows:
netstat -ano | findstr :8081

# On Linux/Mac:
lsof -i :8081

# Kill process (Windows):
taskkill /PID <process_id> /F

# Kill process (Linux/Mac):
kill -9 <process_id>

# Or use different ports in application.yml:
server:
  port: 8084  # Changed from 8081
```

### Issue 3: AWS S3 Upload Fails
```
Error: Unable to execute HTTP request: Connection refused
```

**Solution:**
```bash
# 1. Verify AWS credentials
echo $AWS_ACCESS_KEY_ID
echo $AWS_SECRET_ACCESS_KEY

# 2. Test S3 bucket access
# Install AWS CLI if needed:
pip install awscli

# Test credentials:
aws s3 ls --profile default

# 3. Ensure bucket exists and region matches:
aws s3api list-buckets

# 4. Check IAM permissions:
# User must have s3:GetObject, s3:PutObject, s3:DeleteObject
```

### Issue 4: JWT Token Validation Fails
```
Error: JWT validation error
```

**Solution:**
```bash
# 1. Verify JWT_SECRET is set
echo $JWT_SECRET

# 2. Check JWT_EXPIRATION is reasonable (in milliseconds)
# 86400000 = 24 hours
# 3600000 = 1 hour

# 3. Ensure all services use same JWT_SECRET
# Check in all three application.yml files

# 4. Token might be expired, login again
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password"}'
```

### Issue 5: Compilation Errors
```
Error: cannot find symbol
Error: class X cannot be resolved
```

**Solution:**
```bash
# 1. Clean Maven cache
mvn clean

# 2. Update dependencies
mvn dependency:resolve
mvn dependency:tree

# 3. Check Java version
java -version
# Should be 17 or higher

# 4. Force full rebuild
mvn clean compile -U

# 5. Check for missing imports in Java files
grep -r "^import" src/main/java | sort -u
```

### Issue 6: Permission Denied for File Operations
```
Error: Permission denied or Access Denied
```

**Solution:**
```bash
# 1. Check file permissions on PDFs/uploads
# 2. Ensure tmp directory is writable
# On Linux/Mac:
chmod -R 755 /tmp

# 3. Verify S3 bucket policy allows uploads:
aws s3api get-bucket-policy --bucket healthcare-bucket

# 4. Check IAM user has correct permissions:
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "s3:GetObject",
        "s3:PutObject",
        "s3:DeleteObject"
      ],
      "Resource": "arn:aws:s3:::healthcare-bucket/*"
    }
  ]
}
```

### Issue 7: Database Not Found
```
Error: Unknown database 'healthcare_users'
```

**Solution:**
```bash
# 1. Create missing databases
mysql -u root -p -e "
CREATE DATABASE IF NOT EXISTS healthcare_users;
CREATE DATABASE IF NOT EXISTS healthcare_appointments;
CREATE DATABASE IF NOT EXISTS healthcare_reports;
"

# 2. Verify databases created
mysql -u root -p -e "SHOW DATABASES LIKE 'healthcare%';"

# 3. Check datasource URL in application.yml
# Ensure database name matches
```

### Issue 8: Memory Issues
```
Error: OutOfMemoryError: Java heap space
```

**Solution:**
```bash
# Increase heap size when running
java -Xmx1024m -jar service.jar

# Or set JAVA_OPTS before Maven
export JAVA_OPTS="-Xmx512m -Xms256m"
mvn spring-boot:run
```

---

## Performance Tuning

### MySQL Optimization
```bash
# Add indexes for frequent queries
mysql -u root -p healthcare_appointments < - << EOF
ALTER TABLE appointments ADD INDEX idx_patient (patientId);
ALTER TABLE appointments ADD INDEX idx_doctor (doctorId);
ALTER TABLE reports ADD INDEX idx_patient (patientId);
ALTER TABLE reports ADD INDEX idx_doctor (doctorId);
EOF
```

### Connection Pool
```yaml
# In application.yml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
```

### Cache Configuration
```yaml
# Add Redis for caching (optional)
spring:
  cache:
    type: redis
```

---

## Monitoring & Logs

### Check Service Health
```bash
# User Service Health
curl http://localhost:8081/actuator/health

# Appointment Service Health
curl http://localhost:8082/actuator/health

# Report Service Health
curl http://localhost:8083/actuator/health
```

### View Metrics
```bash
# Prometheus metrics
curl http://localhost:8081/actuator/prometheus
```

### Monitor Logs
```bash
# With Docker
docker-compose logs -f user-service
docker-compose logs -f appointment-service
docker-compose logs -f report-service

# With Maven
# Check console output or log files in target/ directory
```

### Enable Debug Logging
```yaml
# In application.yml
logging:
  level:
    com.healthcare: DEBUG
    org.springframework.security: DEBUG
    org.springframework.web: DEBUG
```

---

## Deployment Checklist

- [ ] All three services build successfully
- [ ] MySQL databases created and accessible
- [ ] AWS credentials configured
- [ ] S3 bucket created and accessible
- [ ] JWT_SECRET set to secure value
- [ ] All environment variables in .env
- [ ] Services start without errors
- [ ] Health endpoints respond
- [ ] Can register new user
- [ ] Can login and get JWT token
- [ ] Can book appointment
- [ ] Can create and publish reports
- [ ] Reports upload to S3 successfully
- [ ] PDFs generate and download correctly

---

## Testing with Postman

### 1. Create Collection
Create a new Postman collection called "Healthcare Platform"

### 2. Set Variables
```json
{
  "base_url": "http://localhost",
  "user_port": "8081",
  "appointment_port": "8082",
  "report_port": "8083",
  "api_path": "/api/v1",
  "token": ""
}
```

### 3. Add Requests
- POST /auth/login (save token to {{token}})
- POST /users (register)
- GET /users/{id}
- POST /appointments
- GET /appointments/patient/{id}
- POST /reports
- PATCH /reports/{id}/publish
- GET /reports/{id}/pdf

### 4. Authorization
Set to: Bearer Token
Token: {{token}}

---

## Docker Compose Troubleshooting

### Container won't start
```bash
# Check logs
docker-compose logs service-name

# Rebuild images
docker-compose build --no-cache

# Remove and restart
docker-compose down -v
docker-compose up -d
```

### Port conflicts
```bash
# List running containers
docker ps -a

# Check port mapping
docker port user-service

# Kill container if needed
docker kill container_id
```

---

## FAQ

**Q: How do I reset the database?**
```bash
mysql -u root -p -e "
DROP DATABASE healthcare_users;
DROP DATABASE healthcare_appointments;
DROP DATABASE healthcare_reports;
"
# Then recreate databases as shown in setup
```

**Q: How do I change the port?**
Edit application.yml:
```yaml
server:
  port: 9081  # Changed from 8081
```

**Q: How do I enable CORS?**
Add to SecurityConfig:
```java
.cors(cors -> cors.configurationSource(request -> 
  new CorsConfiguration().applyPermitDefaultValues()))
```

**Q: How do I add a new user role?**
1. Add to UserRole enum
2. Update PreAuthorize annotations
3. Update SecurityConfig

**Q: How do I backup S3 files?**
```bash
aws s3 sync s3://healthcare-bucket ./backup/
```

---

## Support Resources

- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **Spring Security**: https://spring.io/projects/spring-security
- **AWS SDK**: https://docs.aws.amazon.com/sdk-for-java/
- **MySQL**: https://dev.mysql.com/doc/
- **JWT**: https://jwt.io/
