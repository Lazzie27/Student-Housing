-- ============================================================================
-- Query: Students in a Specific Building
-- Filename: students_in_building.sql
-- Description: Lists all students currently assigned to rooms in a building
-- Parameters: building_id (replace with desired building)
-- ============================================================================

SELECT 
    s.student_id,
    s.name,
    s.email,
    s.phone,
    s.course,
    r.room_number,
    r.capacity,
    c.start_date,
    c.end_date,
    c.monthly_rent,
    b.name AS building_name
FROM Students s
JOIN Contracts c ON s.student_id = c.student_id
JOIN Rooms r ON c.room_id = r.room_id
JOIN Buildings b ON r.building_id = b.building_id
WHERE b.building_id = 1
ORDER BY r.room_number;

-- Alternative: Show just count by building
SELECT 
    b.name AS building_name,
    COUNT(DISTINCT s.student_id) AS number_of_students
FROM Buildings b
LEFT JOIN Rooms r ON b.building_id = r.building_id
LEFT JOIN Contracts c ON r.room_id = c.room_id
LEFT JOIN Students s ON c.student_id = s.student_id
WHERE c.contract_id IS NOT NULL
GROUP BY b.building_id, b.name;
