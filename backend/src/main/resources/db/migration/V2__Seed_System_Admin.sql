-- Seed default Admin User (BCrypt hash for 'admin123')
-- Email: admin@college.com
INSERT INTO users (name, email, password, role, failed_login_attempts, account_non_locked)
SELECT 'System Admin', 'admin@college.com', '$2a$10$n4sQ2hC8F2.hWwXN08KzZOF3uNeq/31Z8.eD8C.9x8x3wX1V6nfeK', 'ADMIN', 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@college.com');

-- Seed Academic Years
INSERT INTO academic_years (name, start_date, end_date, active)
SELECT '2025-2026', '2025-08-01', '2026-06-30', TRUE
WHERE NOT EXISTS (SELECT 1 FROM academic_years WHERE name = '2025-2026');

-- Seed Semesters
INSERT INTO semesters (name, number, active)
SELECT 'Semester 1', 1, TRUE WHERE NOT EXISTS (SELECT 1 FROM semesters WHERE number = 1);
INSERT INTO semesters (name, number, active)
SELECT 'Semester 2', 2, TRUE WHERE NOT EXISTS (SELECT 1 FROM semesters WHERE number = 2);
INSERT INTO semesters (name, number, active)
SELECT 'Semester 3', 3, TRUE WHERE NOT EXISTS (SELECT 1 FROM semesters WHERE number = 3);
INSERT INTO semesters (name, number, active)
SELECT 'Semester 4', 4, TRUE WHERE NOT EXISTS (SELECT 1 FROM semesters WHERE number = 4);
INSERT INTO semesters (name, number, active)
SELECT 'Semester 5', 5, TRUE WHERE NOT EXISTS (SELECT 1 FROM semesters WHERE number = 5);
INSERT INTO semesters (name, number, active)
SELECT 'Semester 6', 6, TRUE WHERE NOT EXISTS (SELECT 1 FROM semesters WHERE number = 6);
INSERT INTO semesters (name, number, active)
SELECT 'Semester 7', 7, TRUE WHERE NOT EXISTS (SELECT 1 FROM semesters WHERE number = 7);
INSERT INTO semesters (name, number, active)
SELECT 'Semester 8', 8, TRUE WHERE NOT EXISTS (SELECT 1 FROM semesters WHERE number = 8);

-- Seed Departments
INSERT INTO departments (name, code)
SELECT 'Computer Science and Engineering', 'CSE' WHERE NOT EXISTS (SELECT 1 FROM departments WHERE code = 'CSE');
INSERT INTO departments (name, code)
SELECT 'Information Science and Engineering', 'ISE' WHERE NOT EXISTS (SELECT 1 FROM departments WHERE code = 'ISE');
INSERT INTO departments (name, code)
SELECT 'Electronics and Communication Engineering', 'ECE' WHERE NOT EXISTS (SELECT 1 FROM departments WHERE code = 'ECE');
INSERT INTO departments (name, code)
SELECT 'Artificial Intelligence and Machine Learning', 'AIML' WHERE NOT EXISTS (SELECT 1 FROM departments WHERE code = 'AIML');
INSERT INTO departments (name, code)
SELECT 'Civil Engineering', 'CIVIL' WHERE NOT EXISTS (SELECT 1 FROM departments WHERE code = 'CIVIL');
INSERT INTO departments (name, code)
SELECT 'Mechanical Engineering', 'MECH' WHERE NOT EXISTS (SELECT 1 FROM departments WHERE code = 'MECH');

-- Seed Sections for CSE (using subselects to find CSE department id)
INSERT INTO sections (name, department_id)
SELECT 'Section A', id FROM departments WHERE code = 'CSE' AND NOT EXISTS (SELECT 1 FROM sections s JOIN departments d ON s.department_id = d.id WHERE s.name = 'Section A' AND d.code = 'CSE')
UNION ALL
SELECT 'Section B', id FROM departments WHERE code = 'CSE' AND NOT EXISTS (SELECT 1 FROM sections s JOIN departments d ON s.department_id = d.id WHERE s.name = 'Section B' AND d.code = 'CSE')
UNION ALL
SELECT 'Section C', id FROM departments WHERE code = 'CSE' AND NOT EXISTS (SELECT 1 FROM sections s JOIN departments d ON s.department_id = d.id WHERE s.name = 'Section C' AND d.code = 'CSE');

