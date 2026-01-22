# Testing Guide - TicketEase

This guide explains how to test your Spring Boot application at different stages of development.

## Table of Contents
1. [Running Unit Tests](#running-unit-tests)
2. [Running Integration Tests](#running-integration-tests)
3. [Manual API Testing](#manual-api-testing)
4. [Testing with Postman](#testing-with-postman)
5. [Testing with cURL](#testing-with-curl)
6. [Testing in Browser](#testing-in-browser)

---

## Running Unit Tests

### Using Maven Command Line

```powershell
# Run all tests
mvn test

# Run a specific test class
mvn test -Dtest=TicketEaseApplicationTests

# Run tests with verbose output
mvn test -X

# Skip tests during build
mvn clean install -DskipTests
```

### Using IDE

**IntelliJ IDEA:**
- Right-click on test class → Run 'TestClassName'
- Or click the green ▶️ button next to the test method
- Run all tests: Right-click `src/test` → Run 'All Tests'

**Eclipse/STS:**
- Right-click test class → Run As → JUnit Test

**VS Code:**
- Click "Run Test" above the test method
- Or use Command Palette → "Java: Run Tests"

### Test Files Created

1. **`TicketEaseApplicationTests.java`** - Tests application context loading
2. **`HealthControllerTest.java`** - Tests REST controller endpoints

---

## Running Integration Tests

Integration tests use `@SpringBootTest` and test the full application context.

```powershell
# Run integration tests
mvn test -Dtest=*Tests
```

---

## Manual API Testing

### Test Endpoints Available

1. **Health Check:** `GET http://localhost:8080/api/health`
2. **Hello Endpoint:** `GET http://localhost:8080/api/hello`

### Start the Application First

```powershell
# Using Maven
mvn spring-boot:run

# Or using IDE - Run TicketEaseApplication.java
```

Wait for: `Started TicketEaseApplication in X.XXX seconds`

---

## Testing with Postman

### Setup
1. Download Postman: https://www.postman.com/downloads/
2. Create a new request

### Test Health Endpoint

**Request:**
- Method: `GET`
- URL: `http://localhost:8080/api/health`
- Headers: None required

**Expected Response:**
```json
{
    "status": "UP",
    "message": "TicketEase API is running"
}
```

### Test Hello Endpoint

**Request:**
- Method: `GET`
- URL: `http://localhost:8080/api/hello`
- Headers: None required

**Expected Response:**
```json
{
    "message": "Hello from TicketEase!"
}
```

---

## Testing with cURL

### Windows PowerShell

```powershell
# Test Health Endpoint
Invoke-RestMethod -Uri "http://localhost:8080/api/health" -Method Get

# Test Hello Endpoint
Invoke-RestMethod -Uri "http://localhost:8080/api/hello" -Method Get
```

### Windows Command Prompt (if cURL is installed)

```cmd
curl http://localhost:8080/api/health
curl http://localhost:8080/api/hello
```

### Linux/Mac/Git Bash

```bash
# Test Health Endpoint
curl http://localhost:8080/api/health

# Test Hello Endpoint
curl http://localhost:8080/api/hello

# Pretty print JSON response
curl http://localhost:8080/api/health | json_pp
```

---

## Testing in Browser

Simply open these URLs in your browser:

1. **Health Check:** http://localhost:8080/api/health
2. **Hello Endpoint:** http://localhost:8080/api/hello

You should see JSON responses displayed in the browser.

---

## Test Configuration

### Test Profile

Tests use a separate configuration file: `src/test/resources/application-test.properties`

- Uses H2 in-memory database (no PostgreSQL needed for tests)
- Faster test execution
- Isolated from development database

### Running Tests Without Database

The test configuration uses H2, so you don't need PostgreSQL running for tests.

---

## Common Test Scenarios

### 1. Test Application Startup

```java
@SpringBootTest
class TicketEaseApplicationTests {
    @Test
    void contextLoads() {
        // Verifies Spring context loads successfully
    }
}
```

### 2. Test REST Controller

```java
@WebMvcTest(HealthController.class)
class HealthControllerTest {
    @Test
    void testHealthEndpoint() {
        // Tests the /api/health endpoint
    }
}
```

### 3. Test with MockMvc

MockMvc allows testing controllers without starting the full server:

```java
mockMvc.perform(get("/api/health"))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.status").value("UP"));
```

---

## Troubleshooting

### Tests Fail with Database Connection Error

- Tests should use H2 (configured in `application-test.properties`)
- Make sure `@ActiveProfiles("test")` is used in test classes
- Check that H2 dependency is in `pom.xml`

### Security Blocks Test Endpoints

- `/api/health` and `/api/hello` are configured as public in `SecurityConfig.java`
- Other endpoints require authentication

### Port 8080 Already in Use

- Change port in `application.properties`: `server.port=8081`
- Or stop the process using port 8080

### Tests Run Slowly

- Use `@WebMvcTest` for controller tests (doesn't load full context)
- Use `@DataJpaTest` for repository tests
- Use `@SpringBootTest` only for integration tests

---

## Next Steps

As you develop more features:

1. **Add Repository Tests** - Test JPA repositories
2. **Add Service Tests** - Test business logic
3. **Add Integration Tests** - Test full request/response cycle
4. **Add Security Tests** - Test authentication/authorization
5. **Add Performance Tests** - Test under load

---

## Quick Test Commands Reference

```powershell
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=HealthControllerTest

# Run with coverage (if JaCoCo is configured)
mvn test jacoco:report

# Start application for manual testing
mvn spring-boot:run

# Build and test
mvn clean test
```
