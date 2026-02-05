-- ============================================================================
-- Query: Contracts Expiring Within 30 Days
-- Filename: contracts_expiring_soon.sql
-- Description: Lists contracts set to expire within the next 30 days
-- Current date: 2026-02-05, so range is 2026-02-05 to 2026-03-07
-- Useful for lease renewal reminders
-- ============================================================================

SELECT 
    c.contract_id,
    s.name AS student_name,
    s.email,
    s.phone,
    r.room_number,
    b.name AS building_name,
    c.start_date,
    c.end_date,
    c.monthly_rent,
    DATEDIFF(c.end_date, CURDATE()) AS days_until_expiry
FROM Contracts c
JOIN Students s ON c.student_id = s.student_id
JOIN Rooms r ON c.room_id = r.room_id
JOIN Buildings b ON r.building_id = b.building_id
WHERE c.end_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY)
ORDER BY c.end_date ASC;

-- Summary version: Count expiring contracts per building
SELECT 
    b.name AS building_name,
    COUNT(c.contract_id) AS expiring_contracts_count,
    MIN(c.end_date) AS earliest_expiry
FROM Contracts c
JOIN Rooms r ON c.room_id = r.room_id
JOIN Buildings b ON r.building_id = b.building_id
WHERE c.end_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY)
GROUP BY b.building_id, b.name;
