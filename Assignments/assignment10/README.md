# Assignment 10 – SOLID and Design Patterns

## 1. Assignment Objective
Practice the **Single Responsibility Principle (SRP)**, the **Strategy pattern**, **constructor injection** (with **Dependency Inversion**), and recognize when to use—and avoid—common design patterns using simple, beginner-friendly Java.

## 2. What Is SRP?
The **Single Responsibility Principle** states that a class should have **only one responsibility** (one reason to change).

## 3. Original SRP Violation
`StudentService.ViolatingStudentService` inside [StudentService.java](src/main/java/com/example/assignment10/StudentService.java) does **three** unrelated jobs inside one method:
1. Validates `name` and `email`.
2. Saves the student to an in-memory `List`.
3. Prints a simulated welcome email.

If validation rules or email wording change, we have to edit the same class that handles storage, increasing the risk of breaking unrelated code.

## 4. Refactored Implementation
Each responsibility is separated into its own small class:
- `StudentValidator` — checks that `name` is not blank and `email` contains `@`.
- `StudentRepository` — stores student records in an in-memory list.
- `EmailService` — simulates sending a welcome email.
- `StudentService` — coordinates those three classes cleanly via constructor injection.

## 5. What Is the Strategy Pattern?
The **Strategy pattern** puts interchangeable algorithms behind a common interface (`DiscountStrategy`) so the caller can switch behavior without modifying its own logic.

## 6. How Interchangeable Algorithms Work
Both `PercentageDiscount` and `FixedDiscount` implement `DiscountStrategy.calculateDiscount(double amount)`. `DiscountService` calls only the interface method—so swapping strategies requires zero changes to `DiscountService`.

## 7. What Is Constructor Injection?
Instead of creating a dependency inside a class (`new PercentageDiscount(10)`), the dependency is **passed in through the constructor**:
```java
DiscountService service = new DiscountService(new PercentageDiscount(10));
```

## 8. How Dependency Inversion Is Demonstrated
`DiscountService` (high-level class) depends on the **abstraction** (`DiscountStrategy`), not on `PercentageDiscount` or `FixedDiscount` (low-level concrete classes). A different implementation can be supplied at runtime without touching `DiscountService`.

## 9. Common Design Patterns Overview
See [DESIGN_PATTERNS.md](DESIGN_PATTERNS.md) for full explanations of:
- **Factory Pattern** — creating notification services by type.
- **Adapter Pattern** — wrapping an incompatible third-party payment gateway.
- **Repository Pattern** — separating data access from business logic.
- **Builder Pattern** — constructing objects with many optional fields.

## 10. Why Unnecessary Patterns Should Be Avoided
Patterns add extra classes and indirection. Only introduce a pattern when a real problem (like multiple changing algorithms or an incompatible third-party API) requires it—otherwise, simple straightforward code is easier to read and maintain. See [DESIGN_PATTERNS.md](DESIGN_PATTERNS.md) for an example.

## 11. How to Compile and Run
Requires **Java 21** (no Maven or database needed).

```powershell
cd D:\hcl-training\Assignments\assignment10
javac -d out src\main\java\com\example\assignment10\*.java
java -cp out com.example.assignment10.Main
```

