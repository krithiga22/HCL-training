# Day 20 – SQL Joins, Aggregations, Views, Indexing and Constraints

**Joins**

Joins are used to combine data from multiple tables based on related columns.

- **INNER JOIN:** Returns only matching records from both tables.
- **LEFT JOIN:** Returns all records from the left table and matching records from the right table. Unmatched values appear as NULL.
- **RIGHT JOIN:** Returns all records from the right table and matching records from the left table.
- **FULL OUTER JOIN:** Returns all records from both tables. MySQL does not directly support FULL OUTER JOIN, so it can be implemented using UNION.
- **CROSS JOIN:** Returns every possible combination of rows from two tables.
- **SELF JOIN:** Joins a table with itself, such as finding employees and their managers.

**Aggregations**

Aggregate functions perform calculations on multiple rows and return a single result.

- **COUNT():** Counts records.
- **SUM():** Calculates the total.
- **AVG():** Calculates the average.
- **MIN():** Finds the minimum value.
- **MAX():** Finds the maximum value.

**GROUP BY:** Groups records with the same values for performing aggregate calculations.

**HAVING:** Filters grouped results based on aggregate conditions, whereas WHERE filters individual rows before grouping.

**Important:** COUNT(*) counts rows, while COUNT(column) ignores NULL values.

### 27. Views, Indexing and Constraints

**Views**

A view is a virtual table created from a SQL query. It simplifies complex queries and provides a reusable way to access selected data.

**Indexing**

An index improves data retrieval speed by helping MySQL locate records efficiently.

- B-tree Index: Supports equality and range searches.
- Unique Index: Prevents duplicate values.
- Composite Index: Uses multiple columns together.
- Full-text Index: Supports text searching.

**EXPLAIN:** Displays the query execution plan and helps understand how MySQL retrieves data.

Indexes improve read performance but require additional storage and can slow down INSERT, UPDATE and DELETE operations.

**Constraints**

Constraints enforce rules to maintain data accuracy and integrity.

- **PRIMARY KEY:** Uniquely identifies each record.
- **FOREIGN KEY:** Maintains relationships between tables.
- **UNIQUE:** Prevents duplicate values.
- **NOT NULL:** Ensures a column cannot contain NULL.
- **CHECK:** Ensures values satisfy a specified condition.
- **DEFAULT:** Assigns a default value when no value is provided.

**Cascading Actions**

- **ON DELETE CASCADE:** Automatically deletes related child records when a parent record is deleted.
- **ON DELETE SET NULL:** Sets the related foreign key to NULL.
- **RESTRICT:** Prevents deleting a parent record when related child records exist.
- **ON UPDATE CASCADE:** Automatically updates related foreign key values when the parent key changes.

## Hands-on Practice Completed

### Joins and Aggregations
- Listed courses with enrolled student counts, including courses with zero enrollments.
- Identified departments with an average CGPA above 7.5.
- Retrieved students who were not enrolled in any course.
- Listed employees along with their managers using SELF JOIN.

### Views, Indexing and Constraints
- Created a view to display the top 5 students in each department based on CGPA, along with the department average.
- Created a table containing 10,000 records and compared query execution plans using EXPLAIN before and after adding an index.
- Added a UNIQUE constraint to prevent duplicate student-course enrollments.
- Added a CHECK constraint to ensure grades remain between 0 and 100.

## Key Takeaways

- Joins combine related information from multiple tables.
- Aggregation functions summarize data.
- GROUP BY and HAVING are used for grouped calculations and filtering.
- Views simplify repeated queries.
- Indexes improve data retrieval performance.
- EXPLAIN helps analyze query execution.
- Constraints maintain data integrity and prevent invalid records.
- Cascading actions control how changes to parent records affect related child records.