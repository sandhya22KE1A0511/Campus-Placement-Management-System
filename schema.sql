-- Campus Placement Management System
-- MySQL 8.x
CREATE DATABASE IF NOT EXISTS campus_placement_db;
USE campus_placement_db;

CREATE TABLE IF NOT EXISTS students (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(80) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_student_name CHECK (CHAR_LENGTH(TRIM(student_name)) > 0),
    CONSTRAINT chk_student_department CHECK (CHAR_LENGTH(TRIM(department)) > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS student_semester_marks (
    student_id INT NOT NULL,
    semester_no TINYINT NOT NULL,
    percentage DECIMAL(5,2) NOT NULL,
    PRIMARY KEY (student_id, semester_no),
    CONSTRAINT chk_semester_no CHECK (semester_no BETWEEN 1 AND 6),
    CONSTRAINT chk_semester_percentage CHECK (percentage BETWEEN 0 AND 100),
    CONSTRAINT fk_marks_student FOREIGN KEY (student_id)
        REFERENCES students(student_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS student_skills (
    student_id INT NOT NULL,
    skill_name VARCHAR(60) NOT NULL,
    PRIMARY KEY (student_id, skill_name),
    CONSTRAINT chk_skill_name CHECK (CHAR_LENGTH(TRIM(skill_name)) > 0),
    CONSTRAINT fk_skills_student FOREIGN KEY (student_id)
        REFERENCES students(student_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS jobs (
    job_id INT PRIMARY KEY AUTO_INCREMENT,
    company_name VARCHAR(120) NOT NULL,
    job_title VARCHAR(120) NOT NULL,
    min_percentage DECIMAL(5,2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_company_name CHECK (CHAR_LENGTH(TRIM(company_name)) > 0),
    CONSTRAINT chk_job_title CHECK (CHAR_LENGTH(TRIM(job_title)) > 0),
    CONSTRAINT chk_job_min_percentage CHECK (min_percentage BETWEEN 0 AND 100)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS job_applications (
    application_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    job_id INT NOT NULL,
    application_status ENUM('PENDING', 'SELECTED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_student_job UNIQUE (student_id, job_id),
    CONSTRAINT fk_application_student FOREIGN KEY (student_id)
        REFERENCES students(student_id) ON DELETE CASCADE,
    CONSTRAINT fk_application_job FOREIGN KEY (job_id)
        REFERENCES jobs(job_id) ON DELETE CASCADE,
    INDEX idx_application_status (application_status)
) ENGINE=InnoDB;

-- Optional verification queries
SHOW TABLES;
SELECT * FROM students;
SELECT * FROM student_semester_marks;
SELECT * FROM student_skills;
SELECT * FROM jobs;
SELECT * FROM job_applications;
