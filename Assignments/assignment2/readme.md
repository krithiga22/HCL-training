# Assignment 2 – Modern Java (8–21)

## 1. Objective
1. Build a Stream pipeline to calculate the number of passed students, highest mark, and average mark.
2. Use Optional to safely handle a student search that may return no result.
3. Create a text-block based report and use a switch expression to map marks to grades.


## 2. Output

PS D:\hcl-training\Assignments\assignment2> javac -d out src/*.java
PS D:\hcl-training\Assignments\assignment2> java -cp out Main      
====================================
      STUDENT PERFORMANCE REPORT
====================================

Total Students       : 10
Passed Students      : 10
Highest Marks        : 98.00
Average Marks        : 80.00

Student Search:
Found: Krithi (Marks: 98.0)
Student with ID 999 not found.

====================================

STUDENT GRADE DETAILS
------------------------------------
ID: 101, Name: Arun, Marks: 75.0, Grade: C
ID: 102, Name: Baskar, Marks: 95.0, Grade: A
ID: 103, Name: Charan, Marks: 68.0, Grade: D
ID: 104, Name: Divya, Marks: 80.0, Grade: B
ID: 105, Name: Ezhil, Marks: 65.0, Grade: D
ID: 106, Name: Jothi, Marks: 90.0, Grade: A
ID: 107, Name: Hari, Marks: 95.0, Grade: A
ID: 108, Name: Indhu, Marks: 79.0, Grade: C
ID: 109, Name: Krithi, Marks: 98.0, Grade: A
ID: 110, Name: Lala, Marks: 55.0, Grade: E
PS D:\hcl-training\Assignments\assignment2> 


## Explanation of Functional Interfaces and Stream Operations

### 1. Functional Interfaces Used

Functional Interfaces are interfaces containing exactly one abstract method. Java provides predefined functional interfaces in the `java.util.function` package. Lambda expressions and method references provide their implementations.

**A. Predicate<T>**

- Used for condition checking.
- Abstract method: `test()`.
- Returns a boolean value.

Example:

```java
.filter(s -> s.getMarks() >= 50)
```

The filter operation accepts a Predicate to check whether a student's marks are 50 or above.

**B. ToDoubleFunction<T>**

- Converts an input object into a double value.
- Abstract method: `applyAsDouble()`.

Example:

```java
.mapToDouble(Student::getMarks)
```

The method reference extracts marks from each Student object and converts the stream into a DoubleStream.

**C. Consumer<T>**

- Accepts an input and performs an operation without returning a value.
- Abstract method: `accept()`.

Example:

```java
.forEach(s -> System.out.println(s.getName()))
```

The Consumer accepts each Student object and prints the student's details.

### 2. Stream Operations Used

Stream API processes collections without directly modifying the original collection.

| Operation | Purpose |
|---|---|
| `stream()` | Creates a stream from the student collection. |
| `filter()` | Selects students who scored 50 or above. |
| `count()` | Counts the number of passed students. |
| `mapToDouble()` | Extracts student marks as double values. |
| `max()` | Finds the highest mark. |
| `average()` | Calculates the average mark. |
| `forEach()` | Processes and displays each student's details. |

### 3. Optional

Optional is a container object that may or may not contain a value. It helps avoid directly handling null values.

Example:

```java
Optional<Student> result = students.stream()
    .filter(s -> s.getStudentId() == 109)
    .findFirst();
```

- `findFirst()` returns an Optional containing the first matching student, or an empty Optional if no match exists.
- `map()` transforms the student into a display message.
- `orElse()` provides a default message when no student is found.

This allows safe handling of both existing and missing student records.

### 4. Text Blocks

Text Blocks were introduced in Java 15 as a standard feature. They use triple double quotes (`"""`) to represent multiline strings.

Example:

```java
String report = """
    STUDENT PERFORMANCE REPORT
    Total Students: %d
    Passed Students: %d
    """.formatted(total, passed);
```

They make multiline reports easier to read and maintain. The `formatted()` method inserts values into the placeholders.

### 5. Switch Expressions

Switch Expressions were introduced as a standard feature in Java 14. They return a value directly using the arrow (`->`) syntax.

Example:

```java
return switch ((int) marks / 10) {
    case 10, 9 -> "A";
    case 8 -> "B";
    case 7 -> "C";
    case 6 -> "D";
    case 5 -> "E";
    default -> "F";
};
```

This maps student marks to grades without requiring traditional break statements.


### Conclusion

This assignment demonstrates modern Java features from Java 8–21. Stream API performs student statistics, Optional safely handles student searches, Text Blocks generate readable reports, and Switch Expressions simplify grade calculation. These features improve code readability, safety, and maintainability.