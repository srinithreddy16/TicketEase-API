# Testing TicketEase API - Quick Guide

## Prerequisites

1. **PostgreSQL Database** must be running
   - Database name: `ticketease` (or `ticketease_db` based on config)
   - Username: `postgres`
   - Password: `postgres`
   - Port: `5432`

2. **Java 17+** installed

3. **Maven** installed (or use IDE)

## Step 1: Run the Application

### Option A: Using Maven (Command Line)
```powershell
cd c:\Projects\TicketEase
mvn spring-boot:run
```

### Option B: Using IDE
- Open `TicketEaseApplication.java`
- Run the main method
- Application starts on **http://localhost:8080**

### Option C: Build and Run JAR
```powershell
mvn clean package
java -jar target/ticketease-0.0.1-SNAPSHOT.jar
```

## Step 2: Verify Application is Running

Test the health endpoint:
```bash
curl http://localhost:8080/api/health
```

Expected response:
```json
{
  "status": "UP",
  "message": "TicketEase API is running"
}
```

## Step 3: Test Ticket API Endpoints

### Note: Security Configuration
Currently, ticket endpoints require authentication. For testing, you can:
1. Temporarily disable security for `/api/tickets` endpoints (see SecurityConfig)
2. Or use basic authentication (if configured)

### Test Endpoints

#### 1. Create a Ticket (POST)
```bash
curl -X POST http://localhost:8080/api/tickets \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Fix login bug",
    "description": "Users cannot login with special characters",
    "priority": "HIGH"
  }'
```

**Expected Response (201 Created):**
```json
{
  "id": 1,
  "title": "Fix login bug",
  "description": "Users cannot login with special characters",
  "status": "OPEN",
  "priority": "HIGH",
  "createdAt": "2026-01-26T10:30:00"
}
```

#### 2. Get All Tickets (GET)
```bash
curl http://localhost:8080/api/tickets
```

**Expected Response (200 OK):**
```json
[
  {
    "id": 1,
    "title": "Fix login bug",
    "description": "Users cannot login with special characters",
    "status": "OPEN",
    "priority": "HIGH",
    "createdAt": "2026-01-26T10:30:00"
  }
]
```

#### 3. Get Ticket by ID (GET)
```bash
curl http://localhost:8080/api/tickets/1
```

**Expected Response (200 OK):**
```json
{
  "id": 1,
  "title": "Fix login bug",
  "description": "Users cannot login with special characters",
  "status": "OPEN",
  "priority": "HIGH",
  "createdAt": "2026-01-26T10:30:00"
}
```

#### 4. Update Ticket (PUT)
```bash
curl -X PUT http://localhost:8080/api/tickets/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Fix login bug - Updated",
    "status": "IN_PROGRESS",
    "priority": "MEDIUM"
  }'
```

**Expected Response (200 OK):**
```json
{
  "id": 1,
  "title": "Fix login bug - Updated",
  "description": "Users cannot login with special characters",
  "status": "IN_PROGRESS",
  "priority": "MEDIUM",
  "createdAt": "2026-01-26T10:30:00"
}
```

#### 5. Delete Ticket (DELETE)
```bash
curl -X DELETE http://localhost:8080/api/tickets/1
```

**Expected Response (204 No Content)** - Empty body

## Step 4: Test Validation Errors

### Test Invalid Title (too short)
```bash
curl -X POST http://localhost:8080/api/tickets \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Hi",
    "description": "Test description",
    "priority": "HIGH"
  }'
```

**Expected Response (400 Bad Request):**
```json
{
  "timestamp": "2026-01-26T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "One or more validation errors occurred",
  "errors": {
    "title": "Title must be between 5 and 100 characters"
  }
}
```

### Test Missing Required Fields
```bash
curl -X POST http://localhost:8080/api/tickets \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Ticket"
  }'
```

**Expected Response (400 Bad Request):**
```json
{
  "timestamp": "2026-01-26T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "One or more validation errors occurred",
  "errors": {
    "description": "Description is required",
    "priority": "Priority is required"
  }
}
```

## Step 5: Test Error Handling

### Test Ticket Not Found (404)
```bash
curl http://localhost:8080/api/tickets/999
```

**Expected Response (404 Not Found):**
```json
{
  "timestamp": "2026-01-26T10:30:00",
  "status": 404,
  "error": "Ticket Not Found",
  "message": "Ticket not found with id: 999"
}
```

## Using Postman

1. **Import Collection:**
   - Create a new collection in Postman
   - Add requests for each endpoint above

2. **Set Base URL:**
   - Base URL: `http://localhost:8080`

3. **Test Scenarios:**
   - Create ticket with valid data
   - Create ticket with invalid data (validation errors)
   - Get all tickets
   - Get ticket by ID
   - Update ticket
   - Delete ticket
   - Get non-existent ticket (404 error)

## Valid Enum Values

### TicketStatus:
- `OPEN`
- `IN_PROGRESS`
- `RESOLVED`

### TicketPriority:
- `LOW`
- `MEDIUM`
- `HIGH`

## Troubleshooting

### Issue: 401 Unauthorized
**Solution:** Update `SecurityConfig.java` to permit `/api/tickets/**` endpoints for testing

### Issue: Database Connection Error
**Solution:** 
- Ensure PostgreSQL is running
- Check database credentials in `application.properties`
- Verify database exists: `CREATE DATABASE ticketease;`

### Issue: Port 8080 Already in Use
**Solution:** Change port in `application.properties`:
```properties
server.port=8081
```

### Issue: Validation Not Working
**Solution:** Ensure `spring-boot-starter-validation` is in `pom.xml`

## Quick Test Script (PowerShell)

Save as `test-api.ps1`:
```powershell
$baseUrl = "http://localhost:8080/api/tickets"

# Create Ticket
Write-Host "Creating ticket..."
$createResponse = Invoke-RestMethod -Uri $baseUrl -Method POST -ContentType "application/json" -Body '{
    "title": "Test Ticket from Script",
    "description": "This is a test ticket created via PowerShell script",
    "priority": "MEDIUM"
}'
Write-Host "Created ticket ID: $($createResponse.id)"

# Get All Tickets
Write-Host "`nGetting all tickets..."
$allTickets = Invoke-RestMethod -Uri $baseUrl -Method GET
Write-Host "Total tickets: $($allTickets.Count)"

# Get Ticket by ID
$ticketId = $createResponse.id
Write-Host "`nGetting ticket ID: $ticketId"
$ticket = Invoke-RestMethod -Uri "$baseUrl/$ticketId" -Method GET
Write-Host "Ticket: $($ticket.title) - Status: $($ticket.status)"
```

Run with: `.\test-api.ps1`
