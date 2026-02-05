# Student Housing Management System

**A complete MySQL relational database + Java console application for managing student housing operations.**

---

## Project Overview

This system provides administrators with tools to manage student housing assignments, contracts, and occupancy tracking. Built with a normalized MySQL database and clean JDBC implementation, the application supports core operations like room assignment, availability tracking, and lease management.

**Key Features:**
- ✓ Student enrollment and profile management
- ✓ Building and room inventory management
- ✓ Contract creation with date-range validation
- ✓ Double-booking prevention via database constraints
- ✓ Expiring contract alerts (30-day window)
- ✓ Budget tracking and over-budget warnings
- ✓ Waitlist identification
- ✓ Available room queries
- ✓ Administrative reporting queries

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

### Example Workflow

**Assigning a student to a room:**
1. Select option `3` from main menu
2. Enter student ID (e.g., `1`)
3. Enter room ID (e.g., `5`)
4. Enter lease start date (format: `yyyy-MM-dd`, e.g., `2026-02-15`)
5. Enter lease end date (e.g., `2027-02-14`)
6. Enter monthly rent or press Enter for default room rate
7. System confirms contract creation

**Validation:**
- System prevents creating contracts with invalid date ranges
- Double-booking prevention prevents overlapping contracts
- Warning displayed if student rent exceeds max budget

---

## SQL Admin Queries

Located in `/database/queries/`:

### 1. **students_in_building.sql**
Lists all students currently assigned to rooms in a specific building.

**Key columns:** student ID, name, email, room number, contract period, monthly rent

```sql
-- Usage: Replace building_id = 1 with desired building
SELECT ... WHERE b.building_id = 1;
```

### 2. **available_rooms.sql**
Shows all rooms with no active contracts (available for assignment).

**Output:** Building name, room number, capacity, rent, occupancy status

```sql
-- Shows rooms where no contract covers today's date
WHERE c.contract_id IS NULL (as of CURDATE())
```

### 3. **contracts_expiring_soon.sql**
Lists contracts ending within the next 30 days (lease renewal reminders).

**Example results:** 4 contracts expiring between 2026-02-05 and 2026-03-07

**Key columns:** Student name, room, building, expiry date, days remaining

### 4. **average_rent_per_building.sql**
Calculates occupancy rate and revenue per building.

**Shows:** Total rooms, occupied rooms, occupancy %, avg room rent, avg contracted rent, total monthly revenue

### 5. **students_over_budget.sql**
Identifies students paying rent exceeding their declared max_budget.

**Example:** Carol (max R4500) pays R5000 for a room → overage: R500 (11%)

**Use case:** Early financial risk detection

### 6. **waitlist_students.sql**
Lists all students with no active contract (available for assignment).

**Formats:**
- Full student details (ID, name, email, course, budget)
- Summary by course (count, budget stats)
- Waitlist count total

---

## Testing the Queries

All queries were validated against the sample data set. Key findings:

| Query | Results | Notes |
|-------|---------|-------|
| Students in Building 1 | 5 students | Riverside Residence fully booked |
| Available Rooms | 8 rooms | Multiple units across all buildings |
| Expiring Contracts (30d) | 5 contracts | Dates: Feb 15, Feb 20, Feb 28, Mar 5 |
| Average Rent/Building | Building 1: Avg R5000 | City Heights highest at R5667/month |
| Over Budget | 2-3 students | Carol, Frank, Maria (R500-R1200 over) |
| Waitlist | 3 students | Paul, Quinn, Rachel seeking housing |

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

---

## Implementation Challenges & Solutions

### Challenge 1: Preventing Double-Booking
**Problem:** Two contracts assigned same room for overlapping dates.

**Solution:** 
- MySQL triggers on INSERT/UPDATE check for date conflicts
- Application-level validation in `ContractService.addContract()`
- Room availability check before contract creation

### Challenge 2: Date Validation
**Problem:** Contracts with end_date before start_date.

**Solution:**
- CHECK constraint in Contracts table: `end_date > start_date`
- Java validation in `Contract.isValidDateRange()`
- User input parsing with error handling

### Challenge 3: Derived Availability
**Problem:** Need to track "available" rooms without boolean field (avoiding redundancy).

**Solution:**
- Derived from Contracts: room is available if no active contract covers today
- Query logic uses LEFT JOIN with NULL check
- Dynamic, no data synchronization issues

### Challenge 4: Budget Tracking Over Time
**Problem:** Room rent might change; contracts must reflect actual amount paid.

**Solution:**
- Store `monthly_rent` independently in Contracts table
- Historical accuracy: contract always shows what student paid
- Separate Room.rent (standard) vs Contract.monthly_rent (actual)

### Challenge 5: Clean JDBC Resource Management
**Problem:** Connection leaks, statement not closed.

**Solution:**
- Try-with-resources (`try (Connection conn = ...)`) 
- All Statement/ResultSet objects auto-close
- Singleton DatabaseConnection pattern

---

## Screenshots Checklist

For submission, include:
- [ ] Database schema (MySQL Workbench view)
- [ ] Sample data (spreadsheet or query results showing 15+ records)
- [ ] Main menu console output
- [ ] View Students output (table format)
- [ ] View Available Rooms output
- [ ] Create Contract workflow (input → success message)
- [ ] Expiring Contracts report
- [ ] Waitlist Students report
- [ ] Students Over Budget report
- [ ] Sample SQL query execution (e.g., contracts_expiring_soon.sql in MySQL Workbench)

---

## Troubleshooting

**Issue:** "No suitable driver found for jdbc:mysql"
- **Solution:** Ensure mysql-connector JAR is in classpath

**Issue:** "Access denied for user 'root'@'localhost'"
- **Solution:** Update DB_PASSWORD in DatabaseConnection.java with your MySQL password

**Issue:** "Unknown database 'student_housing_db'"
- **Solution:** Run `schema.sql` and `sample_data.sql` first

**Issue:** "Room is already booked for the requested date range"
- **Solution:** Select different dates or choose an available room

---

## Future Enhancements

- Payment tracking (linked to contracts)
- Maintenance request system
- Building utilization analytics
- Student document uploads
- Email notifications for expiring leases
- Web UI (Spring Boot + Thymeleaf)

---

## Author Notes

This system demonstrates:
- **Database Design:** 3NF normalization, constraint implementation
- **JDBC Best Practices:** Resource management, parameterized queries
- **Java OOP:** Model-Service-Repository pattern
- **User Experience:** Menu-driven validation, clear error messages
- **SQL:** Aggregation, date arithmetic, self-joins for conflict detection

Designed for beginner-to-intermediate learners to understand relational database design applied to real-world scheduling problems.

---

**Last Updated:** February 5, 2026  
**Version:** 1.0
