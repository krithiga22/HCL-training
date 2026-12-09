
-- STEP 1: CREATE DATABASE
CREATE DATABASE IF NOT EXISTS day20_practice;
USE day20_practice;

-- =========================================================
-- CREATE TABLES AND INSERT SAMPLE DATA
-- =========================================================

-- 1. DEPARTMENTS
CREATE TABLE departments (
    dept_id INT PRIMARY KEY,
    dept_name VARCHAR(50) NOT NULL
);

INSERT INTO departments VALUES
(1, 'IT'),
(2, 'CSE'),
(3, 'ECE');


-- 2. STUDENTS
CREATE TABLE students (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(50) NOT NULL,
    dept_id INT,
    cgpa DECIMAL(3,2),
    FOREIGN KEY (dept_id) REFERENCES departments(dept_id)
);

INSERT INTO students VALUES
(101, 'Arun', 1, 9.20),
(102, 'Bala', 1, 8.80),
(103, 'Charan', 1, 8.10),
(104, 'Divya', 1, 7.90),
(105, 'Ezhil', 1, 7.40),
(106, 'Farah', 1, 6.90),

(107, 'Gokul', 2, 9.50),
(108, 'Hari', 2, 9.00),
(109, 'Indhu', 2, 8.70),
(110, 'Jeeva', 2, 8.20),
(111, 'Kavin', 2, 7.80),
(112, 'Latha', 2, 7.20),

(113, 'Manoj', 3, 7.20),
(114, 'Nila', 3, 7.40);


-- 3. COURSES
CREATE TABLE courses (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(50) NOT NULL
);

INSERT INTO courses VALUES
(201, 'Java'),
(202, 'SQL'),
(203, 'Python'),
(204, 'Cloud Computing');


-- 4. ENROLLMENTS
-- Constraints will be added later in Exercise 7.

CREATE TABLE enrollments (
    enrollment_id INT PRIMARY KEY,
    student_id INT,
    course_id INT,
    grade DECIMAL(5,2),

    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (course_id) REFERENCES courses(course_id)
);

INSERT INTO enrollments VALUES
(1, 101, 201, 92),
(2, 102, 201, 85),
(3, 103, 202, 88),
(4, 104, 202, 79),
(5, 107, 201, 95),
(6, 108, 202, 90),
(7, 109, 203, 87),
(8, 110, 203, 82),
(9, 113, 201, 75),
(10, 114, 203, 78);


-- 5. EMPLOYEES
CREATE TABLE employees (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(50) NOT NULL,
    manager_id INT,
    FOREIGN KEY (manager_id) REFERENCES employees(employee_id)
);

INSERT INTO employees VALUES
(1, 'Ramesh', NULL),
(2, 'Suresh', 1),
(3, 'Priya', 1),
(4, 'Karthik', 2),
(5, 'Meena', 2),
(6, 'Vijay', 3);


-- =========================================================
-- EXERCISE 1
-- List each course with the number of enrolled students,
-- including courses with zero students.
-- Concepts: LEFT JOIN, COUNT, GROUP BY
-- =========================================================

SELECT
    c.course_id,
    c.course_name,
    COUNT(e.student_id) AS enrolled_students
FROM courses c
LEFT JOIN enrollments e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY c.course_id;


-- =========================================================
-- EXERCISE 2
-- Find departments whose average CGPA is above 7.5.
-- Concepts: INNER JOIN, GROUP BY, AVG, HAVING
-- =========================================================

SELECT
    d.dept_name,
    ROUND(AVG(s.cgpa), 2) AS average_cgpa
FROM departments d
JOIN students s
    ON d.dept_id = s.dept_id
GROUP BY d.dept_id, d.dept_name
HAVING AVG(s.cgpa) > 7.5;


-- =========================================================
-- EXERCISE 3
-- Find students enrolled in no course.
-- Concepts: LEFT JOIN, IS NULL
-- =========================================================

SELECT
    s.student_id,
    s.student_name
FROM students s
LEFT JOIN enrollments e
    ON s.student_id = e.student_id
WHERE e.student_id IS NULL;


-- =========================================================
-- EXERCISE 4
-- List employees with their manager's name.
-- Concept: SELF JOIN
-- =========================================================

SELECT
    e.employee_name AS employee,
    m.employee_name AS manager
FROM employees e
LEFT JOIN employees m
    ON e.manager_id = m.employee_id;


-- =========================================================
-- EXERCISE 5
-- Create a VIEW of the top 5 students per department
-- based on CGPA.
-- Also display department average CGPA.
-- Concepts: VIEW, ROW_NUMBER, PARTITION BY
-- =========================================================

CREATE OR REPLACE VIEW top5_students_per_department AS

SELECT
    student_id,
    student_name,
    dept_name,
    cgpa,
    department_average,
    department_rank
FROM (
    SELECT
        s.student_id,
        s.student_name,
        d.dept_name,
        s.cgpa,

        ROUND(
            AVG(s.cgpa) OVER (
                PARTITION BY s.dept_id
            ), 2
        ) AS department_average,

        ROW_NUMBER() OVER (
            PARTITION BY s.dept_id
            ORDER BY s.cgpa DESC, s.student_id
        ) AS department_rank

    FROM students s
    JOIN departments d
        ON s.dept_id = d.dept_id

) ranked_students

WHERE department_rank <= 5;


-- Display the VIEW
SELECT *
FROM top5_students_per_department
ORDER BY dept_name, department_rank;


-- =========================================================
-- EXERCISE 6
-- EXPLAIN before and after adding an INDEX
-- Create a table with 10,000 rows.
-- =========================================================

CREATE TABLE performance_records (
    id INT PRIMARY KEY,
    reference_code VARCHAR(20),
    description VARCHAR(100)
);


-- Generate 10,000 records
SET SESSION cte_max_recursion_depth = 10000;

INSERT INTO performance_records
    (id, reference_code, description)

WITH RECURSIVE numbers AS (
    SELECT 1 AS n

    UNION ALL

    SELECT n + 1
    FROM numbers
    WHERE n < 10000
)

SELECT
    n,
    CONCAT('REF-', LPAD(n, 5, '0')),
    CONCAT('Sample record ', n)
FROM numbers;


-- Verify row count
SELECT COUNT(*) AS total_records
FROM performance_records;


-- BEFORE INDEX
-- Check query execution plan

EXPLAIN
SELECT *
FROM performance_records
WHERE reference_code = 'REF-09999';


-- Create an index
CREATE INDEX idx_reference_code
ON performance_records(reference_code);


-- Update table statistics
ANALYZE TABLE performance_records;


-- AFTER INDEX
-- Check query execution plan again

EXPLAIN
SELECT *
FROM performance_records
WHERE reference_code = 'REF-09999';


-- =========================================================
-- EXERCISE 7
-- Add constraints:
-- 1. A student cannot enroll in the same course twice.
-- 2. Grades must be between 0 and 100.
-- Concepts: UNIQUE, CHECK, ALTER TABLE
-- =========================================================

-- Prevent duplicate student-course combinations

ALTER TABLE enrollments
ADD CONSTRAINT unique_student_course
UNIQUE (student_id, course_id);


-- Ensure grade is valid

ALTER TABLE enrollments
ADD CONSTRAINT check_valid_grade
CHECK (grade BETWEEN 0 AND 100);


-- Verify constraints

SHOW CREATE TABLE enrollments;


-- View final enrollment data

SELECT *
FROM enrollments;


-- =========================================================
-- END OF DAY 20 PRACTICE
-- =========================================================
