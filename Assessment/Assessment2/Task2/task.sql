
-- ============================================================
-- ASSESSMENT 2 - QUESTION 2
-- ONLINE COURSE ENROLLMENT AND ANALYTICS MANAGEMENT SYSTEM
-- Database: MySQL 8.0
-- ============================================================


-- ============================================================
-- TASK 1: CREATE DATABASE AND FOUR TABLES
-- ============================================================

CREATE DATABASE IF NOT EXISTS online_course_db;

USE online_course_db;
-- 1. Student Table

CREATE TABLE Student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    admission_date DATE NOT NULL
);


-- 2. Course Table

CREATE TABLE Course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    course_fee DECIMAL(10,2) NOT NULL,
    CHECK (course_fee >= 0)
);


-- 3. Enrollment Table

CREATE TABLE Enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,

    FOREIGN KEY (student_id)
        REFERENCES Student(student_id),

    FOREIGN KEY (course_id)
        REFERENCES Course(course_id),

    CHECK (status IN ('Enrolled', 'Completed', 'Cancelled'))
);


-- 4. Payment Table

CREATE TABLE Payment (
    payment_id INT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_date DATE,
    payment_status VARCHAR(20) NOT NULL,

    FOREIGN KEY (enrollment_id)
        REFERENCES Enrollment(enrollment_id),

    CHECK (amount >= 0),

    CHECK (payment_status IN ('Paid', 'Pending', 'Failed')),

    UNIQUE (enrollment_id)
);


-- Verify table creation

SHOW TABLES;


-- ============================================================
-- TASK 2: INSERT RECORDS INTO ALL FOUR TABLES
-- ============================================================

-- Insert 10 Students

INSERT INTO Student VALUES
(1, 'Arun Kumar', 'IT', 'arun@gmail.com', '2025-06-10'),
(2, 'Priya Sharma', 'CSE', 'priya@gmail.com', '2025-06-12'),
(3, 'Rahul Raj', 'ECE', 'rahul@gmail.com', '2025-06-15'),
(4, 'Divya S', 'IT', 'divya@gmail.com', '2025-06-18'),
(5, 'Karthik M', 'CSE', 'karthik@gmail.com', '2025-06-20'),
(6, 'Sneha R', 'EEE', 'sneha@gmail.com', '2025-06-22'),
(7, 'Vijay Kumar', 'IT', 'vijay@gmail.com', '2025-06-25'),
(8, 'Meena P', 'ECE', 'meena@gmail.com', '2025-06-27'),
(9, 'Santhosh K', 'CSE', 'santhosh@gmail.com', '2025-07-01'),
(10, 'Nithya R', 'IT', 'nithya@gmail.com', '2025-07-05');


-- Insert 5 Courses

INSERT INTO Course VALUES
(101, 'Java Programming', 'Programming', 8000.00),
(102, 'Python Data Science', 'Data Science', 15000.00),
(103, 'Web Development', 'Development', 12000.00),
(104, 'SQL Database Management', 'Database', 5000.00),
(105, 'Machine Learning', 'AI', 20000.00);


-- Insert 15 Enrollments

INSERT INTO Enrollment VALUES
(1001, 1, 101, '2026-01-05', 'Completed'),
(1002, 1, 102, '2026-01-10', 'Enrolled'),
(1003, 2, 101, '2026-01-12', 'Completed'),
(1004, 2, 103, '2026-01-15', 'Enrolled'),
(1005, 3, 102, '2026-01-18', 'Completed'),
(1006, 3, 104, '2026-01-20', 'Enrolled'),
(1007, 4, 101, '2026-01-22', 'Completed'),
(1008, 4, 105, '2026-01-25', 'Enrolled'),
(1009, 5, 103, '2026-02-01', 'Completed'),
(1010, 5, 104, '2026-02-05', 'Enrolled'),
(1011, 6, 102, '2026-02-08', 'Enrolled'),
(1012, 7, 101, '2026-02-10', 'Completed'),
(1013, 8, 105, '2026-02-12', 'Enrolled'),
(1014, 9, 103, '2026-02-15', 'Completed'),
(1015, 9, 101, '2026-02-18', 'Enrolled');


-- Insert corresponding Payment Records

INSERT INTO Payment VALUES
(2001, 1001, 8000.00, '2026-01-06', 'Paid'),
(2002, 1002, 15000.00, NULL, 'Pending'),
(2003, 1003, 8000.00, '2026-01-13', 'Paid'),
(2004, 1004, 12000.00, NULL, 'Pending'),
(2005, 1005, 15000.00, '2026-01-19', 'Paid'),
(2006, 1006, 5000.00, NULL, 'Failed'),
(2007, 1007, 8000.00, '2026-01-23', 'Paid'),
(2008, 1008, 20000.00, NULL, 'Pending'),
(2009, 1009, 12000.00, '2026-02-02', 'Paid'),
(2010, 1010, 5000.00, NULL, 'Pending'),
(2011, 1011, 15000.00, '2026-02-09', 'Paid'),
(2012, 1012, 8000.00, '2026-02-11', 'Paid'),
(2013, 1013, 20000.00, NULL, 'Pending'),
(2014, 1014, 12000.00, '2026-02-16', 'Paid'),
(2015, 1015, 8000.00, NULL, 'Pending');


-- Verify inserted records

SELECT * FROM Student;
SELECT * FROM Course;
SELECT * FROM Enrollment;
SELECT * FROM Payment;


-- ============================================================
-- TASK 3: WHERE - FILTER STUDENTS BY DEPARTMENT
-- ============================================================

SELECT *
FROM Student
WHERE department = 'IT';


-- ============================================================
-- TASK 4: BETWEEN - FILTER COURSES BY FEES
-- ============================================================

SELECT *
FROM Course
WHERE course_fee BETWEEN 5000 AND 20000;


-- ============================================================
-- TASK 5: INNER JOIN - STUDENTS ENROLLED IN MULTIPLE COURSES
-- ============================================================

SELECT
    s.student_id,
    s.student_name,
    COUNT(e.course_id) AS total_courses
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
GROUP BY s.student_id, s.student_name
HAVING COUNT(e.course_id) > 1;


-- ============================================================
-- TASK 6: LEFT JOIN - DISPLAY ALL STUDENTS
-- INCLUDING STUDENTS WITHOUT ENROLLMENTS
-- ============================================================

SELECT
    s.student_id,
    s.student_name,
    s.department,
    e.enrollment_id,
    e.course_id,
    e.status
FROM Student s
LEFT JOIN Enrollment e
    ON s.student_id = e.student_id
ORDER BY s.student_id, e.enrollment_id;


-- ============================================================
-- TASK 7: GROUP BY - COURSE-WISE ENROLLMENT REPORT
-- ============================================================

SELECT
    c.course_id,
    c.course_name,
    COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
LEFT JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY c.course_id;


-- ============================================================
-- TASK 8: HAVING - COURSES WITH MORE THAN 3 ENROLLMENTS
-- ============================================================

SELECT
    c.course_id,
    c.course_name,
    COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
INNER JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3;


-- ============================================================
-- TASK 9: SUM - TOTAL REVENUE FROM SUCCESSFUL PAYMENTS
-- ============================================================

SELECT
    SUM(amount) AS total_revenue
FROM Payment
WHERE payment_status = 'Paid';


-- ============================================================
-- TASK 10: CREATE VIEW
-- STUDENT NAME, COURSE NAME, ENROLLMENT DATE,
-- AND PAYMENT STATUS
-- ============================================================

CREATE VIEW student_course_payment_view AS
SELECT
    s.student_name,
    c.course_name,
    e.enrollment_date,
    p.payment_status
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
INNER JOIN Course c
    ON e.course_id = c.course_id
LEFT JOIN Payment p
    ON e.enrollment_id = p.enrollment_id;


-- Retrieve data from VIEW

SELECT * FROM student_course_payment_view;


-- ============================================================
-- TASK 11: CREATE INDEX
-- IMPROVE STUDENT ENROLLMENT SEARCH PERFORMANCE
-- ============================================================

CREATE INDEX idx_enrollment_student
ON Enrollment(student_id);


-- Search enrollment records using indexed column

SELECT *
FROM Enrollment
WHERE student_id = 1;


-- Verify index

SHOW INDEX FROM Enrollment;


-- ============================================================
-- TASK 12: TRANSACTION - COMMIT AND ROLLBACK
-- ============================================================

-- COMMIT DEMONSTRATION

START TRANSACTION;

INSERT INTO Student VALUES
(11, 'Test Commit', 'IT', 'commit@gmail.com', '2026-03-01');

COMMIT;

-- Verify committed record

SELECT *
FROM Student
WHERE student_id = 11;


-- ROLLBACK DEMONSTRATION

START TRANSACTION;

INSERT INTO Student VALUES
(12, 'Test Rollback', 'CSE', 'rollback@gmail.com', '2026-03-02');

ROLLBACK;

-- Verify rolled-back record
-- This query returns no rows.

SELECT *
FROM Student
WHERE student_id = 12;


-- ============================================================
-- TASK 13: IDENTIFY STUDENTS WHO ENROLLED BUT HAVE NOT
-- COMPLETED PAYMENT
-- ============================================================

SELECT
    s.student_id,
    s.student_name,
    c.course_name,
    e.enrollment_id,
    p.amount,
    p.payment_status
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
INNER JOIN Course c
    ON e.course_id = c.course_id
LEFT JOIN Payment p
    ON e.enrollment_id = p.enrollment_id
WHERE p.payment_status IS NULL
   OR p.payment_status <> 'Paid';


-- ============================================================
-- END OF ASSESSMENT 2 - QUESTION 2
-- ============================================================
