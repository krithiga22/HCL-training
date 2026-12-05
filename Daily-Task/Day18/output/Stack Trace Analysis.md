## 4. Stack Trace Analysis – ExceptionChain.java

### Stack Trace Output

```text
java.lang.RuntimeException: Data processing failed
    at Day18.src.ExceptionChain.processData(ExceptionChain.java:21)
    at Day18.src.ExceptionChain.main(ExceptionChain.java:9)
Caused by: java.lang.NullPointerException:
Cannot invoke "String.length()" because "<local0>" is null
    at Day18.src.ExceptionChain.readData(ExceptionChain.java:28)
    at Day18.src.ExceptionChain.processData(ExceptionChain.java:18)
    ... 1 more
```

### 1. Execution Flow

The execution flow of the program is:

```text
main() (Line 9)
      |
      v
processData() (Line 18)
      |
      v
readData() (Line 28)
      |
      v
NullPointerException
```

- `main()` calls `processData()`.
- `processData()` calls `readData()`.
- `readData()` attempts to invoke `String.length()` on a null reference.
- The exception travels back to `processData()`.

### 2. Root Cause Analysis (Caused By)

**Root Cause:** `NullPointerException`

**Error Location:** `ExceptionChain.java:28`

The variable `data` contains null, but the program attempts to call its `length()` method.

```java
String data = null;
System.out.println(data.length());
```

Since `data` does not reference a valid String object, Java throws a NullPointerException.

### 3. Chained Wrapper Exception

The `processData()` method catches the original exception and wraps it inside a RuntimeException.

```java
catch (Exception e) {
    throw new RuntimeException("Data processing failed", e);
}
```

- Original exception: NullPointerException.
- Wrapper exception: RuntimeException.
- The original exception is preserved as the cause using `e`.
- This technique is called **Exception Chaining**.

### 4. Exception Handling Point

The `main()` method catches the wrapped exception and prints the complete stack trace.

```java
catch (Exception e) {
    e.printStackTrace();
}
```

The `printStackTrace()` method displays the exception details, method calls, and original cause.

### 5. Three Probable Causes of the Error

**1. Null Variable Assignment or Unpopulated Data State**

The String variable `data` inside `readData()` contains null at line 27. It may have been explicitly initialized to null or never assigned a valid value before calling `.length()`.

**2. Missing or Empty Return Value from an Upstream Operation**

In a real application, a data-reading operation might return null instead of a valid String. Examples include:
- Reading a file and receiving no content.
- Searching for a missing value in a Map.
- Fetching an unavailable database record.
- Reading an unset configuration property.

**3. Missing Null Validation**

The `readData()` method does not verify whether `data` is null before calling `.length()`. Additionally, `processData()` catches a broad `Exception` and wraps it inside a generic RuntimeException.

### 6. Key Observations

| Component | Analysis |
|---|---|
| First Exception | RuntimeException |
| Original Exception | NullPointerException |
| Root Cause | Calling `length()` on null |
| Error Location | ExceptionChain.java:28 |
| Wrapper Location | ExceptionChain.java:21 |
| Handling Location | main(), line 11 |
| Debugging Method | Stack trace analysis |

### 7. Conclusion

Analyzed a Java exception chain containing a RuntimeException and a NullPointerException. Identified the original error using the `Caused by` section, traced the execution flow across methods, and understood how exception chaining preserves the original exception while providing higher-level error information.