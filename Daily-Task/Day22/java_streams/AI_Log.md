## Java Stream Pipeline 1 – Filter High-Salary Employees

**Requirement:** Find employees whose salary is greater than 40000 and return only their names.

**AI-generated code:** Correct.

**Validation:**
- Expected output: `[Bala, Kavi, Farah]`
- Actual output: `[Bala, Kavi, Farah]`

**Errors identified:** None.

**Correction:** No correction required.

**Concepts:** `stream()`, `filter()`, `map()`, `toList()`.

## Java Stream Pipeline 2 – Average Salary by Department

**Requirement:** Group employees by department and calculate average salary.

**AI-generated code:** Correct.

**Expected output:**
- IT = 45000.0
- HR = 40000.0
- Finance = 45000.0

**Actual output:** Matched expected output.

**Errors identified:** None.

**Correction:** No correction required.

**Concepts:** groupingBy(), averagingDouble(), collect().

## Java Stream Pipeline 3 – Highest-Paid Employee

**Requirement:** Find the highest-paid employee in each department.

**AI-generated code:** Correct.

**Expected results:**
- IT: Bala – 50000
- HR: Kavi – 45000
- Finance: Farah – 60000

**Actual output:** Matched expected results.

**Errors identified:** None.

**Correction:** No correction required.

**Concepts:** groupingBy(), maxBy(), Comparator.comparingDouble(), Optional.