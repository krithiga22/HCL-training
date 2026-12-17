# Alumni Network Portal – Core Java Assessment

## 1. Project Overview

The Alumni Network Portal is a console-based Java application developed as part of the HCL Core Java Assessment.

The application demonstrates Core Java concepts through two major functionalities:

1. Alumni Profile Management
2. Job Posting and Mentorship Request Management

The application uses in-memory collections to store and manage data. No database or Spring Boot framework is used.

## 2. Technologies Used

- Java 21
- Apache Maven
- Git and GitHub
- Java Collections Framework
- Object-Oriented Programming
- Generics
- Exception Handling

## 3. Project Structure

```text
alumni-assessment/
│
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── alumni/
│                   ├── exception/
│                   ├── interfaces/
│                   ├── model/
│                   ├── repository/
│                   ├── service/
│                   ├── strategy/
│                   ├── util/
│                   ├── Main.java
│                   └── PortalApplication.java
│
├── pom.xml
└── README.md
```

## 4. Core Functionalities

### Flow 1: Alumni Profile Management

- Add a new alumni profile.
- View all registered alumni.
- Search for an alumni using their ID.
- Remove an alumni profile.
- Prevent duplicate alumni records.

### Flow 2: Jobs and Mentorship Management

- Allow alumni to post job opportunities.
- View available job opportunities.
- Submit mentorship requests.
- View pending mentorship requests.
- Accept or reject mentorship requests.

## 5. Core Java Concepts Implemented

### Object-Oriented Programming

- Encapsulation using private fields and public methods.
- Abstraction using the abstract `User` class.
- Inheritance through `Alumni`, `Student`, and `Admin`.
- Polymorphism through method overriding.
- Interfaces through `JobPostable`.

### Exception Handling

Custom exceptions:

- `AlumniNotFoundException` – checked exception.
- `DuplicateAlumniException` – unchecked exception.

The application also handles invalid inputs and exceptional conditions.

### Collections Framework

| Collection | Purpose |
|---|---|
| ArrayList / List | Managing and returning collections of records |
| HashSet / Set | Tracking processed mentorship requests |
| HashMap / Map | Storing jobs and mentorship requests |
| ArrayDeque / Queue | Managing pending mentorship requests |

### Generics

A generic repository is implemented using:

- `Repository<T, ID>`
- `InMemoryRepository<T, ID>`
- `Identifiable<ID>`

The repository supports saving, finding, listing, and deleting records.

### Sorting

- `Comparable<Job>` for natural sorting.
- `Comparator<Job>` for sorting by company, location, and title.

## 6. In-Memory Data Management

The application stores information using Java collections.

The data is available only while the application is running. Records are not permanently saved to a database or file.

## 7. How to Run the Project

### Step 1: Compile

```bash
mvn clean compile
```

### Step 2: Run the application

```bash
mvn exec:java "-Dexec.mainClass=com.alumni.PortalApplication"
```

## 8. Learning Outcomes

Through this assessment, I practised:

- Designing classes using OOP principles.
- Implementing inheritance and runtime polymorphism.
- Creating and using interfaces.
- Developing custom checked and unchecked exceptions.
- Selecting appropriate Java collections.
- Implementing generic repository classes.
- Sorting objects using Comparable and Comparator.
- Organising a Maven-based Java project.
- Managing source code using Git.

## 9. Future Enhancements

- Integrate a relational database.
- Develop REST APIs using Spring Boot.
- Add authentication and role-based access.
- Build a web interface for alumni and students.

---


