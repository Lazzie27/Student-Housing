-- ============================================================================
-- Query: Available Rooms in Each Building
-- Filename: available_rooms.sql
-- Description: Shows rooms with no active contracts as of today (2026-02-05)
-- Shows capacity, rent, and current occupancy status
-- ============================================================================

SELECT 
    b.building_id,
    b.name AS building_name,
    r.room_id,
    r.room_number,
    r.capacity,
    r.rent,
    CASE 
        WHEN c.contract_id IS NOT NULL THEN 'Occupied'
        ELSE 'Available'
    END AS status,
    CASE
        WHEN c.contract_id IS NOT NULL THEN s.name
        ELSE 'N/A'
    END AS current_occupant,
    CASE
        WHEN c.contract_id IS NOT NULL THEN c.end_date
        ELSE NULL
    END AS lease_end_date
FROM Buildings b
JOIN Rooms r ON b.building_id = r.building_id
LEFT JOIN Contracts c ON r.room_id = c.room_id 
    AND CURDATE() BETWEEN c.start_date AND c.end_date
LEFT JOIN Students s ON c.student_id = s.student_id
ORDER BY b.name, r.room_number;

-- Alternative: Show only available rooms
SELECT 
    b.building_id,
    b.name AS building_name,
    COUNT(r.room_id) AS available_rooms
FROM Buildings b
JOIN Rooms r ON b.building_id = r.building_id
LEFT JOIN Contracts c ON r.room_id = c.room_id 
    AND CURDATE() BETWEEN c.start_date AND c.end_date
WHERE c.contract_id IS NULL
GROUP BY b.building_id, b.name;
