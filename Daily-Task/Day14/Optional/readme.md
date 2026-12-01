
# Java Optional API – Hands-on

## Overview
Practiced Java 21 Optional API to handle null values safely and avoid NullPointerException.

## Concepts Covered

### 1. Creating Optional Objects
- Optional.of() – Creates Optional with a non-null value.
- Optional.ofNullable() – Handles nullable values.
- Optional.empty() – Creates an empty Optional.

### 2. Checking Optional Values
- isPresent() – Checks whether a value exists.
- ifPresent() – Executes an action if a value is present.

### 3. Transforming Values
- map() – Transforms the value inside Optional.
- flatMap() – Transforms values without creating nested Optional.

### 4. Handling Missing Values
- orElse() – Returns a default value.
- orElseGet() – Creates a default value only when needed.
- orElseThrow() – Throws an exception when the value is absent.

### 5. Custom Exception
- Created StudentNotFoundException.
- Used orElseThrow() to handle missing student records.

### 6. Best Practices
- Use Optional mainly as a method return type.
- Avoid Optional for class fields and method parameters.
- Avoid calling get() without checking whether a value exists.
- Prefer meaningful exception messages.

## Project Structure

Optional/
├── bin/
└── src/
    ├── Main.java
    ├── Student.java
    ├── StudentService.java
    └── StudentNotFoundException.java

## Execution Commands

Compile:
javac -d bin src\*.java

Run:
java -cp bin Main

## Practical Implementation

Developed a Student Lookup Service that:
- Searches students by ID.
- Searches students by email.
- Handles missing student records using Optional.
- Retrieves student names and emails using map().
- Uses flatMap() for Optional chaining.
- Provides default values using orElse() and orElseGet().
- Handles missing records using a custom exception.

## Key Learning Outcome

Learned how to use Java Optional to write cleaner,
safer and more readable code while handling
potentially missing values in backend services.
