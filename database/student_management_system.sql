
CREATE DATABASE IF NOT EXISTS student_management_system;
USE student_management_system;

DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS admin;

CREATE TABLE admin (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'Admin'
);

INSERT INTO admin (username, password, role)
VALUES ('admin', 'admin123', 'Admin');

CREATE TABLE students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    reg_no VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    father_name VARCHAR(100) NOT NULL,
    department VARCHAR(100) NOT NULL,
    semester INT NOT NULL,
    section VARCHAR(20) NOT NULL,
    email VARCHAR(120) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

INSERT INTO students (reg_no, name, father_name, department, semester, section, email, phone, address) VALUES
('L1F23BSSE0383', 'Muhammad Burhan', 'Muhammad Akram', 'BS Software Engineering', 5, 'A', 'burhan@example.com', '03001234567', 'Lahore, Pakistan'),
('L1F23BSSE0410', 'Ali Hassan', 'Hassan Raza', 'BS Software Engineering', 5, 'A', 'ali@example.com', '03007654321', 'Lahore, Pakistan'),
('L1F23BSCS0220', 'Ayesha Khan', 'Imran Khan', 'BS Computer Science', 3, 'B', 'ayesha@example.com', '03111234567', 'Islamabad, Pakistan');
