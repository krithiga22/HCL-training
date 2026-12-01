# Day 06 – Exception Handling & AI-Assisted Debugging

## 1. Concepts Learned

### Java Exception Handling

Exception handling is a mechanism used to handle runtime errors and maintain the normal flow of an application.

| Concept | Description |
|---|---|
| `try` | Contains code that may cause an exception. |
| `catch` | Handles an exception thrown inside the try block. |
| `finally` | Executes after try/catch for cleanup or final operations. |
| `throw` | Explicitly throws an exception. |
| `throws` | Declares exceptions that a method may pass to its caller. |
| Checked Exception | Must be caught or declared using `throws`. |
| Unchecked Exception | Runtime exception that does not require mandatory handling. |
| Custom Exception | User-defined exception created for application-specific errors. |
| Multi-catch | Handles multiple exception types in one catch block. |
| Exception Chaining | Preserves the original exception as the cause of another exception. |

### Checked vs Unchecked Exceptions

- **Checked:** Verified at compile time. Example: `IOException`.
- **Unchecked:** Occurs at runtime. Example: `NullPointerException`, `IllegalArgumentException`.

### Important Concepts

- **Exception Chaining:** Uses the original exception as the cause when throwing another exception.
- **Finally Semantics:** The `finally` block normally executes whether an exception occurs or not, unless execution is terminated abnormally.
- **Stack Trace:** Shows the exception type, message, and method-call sequence that led to the error.

## 2. Hands-on Implementation – Order Processor

Developed an Order Processing application to practice exception handling and business-rule validation.

### Features Implemented

- Created an `OrderProcessor` to manage order processing.
- Implemented a custom checked exception:
  - `InsufficientStockException` – Thrown when requested stock is unavailable.
- Implemented a custom unchecked exception:
  - `InvalidQuantityException` – Thrown when the requested quantity is invalid.
- Used `throw` to raise exceptions when business rules fail.
- Used `throws` to declare checked exceptions.
- Implemented multi-catch for handling multiple exception types.
- Practiced exception chaining to preserve the original cause.
- Used `finally` to perform audit/logging operations.
- Ensured the application can recover and continue after an invalid operation.

### Business Rules

1. Order quantity must be greater than zero.
2. Requested quantity must not exceed available stock.

## 3. AI-Assisted Debugging – GitHub Copilot

Practiced using Copilot Chat to understand and debug Java exceptions.

### Activities Performed

- Collected two Java stack traces.
- Pasted the stack traces into Copilot Chat.
- Asked Copilot to explain:
  - Exception type and meaning.
  - Possible cause of the error.
  - Relevant line or method.
  - Suggested solution.
- Compared AI explanations with actual program behaviour.
- Verified suggestions by inspecting the code and running tests.
- Recorded correct and incorrect AI suggestions.

### Key Learning

AI can help identify possible causes and explain stack traces, but its suggestions must always be verified against the actual code.

## 4. Project Integration

Applied exception handling to an existing project.

- Added a dedicated exception package.
- Implemented at least two business-rule validations.
- Created appropriate custom exceptions.
- Ensured invalid operations are handled without terminating the application.
- Updated the menu flow to recover and continue after errors.

## 5. Key Takeaways

- Understood checked and unchecked exceptions.
- Learned the difference between `throw` and `throws`.
- Practiced creating custom exceptions.
- Understood multi-catch and exception chaining.
- Learned the purpose of `finally`.
- Gained experience reading and interpreting stack traces.
- Used GitHub Copilot for debugging assistance and verified its suggestions.
- Applied exception handling to real application business rules.

## 6. Deliverables

- Order Processor Java application.
- `InsufficientStockException` custom checked exception.
- `InvalidQuantityException` custom unchecked exception.
- Exception handling and audit implementation.
- Project exception package and business-rule validations.
- Two stack traces with Copilot explanation and verification notes.


