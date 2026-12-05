# Assignment 4 — Maven, IDE and Debugging

## 1. Assignment Objectives

- Understand the Maven build automation tool.
- Create a Maven project using the standard directory structure.
- Understand and configure `pom.xml`.
- Add and manage external dependencies.
- Execute Maven build lifecycle commands.
- Use IDE debugging features to identify logical errors.
- Analyse Java stack traces and handle runtime exceptions.
- Explore AI-assisted debugging concepts.

## 2. Technologies Used

- Java 21
- Apache Maven
- VS Code / Antigravity IDE
- JUnit 4.13.2
- Gson 2.13.2
- Windows PowerShell

## 3. Project Structure

```text
Assignment4/
│
├── pom.xml
├── README.md
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── assignment/
│   │               ├── App.java
│   │               ├── Student.java
│   │               └── DebugExample.java
│   │
│   └── test/
│       └── java/
│
└── target/
```

## 4. Maven Project Creation

Created a Maven project with the following details:

- Group ID: `com.assignment`
- Artifact ID: `Assignment4`
- Version: `1.0-SNAPSHOT`

Maven follows a standard project structure:

- `src/main/java` – Application source code.
- `src/test/java` – Test source code.
- `pom.xml` – Project configuration and dependencies.
- `target` – Generated compiled files and build outputs.

## 5. Dependency Management

Configured external dependencies in `pom.xml`.

### Gson

Dependency: `com.google.code.gson:gson:2.13.2`

Purpose:
- Used for working with JSON data.
- Converts Java objects into JSON.
- Converts JSON data into Java objects.

### JUnit

Dependency: `junit:junit:4.13.2`

Purpose:
- Supports unit testing.
- Helps verify application functionality.
- Identifies errors during testing.

Updated the generated JUnit version from 3.8.1 to 4.13.2 to resolve the Maven Surefire compatibility issue.

## 6. Maven Commands Executed

All commands were executed from the Assignment4 project directory.

| Command | Purpose |
|---|---|
| `mvn clean` | Removes previous build files |
| `mvn compile` | Compiles Java source files |
| `mvn test` | Executes unit tests |
| `mvn clean test` | Cleans and runs tests |
| `mvn package` | Packages the application into a JAR |

The Maven build and test operations completed successfully.

## 7. Java Application and Logical Debugging

Created `App.java` to calculate the total and average marks.

### Initial code

```java
int[] marks = {80, 70, 90};
int total = 0;

for (int mark : marks) {
    total = total + mark;
}

int average = total / 2;
```

### Problem identified

The total marks were divided by 2 instead of the actual number of marks.

### Corrected code

```java
int average = total / marks.length;
```

### Output

```text
Total Marks: 240
Average Marks: 80
```

This demonstrated how a logical error can produce an incorrect result without causing a compilation error.

## 8. Student Class Implementation

Created `Student.java` with:

- Student ID
- Student name
- Three subject marks
- Constructor
- `calculateAverage()` method
- `getName()` method

Average calculation:

```java
public double calculateAverage() {
    return (mark1 + mark2 + mark3) / 3;
}
```

This demonstrated basic object-oriented programming and method implementation.

## 9. Stack Trace Analysis and Exception Handling

Created `DebugExample.java` to demonstrate a runtime exception.

### Initial problem

```java
int totalMarks = 100;
int numberOfStudents = 0;

int average = totalMarks / numberOfStudents;
```

This caused an `ArithmeticException` because division by zero is invalid for integer arithmetic in Java.

### Exception handling solution

Added an `if-else` condition:

```java
if (numberOfStudents > 0) {
    int average = totalMarks / numberOfStudents;
    System.out.println("Average: " + average);
} else {
    System.out.println("Cannot calculate average: No students found.");
}
```

### Output when there are no students

```text
Cannot calculate average: No students found.
```

### Output when there are five students

```text
Average: 20
```

### Stack trace concepts

- Exception type: `ArithmeticException`
- Cause: Division by zero.
- Source file: `DebugExample.java`
- Method: `main()`

This exercise demonstrated how to identify the exception type, source location and cause from a Java stack trace.

## 10. IDE Debugging

Used the IDE debugging functionality to investigate the logical error in `App.java`.

Debugging concepts covered:

- Breakpoints – Pause execution at a selected line.
- Step Over (F10) – Execute the current line and move to the next line.
- Variables panel – Inspect current variable values.
- Debug Console – Inspect debugging output.

The debugging exercise focused on inspecting the total and average calculations.

## 11. AI-Assisted Debugging

Explored how AI coding assistants can support debugging.

AI assistance can help with:

- Understanding compiler errors.
- Analysing Java exceptions.
- Identifying possible logical errors.
- Suggesting corrected code.
- Explaining unfamiliar code.

AI-generated suggestions should always be reviewed and tested before implementation.

## 12. Key Learnings

- Understood Maven project structure and build automation.
- Learned how to configure dependencies using `pom.xml`.
- Practised Maven lifecycle commands.
- Understood compilation and testing.
- Identified and corrected logical errors.
- Learned to interpret Java stack traces.
- Applied conditional checks to prevent division-by-zero errors.
- Explored IDE debugging and AI-assisted debugging.

## 13. Conclusion

Successfully practised Maven project management, dependency configuration, Java debugging, stack trace analysis and exception handling as part of Assignment 4.
