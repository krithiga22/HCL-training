# Assignment 5 – SQL and Database

## 1. Objective
Assignment 5 — SQL and Database
1. Design Student, Course, and Enrollment tables with primary keys and foreign-key relationships.
2. Insert at least ten student records and five course records.
3. Write SELECT queries using WHERE, IN, BETWEEN, and LIKE.
4. Write INNER JOIN and LEFT JOIN queries to display student-course information.
5. Use GROUP BY, HAVING, COUNT, and AVG to produce a course-wise report.
6. Demonstrate a transaction using COMMIT and ROLLBACK in a test database.

## 2. Tools Used

- Visual Studio Code – Writing SQL scripts.
- MySQL Server – Database management and execution.
- MySQL Workbench – Executing queries and verifying results.
- SQL – Database query language.

**Project file:** `Assignment5.sql`

## 3. Database Design

Database name: `student_course_db`

Three tables are created:

| Table | Description |
|---|---|
| Student | Stores student information |
| Course | Stores course information |
| Enrollment | Connects students and courses |

### Table relationships

- Student has a one-to-many relationship with Enrollment.
- Course has a one-to-many relationship with Enrollment.
- Enrollment connects Student and Course through foreign keys.

### Step 1 – Create Database and Tables

**SQL Code:**

```sql
-- Create Database
CREATE DATABASE student_course_db;

USE student_course_db;

-- Create Student Table
CREATE TABLE Student (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    age INT,
    department VARCHAR(50)
);

-- Create Course Table
CREATE TABLE Course (
    course_id INT PRIMARY KEY AUTO_INCREMENT,
    course_name VARCHAR(100) NOT NULL,
    duration INT,
    fee DECIMAL(10,2)
);

-- Create Enrollment Table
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

-- Verify Tables
SHOW TABLES;
```

**Expected Output:**

```text
Tables_in_student_course_db

Course
Enrollment
Student
```

The three tables are successfully created with primary key and foreign key relationships.

## 4. Insert Records

### Step 2 – Insert Student Records

**SQL Code:**

```sql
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

SELECT * FROM Student;
```

**Expected Output:**

| student_id | student_name | age | department |
|---:|---|---:|---|
| 1 | Arun Kumar | 21 | IT |
| 2 | Priya Sharma | 22 | CSE |
| 3 | Rahul Raj | 20 | ECE |
| 4 | Divya S | 21 | IT |
| 5 | Karthik M | 23 | CSE |
| 6 | Sneha R | 20 | IT |
| 7 | Vijay K | 22 | ECE |
| 8 | Anu P | 21 | CSE |
| 9 | Surya V | 23 | IT |
| 10 | Meena T | 20 | ECE |

**Result:** Successfully inserted 10 student records.

### Step 3 – Insert Course Records

**SQL Code:**

```sql
INSERT INTO Course
(course_name, duration, fee)
VALUES
('Java Programming', 3, 5000.00),
('Python Programming', 4, 6000.00),
('Database Management', 3, 4500.00),
('Web Development', 5, 7000.00),
('Data Analytics', 4, 8000.00);

SELECT * FROM Course;
```

**Expected Output:**

| course_id | course_name | duration | fee |
|---:|---|---:|---:|
| 1 | Java Programming | 3 | 5000.00 |
| 2 | Python Programming | 4 | 6000.00 |
| 3 | Database Management | 3 | 4500.00 |
| 4 | Web Development | 5 | 7000.00 |
| 5 | Data Analytics | 4 | 8000.00 |

**Result:** Successfully inserted 5 course records.

### Step 4 – Insert Enrollment Records

**SQL Code:**

```sql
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

SELECT * FROM Enrollment;
```

**Expected Output:**

| enrollment_id | student_id | course_id | marks |
|---:|---:|---:|---:|
| 1 | 1 | 1 | 85 |
| 2 | 2 | 2 | 90 |
| 3 | 3 | 3 | 75 |
| 4 | 4 | 1 | 88 |
| 5 | 5 | 4 | 92 |
| 6 | 6 | 5 | 80 |
| 7 | 7 | 3 | 70 |
| 8 | 8 | 2 | 95 |
| 9 | 9 | 4 | 78 |
| 10 | 10 | 5 | 89 |
| 11 | 1 | 2 | 87 |
| 12 | 2 | 3 | 82 |
| 13 | 3 | 1 | 76 |
| 14 | 4 | 5 | 91 |
| 15 | 5 | 1 | 84 |

**Result:** Successfully inserted 15 enrollment records.

## 5. SELECT Queries

### Step 5.1 – WHERE Clause

**Purpose:** Retrieves records based on a specified condition.

**SQL Code:**

```sql
SELECT *
FROM Student
WHERE department = 'IT';
```

**Expected Output:**

| student_id | student_name | department |
|---:|---|---|
| 1 | Arun Kumar | IT |
| 4 | Divya S | IT |
| 6 | Sneha R | IT |
| 9 | Surya V | IT |

**Result:** Displays students belonging to the IT department.

### Step 5.2 – IN Operator

**Purpose:** Retrieves records matching any value in a specified list.

**SQL Code:**

```sql
SELECT *
FROM Student
WHERE department IN ('IT', 'CSE');
```

**Expected Output:**

Students from IT and CSE departments:

| student_name | department |
|---|---|
| Arun Kumar | IT |
| Priya Sharma | CSE |
| Divya S | IT |
| Karthik M | CSE |
| Sneha R | IT |
| Anu P | CSE |
| Surya V | IT |

**Result:** Displays students belonging to either IT or CSE departments (7 records).

### Step 5.3 – BETWEEN Operator

**Purpose:** Retrieves records within a specified range, including both boundary values.

**SQL Code:**

```sql
SELECT *
FROM Student
WHERE age BETWEEN 20 AND 22;
```

**Expected Output:**

Students whose ages are 20, 21, or 22 (8 records).

| student_name | age |
|---|---:|
| Arun Kumar | 21 |
| Priya Sharma | 22 |
| Rahul Raj | 20 |
| Divya S | 21 |
| Sneha R | 20 |
| Vijay K | 22 |
| Anu P | 21 |
| Meena T | 20 |

**Result:** Displays students aged between 20 and 22.

### Step 5.4 – LIKE Operator

**Purpose:** Searches for records based on a specified text pattern.

**SQL Code 1 – Names starting with A:**

```sql
SELECT *
FROM Student
WHERE student_name LIKE 'A%';
```

**Expected Output:**

| student_name |
|---|
| Arun Kumar |
| Anu P |

**SQL Code 2 – Names ending with a:**

```sql
SELECT *
FROM Student
WHERE student_name LIKE '%a';
```

**Expected Output:**

| student_name |
|---|
| Priya Sharma |

**SQL Code 3 – Names containing ar:**

```sql
SELECT *
FROM Student
WHERE student_name LIKE '%ar%';
```

**Expected Output:**

| student_name |
|---|
| Arun Kumar |
| Priya Sharma |

**Result:** LIKE successfully retrieves records using text patterns.

## 6. JOIN Operations

### Step 6.1 – INNER JOIN

**Purpose:** Retrieves records having matching values in the joined tables.

**SQL Code:**

```sql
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
```

**Expected Output (sample):**

| student_id | student_name | course_name | marks |
|---:|---|---|---:|
| 1 | Arun Kumar | Java Programming | 85 |
| 2 | Priya Sharma | Python Programming | 90 |
| 3 | Rahul Raj | Database Management | 75 |
| 4 | Divya S | Java Programming | 88 |
| 5 | Karthik M | Web Development | 92 |
| 6 | Sneha R | Data Analytics | 80 |

The complete query returns 15 records.

**Result:** Successfully combines Student, Enrollment and Course information using INNER JOIN.

### Step 6.2 – LEFT JOIN

**Purpose:** Retrieves all records from the left table and matching records from the right table.

**SQL Code:**

```sql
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
```

**Expected Output (sample):**

| student_id | student_name | course_name | marks |
|---:|---|---|---:|
| 1 | Arun Kumar | Java Programming | 85 |
| 1 | Arun Kumar | Python Programming | 87 |
| 2 | Priya Sharma | Python Programming | 90 |
| 2 | Priya Sharma | Database Management | 82 |
| 3 | Rahul Raj | Database Management | 75 |

The complete query returns 15 records.

**Result:** Successfully displays all students and their enrolled courses.

### Step 6.3 – Find Students Without Enrollments

**SQL Code:**

```sql
SELECT
    s.student_id,
    s.student_name
FROM Student s
LEFT JOIN Enrollment e
    ON s.student_id = e.student_id
WHERE e.student_id IS NULL;
```

**Expected Output:**

```text
Empty result set
```

**Explanation:** All students currently have at least one enrollment, so no records are returned.

### Step 6.4 – Display Students Course-wise

**SQL Code:**

```sql
SELECT
    c.course_name,
    s.student_name
FROM Course c
INNER JOIN Enrollment e
    ON c.course_id = e.course_id
INNER JOIN Student s
    ON e.student_id = s.student_id
ORDER BY c.course_name;
```

**Expected Output (sample):**

| course_name | student_name |
|---|---|
| Data Analytics | Sneha R |
| Data Analytics | Meena T |
| Data Analytics | Divya S |
| Database Management | Rahul Raj |
| Database Management | Vijay K |
| Database Management | Priya Sharma |

The complete query returns 15 records.

**Result:** Displays students enrolled in each course.

## 7. Aggregate Functions and Course-wise Report

### Step 7.1 – GROUP BY

**Purpose:** Groups records having the same department.

**SQL Code:**

```sql
SELECT
    department,
    COUNT(*) AS total_students
FROM Student
GROUP BY department;
```

**Expected Output:**

| department | total_students |
|---|---:|
| CSE | 3 |
| ECE | 3 |
| IT | 4 |

**Result:** Successfully displays department-wise student counts.

### Step 7.2 – COUNT and AVG

**Purpose:** Calculates the number of enrollments and average marks for each course.

**SQL Code:**

```sql
SELECT
    c.course_name,
    COUNT(e.student_id) AS total_students,
    AVG(e.marks) AS average_marks
FROM Course c
INNER JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY
    c.course_id,
    c.course_name;
```

**Expected Output:**

| course_name | total_students | average_marks |
|---|---:|---:|
| Java Programming | 4 | 83.25 |
| Python Programming | 3 | 90.67 |
| Database Management | 3 | 75.67 |
| Web Development | 2 | 85.00 |
| Data Analytics | 3 | 86.67 |

**Result:** Successfully calculates course-wise enrollment counts and average marks.

### Step 7.3 – HAVING Clause

**Purpose:** Filters grouped results based on aggregate conditions.

**SQL Code:**

```sql
SELECT
    c.course_name,
    COUNT(e.student_id) AS total_students,
    AVG(e.marks) AS average_marks
FROM Course c
INNER JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY
    c.course_id,
    c.course_name
HAVING AVG(e.marks) > 85;
```

**Expected Output:**

| course_name | total_students | average_marks |
|---|---:|---:|
| Python Programming | 3 | 90.67 |
| Data Analytics | 3 | 86.67 |

**Result:** Displays courses having an average mark greater than 85.

### Step 7.4 – Complete Course-wise Report

**SQL Code:**

```sql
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
```

**Expected Output:**

| course_name | total_enrollments | average_marks |
|---|---:|---:|
| Python Programming | 3 | 90.67 |
| Data Analytics | 3 | 86.67 |
| Web Development | 2 | 85.00 |
| Java Programming | 4 | 83.25 |
| Database Management | 3 | 75.67 |

**Result:** Successfully generated a course-wise report using GROUP BY, HAVING, COUNT, AVG and ORDER BY.

## 8. Transaction Management

Transactions are used to manage database changes. COMMIT permanently saves changes, whereas ROLLBACK cancels uncommitted changes.

### Step 8.1 – Create Test Table

**SQL Code:**

```sql
CREATE TABLE Transaction_Test (
    test_id INT PRIMARY KEY,
    student_name VARCHAR(100),
    department VARCHAR(50)
);

SELECT * FROM Transaction_Test;
```

**Expected Output:**

```text
Empty result set
```

### Step 8.2 – Demonstrate COMMIT

**SQL Code:**

```sql
START TRANSACTION;

INSERT INTO Transaction_Test
(test_id, student_name, department)
VALUES
(1, 'Arun Kumar', 'IT');

SELECT * FROM Transaction_Test;

COMMIT;

SELECT * FROM Transaction_Test;
```

**Expected Output:**

| test_id | student_name | department |
|---:|---|---|
| 1 | Arun Kumar | IT |

**Explanation:**

1. START TRANSACTION begins a transaction.
2. INSERT adds a new record.
3. SELECT displays the inserted record.
4. COMMIT permanently saves the change.

**Result:** The inserted record is successfully committed.

### Step 8.3 – Demonstrate ROLLBACK

**SQL Code:**

```sql
START TRANSACTION;

INSERT INTO Transaction_Test
(test_id, student_name, department)
VALUES
(2, 'Priya Sharma', 'CSE');

SELECT * FROM Transaction_Test;

ROLLBACK;

SELECT * FROM Transaction_Test;
```

**Expected Output before ROLLBACK:**

| test_id | student_name | department |
|---:|---|---|
| 1 | Arun Kumar | IT |
| 2 | Priya Sharma | CSE |

**Expected Output after ROLLBACK:**

| test_id | student_name | department |
|---:|---|---|
| 1 | Arun Kumar | IT |

**Explanation:**

1. START TRANSACTION begins a transaction.
2. INSERT adds Priya Sharma.
3. SELECT displays the inserted record.
4. ROLLBACK cancels the uncommitted insertion.
5. SELECT verifies that only Arun Kumar remains.

**Result:** Successfully demonstrated ROLLBACK. The uncommitted change was undone.

## 9. Final Verification

The following queries were used to verify the database records.

```sql
USE student_course_db;

SELECT COUNT(*) AS total_students
FROM Student;

SELECT COUNT(*) AS total_courses
FROM Course;

SELECT COUNT(*) AS total_enrollments
FROM Enrollment;

SELECT * FROM Transaction_Test;
```

**Expected Output:**

| Verification | Expected count |
|---|---:|
| Total students | 10 |
| Total courses | 5 |
| Total enrollments | 15 |
| Committed transaction records | 1 |

## 10. Concepts Learned

| SQL Concept | Description |
|---|---|
| CREATE DATABASE | Creates a database |
| CREATE TABLE | Creates a table |
| PRIMARY KEY | Uniquely identifies records |
| FOREIGN KEY | Establishes table relationships |
| INSERT | Adds records |
| SELECT | Retrieves records |
| WHERE | Filters records |
| IN | Matches values from a list |
| BETWEEN | Filters a range |
| LIKE | Searches text patterns |
| INNER JOIN | Retrieves matching records |
| LEFT JOIN | Retrieves all left-side records |
| GROUP BY | Groups similar records |
| HAVING | Filters grouped records |
| COUNT | Counts records |
| AVG | Calculates average |
| COMMIT | Saves transaction changes |
| ROLLBACK | Undoes uncommitted changes |

## 11. Conclusion

Successfully designed and implemented a Student Course Management Database using MySQL.