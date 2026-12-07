
-- DAY 25: CRUD OPERATIONS
-- Question 1: Create tables and insert records

CREATE DATABASE IF NOT EXISTS academy_day25;

USE academy_day25;

-- Departments table
CREATE TABLE departments (
    dept_id INT PRIMARY KEY AUTO_INCREMENT,
    dept_name VARCHAR(50) NOT NULL UNIQUE
);

-- Courses table
CREATE TABLE courses (
    course_id INT PRIMARY KEY AUTO_INCREMENT,
    course_name VARCHAR(100) NOT NULL,
    duration INT
);

-- Students table
CREATE TABLE students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(120) UNIQUE,
    cgpa DECIMAL(3,2) DEFAULT 0.00,
    dept VARCHAR(30),
    joined_on DATE
);

-- Insert five departments
INSERT INTO departments (dept_name)
VALUES
('CSE'),
('IT'),
('AIDS'),
('ECE'),
('EEE');

-- Insert five courses
INSERT INTO courses (course_name, duration)
VALUES
('Java Programming', 60),
('SQL Database', 45),
('Python Programming', 50),
('Web Development', 90),
('Data Analytics', 75);

-- Insert five students
INSERT INTO students
(name, email, cgpa, dept, joined_on)
VALUES
('Priya', 'priya@x.com', 8.40, 'CSE', '2024-08-01'),
('Arun', 'arun@x.com', 7.80, 'IT', '2024-08-01'),
('Karthik', 'karthik@x.com', 6.90, 'CSE', '2023-08-01'),
('Anand', 'anand@x.com', 8.20, 'CSE', '2024-06-15'),
('Manoj', 'manoj@x.com', 7.50, 'AIDS', '2024-07-10');

-- Verify records
SELECT * FROM departments;
SELECT * FROM courses;
SELECT * FROM students;



-- Question 2: Filtering and sorting

SELECT *
FROM students
WHERE name LIKE '%an%'
AND joined_on BETWEEN '2024-01-01' AND '2024-12-31'
ORDER BY name ASC;


-- Step 1: Check existing records first

SELECT id, name, cgpa, dept
FROM students
WHERE dept = 'CSE';

-- Step 2: Update the CGPA

UPDATE students
SET cgpa = cgpa + 0.10
WHERE dept = 'CSE';

-- Step 3: Verify the changes
SELECT id, name, cgpa, dept
FROM students
WHERE dept = 'CSE';


-- Delete selected records
DELETE FROM students WHERE id = 2;

-- Remove all records

TRUNCATE TABLE students;

-- Remove the entire table

DROP TABLE students;