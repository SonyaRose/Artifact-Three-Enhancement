# CS-320 MongoDB Project Setup and Testing

## Prerequisites

1. **Java 21 or later**
2. **Maven 3.6 or later**
3. **MongoDB Community Server**

## MongoDB Setup

### Install MongoDB
1. Download MongoDB Community Server
2. Install using default settings (localhost:27017)

### Start MongoDB Service

```bash
# macOS with Homebrew
brew services start mongodb/brew/mongodb-community

# Windows
net start MongoDB

# Linux
sudo systemctl start mongod
```

### Verify MongoDB is Running
```bash
mongosh
```
Should connect successfully to `mongodb://localhost:27017`

## Project Setup

### Clone and Build
```bash
cd /path/to/project
mvn clean compile
```

### Database Configuration
- Host: localhost:27017
- Database: cs499_capstone
- Collections: contacts, tasks, appointments
- Authentication: Not required
- Collections created automatically on first use

## Running Tests

### All Tests (88 total)
```bash
mvn test
```
Expected: Tests run: 88, Failures: 0, Errors: 0

### Original CS-320 Tests Only (59 tests)
```bash
mvn test -Dtest="!*MongoTest"
```

### MongoDB Integration Tests Only (29 tests)
```bash
mvn test -Dtest="*MongoTest"
```

### Individual Test Classes
```bash
# Contact tests
mvn test -Dtest=ContactServiceMongoTest

# Task tests  
mvn test -Dtest=TaskServiceMongoTest

# Appointment tests
mvn test -Dtest=AppointmentServiceMongoTest
```

## Verification Commands

### Check MongoDB Connection
```bash
mongosh --eval "db.runCommand('ping')"
```

### Verify Database Collections
```bash
mongosh cs499_capstone --eval "db.getCollectionNames()"
```
Expected output: ["appointments", "contacts", "tasks"]

### Check Test Reports
```bash
ls target/surefire-reports/TEST-*.xml
```

## Troubleshooting

### MongoDB Not Running
- Run `mongosh` to verify connection
- Check MongoDB service is started
- Verify port 27017 is not blocked

### Tests Skipped
If MongoDB is unavailable, integration tests will be skipped automatically. Original CS-320 tests will still run and pass.

### Manual Database Cleanup
```bash
mongosh
use cs499_capstone
db.contacts.deleteMany({})
db.tasks.deleteMany({})
db.appointments.deleteMany({})
```

## Expected Results

**Successful test run output:**
```
Tests run: 88, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```