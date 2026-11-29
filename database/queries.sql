-- =====================================================================
--  Useful SQL queries for viva / reports  (run after sample_data.sql)
-- =====================================================================
USE internship_portal;

-- 1. All open internships with company name
SELECT i.id, i.title, cp.company_name, i.location, i.work_mode, i.stipend, i.deadline
FROM internships i
JOIN company_profiles cp ON cp.user_id = i.company_id
WHERE i.status = 'OPEN' AND i.deadline >= CURDATE()
ORDER BY i.deadline;

-- 2. Number of applications received per internship
SELECT i.title, COUNT(a.id) AS total_applications
FROM internships i
LEFT JOIN applications a ON a.internship_id = i.id AND a.status <> 'WITHDRAWN'
GROUP BY i.id, i.title
ORDER BY total_applications DESC;

-- 3. Applications of one student (change the e-mail)
SELECT i.title, cp.company_name, a.status, a.applied_at
FROM applications a
JOIN users u ON u.id = a.student_id
JOIN internships i ON i.id = a.internship_id
JOIN company_profiles cp ON cp.user_id = i.company_id
WHERE u.email = 'aarav@student.com';

-- 4. Applicants of one company
SELECT u.full_name AS student, sp.college, i.title, a.status
FROM applications a
JOIN internships i ON i.id = a.internship_id
JOIN users u ON u.id = a.student_id
LEFT JOIN student_profiles sp ON sp.user_id = u.id
WHERE i.company_id = 2;

-- 5. Applications grouped by status
SELECT status, COUNT(*) AS total FROM applications GROUP BY status;

-- 6. Students who have not applied anywhere yet
SELECT u.full_name, u.email
FROM users u
WHERE u.role = 'STUDENT'
  AND NOT EXISTS (SELECT 1 FROM applications a WHERE a.student_id = u.id);

-- 7. Average stipend by work mode (paid internships only)
SELECT work_mode, ROUND(AVG(stipend), 2) AS avg_stipend, COUNT(*) AS postings
FROM internships
WHERE stipend > 0
GROUP BY work_mode;
