# Quick Start Guide - TicketEase

## Prerequisites
- ✅ Java 17 or higher (You have Java 21 installed)
- ⚠️ Maven (Not installed in PATH - see options below)

## Option 1: Using Maven Command Line (Recommended)

### Step 1: Install Maven
1. Download Maven from: https://maven.apache.org/download.cgi
2. Extract to a folder (e.g., `C:\Program Files\Apache\maven`)
3. Add Maven to PATH:
   - Add `C:\Program Files\Apache\maven\bin` to your system PATH environment variable
   - Restart your terminal/PowerShell

### Step 2: Build and Run
```powershell
# Navigate to project directory
cd C:\Users\srini\OneDrive\Desktop\TicketEase

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on: **http://localhost:8080**

## Option 2: Using IntelliJ IDEA

1. **Open Project:**
   - File → Open → Select the `TicketEase` folder
   - IntelliJ will automatically detect it as a Maven project

2. **Wait for Maven Import:**
   - IntelliJ will download dependencies automatically
   - Wait for the Maven sync to complete (check bottom right corner)

3. **Run the Application:**
   - Open `src/main/java/com/ticketease/TicketEaseApplication.java`
   - Click the green ▶️ button next to the `main` method
   - Or right-click the file → Run 'TicketEaseApplication'

## Option 3: Using Eclipse/Spring Tool Suite (STS)

1. **Import Project:**
   - File → Import → Maven → Existing Maven Projects
   - Browse to the `TicketEase` folder
   - Click Finish

2. **Run the Application:**
   - Right-click `TicketEaseApplication.java`
   - Run As → Spring Boot App

## Option 4: Using VS Code

1. **Install Extensions:**
   - Java Extension Pack
   - Spring Boot Extension Pack

2. **Open Project:**
   - File → Open Folder → Select `TicketEase`

3. **Run:**
   - Open `TicketEaseApplication.java`
   - Click "Run" above the main method
   - Or use Command Palette (Ctrl+Shift+P) → "Spring Boot: Run"

## Option 5: Build JAR and Run

```powershell
# Build executable JAR
mvn clean package

# Run the JAR
java -jar target/ticketease-0.0.1-SNAPSHOT.jar
```

## Important Notes

⚠️ **Database Configuration:**
- Before running, make sure PostgreSQL is installed and running
- Update database credentials in:
  - `src/main/resources/application.properties` OR
  - `src/main/resources/application.yml`
- Default settings expect:
  - Database: `ticketease`
  - Username: `postgres`
  - Password: `postgres`
  - Port: `5432`

🔒 **Spring Security:**
- By default, Spring Security will secure all endpoints
- You'll need to configure security or create a security configuration to access endpoints

## Verify Installation

After starting, you should see output like:
```
Started TicketEaseApplication in X.XXX seconds
```

Access the application at: **http://localhost:8080**

## Troubleshooting

- **Port 8080 already in use:** Change `server.port` in `application.properties`
- **Database connection errors:** Ensure PostgreSQL is running and credentials are correct
- **Maven not found:** Install Maven and add to PATH, or use an IDE
