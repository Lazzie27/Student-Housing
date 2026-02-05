# Student Housing Management System

---

## Database Schema

### Core Tables

**Students** (PK: student_id)
- Name, email (unique), phone, course, max_budget
- Constraints: NOT NULL on required fields, UNIQUE email

**Buildings** (PK: building_id)
- Name (unique), address, manager_name
- For organizing housing properties

**Rooms** (PK: room_id, FK: building_id)
- Room number, capacity, monthly rent
- Unique constraint on (building_id, room_number)

**Contracts** (PK: contract_id, FK: student_id, room_id)
- Lease agreements linking students to rooms
- Stores start_date, end_date, monthly_rent
- Constraints: end_date > start_date, prevents overlapping bookings
- Triggers prevent double-booking (application validation layer supports this)

### Normalization

All tables comply with **3NF**:
1. No multi-valued attributes (1NF)
2. All non-key attributes fully dependent on PK (2NF)
3. No transitive dependencies (3NF)

Rent stored in both Rooms and Contracts: Room.rent is the standard rate; Contract.monthly_rent captures the negotiated rate at signing time.

---

## Setup Instructions

### Prerequisites

- **MySQL Server** (5.7 or higher)
- **Java JDK** (11 or higher)
- **MySQL JDBC Driver** (`mysql-connector-java-8.x.x.jar`)
- **Text Editor or IDE** (VS Code, IntelliJ IDEA, etc.)

### Step 1: Create Database

1. Open **MySQL Workbench** or command-line client
2. Run the `schema.sql` script:
   ```sql
   SOURCE /path/to/schema.sql;
   ```
3. Run the `sample_data.sql` script to populate test data:
   ```sql
   SOURCE /path/to/sample_data.sql;
   ```

### Step 2: Configure Java Application

1. **Download MySQL JDBC Driver**
   - Download from: https://dev.mysql.com/downloads/connector/j/
   - Extract the JAR file

2. **Update DatabaseConnection.java**
   - Open `src/db/DatabaseConnection.java`
   - Update these lines:
     ```java
     private static final String DB_URL = "jdbc:mysql://localhost:3306/student_housing_db";
     private static final String DB_USER = "root";
     private static final String DB_PASSWORD = "your_password_here";  // Set your MySQL password
     ```

3. **Add MySQL JDBC JAR to classpath**
   - If using VS Code: Copy the JAR file to your project or set CLASSPATH
   - If using IDE: Add JAR to project libraries

### Step 3: Run the Java Application

**From Command Line:**
```bash
cd StudentHousingProject/src
javac -cp ".:/path/to/mysql-connector.jar" app/Main.java db/*.java model/*.java service/*.java
java -cp ".:/path/to/mysql-connector.jar" app.Main
```

**From IDE (VS Code):**
1. Open folder in VS Code
2. Install Java Extension Pack
3. Create a build/run configuration with MySQL JAR in classpath
4. Press `Ctrl+F5` or use Run menu

---

## Using the Console Application

### Main Menu

```
1. View All Students              - List all enrolled students
2. View Available Rooms          - Show rooms currently unoccupied
3. Create New Contract            - Assign a student to a room
4. View Student Details & Contract - Single student profile lookup
5. View Expiring Contracts        - Leases ending within 30 days
6. View Waitlist Students         - Students awaiting room assignment
7. View Students Over Budget      - Students paying more than max budget
8. View All Contracts             - Complete contract list
0. Exit                           - Close application
```


---

## Code Structure

```
StudentHousingProject/
├── src/
│   ├── app/
│   │   └── Main.java              # Console menu & application logic
│   ├── db/
│   │   └── DatabaseConnection.java # JDBC connection manager
│   ├── model/
│   │   ├── Student.java
│   │   ├── Building.java
│   │   ├── Room.java
│   │   └── Contract.java
│   └── service/
│       ├── StudentService.java    # CRUD for students + queries
│       ├── RoomService.java       # Room availability & queries
│       └── ContractService.java   # Contract management + validation
│
├── database/
│   ├── schema.sql                 # Database schema with constraints
│   ├── sample_data.sql            # 15+ records per table
│   └── queries/
│       ├── students_in_building.sql
│       ├── available_rooms.sql
│       ├── contracts_expiring_soon.sql
│       ├── average_rent_per_building.sql
│       ├── students_over_budget.sql
│       └── waitlist_students.sql
│
├── ERD_EXPLANATION.md             # Entity-relationship design docs
└── README.md                      # This file
```
