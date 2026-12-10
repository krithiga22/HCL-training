# Assessment 2 – Question 2
# Online Course Enrollment and Analytics Management System

## 1. Project Overview

**Objective:** 
Task	
1	Create database and four tables with constraints
2	Insert 10 students, 5 courses, 15 enrollments and payments
3	WHERE – Filter students by department
4	BETWEEN – Filter course fees
5	INNER JOIN – Students enrolled in multiple courses
6	LEFT JOIN – Display all students
7	GROUP BY – Course-wise enrollment report
8	HAVING – Courses with more than 3 enrollments
9	SUM – Total successful payment revenue
10	VIEW – Student enrollment and payment details
11	INDEX – Improve enrollment search
12	COMMIT and ROLLBACK – Transactions
13	Identify unpaid or incomplete payments

**Tools Used:**
- MySQL Server 8.0
- MySQL Workbench
- Visual Studio Code

**Database Name:** `online_course_db`

**SQL File:** `online_course_enrollment.sql`

---

## 2. Tasks and Implementation

### Task 1: Create Database and Tables

**Objective:** Create a database with four tables using primary keys, foreign keys, UNIQUE and CHECK constraints.

**Tables Created:**
1. Student
2. Course
3. Enrollment
4. Payment

**SQL Query:**

```sql
CREATE DATABASE online_course_db;
USE online_course_db;

CREATE TABLE Student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    admission_date DATE NOT NULL
);

CREATE TABLE Course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    course_fee DECIMAL(10,2) NOT NULL,
    CHECK (course_fee >= 0)
);

CREATE TABLE Enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (student_id) REFERENCES Student(student_id),
    FOREIGN KEY (course_id) REFERENCES Course(course_id),
    CHECK (status IN ('Enrolled', 'Completed', 'Cancelled'))
);

CREATE TABLE Payment (
    payment_id INT PRIMARY KEY,
    enrollment_id INT NOT NULL UNIQUE,
    amount DECIMAL(10,2) NOT NULL,
    payment_date DATE,
    payment_status VARCHAR(20) NOT NULL,
    FOREIGN KEY (enrollment_id) REFERENCES Enrollment(enrollment_id),
    CHECK (amount >= 0),
    CHECK (payment_status IN ('Paid', 'Pending', 'Failed'))
);
```

**Expected Output:**

```text
Tables created successfully.

Enrollment
Payment
Student
Course
```

### Task 2: Insert Records

**Objective:** Insert at least 10 student records, 5 course records, 15 enrollment records, and corresponding payment records.

**SQL Query:**

```sql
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

INSERT INTO Course VALUES
(101, 'Java Programming', 'Programming', 8000.00),
(102, 'Python Data Science', 'Data Science', 15000.00),
(103, 'Web Development', 'Development', 12000.00),
(104, 'SQL Database Management', 'Database', 5000.00),
(105, 'Machine Learning', 'AI', 20000.00);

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
```

**Verification Query:**

```sql
SELECT COUNT(*) FROM Student;
SELECT COUNT(*) FROM Course;
SELECT COUNT(*) FROM Enrollment;
SELECT COUNT(*) FROM Payment;
```

**Expected Output:**

| Table | Records |
|---|---:|
| Student | 10 |
| Course | 5 |
| Enrollment | 15 |
| Payment | 15 |

### Task 3: Retrieve Students Using WHERE

**Objective:** Retrieve students belonging to a particular department.

**SQL Query:**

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
| 7 | Vijay Kumar | IT |
| 10 | Nithya R | IT |

**Result:** Retrieved 4 students belonging to the IT department.

### Task 4: Display Courses Using BETWEEN

**Objective:** Retrieve courses having fees between ₹5,000 and ₹20,000.

**SQL Query:**

```sql
SELECT *
FROM Course
WHERE course_fee BETWEEN 5000 AND 20000;
```

**Expected Output:**

| course_id | course_name | course_fee |
|---:|---|---:|
| 101 | Java Programming | 8000 |
| 102 | Python Data Science | 15000 |
| 103 | Web Development | 12000 |
| 104 | SQL Database Management | 5000 |
| 105 | Machine Learning | 20000 |

**Result:** Retrieved all 5 courses within the specified fee range. BETWEEN includes both boundary values.

### Task 5: INNER JOIN – Students Enrolled in Multiple Courses

**Objective:** Identify students enrolled in more than one course using INNER JOIN.

**SQL Query:**

```sql
SELECT
    s.student_id,
    s.student_name,
    COUNT(e.course_id) AS total_courses
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
GROUP BY s.student_id, s.student_name
HAVING COUNT(e.course_id) > 1;
```

**Expected Output:**

| student_id | student_name | total_courses |
|---:|---|---:|
| 1 | Arun Kumar | 2 |
| 2 | Priya Sharma | 2 |
| 3 | Rahul Raj | 2 |
| 4 | Divya S | 2 |
| 5 | Karthik M | 2 |
| 9 | Santhosh K | 2 |

**Result:** Identified 6 students enrolled in multiple courses.

### Task 6: LEFT JOIN – Display All Students

**Objective:** Display all students, including students who have not enrolled in any course.

**SQL Query:**

```sql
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
```

**Expected Output:**

All 10 students are displayed along with their enrollment information.

Student 10 (Nithya R) has no enrollment, so the enrollment-related columns contain NULL.

**Result:** LEFT JOIN retrieves all records from the Student table, even when matching enrollment records do not exist.

### Task 7: GROUP BY – Course-Wise Enrollment Report

**Objective:** Generate a course-wise enrollment report using GROUP BY and COUNT().

**SQL Query:**

```sql
SELECT
    c.course_id,
    c.course_name,
    COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
LEFT JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY c.course_id;
```

**Expected Output:**

| course_name | total_enrollments |
|---|---:|
| Java Programming | 5 |
| Python Data Science | 3 |
| Web Development | 4 |
| SQL Database Management | 2 |
| Machine Learning | 1 |

**Result:** Generated a report showing the total number of enrollments for each course.

### Task 8: HAVING – Courses With More Than Three Enrollments

**Objective:** Display courses having more than three enrollments.

**SQL Query:**

```sql
SELECT
    c.course_id,
    c.course_name,
    COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
INNER JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3;
```

**Expected Output:**

| course_id | course_name | total_enrollments |
|---:|---|---:|
| 101 | Java Programming | 5 |
| 103 | Web Development | 4 |

**Result:** Retrieved 2 courses having more than three enrollments.

### Task 9: SUM – Calculate Total Successful Payment Revenue

**Objective:** Calculate the total revenue collected from successful payments.

**SQL Query:**

```sql
SELECT
    SUM(amount) AS total_revenue
FROM Payment
WHERE payment_status = 'Paid';
```

**Expected Output:**

| total_revenue |
|---:|
| 79000.00 |

**Result:** Total revenue collected from successful payments is ₹79,000.

### Task 10: Create VIEW – Student Course and Payment Details

**Objective:** Create a VIEW displaying student name, course name, enrollment date, and payment status.

**SQL Query:**

```sql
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
```

**Retrieve View Data:**

```sql
SELECT * FROM student_course_payment_view;
```

**Expected Output:**

The VIEW displays 15 enrollment records with the following columns:

| student_name | course_name | enrollment_date | payment_status |
|---|---|---|---|
| Arun Kumar | Java Programming | 2026-01-05 | Paid |
| Arun Kumar | Python Data Science | 2026-01-10 | Pending |
| Priya Sharma | Java Programming | 2026-01-12 | Paid |
| ... | ... | ... | ... |

**Result:** Successfully created a VIEW to simplify access to student, course, and payment information.

### Task 11: Create INDEX – Improve Enrollment Search Performance

**Objective:** Create an index on student_id to improve student enrollment search performance.

**SQL Query:**

```sql
CREATE INDEX idx_enrollment_student
ON Enrollment(student_id);
```

**Search Query:**

```sql
SELECT *
FROM Enrollment
WHERE student_id = 1;
```

**Verify Index:**

```sql
SHOW INDEX FROM Enrollment;
```

**Expected Output:**

```text
Index Name: idx_enrollment_student
Column: student_id
Table: Enrollment
```

**Result:** Successfully created an index on student_id to help optimize searches and joins involving the Enrollment table.

### Task 12: Demonstrate COMMIT and ROLLBACK

**Objective:** Demonstrate transaction management using COMMIT and ROLLBACK.

**A. COMMIT**

```sql
START TRANSACTION;

INSERT INTO Student VALUES
(11, 'Test Commit', 'IT',
 'commit@gmail.com', '2026-03-01');

COMMIT;

SELECT *
FROM Student
WHERE student_id = 11;
```

**Expected Output:**

```text
student_id: 11
student_name: Test Commit
department: IT
```

**Result:** The inserted record is permanently saved using COMMIT.

**B. ROLLBACK**

```sql
START TRANSACTION;

INSERT INTO Student VALUES
(12, 'Test Rollback', 'CSE',
 'rollback@gmail.com', '2026-03-02');

ROLLBACK;

SELECT *
FROM Student
WHERE student_id = 12;
```

**Expected Output:**

```text
Empty Set
```

**Result:** The inserted record is cancelled using ROLLBACK.

### Task 13: Identify Students Who Have Not Completed Payment

**Objective:** Identify students who have enrolled in courses but have not successfully completed payment.

**SQL Query:**

```sql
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
```

**Expected Output:**

The query retrieves 7 records containing:

- Student details
- Course details
- Enrollment ID
- Payment amount
- Payment status (Pending or Failed)

**Result:** Successfully identified students with pending or failed payments.

---

## 3. SQL Concepts Learned

| SQL Concept | Purpose |
|---|---|
| CREATE DATABASE | Create a database |
| CREATE TABLE | Create database tables |
| PRIMARY KEY | Uniquely identify records |
| FOREIGN KEY | Establish table relationships |
| UNIQUE | Prevent duplicate values |
| CHECK | Validate inserted values |
| INSERT | Add records |
| SELECT | Retrieve records |
| WHERE | Filter records |
| BETWEEN | Filter values within a range |
| INNER JOIN | Retrieve matching records |
| LEFT JOIN | Retrieve all left-table records |
| GROUP BY | Group similar records |
| COUNT() | Count records |
| HAVING | Filter grouped records |
| SUM() | Calculate total revenue |
| VIEW | Create a virtual table |
| INDEX | Improve search performance |
| COMMIT | Save transaction changes |
| ROLLBACK | Undo transaction changes |

## 4. Final Verification

Execute the following queries to verify the database records:

```sql
USE online_course_db;

SELECT COUNT(*) AS total_students FROM Student;

SELECT COUNT(*) AS total_courses FROM Course;

SELECT COUNT(*) AS total_enrollments FROM Enrollment;

SELECT COUNT(*) AS total_payments FROM Payment;
```

**Final Expected Output:**

| Description | Count |
|---|---:|
| Total Students | 10 |
| Total Courses | 5 |
| Total Enrollments | 15 |
| Total Payments | 15 |

Additional transaction verification:

```sql
SELECT * FROM Student WHERE student_id = 11;

SELECT * FROM Student WHERE student_id = 12;
```

Student 11 exists because of COMMIT. Student 12 does not exist because of ROLLBACK.

---

## 5. Conclusion

The Online Course Enrollment and Analytics Management System was successfully designed and implemented using MySQL.

Four relational tables were created with appropriate constraints and relationships. Student, course, enrollment, and payment records were inserted and retrieved using SQL queries.

Joins, aggregate functions, GROUP BY, HAVING, views, indexes, and transaction management were implemented successfully.

The project demonstrates the practical application of SQL for database design, data retrieval, enrollment analysis, and payment management.