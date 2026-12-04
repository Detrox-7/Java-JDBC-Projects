CREATE DATABASE IF NOT EXISTS student_management_db;
USE student_management_db;

CREATE TABLE IF NOT EXISTS students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    age INT NOT NULL,
    course VARCHAR(50) NOT NULL,
    marks DOUBLE NOT NULL,
    CONSTRAINT chk_student_age CHECK (age > 0),
    CONSTRAINT chk_student_marks CHECK (marks >= 0 AND marks <= 100)
);

INSERT INTO students (name, email, age, course, marks)
VALUES
    ('Rahul Sharma', 'rahul.sharma@example.com', 20, 'Java', 86.50),
    ('Priya Patel', 'priya.patel@example.com', 21, 'Python', 91.00),
    ('Amit Kumar', 'amit.kumar@example.com', 22, 'Database Systems', 78.50)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    age = VALUES(age),
    course = VALUES(course),
    marks = VALUES(marks);

SELECT * FROM students;
