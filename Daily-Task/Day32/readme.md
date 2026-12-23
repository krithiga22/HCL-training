# Day 32 – JUnit 5 and Mockito

## 1. JUnit 5

JUnit 5 is a Java testing framework used to write and execute automated unit tests. It helps verify whether a program produces the expected output.

### 1.1 JUnit 5 Architecture

JUnit 5 consists of three main components:

- **JUnit Platform:** Provides the foundation for launching testing frameworks and running tests.
- **JUnit Jupiter:** Provides the programming model and annotations used to write JUnit 5 tests.
- **JUnit Vintage:** Supports running tests written using older JUnit versions, such as JUnit 3 and JUnit 4.

### 1.2 Test Structure – Arrange, Act, Assert (AAA)

AAA is a common structure used to organize test methods.

- **Arrange:** Prepare the objects and input data required for the test.
- **Act:** Execute the method being tested.
- **Assert:** Compare the actual result with the expected result.

### 1.3 Common JUnit Annotations

| Annotation | Definition |
|---|---|
| `@Test` | Marks a method as a test method. |
| `@BeforeEach` | Executes before every test method. |
| `@AfterEach` | Executes after every test method. |
| `@BeforeAll` | Executes once before all test methods. |
| `@AfterAll` | Executes once after all test methods. |
| `@DisplayName` | Provides a readable name for a test. |
| `@Disabled` | Temporarily disables a test. |
| `@ParameterizedTest` | Runs the same test with multiple input values. |

### 1.4 Test Lifecycle

The test lifecycle defines the order in which test setup, execution and cleanup happen.

- `@BeforeAll`: Runs once before the test class.
- `@BeforeEach`: Runs before every test.
- `@Test`: Executes the actual test.
- `@AfterEach`: Runs after every test.
- `@AfterAll`: Runs once after all tests.

By default, JUnit creates a new test class instance for each test method (`PER_METHOD`).

### 1.5 Assertions

Assertions are used to verify whether the actual result matches the expected result.

| Assertion | Definition |
|---|---|
| `assertEquals(expected, actual)` | Checks whether two values are equal. |
| `assertNotEquals(expected, actual)` | Checks whether two values are different. |
| `assertTrue(condition)` | Checks whether a condition is true. |
| `assertFalse(condition)` | Checks whether a condition is false. |
| `assertNull(value)` | Checks whether a value is null. |
| `assertNotNull(value)` | Checks whether a value is not null. |
| `assertSame(expected, actual)` | Checks whether two references point to the same object. |
| `assertThrows()` | Checks whether the expected exception is thrown. |
| `assertAll()` | Executes multiple assertions, reporting all failures together. |
| `assertArrayEquals()` | Compares two arrays. |
| `assertIterableEquals()` | Compares two iterables. |

### 1.6 Exception Testing

`assertThrows()` verifies whether a method throws the expected exception.

Example:

```java
assertThrows(
    IllegalArgumentException.class,
    () -> calculator.calculateFee(0)
);
```

It can also be used to check the exception message.

### 1.7 Parameterized Testing

Parameterized tests execute the same test method multiple times with different input values.

They help reduce duplicate test code and verify multiple scenarios.

Common sources:

- `@ValueSource`: Supplies individual values.
- `@CsvSource`: Supplies multiple arguments in CSV format.
- `@MethodSource`: Supplies arguments from a method.
- `@EnumSource`: Supplies enum values.
- `@NullSource`: Supplies a null value.
- `@EmptySource`: Supplies an empty value.
- `@NullAndEmptySource`: Supplies both null and empty values.
- `@CsvFileSource`: Reads test data from a CSV file.

Example:

```java
@ParameterizedTest
@CsvSource({
    "1, 500",
    "2, 1000",
    "5, 2500"
})
void shouldCalculateFee(int credits, int expectedFee) {
    assertEquals(expectedFee, calculator.calculateFee(credits));
}
```

### 1.8 Boundary Value Testing

Boundary testing checks values at the limits of the accepted input range.

For example, if credits must be between 1 and 30, important test values include:

- Minimum valid value: 1
- Maximum valid value: 30
- Below minimum: 0
- Above maximum: 31

This helps identify errors around input limits.

---

## 2. Mockito

Mockito is a Java mocking framework used to create mock objects for dependencies. It helps test a class independently without requiring actual databases, external services or other real dependencies.

### 2.1 Mock Object

A mock object is a simulated object that replaces a real dependency during testing.

For example, while testing `OrderService`, we can mock `OrderRepository` instead of connecting to a real database.

### 2.2 Important Mockito Annotations

| Annotation | Definition |
|---|---|
| `@Mock` | Creates a mock object for a dependency. |
| `@InjectMocks` | Creates the actual class being tested and injects its mock dependencies. |
| `@ExtendWith(MockitoExtension.class)` | Integrates Mockito with JUnit 5. |

### 2.3 Stubbing

Stubbing means defining how a mock object should behave when a particular method is called.

**`when()` and `thenReturn()`**

Used to specify the value returned by a mocked method.

```java
when(repository.findById(1))
    .thenReturn(expectedOrder);
```

**`thenThrow()`**

Used to make a mocked method throw an exception.

```java
when(repository.findById(1))
    .thenThrow(new RuntimeException("Database error"));
```

### 2.4 Verifying Interactions

Verification checks whether a particular method was called on a mock object.

| Method | Definition |
|---|---|
| `verify()` | Checks whether a method was called. |
| `times(n)` | Checks whether a method was called exactly n times. |
| `never()` | Checks whether a method was never called. |
| `verifyNoMoreInteractions()` | Checks whether there were any unverified interactions with specified mocks. |
| `verifyNoInteractions()` | Checks whether the specified mocks had no interactions. |

Example:

```java
verify(repository, times(1)).save(order);
```

This verifies that the repository's `save()` method was called exactly once.

### 2.5 Argument Matchers

Argument matchers allow us to match method arguments without specifying exact values.

Common matchers:

- `any()`: Matches any argument of a compatible type.
- `anyString()`: Matches any non-null String.
- `anyInt()`: Matches any integer.
- `eq(value)`: Matches an exact value.
- `isNull()`: Matches null.
- `notNull()`: Matches a non-null argument.

Example:

```java
when(repository.findById(anyInt()))
    .thenReturn(expectedOrder);
```

When using matchers in a method call, all arguments must use matchers if one argument uses a matcher. Use `eq()` for exact values in that situation.

### 2.6 ArgumentCaptor

`ArgumentCaptor` captures the actual argument passed to a mock method. It allows us to inspect the object passed to a dependency.

Important methods:

- `forClass()`: Creates an ArgumentCaptor for a particular type.
- `capture()`: Captures the argument during verification.
- `getValue()`: Retrieves the captured argument.
- `getAllValues()`: Retrieves all captured arguments.

Example:

```java
ArgumentCaptor<Order> captor =
    ArgumentCaptor.forClass(Order.class);

verify(repository).save(captor.capture());

Order capturedOrder = captor.getValue();

assertEquals("CREATED", capturedOrder.getStatus());
```

This helps verify whether the service passed the correct order details to the repository.

---

## 3. Practical Implementation

### Part 1 – FeeCalculator Using JUnit 5

**Objective:** Test a fee calculation method using JUnit 5.

Implemented:

- Normal fee calculation.
- Minimum and maximum valid credit values.
- Invalid input handling.
- Exception testing using `assertThrows()`.
- Parameterized testing using `@CsvSource`.
- Multiple input and expected output combinations.

**Business rule:** Each credit costs 500, and valid credits must be between 1 and 30.

### Part 2 – OrderService Using Mockito

**Objective:** Test a service class without connecting to a real database or notification service.

Implemented:

- `OrderRepository` interface.
- `NotificationSender` interface.
- `OrderService` class using constructor dependency injection.
- Mocking repository and notification dependencies.
- Stubbing repository responses using `when()` and `thenReturn()`.
- Verifying repository and notification method calls.
- Capturing saved orders using `ArgumentCaptor`.
- Testing null order handling.
- Checking that dependencies are not called when an invalid order is supplied.

---

## 4. Key Differences

| JUnit 5 | Mockito |
|---|---|
| Testing framework. | Mocking framework. |
| Used to write and execute test cases. | Used to create mock dependencies. |
| Provides annotations and assertions. | Provides stubbing, verification and argument capturing. |
| Checks whether actual output matches expected output. | Checks how a class interacts with its dependencies. |

**Conclusion:** JUnit 5 and Mockito can be used together to write unit tests. JUnit verifies the results, while Mockito simulates dependencies and verifies interactions.