CREATE DATABASE IF NOT EXISTS day22_ai_practice;

USE day22_ai_practice;

CREATE TABLE departments (
    department_id INT PRIMARY KEY,
    department_name VARCHAR(50)
);

CREATE TABLE employees (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(50),
    department_id INT,
    salary DECIMAL(10,2),
    FOREIGN KEY (department_id)
        REFERENCES departments(department_id)
);

INSERT INTO departments VALUES
(10, 'IT'),
(20, 'HR'),
(30, 'Finance'),
(40, 'Marketing');

INSERT INTO employees VALUES
(1, 'Arun', 10, 40000),
(2, 'Bala', 10, 50000),
(3, 'Divya', 20, 35000),
(4, 'Kavi', 20, 45000),
(5, 'Ezhil', 30, 30000),
(6, 'Farah', 30, 60000);

SELECT * FROM departments;
SELECT * FROM employees;

-- Report: Employee details with department name
SELECT
    e.employee_id,
    e.employee_name,
    e.salary,
    d.department_name
FROM employees e
INNER JOIN departments d
    ON e.department_id = d.department_id
ORDER BY e.employee_id ASC;

-- Report 2: Average salary by department (including departments with no employees)
SELECT
    d.department_id,
    d.department_name,
    AVG(e.salary) AS average_salary
FROM departments d
LEFT JOIN employees e
    ON d.department_id = e.department_id
GROUP BY
    d.department_id,
    d.department_name
ORDER BY d.department_id ASC;

-- Report 3: Departments with average salary > 40000
SELECT
    d.department_id,
    d.department_name,
    AVG(e.salary) AS average_salary
FROM departments d
INNER JOIN employees e
    ON d.department_id = e.department_id
GROUP BY
    d.department_id,
    d.department_name
HAVING AVG(e.salary) > 40000
ORDER BY d.department_id ASC;