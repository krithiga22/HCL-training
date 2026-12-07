
-- DAY 24: RELATIONAL DATABASE CONCEPTS
-- Question 1: Library Database Design

CREATE DATABASE IF NOT EXISTS library_practice;

USE library_practice;

-- Books table
CREATE TABLE books (
    book_id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    author VARCHAR(100),
    price DECIMAL(8,2)
);

-- Members table
CREATE TABLE members (
    member_id INT PRIMARY KEY AUTO_INCREMENT,
    member_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) UNIQUE
);

-- Loans table
CREATE TABLE loans (
    loan_id INT PRIMARY KEY AUTO_INCREMENT,
    book_id INT NOT NULL,
    member_id INT NOT NULL,
    loan_date DATE NOT NULL,
    return_date DATE,

    FOREIGN KEY (book_id)
        REFERENCES books(book_id),

    FOREIGN KEY (member_id)
        REFERENCES members(member_id)
);

-- Insert books
INSERT INTO books (title, author, price)
VALUES
('Java Basics', 'James', 450.00),
('SQL Guide', 'David', 350.00),
('Python Programming', 'John', 500.00);

-- Insert members
INSERT INTO members (member_name, email)
VALUES
('Priya', 'priya@gmail.com'),
('Arun', 'arun@gmail.com'),
('Karthik', 'karthik@gmail.com');

-- Insert loan records
INSERT INTO loans (book_id, member_id, loan_date)
VALUES
(1, 1, '2026-12-01'),
(2, 1, '2026-12-02'),
(1, 2, '2026-12-03');

-- Verify tables
SELECT * FROM books;
SELECT * FROM members;
SELECT * FROM loans;




-- Question 2: Normalisation to 3NF

CREATE DATABASE IF NOT EXISTS orders_practice;

USE orders_practice;

-- Customer details
CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(100) NOT NULL,
    customer_city VARCHAR(100)
);

-- Product details
CREATE TABLE products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL,
    price DECIMAL(10,2)
);

-- Order details
CREATE TABLE orders (
    order_id INT PRIMARY KEY,
    customer_id INT NOT NULL,

    FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
);

-- Order items: junction/detail table
CREATE TABLE order_items (
    order_id INT,
    product_id INT,
    quantity INT DEFAULT 1,

    PRIMARY KEY (order_id, product_id),

    FOREIGN KEY (order_id)
        REFERENCES orders(order_id),

    FOREIGN KEY (product_id)
        REFERENCES products(product_id)
);

-- Insert sample data
INSERT INTO customers (customer_name, customer_city)
VALUES
('Priya', 'Salem'),
('Arun', 'Chennai');

INSERT INTO products (product_name, price)
VALUES
('Laptop', 55000.00),
('Mouse', 800.00);

INSERT INTO orders (order_id, customer_id)
VALUES
(101, 1),
(102, 2);

INSERT INTO order_items (order_id, product_id, quantity)
VALUES
(101, 1, 1),
(101, 2, 2),
(102, 1, 1);

-- Verify
SELECT * FROM customers;
SELECT * FROM products;
SELECT * FROM orders;
SELECT * FROM order_items;




-- Question 3: Junction Table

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

    FOREIGN KEY (student_id)
        REFERENCES students(student_id),

    FOREIGN KEY (course_id)
        REFERENCES courses(course_id)
);

-- Insert students
INSERT INTO students VALUES
(101, 'Priya'),
(102, 'Arun');

-- Insert courses
INSERT INTO courses VALUES
(501, 'Java'),
(502, 'SQL');

-- Insert enrolments
INSERT INTO enrollments VALUES
(101, 501),
(101, 502),
(102, 501);

-- Verify
SELECT * FROM enrollments;
