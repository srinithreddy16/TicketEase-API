# Quick Testing Reference

## 🚀 Quick Start Testing

### 1. Run All Tests
```powershell


mvn test
```

### 2. Start Application for Manual Testing
```powershell
mvn spring-boot:run
```

### 3. Test Endpoints in Browser
- Health: http://localhost:8080/api/health
- Hello: http://localhost:8080/api/hello

### 4. Test with PowerShell
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/health"
Invoke-RestMethod -Uri "http://localhost:8080/api/hello"
```

## 📋 Test Files

- `TicketEaseApplicationTests.java` - Application context tests
- `HealthControllerTest.java` - REST endpoint tests

## ✅ Expected Test Results

When you run `mvn test`, you should see:
- ✅ TicketEaseApplicationTests.contextLoads()
- ✅ TicketEaseApplicationTests.applicationStarts()
- ✅ HealthControllerTest.testHealthEndpoint()
- ✅ HealthControllerTest.testHelloEndpoint()

## 🔍 Verify Application is Running

After starting with `mvn spring-boot:run`, look for:
```
Started TicketEaseApplication in X.XXX seconds
```

Then test endpoints are ready!
