-- ============================================================================
-- Student Housing Management System - Sample Data
-- Current Date: 2026-02-05
-- ============================================================================

USE student_housing_db;

-- ============================================================================
-- INSERT: Buildings (3 buildings)
-- ============================================================================
INSERT INTO Buildings (name, address, manager_name) VALUES
('Riverside Residence', '123 River Lane, Cape Town', 'John Smith'),
('City Heights', '456 Main Street, Johannesburg', 'Sarah Johnson'),
('Campus Commons', '789 University Ave, Stellenbosch', 'Michael Chen');

-- ============================================================================
-- INSERT: Students (18 students - mix of contract/no contract)
-- Note: Current date is 2026-02-05
-- Some max_budget lower than room rent to test budget query
-- ============================================================================
INSERT INTO Students (name, email, phone, course, max_budget) VALUES
('Alice Johnson', 'alice.johnson@student.ac.za', '0721234567', 'Computer Science', 5500.00),
('Bob Smith', 'bob.smith@student.ac.za', '0722345678', 'Engineering', 6000.00),
('Carol White', 'carol.white@student.ac.za', '0723456789', 'Business Admin', 4500.00),
('David Brown', 'david.brown@student.ac.za', '0724567890', 'Medicine', 7000.00),
('Emma Davis', 'emma.davis@student.ac.za', '0725678901', 'Law', 5200.00),
('Frank Miller', 'frank.miller@student.ac.za', '0726789012', 'Arts', 4000.00),
('Grace Lee', 'grace.lee@student.ac.za', '0727890123', 'Computer Science', 5800.00),
('Henry Wilson', 'henry.wilson@student.ac.za', '0728901234', 'Engineering', 6200.00),
('Iris Taylor', 'iris.taylor@student.ac.za', '0729012345', 'Medicine', 6800.00),
('Jack Anderson', 'jack.anderson@student.ac.za', '0730123456', 'Business Admin', 4800.00),
('Karen Thomas', 'karen.thomas@student.ac.za', '0731234567', 'Science', 5500.00),
('Leo Garcia', 'leo.garcia@student.ac.za', '0732345678', 'Engineering', 6000.00),
('Maria Martinez', 'maria.martinez@student.ac.za', '0733456789', 'Arts', 3800.00),
('Nathan Cohen', 'nathan.cohen@student.ac.za', '0734567890', 'Law', 5400.00),
('Olivia Evans', 'olivia.evans@student.ac.za', '0735678901', 'Computer Science', 5600.00),
('Paul Harris', 'paul.harris@student.ac.za', '0736789012', 'Business Admin', 4200.00),
('Quinn Rodriguez', 'quinn.rodriguez@student.ac.za', '0737890123', 'Engineering', 6500.00),
('Rachel Young', 'rachel.young@student.ac.za', '0738901234', 'Medicine', 6900.00);

-- ============================================================================
-- INSERT: Rooms (18 rooms - 6 per building)
-- Mix of available and occupied rooms
-- Rent varies: 4500-7000 per month
-- ============================================================================
INSERT INTO Rooms (room_number, capacity, rent, building_id) VALUES
-- Riverside Residence (Building 1)
('101', 1, 4500.00, 1),
('102', 1, 4500.00, 1),
('103', 2, 5500.00, 1),
('201', 1, 4800.00, 1),
('202', 2, 5800.00, 1),
('301', 2, 6500.00, 1),

-- City Heights (Building 2)
('101', 1, 5000.00, 2),
('102', 1, 5000.00, 2),
('103', 2, 6000.00, 2),
('201', 1, 5200.00, 2),
('202', 2, 6200.00, 2),
('301', 2, 7000.00, 2),

-- Campus Commons (Building 3)
('101', 1, 4800.00, 3),
('102', 1, 4800.00, 3),
('103', 2, 5700.00, 3),
('201', 1, 5000.00, 3),
('202', 2, 6000.00, 3),
('301', 2, 6800.00, 3);

-- ============================================================================
-- INSERT: Contracts (16 contracts)
-- Scenarios:
--   - Some contracts expiring within 30 days (by 2026-03-07)
--   - Some students over budget (max_budget < monthly_rent)
--   - Some students with no contracts (waitlist)
--   - Multiple active contracts across buildings
-- ============================================================================
INSERT INTO Contracts (student_id, room_id, start_date, end_date, monthly_rent) VALUES

-- Long-term contracts (not expiring soon)
(1, 1, '2025-01-15', '2026-12-31', 4500.00),     -- Alice in Riverside 101
(2, 3, '2025-02-01', '2027-01-31', 5500.00),     -- Bob in Riverside 103
(4, 12, '2025-03-10', '2026-12-31', 6200.00),    -- David in City Heights 202
(5, 15, '2025-04-05', '2026-11-30', 5700.00),    -- Emma in Campus Commons 103
(7, 6, '2025-05-20', '2026-08-31', 6500.00),     -- Grace in Riverside 301

-- Contracts expiring WITHIN 30 days (by 2026-03-07)
(3, 7, '2025-01-10', '2026-02-28', 5000.00),     -- Carol in City Heights 101 (expires Feb 28)
(6, 2, '2024-01-01', '2026-02-15', 4500.00),     -- Frank in Riverside 102 (expires Feb 15)
(8, 8, '2025-06-01', '2026-02-20', 6000.00),     -- Henry in City Heights 102 (expires Feb 20)
(9, 11, '2025-07-15', '2026-03-05', 6200.00),    -- Iris in City Heights 202 (expires Mar 5)
(10, 14, '2025-08-01', '2026-02-28', 5700.00),   -- Jack in Campus Commons 103 (expires Feb 28)

-- Contracts where student is OVER BUDGET
-- Carol's max is 4500, but pays 5000 (room 7)
-- Frank's max is 4000, but pays 4500 (room 2)
-- Maria's max is 3800, but pays 5000 (room 7) - VERY over budget
(13, 7, '2025-09-01', '2026-09-01', 5000.00),    -- Maria in City Heights 101 (over budget)

-- Standard mid-range contracts
(11, 4, '2025-10-01', '2026-10-31', 4800.00),    -- Karen in Riverside 201
(12, 9, '2025-11-10', '2026-11-09', 6000.00),    -- Leo in City Heights 103
(14, 13, '2025-12-01', '2026-12-31', 4800.00),   -- Nathan in Campus Commons 101
(15, 16, '2026-01-01', '2027-01-01', 5000.00);   -- Olivia in Campus Commons 201

-- ============================================================================
-- Waitlist Students (Students 16, 17, 18 have NO contracts)
-- These students are NOT assigned to any room
-- Paul, Quinn, Rachel are on the waitlist
-- ============================================================================
-- (No inserts needed - just leave them without contracts)

-- ============================================================================
-- Summary of Data:
-- - 3 Buildings with different managers
-- - 18 Students (15 with contracts, 3 on waitlist)
-- - 18 Rooms (across 3 buildings)
-- - 16 Contracts:
--   * 2 expiring within 30 days from 2026-02-05
--   * 3 more expiring by 2026-03-07 (total 5)
--   * 2 students over budget (Carol, Frank)
--   * 1 severely over budget (Maria)
--   * 3 students on waitlist (Paul, Quinn, Rachel)
-- ============================================================================
