-- ============================================================================
-- Student Housing Management System - Database Schema
-- MySQL Version: 5.7+
-- ============================================================================

-- Drop existing database if it exists (for clean slate)
DROP DATABASE IF EXISTS student_housing_db;

-- Create the database
CREATE DATABASE student_housing_db;
USE student_housing_db;

-- ============================================================================
-- TABLE: Buildings
-- Description: Stores building information and property managers
-- ============================================================================
CREATE TABLE Buildings (
    building_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    address VARCHAR(255) NOT NULL,
    manager_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: Students
-- Description: Stores student information and budget constraints
-- Constraints:
--   - Email must be unique (no duplicate accounts)
--   - max_budget must be positive
-- ============================================================================
CREATE TABLE Students (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15),
    course VARCHAR(100) NOT NULL,
    max_budget DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CHECK (max_budget > 0),
    INDEX idx_email (email),
    INDEX idx_course (course)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: Rooms
-- Description: Stores room information with capacity and rent
-- Constraints:
--   - Composite unique constraint: each building has unique room numbers
--   - capacity and rent must be positive
--   - building_id is a foreign key to Buildings table
-- ============================================================================
CREATE TABLE Rooms (
    room_id INT PRIMARY KEY AUTO_INCREMENT,
    room_number VARCHAR(20) NOT NULL,
    capacity INT NOT NULL,
    rent DECIMAL(10, 2) NOT NULL,
    building_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CHECK (capacity > 0),
    CHECK (rent > 0),
    UNIQUE KEY unique_room_per_building (building_id, room_number),
    FOREIGN KEY (building_id) REFERENCES Buildings(building_id) ON DELETE RESTRICT,
    
    INDEX idx_building_id (building_id),
    INDEX idx_room_number (room_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: Contracts
-- Description: Manages student-room assignments with lease period
-- Constraints:
--   - end_date must be after start_date (valid lease period)
--   - monthly_rent must be positive
--   - No overlapping contracts for the same room (enforced by app logic + triggers)
--   - Foreign keys ensure referential integrity
-- ============================================================================
CREATE TABLE Contracts (
    contract_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    room_id INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    monthly_rent DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CHECK (end_date > start_date),
    CHECK (monthly_rent > 0),
    FOREIGN KEY (student_id) REFERENCES Students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES Rooms(room_id) ON DELETE RESTRICT,
    
    INDEX idx_student_id (student_id),
    INDEX idx_room_id (room_id),
    INDEX idx_start_date (start_date),
    INDEX idx_end_date (end_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- STORED PROCEDURE: Check Room Availability
-- Description: Checks if a room is available for a given date range
-- Parameters:
--   p_room_id: The room to check
--   p_start_date: Desired lease start date
--   p_end_date: Desired lease end date
-- Returns: 1 if available, 0 if booked
-- ============================================================================
DELIMITER //

CREATE PROCEDURE check_room_availability(
    IN p_room_id INT,
    IN p_start_date DATE,
    IN p_end_date DATE,
    OUT p_available INT
)
BEGIN
    SELECT CASE 
        WHEN COUNT(*) = 0 THEN 1
        ELSE 0
    END INTO p_available
    FROM Contracts
    WHERE room_id = p_room_id
    AND start_date < p_end_date
    AND end_date > p_start_date;
END //

DELIMITER ;

-- ============================================================================
-- TRIGGER: Prevent Double-Booking (before insert)
-- Description: Prevents inserting contracts that overlap with existing ones
-- ============================================================================
DELIMITER //

CREATE TRIGGER prevent_double_booking_before_insert
BEFORE INSERT ON Contracts
FOR EACH ROW
BEGIN
    DECLARE overlap_count INT;
    
    SELECT COUNT(*) INTO overlap_count
    FROM Contracts
    WHERE room_id = NEW.room_id
    AND start_date < NEW.end_date
    AND end_date > NEW.start_date;
    
    IF overlap_count > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Room is already booked for the requested date range';
    END IF;
END //

DELIMITER ;

-- ============================================================================
-- TRIGGER: Prevent Double-Booking (before update)
-- Description: Prevents updating contracts to overlap with others
-- ============================================================================
DELIMITER //

CREATE TRIGGER prevent_double_booking_before_update
BEFORE UPDATE ON Contracts
FOR EACH ROW
BEGIN
    DECLARE overlap_count INT;
    
    SELECT COUNT(*) INTO overlap_count
    FROM Contracts
    WHERE room_id = NEW.room_id
    AND contract_id != NEW.contract_id
    AND start_date < NEW.end_date
    AND end_date > NEW.start_date;
    
    IF overlap_count > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Room is already booked for the requested date range';
    END IF;
END //

DELIMITER ;

-- ============================================================================
-- End of Schema
-- ============================================================================
