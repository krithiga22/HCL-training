# Day 18 – AI Integration: Debugging with Copilot

## 23. AI Integration: Debugging with Copilot

### Learning Objectives
- Interpret a Java stack trace.
- Use GitHub Copilot Chat to understand and fix errors responsibly.
- Identify the root cause of exceptions.
- Compare manual debugging with AI-assisted debugging.

---

## 1. Reading a Stack Trace

A stack trace is an error report that shows the exception type, error message, method calls, and the location where the error occurred.

### Example

```text
Exception in thread "main" java.lang.NullPointerException:
Cannot invoke "String.length()" because "name" is null

at com.academy.service.StudentService.validate(StudentService.java:42)
at com.academy.service.StudentService.save(StudentService.java:28)
at com.academy.controller.StudentController.create(StudentController.java:19)

Caused by: java.sql.SQLException: Database connection failed
```

### How to Read a Stack Trace

1. First line – Identifies the exception type and error message.
2. First application stack frame – Shows where the exception occurred.
3. Following lines – Show the sequence of method calls.
4. Last `Caused by` – Usually identifies the original underlying cause.

**Important Points:**
- Read the stack trace from top to bottom.
- Look for your package name to identify the relevant source file.
- Line numbers indicate where the exception was thrown, not necessarily where the incorrect value was created.
- The deepest meaningful `Caused by` entry usually identifies the root cause.

---

## 2. Using GitHub Copilot for Debugging

GitHub Copilot Chat helps developers understand exceptions, investigate possible causes, and suggest solutions.

### Prompts Used

**Prompt 1 – Understand an Exception**
```text
Explain this exception and list the most likely causes.
Do not change the code yet.
```

**Prompt 2 – Fix the Error**
```text
Use /fix on the selected code.
Explain why this fix works.
```

**Prompt 3 – Identify Possible Causes**
```text
Give me 3 hypotheses ranked by likelihood
and a breakpoint plan to test each.
```

### Reviewing AI-Generated Suggestions

Before accepting Copilot's suggestions:

- Verify whether the explanation matches the debugger output.
- Reproduce the error to confirm the problem.
- Avoid fixes that simply hide exceptions using unnecessary try-catch blocks or default null values.
- Check whether the suggested fix introduces new edge cases.
- Add tests for the failing scenario.
- Never share passwords, API tokens, secrets, or customer data in AI prompts.

---

## 3. Practical Task 1 – Break a Program in Three Ways

Created `ExceptionDebugging.java` to deliberately introduce three runtime exceptions and analyze their stack traces.

### A. NullPointerException

**Code:**
```java
String name = null;
System.out.println(name.length());
```

**Cause:** Calling the `length()` method on a null String reference.

**Fix:**
```java
String name = "Krithiga";
System.out.println(name.length());
```

### B. ArrayIndexOutOfBoundsException

**Code:**
```java
int[] numbers = {10, 20, 30};
System.out.println(numbers[5]);
```

**Cause:** Accessing an invalid array index. The valid indexes are 0, 1, and 2.

**Fix:**
```java
System.out.println(numbers[2]);
```

### C. ClassCastException

**Code:**
```java
Object value = "Hello";
Integer number = (Integer) value;
System.out.println(number);
```

**Cause:** Attempting to cast a String object into an Integer object.

**Fix:**
```java
Object value = "Hello";
String result = (String) value;
System.out.println(result);
```

### Commands Used

```bash
javac ExceptionDebugging.java
java ExceptionDebugging
```

**Observation:** Java stops executing the remaining statements when an uncaught exception occurs. Each exception was tested separately by commenting out the previous error.

### Copilot Comparison

- Read and analyzed the stack trace manually.
- Predicted the exception type and cause.
- Asked GitHub Copilot to explain the exception.
- Compared the AI explanation with the manual prediction.
- Verified the suggested fixes by running the program again.

---

## 4. Practical Task 2 – Identify the Root Cause from Multiple Caused By Lines

Created `ExceptionChain.java` to understand exception chaining and identify the original cause of an error.

### Implementation

```java
public class ExceptionChain {

    public static void main(String[] args) {
        try {
            processData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void processData() {
        try {
            readData();
        } catch (Exception e) {
            throw new RuntimeException(
                "Data processing failed", e);
        }
    }

    static void readData() {
        String data = null;
        System.out.println(data.length());
    }
}
```

### Commands Used

```bash
javac ExceptionChain.java
java ExceptionChain
```

### Stack Trace Analysis

| Exception | Explanation |
|---|---|
| RuntimeException | Higher-level exception thrown during data processing |
| NullPointerException | Original exception |
| Root cause | Calling `length()` on a null String |
| Error location | `readData()` method |

**Observation:** The RuntimeException wraps the original NullPointerException. By examining the `Caused by` section, the original problem can be identified.

---

## 5. Important Concepts Learned

| Concept | Description |
|---|---|
| Stack Trace | Shows the exception and method-call sequence |
| NullPointerException | Accessing a null reference |
| ArrayIndexOutOfBoundsException | Accessing an invalid array index |
| ClassCastException | Incompatible object type casting |
| Root Cause | Original reason for an exception |
| Exception Chaining | Wrapping one exception inside another |
| GitHub Copilot | AI-assisted debugging |
| Breakpoint | Pauses execution to inspect program state |

---

## 6. Conclusion

Practiced Java exception debugging by deliberately introducing NullPointerException, ArrayIndexOutOfBoundsException, and ClassCastException. Analyzed stack traces, predicted error causes, and compared manual debugging with GitHub Copilot suggestions.

Also learned how to identify the original root cause from nested exceptions using `Caused by` messages and how to validate AI-generated debugging suggestions responsibly.