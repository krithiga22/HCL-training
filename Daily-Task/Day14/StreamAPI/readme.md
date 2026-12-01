# Part 1 – Java Stream API

## Overview
Learned Java Stream API to process and analyze collection data using functional-style programming. Practiced filtering, transforming, sorting, grouping, aggregating, and collecting data using Stream operations.

## 1. Introduction to Stream API

A Stream is used to process data from collections in a declarative and functional way.

### Traditional Approach vs Stream API

Traditional approach:
```java
List<Integer> result = new ArrayList<>();

for (int n : numbers) {
    if (n > 20) {
        result.add(n);
    }
}
```

Stream approach:
```java
List<Integer> result = numbers.stream()
        .filter(n -> n > 20)
        .toList();
```

### Stream vs Collection

| Collection | Stream |
|---|---|
| Stores data | Processes data |
| Can be reused | Single-use |
| Supports direct iteration | Supports pipeline operations |
| Stores elements | Does not store processed results |

---

## 2. Stream Creation

Different ways to create streams:

### From a Collection
```java
List<String> names = List.of("Arun", "Bala", "Kumar");
names.stream().forEach(System.out::println);
```

### Using Stream.of()
```java
Stream<Integer> numbers = Stream.of(10, 20, 30);
```

### Using Arrays
```java
int[] arr = {10, 20, 30};
Arrays.stream(arr).forEach(System.out::println);
```

### Empty Stream
```java
Stream<String> stream = Stream.empty();
```

### Generate Stream
```java
Stream.generate(() -> "Hello")
      .limit(3)
      .forEach(System.out::println);
```

---

## 3. Intermediate Operations

Intermediate operations transform or filter stream elements and return another Stream.

| Operation | Purpose |
|---|---|
| `filter()` | Select elements based on a condition |
| `map()` | Transform each element |
| `flatMap()` | Transform and flatten nested collections |
| `sorted()` | Sort elements |
| `distinct()` | Remove duplicates |
| `limit()` | Restrict the number of elements |
| `skip()` | Skip the first N elements |

### filter()
Select elements satisfying a condition.
```java
numbers.stream()
       .filter(n -> n > 20)
       .toList();
```

### map()
Transform each element.
```java
numbers.stream()
       .map(n -> n * 2)
       .toList();
```

### flatMap()
Flatten nested collections into a single stream.
```java
List<List<String>> subjects = List.of(
    List.of("Java", "Python"),
    List.of("SQL", "React")
);

List<String> result = subjects.stream()
        .flatMap(list -> list.stream())
        .toList();
```

### sorted()
```java
numbers.stream()
       .sorted()
       .toList();
```

Descending order:
```java
numbers.stream()
       .sorted(Comparator.reverseOrder())
       .toList();
```

### distinct()
```java
numbers.stream()
       .distinct()
       .toList();
```

### limit() and skip()
```java
numbers.stream().limit(3).toList();
numbers.stream().skip(3).toList();
```

---

## 4. Terminal Operations

Terminal operations produce a final result or perform an action. They trigger stream execution.

| Operation | Purpose |
|---|---|
| `collect()` | Collect elements into a collection or result |
| `toList()` | Collect elements into an unmodifiable List |
| `forEach()` | Perform an action on each element |
| `reduce()` | Combine elements into a single result |
| `count()` | Count elements |
| `anyMatch()` | Check whether at least one element matches |
| `allMatch()` | Check whether all elements match |
| `noneMatch()` | Check whether no elements match |

### count()
```java
long count = numbers.stream()
        .filter(n -> n > 20)
        .count();
```

### anyMatch()
```java
boolean result = numbers.stream()
        .anyMatch(n -> n > 50);
```

### reduce()
Combines elements into a single value.

```java
int sum = numbers.stream()
        .reduce(0, (a, b) -> a + b);
```

- `0` – Initial value.
- `a` – Accumulated result.
- `b` – Current element.

### collect()
```java
List<Integer> result = numbers.stream()
        .filter(n -> n > 20)
        .collect(Collectors.toList());
```

---

## 5. Collectors API

Collectors are used to perform advanced aggregation and collection operations.

| Collector | Purpose |
|---|---|
| `groupingBy()` | Group elements based on a property |
| `partitioningBy()` | Divide elements into true and false groups |
| `toMap()` | Convert stream elements into a Map |
| `joining()` | Join strings into one string |
| `summingDouble()` | Calculate the sum of double values |
| `averagingDouble()` | Calculate the average |
| `summarizingDouble()` | Calculate count, sum, average, min and max |
| `counting()` | Count grouped elements |

### groupingBy()
Group employees by department.
```java
Map<String, List<Employee>> result =
    employees.stream()
        .collect(Collectors.groupingBy(
            Employee::getDepartment
        ));
```

### Grouping with summingDouble()
Calculate total salary by department.
```java
Map<String, Double> result =
    employees.stream()
        .collect(Collectors.groupingBy(
            Employee::getDepartment,
            Collectors.summingDouble(Employee::getSalary)
        ));
```

### partitioningBy()
Divide employees based on salary.
```java
Map<Boolean, List<Employee>> result =
    employees.stream()
        .collect(Collectors.partitioningBy(
            e -> e.getSalary() > 40000
        ));
```

### toMap()
Convert employee data into a Map.
```java
Map<Integer, String> result =
    employees.stream()
        .collect(Collectors.toMap(
            e -> e.id,
            Employee::getName
        ));
```

Duplicate keys require a merge function to avoid an exception.

### joining()
Combine employee names into a comma-separated string.
```java
String result = employees.stream()
        .map(Employee::getName)
        .collect(Collectors.joining(", "));
```

### summarizingDouble()
Calculate multiple statistics.
```java
DoubleSummaryStatistics stats =
    employees.stream()
        .collect(Collectors.summarizingDouble(
            Employee::getSalary
        ));

stats.getCount();
stats.getSum();
stats.getAverage();
stats.getMin();
stats.getMax();
```

---

## 6. Lazy Evaluation

Intermediate operations are lazy. They do not execute immediately.

Execution happens only when a terminal operation is called.

Example:
```java
Stream<Integer> result = numbers.stream()
        .filter(n -> n > 20);

System.out.println("Before terminal operation");

result.toList();
```

**Execution flow:**

1. Create a Stream.
2. Define intermediate operations.
3. Call a terminal operation.
4. Stream pipeline executes.

**Important:** A Stream cannot be reused after a terminal operation.

---

## 7. Parallel Streams

Parallel streams divide processing into multiple tasks and execute them using multiple threads.

### Sequential Stream
```java
numbers.stream()
       .forEach(System.out::println);
```

### Parallel Stream
```java
numbers.parallelStream()
       .forEach(System.out::println);
```

### When Parallel Streams Help
- Large datasets.
- CPU-intensive independent operations.
- Operations that can be divided efficiently.
- Workloads where parallel execution overhead is justified.

### When Parallel Streams Hurt
- Small datasets.
- I/O-intensive operations.
- Shared mutable state.
- Thread contention.
- Operations where maintaining encounter order is important.

**Important:** Parallel streams are not always faster. Performance depends on dataset size, CPU cores, operation cost, and overhead. Benchmark using JMH for reliable comparisons.

---

## 8. Mini Project – Sales Analytics

### Objective
Analyze sales order data using Stream API and Collectors.

### Technologies
- Java 21
- Stream API
- Collectors API
- Collections Framework

### Order Data Structure
```java
class Order {
    int orderId;
    String customer;
    String category;
    String product;
    String status;
    double amount;
}
```

### Requirements Implemented

**1. Revenue by Category**

Used `groupingBy()` and `summingDouble()` to calculate total revenue for each product category.

```java
Map<String, Double> revenueByCategory =
    orders.stream()
        .filter(o -> !o.getStatus().equals("CANCELLED"))
        .collect(Collectors.groupingBy(
            Order::getCategory,
            Collectors.summingDouble(Order::getAmount)
        ));
```

**2. Top 3 Customers**

Used `groupingBy()`, `summingDouble()`, `sorted()` and `limit()` to identify customers with the highest total order value.

**3. Orders by Status**

Used `groupingBy()` to group orders into DELIVERED, PENDING and CANCELLED categories.

**4. Order Partitioning**

Used `partitioningBy()` to separate delivered orders from other orders.

**5. Average Basket Size**

Used `mapToDouble()` and `average()` to calculate average order value.

**6. Product List**

Used `map()`, `distinct()` and `Collectors.joining()` to generate a comma-separated product list.

**7. Dataset Generation**

Generated 1,000 sample orders using Java Random to test analytics operations on a larger dataset.

### Concepts Applied

- Stream creation
- Filtering and transformation
- Sorting and limiting
- Grouping and partitioning
- Aggregation and statistics
- String joining
- Sequential and parallel processing

---

## 9. Important Differences – Quick Revision

| Comparison | Difference |
|---|---|
| filter vs map | Select elements vs transform elements |
| map vs flatMap | Transform vs transform and flatten |
| Intermediate vs Terminal | Returns Stream vs produces final result |
| groupingBy vs partitioningBy | Multiple groups vs two Boolean groups |
| reduce vs collect | Combine into one result vs accumulate into a container/result |
| stream vs parallelStream | Sequential vs parallel processing |

---

## 10. Key Takeaways

1. Stream API simplifies collection data processing.
2. Intermediate operations are lazy.
3. Terminal operations trigger execution.
4. Streams are single-use.
5. `filter()` selects data and `map()` transforms data.
6. `flatMap()` is useful for nested collections.
7. Collectors support grouping, partitioning and aggregation.
8. Parallel streams can improve CPU-bound processing but are not always faster.
9. Stream API is useful for real-world backend applications, analytics and data processing.

---

**Learning Status:** Part 1 – Java Stream API  
**Next Topic:** Part 2 – Optional Class and Null Handling
