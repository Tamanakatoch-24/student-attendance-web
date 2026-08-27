-- ============================================
-- Student Attendance & Performance Management System (Web Edition)
-- Database Schema - identical to the console version, so the same
-- database can be reused if you already have it set up.
-- ============================================

CREATE DATABASE IF NOT EXISTS attendance_system;
USE attendance_system;

CREATE TABLE IF NOT EXISTS faculty (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(50) UNIQUE NOT NULL,
    password     VARCHAR(50) NOT NULL
);

INSERT INTO faculty (username, password)
VALUES ('admin', 'admin123')
ON DUPLICATE KEY UPDATE username = username;

CREATE TABLE IF NOT EXISTS students (
    roll_no      VARCHAR(20)  PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    class_name   VARCHAR(50)  NOT NULL,
    contact      VARCHAR(20),
    password     VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS attendance (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    roll_no      VARCHAR(20) NOT NULL,
    att_date     DATE        NOT NULL,
    status       VARCHAR(10) NOT NULL,
    FOREIGN KEY (roll_no) REFERENCES students(roll_no) ON DELETE CASCADE,
    UNIQUE KEY unique_attendance_per_day (roll_no, att_date)
);

CREATE TABLE IF NOT EXISTS marks (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    roll_no        VARCHAR(20) NOT NULL,
    subject        VARCHAR(50) NOT NULL,
    mst_no         VARCHAR(20) NOT NULL,
    marks_obtained DOUBLE      NOT NULL,
    max_marks      DOUBLE      NOT NULL,
    FOREIGN KEY (roll_no) REFERENCES students(roll_no) ON DELETE CASCADE
);

-- Safe to re-run: if you already had a `students` table without the
-- `password` column (e.g. from an earlier version of this project),
-- this adds it and gives every existing student a default password
-- equal to their own roll number.
ALTER TABLE students ADD COLUMN IF NOT EXISTS password VARCHAR(50);
UPDATE students SET password = roll_no WHERE password IS NULL;
