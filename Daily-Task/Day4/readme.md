# Day 04 – OOP Concepts & IDE Debugging

## 1. Concepts Learned

### Object-Oriented Programming (OOP)

| Concept | Description |
|---|---|
| Class | Blueprint used to create objects. |
| Fields | Variables that represent object data. |
| Methods | Define the behaviour of an object. |
| Constructor | Initializes an object when it is created. |
| `this` | Refers to the current object. |
| `super` | Refers to the parent class. |
| Encapsulation | Protects data using private fields and controlled access. |
| Constructor Overloading | Multiple constructors with different parameter lists. |
| Constructor Chaining | Calling another constructor using `this()`. |
| Static Members | Shared by all objects of a class. |
| Instance Members | Belong to individual objects. |

### Access Modifiers

| Modifier | Accessibility |
|---|---|
| `private` | Same class only |
| default | Same package |
| `protected` | Same package and subclasses |
| `public` | Accessible everywhere |

### Packages
- Organize related Java classes.
- Avoid naming conflicts.
- Improve code maintainability.

### IDE Debugging

| Feature | Description |
|---|---|
| Breakpoint | Pauses execution at a selected line. |
| Conditional Breakpoint | Pauses when a condition is satisfied. |
| Logpoint | Prints information without pausing execution. |
| Step Into | Enters a method call. |
| Step Over | Executes a line without entering the method. |
| Step Out | Exits the current method. |
| Watch | Monitors variable values. |
| Call Stack | Shows the sequence of method calls. |
| Hot Code Replace | Applies supported code changes during debugging. |

## 2. Hands-on Implementation – BankAccount

Developed a BankAccount application to apply Java OOP concepts.

### Project Structure

```text
BankAccount/
└── src/
    ├── model/
    │   └── BankAccount.java
    ├── service/
    │   └── BankService.java
    └── app/
        └── Main.java
```

### Features Implemented

- Created a `BankAccount` class with private fields.
- Used encapsulation to protect account details.
- Implemented a static counter to track created accounts.
- Created three overloaded constructors with constructor chaining using `this()`.
- Implemented deposit and withdrawal operations.
- Added validation to prevent invalid transactions.
- Overrode `equals()` and `hashCode()` for account comparison.
- Separated model, service, and application logic using packages.

## 3. Debugging Practice

Practiced debugging a deliberately introduced bug in the `withdraw()` method.

- Set a conditional breakpoint to identify the problematic execution.
- Used Watch to monitor balance and withdrawal amount.
- Inspected the Call Stack to understand method execution.
- Corrected the bug using Hot Code Replace.
- Verified the corrected program behaviour.

## 4. Key Learnings

- Understood how OOP concepts are applied in real applications.
- Learned constructor overloading and chaining.
- Understood the difference between static and instance members.
- Practiced access control and package organization.
- Learned the importance of overriding `equals()` and `hashCode()` together.
- Gained practical experience in identifying and fixing bugs using an IDE debugger.

## 5. Deliverables

- BankAccount application source code.
- Model, Service, and App packages.
- Constructor chaining and transaction validation.
- `equals()` and `hashCode()` implementation.
- Debugging screenshots (conditional breakpoint, watch, and bug fix).

