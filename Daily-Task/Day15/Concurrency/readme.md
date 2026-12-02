
# Day 15 – Concurrency Essentials (Java)

## Overview
Learned Java concurrency concepts to execute multiple tasks,
retrieve asynchronous results, combine operations, and handle
failures using ExecutorService, Callable, Future, and CompletableFuture.

## 1. Concepts Covered

### Threads
- Understanding threads and concurrent execution.
- Creating threads using the Thread class.
- start(), run(), sleep(), join().
- Difference between concurrency and parallelism.

### ExecutorService
- Managing threads using thread pools.
- Executors.newFixedThreadPool().
- Submitting tasks using submit().
- Managing pool lifecycle using shutdown().

### Runnable vs Callable
| Runnable | Callable |
|----------|----------|
| run() | call() |
| No return value | Returns a value |
| Cannot declare checked exceptions | Can throw checked exceptions |

### Future
- Represents a result available in the future.
- submit() returns a Future.
- get() retrieves the result and blocks if necessary.
- isDone() checks task completion.
- cancel() attempts task cancellation.

### CompletableFuture
- Asynchronous programming in Java.
- supplyAsync() – Executes a task and returns a result.
- runAsync() – Executes a task without a result.
- thenApply() – Transforms a result.
- thenCompose() – Chains asynchronous operations.
- thenCombine() – Combines two future results.
- allOf() – Waits for multiple futures.
- exceptionally() – Handles asynchronous failures.
- join() – Retrieves the result, waiting if necessary.

### Thread Safety
- Race conditions and shared mutable state.
- synchronized and ReentrantLock.
- AtomicInteger.
- ConcurrentHashMap.
- Importance of thread-safe programming.

### Java 21 Virtual Threads
- Introduction to lightweight virtual threads.
- Executors.newVirtualThreadPerTaskExecutor().
- Suitable for applications with many blocking I/O tasks.

## 2. Hands-on Project – Price Aggregator

### Objective
Simulate an e-commerce price comparison system that
fetches product prices from three suppliers:

| Supplier | Price | Delay |
|----------|-------|-------|
| Amazon | Rs.55,000 | 2 seconds |
| Flipkart | Rs.53,000 | 1.5 seconds |
| Reliance Digital | Rs.54,000 | 1 second |

### Project Structure

Day15/
└── Concurrency/
    ├── src/
    │   ├── PriceSupplier.java
    │   ├── SequentialAggregator.java
    │   ├── ExecutorAggregator.java
    │   └── CompletableFutureAggregator.java
    ├── out/
    └── README.md

### Part 1 – Sequential Aggregator
File: SequentialAggregator.java

- Fetches supplier prices one after another.
- Uses direct method calls.
- Waits for each supplier to respond.
- Measures total execution time.

Expected execution time: Approximately 4.5 seconds.

### Part 2 – ExecutorService + Callable + Future
File: ExecutorAggregator.java

- Creates a fixed thread pool of three threads.
- Defines supplier tasks using Callable<String>.
- Submits tasks using ExecutorService.submit().
- Retrieves results using Future.get().
- Shuts down the executor.

Expected execution time: Approximately 2 seconds.

### Part 3 – CompletableFuture
File: CompletableFutureAggregator.java

- Executes supplier requests using supplyAsync().
- Waits for all suppliers using allOf().
- Retrieves results using join().
- Handles supplier failures using exceptionally().
- Uses fallback messages when a supplier fails.

Expected execution time: Approximately 2 seconds.

## 3. Execution Time Comparison

| Approach | Execution Time |
|----------|----------------|
| Sequential | ~4500 ms |
| ExecutorService | ~2000 ms |
| CompletableFuture | ~2000 ms |

*Timings are approximate and depend on system performance.*

## 4. Important Learnings

- Sequential execution waits for each task to finish.
- ExecutorService manages reusable worker threads.
- Callable allows tasks to return results.
- Future provides access to results of submitted tasks.
- Future.get() is a blocking operation.
- CompletableFuture supports asynchronous task composition.
- allOf() coordinates multiple independent tasks.
- exceptionally() provides exception recovery.
- Async execution is particularly useful for independent I/O-bound operations.
- Shared mutable state requires thread-safety mechanisms.
- Thread pools should be shut down properly.

## 5. Compilation and Execution

Compile:

    javac -d out src/*.java

Run Sequential:

    java -cp out SequentialAggregator

Run ExecutorService:

    java -cp out ExecutorAggregator

Run CompletableFuture:

    java -cp out CompletableFutureAggregator

## 6. Key Takeaway

Java Concurrency allows multiple tasks to execute concurrently,
improving application responsiveness and reducing waiting time.

ExecutorService provides task and thread management, while
CompletableFuture makes asynchronous workflows easier to
compose, combine, and handle errors.
