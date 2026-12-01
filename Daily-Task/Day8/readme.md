# Day 08 – Collections Framework (Part 2)

## 1. Concepts Learned

### Map Interface

A `Map` stores data as **key-value pairs**. Keys must be unique, but values can be duplicated.

| Implementation | Description |
|---|---|
| `HashMap` | Stores key-value pairs; no guaranteed order; average O(1) lookup |
| `LinkedHashMap` | Maintains insertion order |
| `TreeMap` | Stores keys in sorted order; O(log n) operations |

**Common Map methods:**
- `put(key, value)` – Add or update an entry.
- `get(key)` – Retrieve a value.
- `getOrDefault(key, defaultValue)` – Return a default if the key is missing.
- `containsKey(key)` – Check whether a key exists.
- `remove(key)` – Remove an entry.
- `keySet()` – Get all keys.
- `entrySet()` – Iterate through key-value pairs.
- `merge(key, value, function)` – Add or update a value using a merging function.

### Frequency Count Using `merge()`

```java
Map<String, Integer> frequency = new HashMap<>();

String[] names = {"Java", "Python", "Java", "C++", "Java"};

for (String name : names) {
    frequency.merge(name, 1, Integer::sum);
}
```

`merge()` adds `1` when the key is new and increments the existing count when the key is already present.

### Comparable vs Comparator

Both are used to define object-sorting rules.

| Comparable | Comparator |
|---|---|
| Defines natural/default ordering | Defines custom ordering |
| Implemented inside the class | Defined separately |
| Uses `compareTo()` | Uses `compare()` |
| Usually one natural ordering | Multiple sorting strategies possible |

**Comparable example:**

```java
class Employee implements Comparable<Employee> {
    int id;

    @Override
    public int compareTo(Employee other) {
        return Integer.compare(this.id, other.id);
    }
}
```

**Comparator example:**

```java
Comparator<Employee> bySalary =
    Comparator.comparingDouble(Employee::getSalary);
```

**Comparator chaining:**

```java
Comparator<Employee> salaryOrder =
    Comparator.comparingDouble(Employee::getSalary)
              .reversed()
              .thenComparing(Employee::getName);
```

- `comparing()` – Sort using a selected field.
- `reversed()` – Reverse the sorting order.
- `thenComparing()` – Apply another sorting condition when values are equal.

### HashMap and the `equals()` / `hashCode()` Contract

When using custom objects as `HashMap` keys:

- `equals()` checks whether two objects are logically equal.
- `hashCode()` helps determine the bucket where an object is stored.
- If two objects are equal according to `equals()`, they **must have the same hash code**.
- Unequal objects may still have the same hash code.

Always override both `equals()` and `hashCode()` together when using object-based keys.

## 2. Hands-on – Employee Directory

**File:** `EmployeeDirectory.java`

Implemented the following features:

1. **HashMap Lookup**
   - Store employees using employee ID as the key.
   - Retrieve employee details using their ID.

2. **Frequency Count**
   - Count repeated department names using `Map.merge()`.

3. **TreeMap Department Report**
   - Organize department information by sorted department names.

4. **Comparable – Sort by Employee ID**
   - Implement `Comparable<Employee>`.
   - Define employee ID as the natural sorting order.

5. **Top-5 Salary Report**
   - Use `Comparator.comparingDouble()`.
   - Apply `reversed()` for highest salary first.
   - Use `thenComparing()` to resolve salary ties.

6. **Missing `hashCode()` Bug Demonstration**
   - Create custom employee key objects.
   - Override `equals()` but initially omit `hashCode()`.
   - Observe incorrect HashMap lookup behavior.
   - Fix the issue by overriding both methods consistently.

## 3. Key Takeaways

- `Map` stores data as key-value pairs.
- `HashMap`, `LinkedHashMap`, and `TreeMap` differ in ordering.
- `merge()` simplifies frequency counting.
- `Comparable` defines natural ordering; `Comparator` defines custom ordering.
- Comparator chaining supports multiple sorting conditions.
- Equal objects must have equal hash codes.
- Override `equals()` and `hashCode()` together for reliable HashMap key behavior.

## 4. Deliverables

- `EmployeeDirectory.java`
- HashMap employee lookup.
- Department frequency count using `merge()`.
- TreeMap department report.
- Employee sorting by ID and salary.
- Missing `hashCode()` bug demonstration and corrected implementation.
