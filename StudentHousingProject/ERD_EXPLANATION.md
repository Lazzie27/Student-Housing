# Entity Relationship Diagram (ERD) - Student Housing Management System

## Entities & Relationships

### 1. **Students**
- **Attributes**: student_id (PK), name, email, phone, course, max_budget
- **Cardinality**: One-to-Many with Contracts

### 2. **Buildings**
- **Attributes**: building_id (PK), name, address, manager_name
- **Cardinality**: One-to-Many with Rooms

### 3. **Rooms**
- **Attributes**: room_id (PK), room_number, capacity, rent, building_id (FK)
- **Cardinality**: One-to-Many with Contracts

### 4. **Contracts**
- **Attributes**: contract_id (PK), student_id (FK), room_id (FK), start_date, end_date, monthly_rent
- **Relationships**: Many-to-One with Students, Many-to-One with Rooms

## Relationship Diagram
```
STUDENTS (1) ──── (Many) CONTRACTS
                     │
                     │ (Many)
                     │
                  (1) ROOMS (Many) ──── (1) BUILDINGS
```

## Design Justification (Database Normalization & Choices)

### Normalization Compliance

**First Normal Form (1NF)**: All tables have atomic attributes. Each field contains only single values (no multi-valued attributes). For example, Students store one email, course per student; Rooms store fixed capacity values.

**Second Normal Form (2NF)**: All non-key attributes are fully dependent on the primary key, not partial dependencies. In the Rooms table, all attributes (room_number, capacity, rent) depend entirely on room_id, not just building_id. Similarly, Contract attributes depend on contract_id.

**Third Normal Form (3NF)**: No transitive dependencies. We store manager_name in Buildings (not in Rooms), avoiding redundancy. Room rent is stored once in Rooms table; Contracts stores the actual monthly_rent charged at contract time (immutable historical record).

### Key Design Decisions

**1. Separate Buildings table**: Rather than embedding building info in Rooms, we use a dedicated Buildings table. This allows:
   - Easy querying of building-level analytics (e.g., average rent per building)
   - Manager contact updates without modifying room records
   - Scalability if building management features expand

**2. Monthly_rent in Contracts**: We store monthly_rent separately in Contracts, not derived from Room.rent. Rationale:
   - Rent can change over time; contracts capture the negotiated rent at signing
   - Provides audit trail and historical accuracy
   - Prevents incorrect calculations if room rent changes mid-contract

**3. Start/End date validation**: Constraints enforce date integrity (end_date > start_date) to prevent invalid contract periods and catch data entry errors early.

**4. Double-booking prevention**: Unique constraint on (room_id, start_date, end_date) range in Contracts prevents overlapping bookings for the same room. Application logic validates no overlaps before inserting.

**5. Email uniqueness**: Students.email is UNIQUE to prevent duplicate student accounts.

**6. Composite unique constraint**: UNIQUE(building_id, room_number) ensures each room has a unique number within a building (allows Room 101 in Building A and Room 101 in Building B).

### Business Logic Support

- **Availability tracking**: A room is "available" if no active contract covers today's date—determined by querying Contracts dynamically rather than storing a static flag
- **Budget enforcement**: Queries can identify students (via Contracts) whose max_budget < monthly_rent, enabling early warnings
- **Waitlist**: Students with no Contracts are implicitly on the waitlist—a simple LEFT JOIN identifies them
- **Expiration tracking**: Query Contracts where end_date falls within 30 days for lease renewal reminders

### Scalability Considerations

- Indexed foreign keys (student_id, room_id, building_id) for fast joins
- Date indexing on Contracts.start_date and end_date for range queries
- Structure easily extends to add Payment, Maintenance, or Inspection entities in future

**Total design achieves BCNF for the core system**, eliminating all anomalies while maintaining intuitive querying for the admin dashboard.
