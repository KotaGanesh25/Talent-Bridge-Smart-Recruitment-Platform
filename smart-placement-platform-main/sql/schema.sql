-- ============================================================
-- Smart Student Placement & Recruitment Platform
-- MySQL Schema
-- ============================================================

DROP DATABASE IF EXISTS placement_platform;
CREATE DATABASE placement_platform;
USE placement_platform;

-- ---------------- Students ----------------
CREATE TABLE students (
    student_id      INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100)  NOT NULL,
    email           VARCHAR(150)  NOT NULL UNIQUE,
    password        VARCHAR(255)  NOT NULL,  
    branch          VARCHAR(50)   NOT NULL,
    cgpa            DECIMAL(3,2)  NOT NULL DEFAULT 0.00,
    backlogs        INT           NOT NULL DEFAULT 0,
    passing_year    INT           NOT NULL,
    phone           VARCHAR(20),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------------- Skills ----------------
CREATE TABLE skills (
    skill_id        INT AUTO_INCREMENT PRIMARY KEY,
    skill_name      VARCHAR(80) NOT NULL UNIQUE
);

-- ---------------- Student <-> Skills ----------------
CREATE TABLE student_skills (
    student_id      INT NOT NULL,
    skill_id        INT NOT NULL,
    proficiency     ENUM('Beginner','Intermediate','Advanced') DEFAULT 'Intermediate',
    PRIMARY KEY (student_id, skill_id),
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE
);

-- ---------------- Companies ----------------
CREATE TABLE companies (
    company_id       INT AUTO_INCREMENT PRIMARY KEY,
    name              VARCHAR(150) NOT NULL,
    description       TEXT,
    min_cgpa          DECIMAL(3,2) NOT NULL DEFAULT 0.00,
    max_backlogs      INT NOT NULL DEFAULT 0,
    allowed_branches  VARCHAR(255) NOT NULL,   
    package_lpa       DECIMAL(5,2) DEFAULT 0.00,
    created_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------------- Company <-> Required Skills ----------------
CREATE TABLE company_required_skills (
    company_id      INT NOT NULL,
    skill_id        INT NOT NULL,
    PRIMARY KEY (company_id, skill_id),
    FOREIGN KEY (company_id) REFERENCES companies(company_id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(skill_id) ON DELETE CASCADE
);

-- ---------------- Placement Drives ----------------
CREATE TABLE placement_drives (
    drive_id               INT AUTO_INCREMENT PRIMARY KEY,
    company_id              INT NOT NULL,
    role_title               VARCHAR(120) NOT NULL,
    drive_date                DATE NOT NULL,
    location                  VARCHAR(120),
    registration_deadline     DATE NOT NULL,
    status                    ENUM('Upcoming','Ongoing','Completed','Cancelled') DEFAULT 'Upcoming',
    FOREIGN KEY (company_id) REFERENCES companies(company_id) ON DELETE CASCADE
);

-- ---------------- Applications (Recruitment tracking) ----------------
CREATE TABLE applications (
    application_id   INT AUTO_INCREMENT PRIMARY KEY,
    student_id        INT NOT NULL,
    drive_id           INT NOT NULL,
    applied_on          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    stage                ENUM('Applied','Shortlisted','Interview','Selected','Rejected') DEFAULT 'Applied',
    remarks              VARCHAR(255),
    UNIQUE KEY unique_application (student_id, drive_id),
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (drive_id) REFERENCES placement_drives(drive_id) ON DELETE CASCADE
);

-- ---------------- Admins ----------------
CREATE TABLE admins (
    admin_id        INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(60) NOT NULL UNIQUE,
    password        VARCHAR(255) NOT NULL  
);

-- ============================================================
-- Seed data
-- ============================================================

-- Default admin login -> username: admin | password: admin123
INSERT INTO admins (username, password) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9');

-- Skills
INSERT INTO skills (skill_name) VALUES
('Java'),('Python'),('SQL'),('JavaScript'),('React'),
('Data Structures'),('DBMS'),('Machine Learning'),('C++'),('Communication');

-- Sample student login -> email: aisha@example.com | password: student123
INSERT INTO students (name, email, password, branch, cgpa, backlogs, passing_year, phone) VALUES
('Aisha Khan', 'aisha@example.com', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', 'CSE', 8.50, 0, 2026, '9876543210'),
('Rohan Verma', 'rohan@example.com', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', 'IT', 7.20, 1, 2026, '9876500000'),
('Sneha Patil', 'sneha@example.com', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', 'ECE', 9.10, 0, 2026, '9876511111');

INSERT INTO student_skills (student_id, skill_id, proficiency) VALUES
(1, 1, 'Advanced'), (1, 3, 'Advanced'), (1, 6, 'Intermediate'),
(2, 2, 'Intermediate'), (2, 3, 'Beginner'),
(3, 4, 'Advanced'), (3, 5, 'Advanced'), (3, 7, 'Intermediate');

-- Sample companies
INSERT INTO companies (name, description, min_cgpa, max_backlogs, allowed_branches, package_lpa) VALUES
('TechNova Systems', 'Product-based company hiring backend engineers.', 7.50, 0, 'CSE,IT', 12.00),
('BrightWave Analytics', 'Data & ML solutions company.', 7.00, 1, 'CSE,IT,ECE', 9.50),
('NextGen Web', 'Frontend-focused web development firm.', 6.50, 2, 'CSE,IT,ECE,EEE', 6.00);

INSERT INTO company_required_skills (company_id, skill_id) VALUES
(1, 1), (1, 3), (1, 6),
(2, 2), (2, 8), (2, 3),
(3, 4), (3, 5);

-- Sample placement drives
INSERT INTO placement_drives (company_id, role_title, drive_date, location, registration_deadline, status) VALUES
(1, 'Software Engineer', '2026-09-15', 'Bangalore', '2026-09-05', 'Upcoming'),
(2, 'Data Analyst', '2026-09-20', 'Pune', '2026-09-10', 'Upcoming'),
(3, 'Frontend Developer', '2026-08-25', 'Remote', '2026-08-20', 'Ongoing');
