## SQL Report 1 – Employee Details with Department
 Report: Employee details with department name
SELECT
    e.employee_id,
    e.employee_name,
    e.salary,
    d.department_name
FROM employees e
INNER JOIN departments d
    ON e.department_id = d.department_id
ORDER BY e.employee_id ASC;

**Requirement:** Display employee details with department names.

**AI-generated query:** Correct.

**Expected rows:** 6

**Actual rows:** 6

**Errors identified:** None.

**Correction:** No correction required.

**Concepts:** INNER JOIN, table aliases, ON, ORDER BY.

## SQL Report 2 – Average Salary by Department

**Requirement:** Calculate the average salary for every department, including departments with no employees.

**AI-generated query:**
```sql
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
```

**Validation:**

Expected results:
- IT: 45000
- HR: 40000
- Finance: 45000
- Marketing: NULL

Expected row count: 4.

**Errors identified:** None.

**Correction:** No correction required.

**Concepts learned:**
- `LEFT JOIN` – Includes departments without employees.
- `AVG()` – Calculates average salary.
- `GROUP BY` – Groups employees by department.
- `ORDER BY` – Sorts departments by ID.

**Conclusion:** The AI-generated SQL query is logically correct.

## SQL Report 3 – Departments with Average Salary Greater Than 40000

**Requirement:** Find departments whose average salary is greater than 40000.

**AI-generated query:** Correct.

**Expected results:**
- IT: 45000
- Finance: 45000

**Expected row count:** 2

**Errors identified:** None.

**Correction:** No correction required.

**Concepts learned:**
- INNER JOIN
- AVG()
- GROUP BY
- HAVING
- ORDER BY

**Conclusion:** The query correctly uses HAVING to filter aggregated department results instead of WHERE.