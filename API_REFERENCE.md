# Healthcare Platform - API Reference Guide

## Service URLs
- **User Service**: `http://localhost:8081/api/v1`
- **Appointment Service**: `http://localhost:8082/api/v1`
- **Report Service**: `http://localhost:8083/api/v1`

---

## 1. USER SERVICE ENDPOINTS

### Authentication
#### POST /auth/login
Login and receive JWT token
```json
Request:
{
  "email": "patient@example.com",
  "password": "SecurePass123!"
}

Response (200):
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "type": "Bearer",
  "expiresIn": 86400,
  "user": {
    "id": 1,
    "email": "patient@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "+1234567890",
    "role": "PATIENT",
    "isActive": true,
    "createdAt": "2026-05-29T02:00:00",
    "updatedAt": "2026-05-29T02:00:00"
  }
}
```

#### POST /auth/validate
Validate JWT token
```
Request Header:
Authorization: Bearer <TOKEN>

Response (200):
true
```

### User Management
#### POST /users
Register new user (no auth required)
```json
Request:
{
  "email": "newpatient@example.com",
  "password": "SecurePass123!",
  "firstName": "Jane",
  "lastName": "Smith",
  "phone": "+9876543210"
}

Response (201):
{
  "id": 2,
  "email": "newpatient@example.com",
  "firstName": "Jane",
  "lastName": "Smith",
  "phone": "+9876543210",
  "role": "PATIENT",
  "isActive": true,
  "createdAt": "2026-05-29T02:10:00",
  "updatedAt": "2026-05-29T02:10:00"
}
```

#### GET /users/{id}
Get user profile
```
Request Header:
Authorization: Bearer <TOKEN>

Response (200):
{
  "id": 1,
  "email": "patient@example.com",
  "firstName": "John",
  "lastName": "Doe",
  ...
}
```

#### GET /users
List all users (ADMIN only)
```
Request Header:
Authorization: Bearer <ADMIN_TOKEN>

Response (200):
[
  { user object },
  { user object }
]
```

#### PUT /users/{id}
Update user profile
```json
Request Header:
Authorization: Bearer <TOKEN>

Request:
{
  "email": "patient@example.com",
  "password": "NewPassword123!",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890"
}

Response (200):
{
  "id": 1,
  ...
}
```

#### DELETE /users/{id}
Delete user (ADMIN only)
```
Request Header:
Authorization: Bearer <ADMIN_TOKEN>

Response (204): No Content
```

---

## 2. APPOINTMENT SERVICE ENDPOINTS

### Appointments
#### POST /appointments
Book appointment
```json
Request Header:
Authorization: Bearer <TOKEN>

Request:
{
  "patientId": 1,
  "doctorId": 2,
  "appointmentDateTime": "2026-06-01T11:30:00",
  "notes": "Regular checkup"
}

Response (201):
{
  "id": 1,
  "patientId": 1,
  "doctorId": 2,
  "appointmentDateTime": "2026-06-01T11:30:00",
  "status": "SCHEDULED",
  "notes": "Regular checkup",
  "createdAt": "2026-05-29T02:15:00",
  "updatedAt": "2026-05-29T02:15:00"
}
```

#### GET /appointments/{id}
Get appointment details
```
Request Header:
Authorization: Bearer <TOKEN>

Response (200):
{
  "id": 1,
  "patientId": 1,
  "doctorId": 2,
  ...
}
```

#### GET /appointments/patient/{patientId}
Get patient's appointments
```
Request Header:
Authorization: Bearer <TOKEN>

Response (200):
[
  { appointment object },
  { appointment object }
]
```

#### GET /appointments/doctor/{doctorId}
Get doctor's appointments
```
Request Header:
Authorization: Bearer <TOKEN>

Response (200):
[
  { appointment object },
  { appointment object }
]
```

#### GET /appointments/date-range
Filter appointments by date range (ADMIN only)
```
Request Header:
Authorization: Bearer <ADMIN_TOKEN>

Query Parameters:
?startDate=2026-06-01T00:00:00&endDate=2026-06-30T23:59:59

Response (200):
[ appointment objects ]
```

#### PUT /appointments/{id}
Update appointment
```json
Request Header:
Authorization: Bearer <TOKEN>

Request:
{
  "patientId": 1,
  "doctorId": 2,
  "appointmentDateTime": "2026-06-02T14:00:00",
  "notes": "Updated notes"
}

Response (200):
{
  "id": 1,
  ...
}
```

#### PATCH /appointments/{id}/cancel
Cancel appointment
```
Request Header:
Authorization: Bearer <TOKEN>

Response (200):
{
  "id": 1,
  "status": "CANCELLED",
  ...
}
```

#### DELETE /appointments/{id}
Delete appointment (ADMIN only)
```
Request Header:
Authorization: Bearer <ADMIN_TOKEN>

Response (204): No Content
```

---

## 3. REPORT SERVICE ENDPOINTS

### Reports
#### POST /reports
Create medical report (DOCTOR only)
```json
Request Header:
Authorization: Bearer <DOCTOR_TOKEN>

Request:
{
  "appointmentId": 1,
  "patientId": 1,
  "doctorId": 2,
  "diagnosis": "Hypertension",
  "prescription": "Lisinopril 10mg daily",
  "notes": "BP elevated, monitor closely"
}

Response (201):
{
  "id": 1,
  "appointmentId": 1,
  "patientId": 1,
  "doctorId": 2,
  "diagnosis": "Hypertension",
  "prescription": "Lisinopril 10mg daily",
  "notes": "BP elevated, monitor closely",
  "fileUrl": null,
  "status": "DRAFT",
  "createdAt": "2026-05-29T02:20:00",
  "updatedAt": "2026-05-29T02:20:00"
}
```

#### GET /reports/{id}
Get report details
```
Request Header:
Authorization: Bearer <TOKEN>

Response (200):
{
  "id": 1,
  "status": "DRAFT",
  ...
}
```

#### GET /reports/patient/{patientId}
Get patient's reports
```
Request Header:
Authorization: Bearer <TOKEN>

Response (200):
[
  { report object },
  { report object }
]
```

#### GET /reports/doctor/{doctorId}
Get doctor's reports
```
Request Header:
Authorization: Bearer <DOCTOR_TOKEN>

Response (200):
[
  { report object },
  { report object }
]
```

#### GET /reports/date-range
Filter reports by date range (ADMIN only)
```
Request Header:
Authorization: Bearer <ADMIN_TOKEN>

Query Parameters:
?startDate=2026-06-01T00:00:00&endDate=2026-06-30T23:59:59

Response (200):
[ report objects ]
```

#### PUT /reports/{id}
Update report (DOCTOR only, DRAFT status only)
```json
Request Header:
Authorization: Bearer <DOCTOR_TOKEN>

Request:
{
  "appointmentId": 1,
  "patientId": 1,
  "doctorId": 2,
  "diagnosis": "Updated diagnosis",
  "prescription": "Updated prescription",
  "notes": "Updated notes"
}

Response (200):
{
  "id": 1,
  ...
}
```

#### PATCH /reports/{id}/publish
Publish report (DOCTOR only)
- Generates PDF
- Uploads to AWS S3
- Sets status to SENT_TO_PATIENT
- Returns S3 file URL
```
Request Header:
Authorization: Bearer <DOCTOR_TOKEN>

Response (200):
{
  "id": 1,
  "fileUrl": "https://healthcare-bucket.s3.amazonaws.com/reports/uuid.pdf",
  "status": "SENT_TO_PATIENT",
  ...
}
```

#### GET /reports/{id}/pdf
Download report as PDF
```
Request Header:
Authorization: Bearer <TOKEN>

Response (200):
[PDF file stream]

Headers:
Content-Type: application/pdf
Content-Disposition: attachment; filename=report_1.pdf
```

#### DELETE /reports/{id}
Delete report (ADMIN only)
- Deletes from database
- Removes file from S3
```
Request Header:
Authorization: Bearer <ADMIN_TOKEN>

Response (204): No Content
```

---

## Error Responses

### 400 Bad Request
```json
{
  "timestamp": "2026-05-29T02:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed: email must be valid"
}
```

### 401 Unauthorized
```json
{
  "timestamp": "2026-05-29T02:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid credentials"
}
```

### 403 Forbidden
```json
{
  "timestamp": "2026-05-29T02:00:00",
  "status": 403,
  "error": "Forbidden",
  "message": "Access denied"
}
```

### 404 Not Found
```json
{
  "timestamp": "2026-05-29T02:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id: 999"
}
```

### 409 Conflict
```json
{
  "timestamp": "2026-05-29T02:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "Email already registered"
}
```

### 500 Internal Server Error
```json
{
  "timestamp": "2026-05-29T02:00:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred"
}
```

---

## Common Headers

### Required Headers
```
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json (for POST/PUT requests)
```

### JWT Token Format
```
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJwYXRpZW50QGV4YW1wbGUuY29tIiwiaWF0IjoxNjg1Mzc3NjAwLCJleHAiOjE2ODU0NjQwMDB9.signature
```

---

## Pagination & Filtering

Appointment and Report services support filtering:

### By Date Range
```
GET /appointments/date-range?startDate=2026-06-01T00:00:00&endDate=2026-06-30T23:59:59
GET /reports/date-range?startDate=2026-06-01T00:00:00&endDate=2026-06-30T23:59:59
```

### By Patient
```
GET /appointments/patient/1
GET /reports/patient/1
```

### By Doctor
```
GET /appointments/doctor/2
GET /reports/doctor/2
```

---

## Quick Test Workflow

1. **Register User**
   ```bash
   POST /users (User Service)
   ```

2. **Login**
   ```bash
   POST /auth/login (User Service)
   ```

3. **Book Appointment**
   ```bash
   POST /appointments (Appointment Service)
   Use JWT token from login
   ```

4. **Create Report**
   ```bash
   POST /reports (Report Service)
   Doctor creates report for appointment
   ```

5. **Publish Report**
   ```bash
   PATCH /reports/{id}/publish (Report Service)
   Generates PDF and uploads to S3
   ```

6. **Download Report**
   ```bash
   GET /reports/{id}/pdf (Report Service)
   Downloads PDF from S3
   ```
