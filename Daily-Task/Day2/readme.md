# Day 02 – Language Fundamentals + Git Fundamentals

## 1. Topics Learned

### Java Language Fundamentals
- 8 Primitive Data Types and their ranges.
- Variables and Constants (`final` keyword).
- Arrays:
  - One-dimensional arrays (1D).
  - Two-dimensional arrays (2D).
- Operators:
  - Arithmetic
  - Relational
  - Logical
  - Assignment
  - Unary
  - Ternary
- Operator Precedence.
- Type Casting:
  - Widening (Automatic).
  - Narrowing (Explicit).
- Integer Overflow.
- Floating-point Precision.

### Git Fundamentals
- Git initialization (`git init`).
- Cloning repositories (`git clone`).
- Staging changes (`git add`).
- Committing changes (`git commit`).
- Pushing changes (`git push`).
- Pulling changes (`git pull`).
- `.gitignore` configuration.
- SSH key generation and GitHub authentication.

## 2. Hands-on Practice

### Monthly Usage Analyser

Developed a Java program to analyse monthly usage data.

**Implementation:**
- Created an `int[]` array to store usage for 12 months.
- Defined slab values using `final` constants.
- Calculated:
  - Total usage.
  - Average usage.
  - Maximum usage.
  - Minimum usage.
- Used type casting to calculate the average accurately.
- Used the ternary operator to assign a character grade.
- Fixed integer overflow by using `long` for larger calculations.
- Used a 2D array to store usage data for 3 houses.

### GitHub Setup
- Initialized a local Git repository.
- Created a new GitHub repository.
- Generated and configured an SSH key.
- Connected the local repository to GitHub.
- Added and committed project files.
- Pushed the project to GitHub using SSH.
- Practiced maintaining meaningful commit history.

## 3. Key Takeaways
- Understood Java primitive data types and their ranges.
- Learned array creation, initialization, and traversal.
- Understood constants, operators, and operator precedence.
- Practiced widening and narrowing type casting.
- Learned how integer overflow occurs and how to prevent it using `long`.
- Understood the Git working directory → staging area → commit → remote workflow.
- Learned SSH authentication and `.gitignore` usage.

## 4. Deliverables
- Monthly Usage Analyser Java program.
- 1D array implementation for 12 months.
- 2D array implementation for 3 houses.
- GitHub repository link.
- Minimum 3 meaningful Git commits.
- SSH authentication setup.
