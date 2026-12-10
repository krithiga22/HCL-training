
-- =========================================
-- ASSIGNMENT 5: SQL AND DATABASE
-- Student Course Management System
-- =========================================

-- Step 1: Create Database
CREATE DATABASE student_course_db;

-- Select Database
USE student_course_db;


-- Step 2: Create Student Table
CREATE TABLE Student (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    age INT,
    department VARCHAR(50)
);


-- Step 3: Create Course Table
CREATE TABLE Course (
    course_id INT PRIMARY KEY AUTO_INCREMENT,
    course_name VARCHAR(100) NOT NULL,
    duration INT,
    fee DECIMAL(10,2)
);


-- Step 4: Create Enrollment Table
CREATE TABLE Enrollment (
    enrollment_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT,
    course_id INT,
    enrollment_date DATE,
    marks DECIMAL(5,2),

    FOREIGN KEY (student_id)
        REFERENCES Student(student_id),

    FOREIGN KEY (course_id)
        REFERENCES Course(course_id)
);

-- =========================================
-- Step 3: Insert Student Records
-- =========================================

INSERT INTO Student
(student_name, email, age, department)
VALUES
('Arun Kumar', 'arun@gmail.com', 21, 'IT'),
('Priya Sharma', 'priya@gmail.com', 22, 'CSE'),
('Rahul Raj', 'rahul@gmail.com', 20, 'ECE'),
('Divya S', 'divya@gmail.com', 21, 'IT'),
('Karthik M', 'karthik@gmail.com', 23, 'CSE'),
('Sneha R', 'sneha@gmail.com', 20, 'IT'),
('Vijay K', 'vijay@gmail.com', 22, 'ECE'),
('Anu P', 'anu@gmail.com', 21, 'CSE'),
('Surya V', 'surya@gmail.com', 23, 'IT'),
('Meena T', 'meena@gmail.com', 20, 'ECE');


-- Verify Student Records
SELECT * FROM Student;


-- =========================================
-- Step 3: Insert Course Records
-- =========================================

INSERT INTO Course
(course_name, duration, fee)
VALUES
('Java Programming', 3, 5000.00),
('Python Programming', 4, 6000.00),
('Database Management', 3, 4500.00),
('Web Development', 5, 7000.00),
('Data Analytics', 4, 8000.00);


-- Verify Course Records
SELECT * FROM Course;


-- =========================================
-- Step 3: Insert Enrollment Records
-- =========================================

INSERT INTO Enrollment
(student_id, course_id, enrollment_date, marks)
VALUES
(1, 1, '2026-01-10', 85),
(2, 2, '2026-01-11', 90),
(3, 3, '2026-01-12', 75),
(4, 1, '2026-01-13', 88),
(5, 4, '2026-01-14', 92),
(6, 5, '2026-01-15', 80),
(7, 3, '2026-01-16', 70),
(8, 2, '2026-01-17', 95),
(9, 4, '2026-01-18', 78),
(10, 5, '2026-01-19', 89),
(1, 2, '2026-01-20', 87),
(2, 3, '2026-01-21', 82),
(3, 1, '2026-01-22', 76),
(4, 5, '2026-01-23', 91),
(5, 1, '2026-01-24', 84);


-- Verify Enrollment Records
SELECT * FROM Enrollment;




-- 4.1 WHERE Clause
-- Display students from IT department

SELECT *
FROM Student
WHERE department = 'IT';

-- Students whose age is greater than 21

SELECT *
FROM Student
WHERE age > 21;

-- 4.3 BETWEEN Operator
-- Students aged between 20 and 22

SELECT *
FROM Student
WHERE age BETWEEN 20 AND 22;


-- 4.4 LIKE Operator

SELECT *
FROM Student
WHERE student_name LIKE 'A%';



-- =========================================
-- Step 5.1: INNER JOIN
-- Display student names and course names
-- =========================================

SELECT
    s.student_id,
    s.student_name,
    c.course_name,
    e.marks
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
INNER JOIN Course c
    ON e.course_id = c.course_id;


-- =========================================
-- Step 5.2: LEFT JOIN
-- Display all students and their courses
-- =========================================

SELECT
    s.student_id,
    s.student_name,
    c.course_name,
    e.marks
FROM Student s
LEFT JOIN Enrollment e
    ON s.student_id = e.student_id
LEFT JOIN Course c
    ON e.course_id = c.course_id;


-- =========================================
-- Step 6.4: Complete Course-wise Report( using: Groupby,having,count ,avg )
-- =========================================

SELECT
    c.course_id,
    c.course_name,
    COUNT(e.student_id) AS total_enrollments,
    AVG(e.marks) AS average_marks
FROM Course c
LEFT JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY
    c.course_id,
    c.course_name
HAVING COUNT(e.student_id) >= 2
ORDER BY average_marks DESC;


-- =========================================
-- Step 7: Transaction Management
-- =========================================

-- Create a separate test table

CREATE TABLE Transaction_Test (
    test_id INT PRIMARY KEY,
    student_name VARCHAR(100),
    department VARCHAR(50)
);

-- Check table
SELECT * FROM Transaction_Test;


-- =========================================
-- Demonstration of COMMIT
-- =========================================

START TRANSACTION;

INSERT INTO Transaction_Test
(test_id, student_name, department)
VALUES
(1, 'Arun Kumar', 'IT');

-- Check inserted record
SELECT * FROM Transaction_Test;

-- Save changes permanently
COMMIT;

-- Verify committed record
SELECT * FROM Transaction_Test;


-- =========================================
-- Demonstration of ROLLBACK
-- =========================================

START TRANSACTION;

INSERT INTO Transaction_Test
(test_id, student_name, department)
VALUES
(2, 'Priya Sharma', 'CSE');

-- Check inserted record
SELECT * FROM Transaction_Test;

-- Undo the uncommitted change
ROLLBACK;

-- Verify rollback
SELECT * FROM Transaction_Test;
