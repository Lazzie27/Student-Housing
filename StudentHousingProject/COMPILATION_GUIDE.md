# Build and Compilation Guide

## Option 1: Command Line Compilation & Execution (Windows/PowerShell)

### Step 1: Download MySQL JDBC Driver
```powershell
# Download from: https://dev.mysql.com/downloads/connector/j/
# Extract to a known location, e.g., C:\mysql-connector\mysql-connector-java-8.0.33.jar
```

### Step 2: Navigate to source directory
```powershell
cd .\src
```

### Step 3: Compile all Java files
```powershell
# Set the JDBC driver path
$DRIVER_JAR = "C:\mysql-connector\mysql-connector-java-8.0.33.jar"

# Compile
javac -cp ".;$DRIVER_JAR" app/Main.java db/DatabaseConnection.java `
    model/Student.java model/Building.java model/Room.java model/Contract.java `
    service/StudentService.java service/RoomService.java service/ContractService.java
```

### Step 4: Run the application
```powershell
java -cp ".;$DRIVER_JAR" app.Main
```

---

## Option 2: Visual Studio Code (Recommended for Beginners)

### Step 1: Install Extensions
- Extension Pack for Java (Microsoft)
- MySQL (comes with Java extension)

### Step 2: Create VS Code workspace
```
File → Open Folder → Select StudentHousingProject
```

### Step 3: Configure launch.json
Create `.vscode/launch.json`:
```json
{
    "version": "0.2.0",
    "configurations": [
        {
            "name": "Java: Run Main",
            "type": "java",
            "name": "Launch Main",
            "request": "launch",
            "mainClass": "app.Main",
            "projectName": "StudentHousingProject",
            "cwd": "${workspaceFolder}/src",
            "args": [],
            "console": "integratedTerminal",
            "internalConsoleOptions": "neverOpen"
        }
    ]
}
```

### Step 4: Configure classpath (if needed)
Edit `.vscode/settings.json`:
```json
{
    "java.project.referencedLibraries": [
        "C:/mysql-connector/mysql-connector-java-8.0.33.jar"
    ]
}
```

### Step 5: Run
Press `Ctrl+F5` or click Run icon

---

## Option 3: IDE Compilation (IntelliJ IDEA)

### Step 1: Create new project from source
```
File → New → Project from Existing Sources
```

### Step 2: Add MySQL library
```
File → Project Structure → Libraries → + (Add JAR)
Select mysql-connector-java-x.x.x.jar
```

### Step 3: Mark src as sources root
```
Right-click src folder → Mark Directory As → Sources Root
```

### Step 4: Run
```
Run → Run 'Main'
```

---

## Troubleshooting Compilation Issues

### ClassNotFoundException: com.mysql.cj.jdbc.Driver
**Cause:** MySQL JDBC driver not in classpath
**Solution:** 
- Verify driver JAR path is correct
- Make sure path uses forward slashes or escaped backslashes in PowerShell

### Cannot find symbol: class Scanner (or other standard library)
**Cause:** Java path not set or JDK not installed
**Solution:**
- Install Java JDK 11+ from https://adoptium.net/
- Verify: `java -version` and `javac -version`

### "No database selected" error at runtime
**Cause:** schema.sql not executed
**Solution:**
- Run `schema.sql` in MySQL before starting Java app
- Run `sample_data.sql` for test data

### "Root user password wrong" error
**Cause:** DB_PASSWORD doesn't match MySQL installation
**Solution:**
- Edit DatabaseConnection.java
- Set correct password: `private static final String DB_PASSWORD = "your_actual_password";`

---

## Running Tests/Queries

### Test database connection
```java
// In Main.java, the app tests connection at startup
// You'll see: "✓ Successfully connected to MySQL database!"
```

### Manually run admin queries
```sql
-- Open MySQL Workbench or CLI
USE student_housing_db;
SOURCE database/queries/students_in_building.sql;
SOURCE database/queries/available_rooms.sql;
-- etc.
```

---

## Package Structure Summary

```
app.Main                    - Main entry point
db.DatabaseConnection       - JDBC singleton
model.*                     - Data classes
service.*                   - Business logic + database operations

Compilation order (dependencies):
1. model.* (no dependencies)
2. db.DatabaseConnection (imports model.*)
3. service.* (imports db.* and model.*)
4. app.Main (imports service.*, db.*, model.*)
```

---

## Performance Tips

- Database indexes are created on FK and date columns
- PreparedStatement used for all parameterized queries (prevents SQL injection)
- Dates validated before sending to database
- Connection pooling could be added for multi-threaded version

---

## Next Steps

1. Compile and run successfully ✓
2. Test database connection ✓
3. Run through menu options ✓
4. Execute admin queries in MySQL Workbench ✓
5. Document with screenshots ✓
