# SOLID Principles — Learnings

## Comparison Table

| Letter | Full Form | Simple Meaning | Violation Example | Refactored Solution |
|---|---|---|---|---|
| **S** | Single Responsibility Principle | One class should have **one job** (one reason to change). | `EmployeeBad` calculates salary, saves to DB, and formats reports. | Split into `Employee`, `SalaryCalculator`, `EmployeeRepository`, and `EmployeeReportGenerator`. |
| **O** | Open/Closed Principle | **Open** for extension, **closed** for modification. | `DiscountBad` edits an `if-else` chain for every new discount. | Use `DiscountPolicy` interface; add new classes (`VipDiscount`, etc.) without editing `DiscountCalculator`. |
| **L** | Liskov Substitution Principle | A child class must safely **replace** its parent class without breaking behavior. | `Square extends Rectangle` overrides setters so `width=5, height=10` gives area `100`. | Both `Rectangle` and `Square` implement a shared `Shape` interface with `area()`. |
| **I** | Interface Segregation Principle | Don't force classes to implement methods they **don't need**. | `Worker` forces `Robot` to throw errors on `eat()` and `sleep()`. | Split into `Workable`, `Eatable`, and `Sleepable`. |
| **D** | Dependency Inversion Principle | Depend on **abstractions**, not concrete classes. | `OrderService` creates `new EmailSender()` directly. | Inject `NotificationSender` interface via constructor (`EmailSender` / `SmsSender`). |

---

## Detailed Notes

### 1. Single Responsibility Principle (SRP)
- **What was wrong:** Changing report formatting forced editing the same class that calculated salary and saved to the DB.
- **How refactoring solved it:** Each concern lives in its own small class.
- **Benefit:** Easier to read, test, and update without breaking unrelated logic.
- **Real-world example:** Spring Boot's layered architecture — `Controller`, `Service`, and `Repository` each have one job.

### 2. Open/Closed Principle (OCP)
- **What was wrong:** Adding a new discount meant opening and changing `calculateDiscount(...)`.
- **How refactoring solved it:** New discounts implement `DiscountPolicy` — existing `DiscountCalculator` never changes.
- **Benefit:** Lower risk of breaking tested code when adding features.
- **Real-world example:** Adding a new payment method (`NetBanking`) by implementing a `PaymentStrategy` interface.

### 3. Liskov Substitution Principle (LSP)
- **What was wrong:** Replacing a `Rectangle` reference with a `Square` changed the meaning of `setWidth` and `setHeight`.
- **How refactoring solved it:** Both share `Shape` (only `area()`) instead of forcing broken inheritance.
- **Benefit:** Polymorphism works reliably without surprises.
- **Real-world example:** A `ReadOnlyList` shouldn't inherit a mutable `List` contract that throws on `add()`.

### 4. Interface Segregation Principle (ISP)
- **What was wrong:** `Robot` implemented `eat()` and `sleep()` only to throw `UnsupportedOperationException`.
- **How refactoring solved it:** Smaller interfaces (`Workable`, `Eatable`, `Sleepable`) let each class implement only what applies.
- **Benefit:** Cleaner implementations with no dummy or failing methods.
- **Real-world example:** Separating `Readable` and `Writable` streams instead of one giant I/O interface.

### 5. Dependency Inversion Principle (DIP)
- **What was wrong:** `OrderService` was locked to `EmailSender` — impossible to swap to SMS or mock in tests cleanly.
- **How refactoring solved it:** `OrderService` takes `NotificationSender` in its constructor.
- **Benefit:** Loose coupling and effortless Mockito unit testing.
- **Real-world example:** Spring Boot constructor injection of service/repository interfaces.
