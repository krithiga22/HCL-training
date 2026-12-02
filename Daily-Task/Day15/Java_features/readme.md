# Java 9–21 Key Features – Hands-on Practice

## Overview

This project demonstrates important modern Java features introduced between Java 9 and Java 21 through practical coding examples.

**Java Version:** Java 21 LTS

**Topics Covered:**

1. `var` – Local variable type inference
2. Switch expressions – Returning values from switch
3. Text blocks – Multiline strings
4. Records – Compact immutable data carriers
5. Compact constructors – Record validation
6. Pattern matching for `instanceof`
7. Sealed interfaces and classes
8. Pattern matching for switch
9. Guard conditions using `when`
10. Record patterns – Extracting record components
11. Immutable collections using `List.copyOf()`
12. Virtual threads – Lightweight concurrency

## Project Structure

```text
Java21Features/
│
├── src/
│   ├── Main.java
│   ├── Employee.java
│   ├── Student.java
│   ├── Payment.java
│   └── Team.java
│
├── out/
└── README.md
```

## Hands-on Implementations

### 1. Employee Record
- Converted Employee POJO into a record.
- Used compact constructor for validation.
- Implemented annual salary calculation.
- Tested generated `equals()` and `toString()` methods.

### 2. Student Record
- Created a Student record.
- Validated ID, name, age and CGPA.
- Implemented grade classification using switch expressions.

### 3. Sealed Payment Hierarchy
- Created a sealed Payment interface.
- Restricted implementations to Card, Upi and Cash.
- Calculated transaction fees using pattern matching switch.
- Used `when` guards for conditional payment fees.

### 4. Text Blocks
- Created multiline SQL queries.
- Used `.formatted()` to insert dynamic department values.

### 5. Pattern Matching
- Used pattern matching with `instanceof`.
- Extracted String values without explicit casting.
- Used record patterns to extract Student components.

### 6. Immutable Collections
- Used `List.copyOf()` to create an unmodifiable defensive copy.
- Implemented an immutable Team record.

### 7. Virtual Threads
- Created multiple virtual threads.
- Executed concurrent tasks.
- Used `Executors.newVirtualThreadPerTaskExecutor()`.
- Practised blocking operations using `Thread.sleep()`.

## How to Compile and Run

### Prerequisites

- JDK 21 installed
- Java configured in PATH
- VS Code or any Java IDE

Verify Java:

```bash
java -version
javac -version
```

### Compile

Open the terminal inside the project folder.

```bash
mkdir out
javac -d out src/*.java
```

### Run

```bash
java -cp out Main
```

## Expected Learning Outcomes

After completing this project, you should be able to:

- Write cleaner Java code using modern language features.
- Create records instead of repetitive POJOs.
- Validate data using compact constructors.
- Design controlled inheritance using sealed interfaces.
- Use switch expressions and pattern matching.
- Extract record components using record patterns.
- Write readable multiline strings.
- Understand virtual threads and concurrent execution.

## Important Notes

- Records became permanent in Java 16.
- Sealed classes became permanent in Java 17.
- Pattern matching for switch and record patterns became permanent in Java 21.
- Virtual threads became permanent in Java 21.
- `var` was introduced in Java 10.
- Text blocks became permanent in Java 15.

**Project Status:** Hands-on implementation and practice.