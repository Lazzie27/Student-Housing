-- ============================================================================
-- Query: Show Students on Waitlist (No Active Contract)
-- Filename: waitlist_students.sql
-- Description: Lists all students who have NOT been assigned a room
-- (no active contract). These are students looking for housing.
-- ============================================================================

SELECT 
    s.student_id,
    s.name,
    s.email,
    s.phone,
    s.course,
    s.max_budget,
    s.created_at AS student_registered_date
FROM Students s
LEFT JOIN Contracts c ON s.student_id = c.student_id
WHERE c.contract_id IS NULL
ORDER BY s.created_at ASC;

-- Detailed version: Show waitlist count and budget range per course
SELECT 
    s.course,
    COUNT(s.student_id) AS waitlist_count,
    MIN(s.max_budget) AS min_budget,
    ROUND(AVG(s.max_budget), 2) AS avg_budget,
    MAX(s.max_budget) AS max_budget
FROM Students s
LEFT JOIN Contracts c ON s.student_id = c.student_id
WHERE c.contract_id IS NULL
GROUP BY s.course
ORDER BY waitlist_count DESC;

-- Summary: Total waitlist count
SELECT COUNT(s.student_id) AS waiting_students
FROM Students s
LEFT JOIN Contracts c ON s.student_id = c.student_id
WHERE c.contract_id IS NULL;
