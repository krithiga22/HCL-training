# Assessment 2 – Task 1 
## Student Performance Analytics and Management System

### 1. Objective

Develop a Student Performance Analytics Requirements:
1. Create a Student class with the following attributes:
Student ID
Student Name
Department
Semester
Marks in three subjects
2. Implement the following functionalities:
   -> Add a minimum of 10 student records.
   ->Display all student details.
   ->Filter students who scored more than 75% using Predicate and Streams.
   ->Calculate the average marks using mapToDouble() and average().
   ->Identify the student with the highest total marks.
   ->Group students based on their departments using Collectors.groupingBy().
   ->Sort students based on total marks using Comparator.
   ->Use Optional to handle cases where a student record is unavailable.
   ->Generate a department-wise student performance report.
3. Use lambda expressions and method references wherever appropriate.
4. Use immutable collections wherever suitable.
5. Implement at least one asynchronous operation using CompletableFuture to generate the performance report.


### 2. Technologies Used

- Java 21
- VS Code
- Java Collections Framework
- Java Stream API
- Functional Interfaces
- CompletableFuture

### 3. Project Structure

```text
Task1/
│
├── src/
│   ├── Student.java
│   └── StudentAnalytics.java
│
└── out/
```

### 4. Student Details

Created a `Student` class with the following attributes:

- Student ID
- Student Name
- Department
- Semester
- Subject 1 Marks
- Subject 2 Marks
- Subject 3 Marks

Methods implemented:

- Getters for student details
- `getTotalMarks()` – calculates total marks.
- `getPercentage()` – calculates percentage.
- `displayStudent()` – displays student information.

Added 10 student records belonging to IT, CSE and ECE departments.

### 5. Modules Implemented

#### Module 1 – Add and Display Students

- Created 10 student records.
- Used `List.of()` to store student objects.
- Used `forEach()` and method references to display records.

#### Module 2 – Filter Students Above 75%

- Used `Predicate<Student>` as a functional interface.
- Used Stream API and `filter()`.
- Displayed students scoring above 75%.

#### Module 3 – Calculate Average Percentage

- Used `mapToDouble()` to extract percentages.
- Used `average()` to calculate the overall average.
- Used `orElse()` to provide a default value.

Sample output:

```text
Average Percentage: 80.47%
```

#### Module 4 – Find Highest Marks

- Used `Comparator.comparingDouble()`.
- Used Stream API `max()` to identify the topper.
- Used `Optional<Student>` to handle the result.

Sample output:

```text
Student Name: Meena
Student ID: 110
Total Marks: 289
Percentage: 96.33%
```

#### Module 5 – Group Students by Department

- Used `Collectors.groupingBy()`.
- Grouped student records into IT, CSE and ECE.
- Used `LinkedHashMap` to maintain department insertion order.

#### Module 6 – Sort Students by Total Marks

- Used `Comparator.comparingDouble()`.
- Used `reversed()` for descending order.
- Displayed students from highest to lowest total marks.

#### Module 7 – Search Student Using Optional

- Created a `findStudentById()` method.
- Used `filter()` and `findFirst()`.
- Used `ifPresentOrElse()` to handle both existing and unavailable student records.

Sample output:

```text
===== SEARCH STUDENT =====
Student Name: Rahul

===== SEARCH UNAVAILABLE STUDENT =====
Student not found with ID: 999
```

#### Module 8 – Department-wise Performance Report

- Used `Collectors.summarizingDouble()`.
- Used `DoubleSummaryStatistics`.
- Generated department-wise:
  - Total student count
  - Average percentage
  - Highest percentage
  - Lowest percentage

Sample output:

```text
Department: IT
Total Students: 4
Average Percentage: 84.75%
Highest Percentage: 96.33%
Lowest Percentage: 75.00%

Department: CSE
Total Students: 3
Average Percentage: 80.56%
Highest Percentage: 91.00%
Lowest Percentage: 60.00%

Department: ECE
Total Students: 3
Average Percentage: 75.33%
Highest Percentage: 92.00%
Lowest Percentage: 65.00%
```

#### Module 9 – Asynchronous Report Using CompletableFuture

- Used `CompletableFuture.runAsync()`.
- Generated the department performance report asynchronously.
- Used `join()` to wait for completion.
- Displayed the thread executing the report.

Sample output:

```text
===== ASYNCHRONOUS REPORT =====

Report running on thread: ForkJoinPool.commonPool-worker-1

Asynchronous report completed!
```

*Note: The thread name and output ordering may vary.*

#### Module 10 – Immutable Collections

- Used `List.of()` to create an immutable student list.
- Used `List.copyOf()` to create an immutable copy of high-performing students.
- Prevented accidental structural modifications to collections.

### 6. Compilation and Execution

Open the VS Code terminal inside the `Task1` folder.

Compile the Java files:

```powershell
javac -d out src/*.java
```

Run the application:

```powershell
java -cp out com.assessment.StudentAnalytics
```

### 7. Java Concepts Covered

| Concept | Usage |
|---|---|
| Classes and Objects | Student records |
| Encapsulation | Private fields and getters |
| List | Store student records |
| Predicate | Filter high performers |
| Lambda Expressions | Filtering and report processing |
| Method References | Display and getter methods |
| Stream API | Process student records |
| mapToDouble() | Extract percentages |
| average() | Calculate average |
| Comparator | Compare and sort marks |
| Optional | Handle missing student records |
| groupingBy() | Group by department |
| summarizingDouble() | Generate statistics |
| CompletableFuture | Asynchronous report |
| Immutable Collections | List.of() and List.copyOf() |

### 8. Result

Successfully developed and executed the Student Performance Analytics and Management System using modern Java features.

The application supports student record management, filtering, sorting, searching, department-wise analysis, immutable collections and asynchronous report generation.