# Day 34 – Coding Standards and Code Coverage

## 1. Objectives

Learn how to maintain consistent code quality and measure test coverage in a Java Maven project.

**Hands-on tasks:**
1. Apply a team coding style using Checkstyle and a Java formatter.
2. Add JaCoCo to the Books API, identify untested branches, write additional tests, and enforce a minimum 70% code coverage threshold.

---

## 2. Checkstyle – Coding Standards

### What is Checkstyle?

Checkstyle is a static code analysis tool that checks whether Java source code follows predefined coding standards.

It identifies coding-style violations without executing the application.

### Rules checked

- Naming conventions.
- Indentation.
- Line length.
- Import statements.
- Braces.
- Whitespace.
- Other configured coding conventions.

### Maven configuration

Checkstyle is integrated into Maven using the Maven Checkstyle Plugin.

The team rules are maintained in a Checkstyle configuration file (`checkstyle.xml`).

### Commands

Check coding violations:

```bash
mvn checkstyle:check
```

### Output verification

- If violations exist, Maven reports the affected files and line numbers.
- After fixing the violations, run the command again.
- A successful execution indicates that the configured Checkstyle rules are satisfied.

---

## 3. Java Code Formatter

### What is a formatter?

A code formatter automatically adjusts source-code formatting according to predefined rules.

It helps maintain consistent formatting across a team.

### Difference between Checkstyle and Formatter

| Checkstyle | Formatter |
|---|---|
| Checks coding standards. | Automatically formats code. |
| Reports violations. | Fixes supported formatting issues. |
| Does not automatically fix violations. | Changes source-code formatting. |

### Maven commands

Check formatting:

```bash
mvn spotless:check
```

Automatically apply formatting:

```bash
mvn spotless:apply
```

After formatting, run the check command again to verify the result.

---

## 4. JaCoCo – Code Coverage

### What is JaCoCo?

JaCoCo (Java Code Coverage) is a tool used to measure how much of the application code is executed while running tests.

It helps identify code that is not covered by existing tests.

### Types of coverage

**1. Line Coverage**

Measures how many executable source-code lines were executed during testing.

**2. Branch Coverage**

Measures how many possible branches of conditional statements were executed.

For example:

```java
if (book != null) {
    return book;
} else {
    throw new RuntimeException("Book not found");
}
```

There are two possible branches:

- Book exists.
- Book does not exist.

Testing only the first condition means the second branch remains uncovered.

### Maven configuration

JaCoCo is integrated using the JaCoCo Maven Plugin.

It generates coverage reports and checks whether the configured minimum coverage requirement is satisfied.

### Commands

Run tests and generate the report:

```bash
mvn clean verify
```

Generate the report separately:

```bash
mvn jacoco:report
```

### JaCoCo report location

```text
target/site/jacoco/index.html
```

Open `index.html` in a browser to inspect the coverage report.

### Understanding the report

| Metric | Meaning |
|---|---|
| Instructions | Bytecode instructions executed. |
| Branches | Conditional branches executed. |
| Lines | Source-code lines executed. |
| Methods | Methods executed. |
| Classes | Classes executed. |

Red indicates missed coverage, while green indicates covered code. Yellow indicates partially covered code in applicable source views.

Click individual packages and classes to identify uncovered lines and branches.

---

## 5. 70% Code Coverage Threshold

A minimum coverage threshold is configured using JaCoCo's `check` goal.

For this hands-on, the configured threshold is 70% line coverage.

The build should fail if the configured coverage requirement is not met.

### Expected behaviour

| Coverage | Expected result |
|---|---|
| 85% | BUILD SUCCESS |
| 70% | BUILD SUCCESS |
| 65% | BUILD FAILURE |

The threshold is enforced during Maven's `verify` phase.

**Important:** Line coverage and branch coverage are different metrics. A 70% line coverage requirement does not automatically guarantee 70% branch coverage.

---

## 6. Practical Workflow

### Task 1 – Coding standards

1. Configure Checkstyle.
2. Configure the Java formatter.
3. Run Checkstyle and identify violations.
4. Fix all violations.
5. Apply formatting.
6. Run both checks again.
7. Verify successful execution.

### Task 2 – Code coverage

1. Configure JaCoCo in the Books API.
2. Run the existing tests.
3. Generate the initial coverage report.
4. Inspect uncovered lines and branches.
5. Write additional tests for missing scenarios.
6. Generate the report again.
7. Configure the 70% minimum line coverage threshold.
8. Run Maven verification.
9. Verify that the build fails when coverage is below the threshold and succeeds when it is satisfied.

---

## 7. Important Maven Commands

| Command | Purpose |
|---|---|
| `mvn checkstyle:check` | Check coding-standard violations. |
| `mvn spotless:check` | Verify code formatting. |
| `mvn spotless:apply` | Apply code formatting. |
| `mvn test` | Execute tests. |
| `mvn clean verify` | Clean, execute tests, and verify configured build checks. |
| `mvn jacoco:report` | Generate JaCoCo coverage report. |

---

## 8. What I Learned

- How to maintain consistent coding standards across a Java project.
- How Checkstyle identifies coding-style violations.
- How a formatter automatically maintains consistent code formatting.
- The difference between static code analysis and code formatting.
- How to integrate Checkstyle and a formatter into Maven.
- What