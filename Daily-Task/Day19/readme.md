# Day 19 Practice – Database Concepts and CRUD Operations

## Topics Covered
- Topic 24: Relational Database Concepts
- Topic 25: CRUD Operations
- Database: MySQL
- Tools: VS Code, MySQL Workbench

---

# 1. Learning Notes

## Topic 24 – Relational Database Concepts

### RDBMS
- RDBMS stands for Relational Database Management System.
- Stores data in tables containing rows and columns.
- Tables are connected using relationships.
- Examples: MySQL, Oracle, PostgreSQL.

### Database Keys

| Key | Purpose |
|---|---|
| Primary Key | Uniquely identifies each record |
| Foreign Key | Connects two tables |
| Composite Key | Uses multiple columns as a key |
| Unique Key | Prevents duplicate values |
| Candidate Key | Can uniquely identify a record |

### Relationships
- One-to-One: One record relates to one record.
- One-to-Many: One record relates to multiple records.
- Many-to-Many: Multiple records relate to multiple records.

### Junction Table
- Used to connect two tables in a many-to-many relationship.
- Contains foreign keys from both tables.
- Example: Students, Courses and Enrollments.

### Normalization
Normalization organizes tables to reduce duplicate data and improve consistency.

| Normal Form | Rule |
|---|---|
| 1NF | Each column contains atomic values |
| 2NF | No partial dependency |
| 3NF | No transitive dependency |

### Database Anomalies
- Insertion Anomaly: Difficulty inserting data.
- Update Anomaly: Repeated data causes inconsistency.
- Deletion Anomaly: Deleting one record may remove useful information.

## Topic 25 – CRUD Operations

CRUD represents four basic operations.

| Operation | SQL Command | Purpose |
|---|---|---|
| Create | INSERT | Add records |
| Read | SELECT | Retrieve records |
| Update | UPDATE | Modify records |
| Delete | DELETE | Remove records |

### Important SQL Commands

| Command | Purpose |
|---|---|
| CREATE | Creates a database or table |
| INSERT | Adds records |
| SELECT | Retrieves records |
| WHERE | Filters records |
| LIKE | Searches text patterns |
| BETWEEN | Checks a range |
| ORDER BY | Sorts records |
| UPDATE | Modifies records |
| DELETE | Removes records |
| ALTER | Changes table structure |

### DELETE vs TRUNCATE vs DROP

| DELETE | TRUNCATE | DROP |
|---|---|---|
| Removes selected rows | Removes all rows | Removes entire table |
| Supports WHERE | No WHERE | No WHERE |
| Keeps table structure | Keeps table structure | Removes structure |

---

# 2. Hands-on Practice

# Topic 24 – Relational Database Concepts

## Question 1: Library Database Design

**Objective:** Create tables for books, members and loans with primary and foreign keys.

### Tables Created
- `books` – stores book details.
- `members` – stores member details.
- `loans` – connects books and members.

### SQL Implementation

```sql
CREATE DATABASE IF NOT EXISTS library_practice;
USE library_practice;

CREATE TABLE books (
    book_id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(150),
    author VARCHAR(100),
    price DECIMAL(10,2)
);

CREATE TABLE members (
    member_id INT PRIMARY KEY AUTO_INCREMENT,
    member_name VARCHAR(100),
    email VARCHAR(100) UNIQUE
);

CREATE TABLE loans (
    loan_id INT PRIMARY KEY AUTO_INCREMENT,
    book_id INT,
    member_id INT,
    loan_date DATE,
    return_date DATE,
    FOREIGN KEY (book_id) REFERENCES books(book_id),
    FOREIGN KEY (member_id) REFERENCES members(member_id)
);
```

### Insert Sample Records

```sql
INSERT INTO books (title, author, price)
VALUES
('Java Programming', 'James Gosling', 450.00),
('Python Basics', 'John Smith', 350.00),
('Database Systems', 'Elmasri', 550.00);

INSERT INTO members (member_name, email)
VALUES
('Arun', 'arun@gmail.com'),
('Priya', 'priya@gmail.com'),
('Karthik', 'karthik@gmail.com');

INSERT INTO loans
(book_id, member_id, loan_date, return_date)
VALUES
(1, 1, '2026-12-01', '2026-12-15'),
(2, 2, '2026-12-02', '2026-12-16'),
(3, 3, '2026-12-03', '2026-12-17');
```

### Verification

```sql
SELECT * FROM books;
SELECT * FROM members;
SELECT * FROM loans;
```

**What I Practiced:**
- Creating related tables.
- Defining primary and foreign keys.
- Using AUTO_INCREMENT and UNIQUE.
- Inserting and retrieving records.

---

## Question 2: Normalize Orders to 3NF

**Objective:** Normalize the original table:

`orders(order_id, customer_name, customer_city, product, price)`

### Normalized Tables
- `customers` – customer details.
- `products` – product details.
- `orders` – order and customer relationship.
- `order_items` – products belonging to each order.

### SQL Implementation

```sql
CREATE DATABASE IF NOT EXISTS orders_practice;
USE orders_practice;

CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(100),
    customer_city VARCHAR(100)
);

CREATE TABLE products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100),
    price DECIMAL(10,2)
);

CREATE TABLE orders (
    order_id INT PRIMARY KEY,
    customer_id INT,
    FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
);

CREATE TABLE order_items (
    order_id INT,
    product_id INT,
    quantity INT,
    PRIMARY KEY (order_id, product_id),
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);
```

### Insert Sample Records

```sql
INSERT INTO customers (customer_name, customer_city)
VALUES
('Arun', 'Salem'),
('Priya', 'Coimbatore');

INSERT INTO products (product_name, price)
VALUES
('Laptop', 55000.00),
('Mouse', 700.00);

INSERT INTO orders (order_id, customer_id)
VALUES
(101, 1),
(102, 2);

INSERT INTO order_items (order_id, product_id, quantity)
VALUES
(101, 1, 1),
(101, 2, 2),
(102, 2, 1);
```

### Verification

```sql
SELECT * FROM customers;
SELECT * FROM products;
SELECT * FROM orders;
SELECT * FROM order_items;
```

**What I Practiced:**
- Separating repeated customer and product details.
- Creating normalized tables.
- Connecting tables using foreign keys.
- Using a composite primary key.
- Using `order_items` to represent a many-to-many relationship.

---

## Question 3: Student-Course Junction Table

**Objective:** Explain how a junction table handles a many-to-many relationship.

### Tables Created
- `students`
- `courses`
- `enrollments`

### SQL Implementation

```sql
CREATE DATABASE IF NOT EXISTS junction_practice;
USE junction_practice;

CREATE TABLE students (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100)
);

CREATE TABLE courses (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100)
);

CREATE TABLE enrollments (
    student_id INT,
    course_id INT,
    PRIMARY KEY (student_id, course_id),
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (course_id) REFERENCES courses(course_id)
);
```

### Insert Sample Records

```sql
INSERT INTO students VALUES
(1, 'Arun'),
(2, 'Priya');

INSERT INTO courses VALUES
(101, 'Java'),
(102, 'SQL');

INSERT INTO enrollments VALUES
(1, 101),
(1, 102),
(2, 101);
```

### Verification

```sql
SELECT * FROM students;
SELECT * FROM courses;
SELECT * FROM enrollments;
```

**What I Practiced:**
- Creating a junction table.
- Connecting students and courses.
- Using two foreign keys.
- Implementing a composite primary key.

---

# Topic 25 – CRUD Operations

## Question 1: Create Departments and Courses Tables

**Objective:** Create two tables and insert at least five records into each.

### SQL Implementation

```sql
CREATE DATABASE IF NOT EXISTS academy_day25;
USE academy_day25;

CREATE TABLE departments (
    dept_id INT PRIMARY KEY AUTO_INCREMENT,
    dept_name VARCHAR(100) UNIQUE
);

CREATE TABLE courses (
    course_id INT PRIMARY KEY AUTO_INCREMENT,
    course_name VARCHAR(100),
    duration VARCHAR(50)
);
```

### Insert Records

```sql
INSERT INTO departments (dept_name)
VALUES
('CSE'), ('IT'), ('AIDS'), ('ECE'), ('EEE');

INSERT INTO courses (course_name, duration)
VALUES
('Java Programming', '3 Months'),
('SQL Database', '2 Months'),
('Python Programming', '3 Months'),
('Web Development', '4 Months'),
('Data Analytics', '3 Months');
```

### Verification

```sql
SELECT * FROM departments;
SELECT * FROM courses;
```

**What I Practiced:**
- Creating databases and tables.
- Using primary keys and UNIQUE constraints.
- Inserting multiple records.
- Retrieving records using SELECT.

---

## Question 2: Search Students by Name and Joining Year

**Objective:**
- Find students whose names contain `an`.
- Filter students who joined in 2024.
- Sort results by name.

### Create Students Table

```sql
CREATE TABLE students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    email VARCHAR(100) UNIQUE,
    cgpa DECIMAL(3,2) DEFAULT 0.00,
    dept VARCHAR(50),
    joined_on DATE
);
```

### Insert Records

```sql
INSERT INTO students
(name, email, cgpa, dept, joined_on)
VALUES
('Priya', 'priya@x.com', 8.40, 'CSE', '2024-08-01'),
('Arun', 'arun@x.com', 7.80, 'IT', '2024-08-01'),
('Karthik', 'karthik@x.com', 6.90, 'CSE', '2023-08-01'),
('Anand', 'anand@x.com', 8.20, 'CSE', '2024-06-15'),
('Manoj', 'manoj@x.com', 7.50, 'AIDS', '2024-07-10');
```

### SQL Query

```sql
SELECT *
FROM students
WHERE name LIKE '%an%'
AND joined_on BETWEEN '2024-01-01' AND '2024-12-31'
ORDER BY name ASC;
```

### Expected Result

| Name | Department | Joined Date |
|---|---|---|
| Anand | CSE | 2024-06-15 |
| Manoj | AIDS | 2024-07-10 |

**What I Practiced:**
- SELECT and WHERE.
- LIKE for text searching.
- BETWEEN for date filtering.
- AND for combining conditions.
- ORDER BY for sorting.

---

## Question 3: Update CSE Students' CGPA

**Objective:** Increase the CGPA of all CSE students by 0.1 and verify the changes.

### Step 1: View Existing Records

```sql
SELECT id, name, cgpa, dept
FROM students
WHERE dept = 'CSE';
```

### Step 2: Update CGPA

```sql
UPDATE students
SET cgpa = cgpa + 0.10
WHERE dept = 'CSE';
```

### Step 3: Verify Changes

```sql
SELECT id, name, cgpa, dept
FROM students
WHERE dept = 'CSE';
```

### Expected Result

| Name | Previous CGPA | Updated CGPA |
|---|---:|---:|
| Priya | 8.40 | 8.50 |
| Karthik | 6.90 | 7.00 |
| Anand | 8.20 | 8.30 |

**What I Practiced:**
- UPDATE and SET.
- Arithmetic operations in SQL.
- WHERE to update selected records.
- SELECT to verify updated data.

**Note:** Execute the UPDATE query only once. Running it again increases CGPA by another 0.1.

---

## Question 4: DELETE vs TRUNCATE vs DROP

**Objective:** Understand the difference between commands used to remove records and tables.

### DELETE

```sql
DELETE FROM students
WHERE id = 2;
```

- Removes selected records.
- Supports WHERE.
- Table structure remains.

### TRUNCATE

```sql
TRUNCATE TABLE students;
```

- Removes all records.
- Does not support WHERE.
- Table structure remains.

### DROP

```sql
DROP TABLE students;
```

- Removes the entire table.
- Deletes both data and structure.

**What I Practiced:**
- Understood the purpose of DELETE.
- Understood how TRUNCATE removes all rows.
- Understood how DROP removes the table.
- Learned to use destructive commands carefully.

---

# 3. Execution Steps

### VS Code
1. Opened the existing `hcl-training` folder.
2. Created the `Day19 Practice` folder.
3. Created the two SQL script files.
4. Added the Topic 24 and Topic 25 queries.
5. Saved the files.

### MySQL Workbench
1. Opened the local MySQL connection.
2. Selected File → Open SQL Script.
3. Opened the required SQL file.
4. Executed queries using the lightning bolt button.
5. Checked database and table creation.
6. Verified inserted and updated records using SELECT.

---

# 4. Project Structure

```text
hcl-training/
|
|-- Day19 Practice/
    |
    |-- Day24_Relational_Database.sql
    |-- Day25_CRUD_Operations.sql
    |-- README.md
```

---

# 5. Git Commands

```powershell
cd D:\hcl-training

git status

git add "Day19 Practice"

git commit -m "Day 19 Practice: Database Concepts and CRUD"

git push
```

---

# 6. Learning Outcomes

After completing this practice, I learned:

- Relational database concepts and keys.
- One-to-one, one-to-many and many-to-many relationships.
- Junction tables and normalization.
- 1NF, 2NF and 3NF.
- Database anomalies.
- Creating databases and tables.
- Inserting and retrieving records.
- Filtering and sorting data.
- Updating and deleting records.
- Difference between DELETE, TRUNCATE and DROP.
- Executing SQL scripts using MySQL Workbench.

## Conclusion

Completed hands-on practice on relational database design, normalization and CRUD operations using MySQL. Created related tables, inserted sample records, searched and updated student data, and verified the results using SQL queries.