# Day 05 – Inheritance & Polymorphism + Git Branching & Merging

## 1. Concepts Learned

### Inheritance
Inheritance allows a child class to reuse and extend the properties and methods of a parent class.

- **Single Inheritance:** One child inherits from one parent.
- **Multilevel Inheritance:** A class inherits from a child class that already inherits from another class.
- **Hierarchical Inheritance:** Multiple child classes inherit from the same parent.

### Abstract Class vs Interface

| Abstract Class | Interface |
|---|---|
| Declared using `abstract` | Declared using `interface` |
| Can have abstract and concrete methods | Defines a contract; can also have default and static methods |
| Can have constructors and instance fields | Cannot have constructors; fields are implicitly public, static and final |
| A class can extend only one class | A class can implement multiple interfaces |

### Polymorphism
Polymorphism means one method name or reference can represent different behaviours.

- **Method Overloading:** Same method name with different parameter lists.
- **Method Overriding:** Child class provides its own implementation of a parent method.
- **Runtime Polymorphism:** Overridden method execution is determined by the actual object at runtime.
- **`@Override`:** Indicates that a method is intended to override a parent method.
- **`super`:** Accesses parent-class constructors or members.

### Git Branching & Merging

| Concept | Description |
|---|---|
| Branch | Independent line of development. |
| Merge | Combines changes from different branches. |
| Fast-Forward Merge | Moves the branch pointer forward when possible. |
| Three-Way Merge | Combines changes using a common ancestor. |
| Rebase | Replays commits on top of another branch. |
| Merge Conflict | Occurs when Git cannot automatically combine changes. |
| Conflict Resolution | Manually fixes conflicting changes and completes the merge or rebase. |

## 2. Hands-on Implementation – Payment System

Developed a payment application using inheritance, abstraction, interfaces, and polymorphism.

### Class Hierarchy

```text
                 Payment (Abstract)
                 /       |       \
                /        |        \
          CardPayment  UPIPayment  CashPayment

                 Refundable (Interface)
```

### Features Implemented

- Created an abstract `Payment` class.
- Implemented `CardPayment`, `UPIPayment`, and `CashPayment` subclasses.
- Used inheritance to reuse common payment properties and methods.
- Implemented the `Refundable` interface for refundable payment types.
- Used method overriding to provide payment-specific implementations.
- Used `@Override` to validate overridden methods.
- Used `super` to access parent-class functionality.
- Implemented overloaded `pay()` methods with different parameter lists.
- Demonstrated runtime polymorphism using parent-class references.

## 3. Git Hands-on – Branching & Conflict Resolution

Practiced collaborative Git workflows with another student.

### Activities Performed

1. Created separate branches for two developers.
2. Both developers modified the same file independently.
3. Committed changes on their respective branches.
4. Merged the branches and intentionally created a merge conflict.
5. Identified Git conflict markers and resolved conflicting code manually.
6. Tested the corrected code.
7. Completed the merge.
8. Created a second branch and practiced rebasing it onto `main`.

### Important Git Commands

```bash
# Create and switch to a branch
git switch -c feature/payment

# Stage and commit changes
git add .
git commit -m "Add payment implementation"

# Switch to main
git switch main

# Merge a branch
git merge feature/payment

# Rebase another branch
git switch feature/refund
git rebase main

# Push changes
git push origin main
```

## 4. Key Learnings

- Understood inheritance hierarchies and code reusability.
- Learned the differences between abstract classes and interfaces.
- Understood method overloading, overriding, and runtime polymorphism.
- Practiced designing applications using abstract classes and interfaces.
- Learned how multiple developers collaborate using Git branches.
- Understood fast-forward and three-way merges.
- Practiced resolving merge conflicts and rebasing branches.

## 5. Deliverables

- Payment System Java source code.
- UML class diagram / hierarchy sketch.
- Abstract `Payment` class and payment subclasses.
- `Refundable` interface implementation.
- Git branches with meaningful commits.
- Pull Request (PR) showing resolved merge conflict.
- Evidence of successful rebase.

## Git Commit

```bash
git add .
git commit -m "day-5: inheritance-polymorphism"
git push
```

