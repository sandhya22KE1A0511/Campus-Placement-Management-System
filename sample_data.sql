-- Sample data for Campus Placement Management System
-- Run AFTER schema.sql.
-- WARNING: Deletes existing records from these tables before inserting fixed sample IDs.
USE campus_placement_db;

DELETE FROM job_applications;
DELETE FROM student_skills;
DELETE FROM student_semester_marks;
DELETE FROM jobs;
DELETE FROM students;

-- 1. Five students
INSERT INTO students (student_id, student_name, department) VALUES
(1, 'Ananya Rao', 'CSE'),
(2, 'Ravi Shah', 'ECE'),
(3, 'Priya Sharma', 'IT'),
(4, 'Kiran Kumar', 'CSE'),
(5, 'Meera Reddy', 'EEE');

-- 2. Six marks for each student (30 rows total)
INSERT INTO student_semester_marks (student_id, semester_no, percentage) VALUES
(1, 1, 80), (1, 2, 75), (1, 3, 85), (1, 4, 70), (1, 5, 90), (1, 6, 80),
(2, 1, 60), (2, 2, 55), (2, 3, 58), (2, 4, 57), (2, 5, 59), (2, 6, 56),
(3, 1, 88), (3, 2, 91), (3, 3, 86), (3, 4, 90), (3, 5, 87), (3, 6, 92),
(4, 1, 72), (4, 2, 74), (4, 3, 70), (4, 4, 76), (4, 5, 73), (4, 6, 75),
(5, 1, 65), (5, 2, 68), (5, 3, 70), (5, 4, 66), (5, 5, 69), (5, 6, 67);

-- 3. Five skill rows (one skill per student)
INSERT INTO student_skills (student_id, skill_name) VALUES
(1, 'JAVA'),
(2, 'SQL'),
(3, 'PYTHON'),
(4, 'SPRING BOOT'),
(5, 'HTML');

-- 4. Five jobs
INSERT INTO jobs (job_id, company_name, job_title, min_percentage) VALUES
(1, 'ExampleTech', 'Java Trainee', 70.00),
(2, 'CitySoft', 'Support Trainee', 55.00),
(3, 'DataWorks', 'Python Developer Intern', 80.00),
(4, 'CloudNine', 'Graduate Engineer Trainee', 72.00),
(5, 'WebNest', 'Frontend Developer Intern', 65.00);

-- 5. Five applications
INSERT INTO job_applications (application_id, student_id, job_id, application_status) VALUES
(1, 1, 1, 'SELECTED'),
(2, 2, 2, 'PENDING'),
(3, 3, 3, 'SELECTED'),
(4, 4, 4, 'REJECTED'),
(5, 5, 5, 'PENDING');

-- Verify sample data
SELECT * FROM students ORDER BY student_id;
SELECT student_id, COUNT(*) AS semester_count,
       ROUND(AVG(percentage), 2) AS average_percentage
FROM student_semester_marks GROUP BY student_id ORDER BY student_id;
SELECT * FROM student_skills ORDER BY student_id;
SELECT * FROM jobs ORDER BY job_id;
SELECT * FROM job_applications ORDER BY application_id;
