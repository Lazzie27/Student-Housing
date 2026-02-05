-- ============================================================================
-- Query: Average Rent Per Building
-- Filename: average_rent_per_building.sql
-- Description: Calculates average room rent and average contracted rent
-- Shows occupancy rate and revenue insights
-- ============================================================================

SELECT 
    b.building_id,
    b.name AS building_name,
    COUNT(DISTINCT r.room_id) AS total_rooms,
    COUNT(DISTINCT c.contract_id) AS occupied_rooms,
    ROUND(COUNT(DISTINCT c.contract_id) / COUNT(DISTINCT r.room_id) * 100, 2) AS occupancy_rate_percent,
    ROUND(AVG(r.rent), 2) AS avg_room_rent,
    ROUND(AVG(c.monthly_rent), 2) AS avg_contracted_rent,
    ROUND(SUM(c.monthly_rent), 2) AS total_monthly_revenue
FROM Buildings b
LEFT JOIN Rooms r ON b.building_id = r.building_id
LEFT JOIN Contracts c ON r.room_id = c.room_id
GROUP BY b.building_id, b.name
ORDER BY total_monthly_revenue DESC;

-- Detailed version: Room-level breakdown
SELECT 
    b.name AS building_name,
    r.room_number,
    r.rent,
    CASE 
        WHEN c.contract_id IS NOT NULL THEN c.monthly_rent
        ELSE 0
    END AS current_rent,
    CASE 
        WHEN c.contract_id IS NOT NULL THEN 'Occupied'
        ELSE 'Available'
    END AS status
FROM Buildings b
JOIN Rooms r ON b.building_id = r.building_id
LEFT JOIN Contracts c ON r.room_id = c.room_id 
    AND CURDATE() BETWEEN c.start_date AND c.end_date
ORDER BY b.name, r.room_number;
