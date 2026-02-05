-- ============================================================================
-- Query: Identify Students Over Budget
-- Filename: students_over_budget.sql
-- Description: Lists students whose max_budget is less than their 
-- contracted monthly rent - potential financial risk students
-- ============================================================================

SELECT 
    s.student_id,
    s.name AS student_name,
    s.email,
    s.course,
    s.max_budget,
    c.monthly_rent,
    (c.monthly_rent - s.max_budget) AS amount_over_budget,
    ROUND((c.monthly_rent - s.max_budget) / s.max_budget * 100, 2) AS percent_over,
    r.room_number,
    b.name AS building_name,
    c.start_date,
    c.end_date
FROM Students s
JOIN Contracts c ON s.student_id = c.student_id
JOIN Rooms r ON c.room_id = r.room_id
JOIN Buildings b ON r.building_id = b.building_id
WHERE c.monthly_rent > s.max_budget
ORDER BY (c.monthly_rent - s.max_budget) DESC;

-- Summary: Count and total overage by building
SELECT 
    b.name AS building_name,
    COUNT(s.student_id) AS over_budget_students,
    ROUND(SUM(c.monthly_rent - s.max_budget), 2) AS total_overage_amount
FROM Students s
JOIN Contracts c ON s.student_id = c.student_id
JOIN Rooms r ON c.room_id = r.room_id
JOIN Buildings b ON r.building_id = b.building_id
WHERE c.monthly_rent > s.max_budget
GROUP BY b.building_id, b.name;
