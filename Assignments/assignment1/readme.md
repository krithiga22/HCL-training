# Assignment 1 – Student Filtering Using Functional Interfaces

## 1. Objective

1. Create a Student class or record with student ID, name, and marks. Store at least ten students in a collection.
2. Use Predicate to filter students who scored 50 or above. Use Function to convert each student into a display string and Consumer to print the result.

## 2. Technologies Used

- Java 8+
- ArrayList – To store student objects.
- Predicate – To filter students based on marks.
- Function – To convert student objects into display strings.
- Consumer – To print the results.
- Stream API – To process collection elements.

## 3. Project Structure

```text
assignment1/
│
├── src/
│   ├── Student.java
│   └── Main.java
│
└── out/
```

## 4. Concepts Implemented

| Concept | Usage |
|---|---|
| Student Class | Stores student ID, name, and marks. |
| ArrayList | Stores 10 student objects. |
| Predicate<Student> | Checks whether marks are greater than or equal to 50. |
| Function<Student, String> | Converts student details into a display string. |
| Consumer<String> | Prints the converted student details. |
| Stream API | Processes students using filter, map, and forEach. |
| Lambda Expressions | Provides implementations for functional interfaces. |

## 5. Program Execution

Compile the Java files:

```powershell
javac -d out src/*.java
```

Run the program:

```powershell
java -cp out Main
```

## 6. Sample Output

```text
Students who scored 50 or above:
ID: 102, Name: Baskar, Marks: 85.0
ID: 106, Name: Jothi, Marks: 70.0
ID: 107, Name: Hari, Marks: 65.0
ID: 109, Name: Krithi, Marks: 78.0
ID: 110, Name: lala, Marks: 55.0
```

---

# One-Page Explanation – Functional Interfaces and Stream Operations

## 1. Functional Interfaces

A Functional Interface is an interface that contains exactly one abstract method. Java provides predefined functional interfaces in the `java.util.function` package. They can be implemented using Lambda Expressions.

### A. Predicate<T>

- Used to check a condition.
- Accepts one input and returns a boolean value.
- Abstract method: `test()`.

Example:

```java
Predicate<Student> passed =
    s -> s.getMarks() >= 50;
```

Here, the Predicate checks whether a student's marks are 50 or above. It returns `true` if the condition is satisfied; otherwise, it returns `false`.

### B. Function<T, R>

- Used to transform one value into another.
- Accepts one input and returns a result.
- Abstract method: `apply()`.

Example:

```java
Function<Student, String> display =
    s -> "ID: " + s.getStudentId()
       + ", Name: " + s.getName()
       + ", Marks: " + s.getMarks();
```

Here, the Function converts a Student object into a String containing student details.

### C. Consumer<T>

- Used to perform an operation on an input.
- Accepts one input and does not return a value.
- Abstract method: `accept()`.

Example:

```java
Consumer<String> print =
    s -> System.out.println(s);
```

Here, the Consumer accepts the converted String and prints it.

## 2. Stream Operations

Stream API is used to process collections of data in a functional programming style without modifying the original collection.

### A. stream()

Creates a stream from the collection.

```java
students.stream()
```

### B. filter()

An intermediate operation that selects elements based on a condition. It uses Predicate.

```java
.filter(passed)
```

Only students who scored 50 or above are selected.

### C. map()

An intermediate operation that transforms each element into another value. It uses Function.

```java
.map(display)
```

Each Student object is converted into a display String.

### D. forEach()

A terminal operation that performs an action on each element. It uses Consumer.

```java
.forEach(print);
```

Each converted student detail is printed.

## 3. Execution Flow

```text
ArrayList<Student>
       |
       v
    stream()
       |
       v
 filter(passed)
       |
       v
   map(display)
       |
       v
   forEach(print)
       |
       v
  Display Results
```

## 4. Important Points

- Predicate is used for condition checking.
- Function is used for data transformation.
- Consumer is used for performing operations.
- `filter()` and `map()` are intermediate operations.
- `forEach()` is a terminal operation.
- Stream operations are lazy until a terminal operation is executed.
- The original ArrayList remains unchanged.

## Conclusion

This assignment demonstrates how Java Functional Interfaces and Stream API simplify collection processing. Predicate filters students, Function transforms student details, and Consumer prints the results using Lambda Expressions.