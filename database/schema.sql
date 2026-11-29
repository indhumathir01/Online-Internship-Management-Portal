-- =====================================================================
--  Online Internship Management Portal  -  DATABASE SCHEMA  (MySQL 8)
--
--  HOW TO RUN (pick one):
--    A) MySQL Workbench : File > Open SQL Script > schema.sql > click the lightning bolt
--    B) Command line    : mysql -u root -p < database/schema.sql
--
--  WARNING: this script DROPS and re-creates the tables, so running it
--  again deletes all existing data. That is handy while developing.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS internship_portal
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE internship_portal;

-- Drop in reverse order of dependency
DROP TABLE IF EXISTS applications;
DROP TABLE IF EXISTS internships;
DROP TABLE IF EXISTS student_profiles;
DROP TABLE IF EXISTS company_profiles;
DROP TABLE IF EXISTS users;

-- ---------------------------------------------------------------------
-- 1. users : every person who can log in (student, company or admin)
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100)  NOT NULL,
    email         VARCHAR(120)  NOT NULL UNIQUE,
    password_hash VARCHAR(255)  NOT NULL,
    role          ENUM('STUDENT', 'COMPANY', 'ADMIN') NOT NULL,
    phone         VARCHAR(20)   NULL,
    is_active     TINYINT(1)    NOT NULL DEFAULT 1,
    created_at    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_users_role (role)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 2. student_profiles : extra details for users with role STUDENT (1 : 1)
-- ---------------------------------------------------------------------
CREATE TABLE student_profiles (
    user_id       INT PRIMARY KEY,
    college       VARCHAR(150) NOT NULL,
    course        VARCHAR(100) NULL,
    year_of_study TINYINT      NULL,
    skills        VARCHAR(255) NULL,
    resume_link   VARCHAR(255) NULL,
    about         TEXT         NULL,
    CONSTRAINT fk_student_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 3. company_profiles : extra details for users with role COMPANY (1 : 1)
-- ---------------------------------------------------------------------
CREATE TABLE company_profiles (
    user_id      INT PRIMARY KEY,
    company_name VARCHAR(150) NOT NULL,
    industry     VARCHAR(100) NULL,
    website      VARCHAR(150) NULL,
    location     VARCHAR(100) NULL,
    description  TEXT         NULL,
    CONSTRAINT fk_company_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 4. internships : postings created by companies (1 company : many internships)
-- ---------------------------------------------------------------------
CREATE TABLE internships (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    company_id      INT           NOT NULL,
    title           VARCHAR(150)  NOT NULL,
    description     TEXT          NOT NULL,
    location        VARCHAR(100)  NOT NULL,
    work_mode       ENUM('Remote', 'On-site', 'Hybrid') NOT NULL DEFAULT 'On-site',
    duration_months TINYINT       NOT NULL,
    stipend         DECIMAL(10,2) NOT NULL DEFAULT 0,
    skills_required VARCHAR(255)  NULL,
    openings        INT           NOT NULL DEFAULT 1,
    deadline        DATE          NOT NULL,
    status          ENUM('OPEN', 'CLOSED') NOT NULL DEFAULT 'OPEN',
    created_at      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_internship_company FOREIGN KEY (company_id)
        REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_internship_status (status, deadline),
    INDEX idx_internship_company (company_id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 5. applications : a student applying to an internship (many : many)
--    A student can apply to the same internship only once (UNIQUE key).
-- ---------------------------------------------------------------------
CREATE TABLE applications (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    internship_id INT NOT NULL,
    student_id    INT NOT NULL,
    cover_letter  TEXT NULL,
    status        ENUM('APPLIED', 'SHORTLISTED', 'ACCEPTED', 'REJECTED', 'WITHDRAWN')
                  NOT NULL DEFAULT 'APPLIED',
    applied_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_app_internship FOREIGN KEY (internship_id)
        REFERENCES internships (id) ON DELETE CASCADE,
    CONSTRAINT fk_app_student FOREIGN KEY (student_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uq_one_application UNIQUE (internship_id, student_id),
    INDEX idx_app_student (student_id),
    INDEX idx_app_status (status)
) ENGINE = InnoDB;
