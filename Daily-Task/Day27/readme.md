# Day 27 – Spring Data JPA

## 1. Learning Objectives

- Understand ORM, JPA, Hibernate, and Spring Data JPA.
- Map Java classes to database tables using entities.
- Create entity relationships using JPA annotations.
- Write database queries using `JpaRepository`.
- Understand derived queries, JPQL, and native SQL.
- Implement pagination and sorting.
- Understand and fix the N+1 query problem.
- Use `@Transactional` and understand database schema generation.

---

## 2. ORM, JPA, Hibernate, and Spring Data JPA

| Concept | Meaning |
|---|---|
| ORM | Object Relational Mapping – maps Java objects to database tables. |
| JPA | Java Persistence API – specification for managing relational data in Java. |
| Hibernate | ORM framework that implements JPA. |
| Spring Data JPA | Simplifies database operations using repository interfaces. |

**Basic flow:**

`Controller → Service → Repository → Hibernate/JPA → Database`

- Entity represents a database table.
- Repository performs database operations.
- Hibernate generates SQL queries based on entity and repository operations.
- The database stores and retrieves the records.

---

## 3. Entity Mapping

An entity is a Java class mapped to a database table.

Important annotations:

| Annotation | Purpose |
|---|---|
| `@Entity` | Marks a class as a JPA entity. |
| `@Table` | Specifies the database table name. |
| `@Id` | Defines the primary key. |
| `@GeneratedValue` | Generates primary key values automatically. |
| `@Column` | Configures column properties. |
| `@JoinColumn` | Defines the foreign key column. |
| `@JoinTable` | Defines a separate table for a relationship. |

Example:

```java
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private double cgpa;

    protected Student() {
    }
}
```

**Important:** JPA requires a no-argument constructor. A protected constructor is sufficient.

---

## 4. Entity Relationships

Three important relationships:

### One-to-One

One record is associated with one other record.

Example: One student has one student profile.

Annotation: `@OneToOne`

### One-to-Many and Many-to-One

One department can have many students, but each student belongs to one department.

<pre>
Department (1) ─────── (Many) Student
</pre>

Department:

```java
@OneToMany(mappedBy = "department")
private List<Student> students = new ArrayList<>();
```

Student:

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "dept_id")
private Department department;
```

- `@ManyToOne` is the owning side because it contains the foreign key.
- `mappedBy` identifies the field that owns the relationship.
- `dept_id` is the foreign key in the Student table.

### Many-to-Many

One student can enroll in multiple courses, and one course can have multiple students.

<pre>
Student (Many) ─── Enrollments ─── (Many) Course
</pre>

Example:

```java
@ManyToMany
@JoinTable(
    name = "enrollments",
    joinColumns = @JoinColumn(name = "student_id"),
    inverseJoinColumns = @JoinColumn(name = "course_id")
)
private Set<Course> courses = new HashSet<>();
```

The `enrollments` table connects students and courses through their IDs.

---

## 5. Repository and JpaRepository

`JpaRepository` provides ready-made database operations without manually writing SQL.

```java
public interface StudentRepository
        extends JpaRepository<Student, Long> {
}
```

Common methods:

| Method | Purpose |
|---|---|
| `save()` | Insert or update a record. |
| `findById()` | Find a record by primary key. |
| `findAll()` | Retrieve all records. |
| `deleteById()` | Delete a record by ID. |
| `existsById()` | Check whether a record exists. |
| `count()` | Count records. |

### Derived Query Methods

Spring Data JPA generates queries from method names.

```java
Optional<Student> findByEmail(String email);

List<Student> findByDepartmentNameAndCgpaGreaterThanEqual(
    String dept, double min
);

boolean existsByEmail(String email);

List<Student> findTop5ByOrderByCgpaDesc();
```

Examples:
- `findByEmail()` searches by email.
- `findByDepartmentName()` searches using the department name.
- `GreaterThanEqual` checks values greater than or equal to the given value.
- `OrderByCgpaDesc` sorts CGPA in descending order.
- `Top5` returns at most five records.

### JPQL

JPQL uses entity names and Java entity properties instead of database table and column names.

```java
@Query("SELECT s FROM Student s WHERE s.department.name = :dept")
List<Student> findStudentsByDepartment(
    @Param("dept") String dept
);
```

### Native SQL

Native SQL uses actual database table and column names.

```java
@Query(
    value = "SELECT * FROM students WHERE cgpa > ?1",
    nativeQuery = true
)
List<Student> findStudentsAboveCgpa(double min);
```

**Difference:**

| JPQL | Native SQL |
|---|---|
| Uses entity and property names. | Uses table and column names. |
| Database-independent in general. | Can depend on database syntax. |
| Works with JPA entities. | Executes SQL directly. |

---

## 6. Pagination and Sorting

Pagination retrieves records in smaller groups instead of loading all records at once.

Sorting arranges records in ascending or descending order.

Important classes:
- `Pageable`
- `PageRequest`
- `Page`
- `Sort`

Example:

```java
Pageable pageable = PageRequest.of(
    0,
    20,
    Sort.by("cgpa").descending()
);

Page<Student> page = repository.findAll(pageable);
```

Important methods:

| Method | Purpose |
|---|---|
| `getContent()` | Returns records on the current page. |
| `getTotalElements()` | Returns the total number of matching records. |
| `getTotalPages()` | Returns the total number of pages. |
| `hasNext()` | Checks whether another page exists. |
| `hasPrevious()` | Checks whether a previous page exists. |

Example API request:

```http
GET /api/students?page=0&size=20&sort=cgpa,desc
```

- `page=0` means the first page.
- `size=20` means 20 records per page.
- `sort=cgpa,desc` means sort CGPA in descending order.

---

## 7. Fetch Types

Fetch type determines when related entity data is loaded.

| Fetch Type | Meaning |
|---|---|
| LAZY | Related data is loaded when accessed. |
| EAGER | Related data is loaded immediately with the entity. |

Example:

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "dept_id")
private Department department;
```

**Important:**
- To-many relationships default to LAZY.
- To-one relationships default to EAGER.
- Prefer LAZY loading where appropriate instead of making every relationship EAGER.

---

## 8. N+1 Query Problem

The N+1 problem occurs when Hibernate executes:
- One query to retrieve a list of parent records.
- Additional queries to retrieve related records individually.

Example:

If 10 students are retrieved and each student's department is accessed, Hibernate may execute:

- 1 query to retrieve students.
- 10 additional queries to retrieve departments.

Total: 11 queries.

### Fix using JOIN FETCH

```java
@Query("SELECT s FROM Student s JOIN FETCH s.department")
List<Student> findAllWithDepartment();
```

`JOIN FETCH` retrieves students and their departments in one query.

Another option is `@EntityGraph`:

```java
@EntityGraph(attributePaths = "department")
List<Student> findAll();
```

**How to identify N+1:**

Enable SQL logging:

```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Compare the SQL queries before and after applying the fix.

---

## 9. @Transactional

`@Transactional` manages database transactions.

A transaction groups database operations into one unit of work.

```java
@Service
public class StudentService {

    @Transactional
    public Student createStudent(Student student) {
        return repository.save(student);
    }

    @Transactional(readOnly = true)
    public List<Student> getStudents() {
        return repository.findAll();
    }
}
```

Important points:

- A successful transaction is committed.
- By default, an unchecked (`RuntimeException`) exception causes rollback.
- Checked exceptions do not trigger rollback by default.
- Use `rollbackFor` when rollback is required for checked exceptions.
- `readOnly = true` indicates a read-only transaction.

---

## 10. Database Schema Generation

Configure schema generation using:

```properties
spring.jpa.hibernate.ddl-auto=update
```

| Value | Purpose |
|---|---|
| `none` | Hibernate does not manage the schema. |
| `validate` | Checks whether the existing schema matches the entities. |
| `update` | Updates the schema based on entity changes. |
| `create` | Creates the schema when the application starts. |
| `create-drop` | Creates the schema and drops it when the application stops. |

**Important:**
- `update` is useful during development.
- `validate` is safer when an existing schema must be checked.
- `create` and `create-drop` can destroy existing data.
- For production schema changes, use Flyway or Liquibase migrations.

---

## 11. Hands-on Practice Completed

### Task 1 – Student, Department, and Course Relationships

- Created Student, Department, and Course entities.
- Configured the appropriate JPA relationships.
- Tested entity relationships using H2 or MySQL.
- Verified that related records could be saved and retrieved.

### Task 2 – Pagination and Sorting

- Added pagination to the Student list endpoint.
- Used `Pageable`, `PageRequest`, and `Page`.
- Implemented sorting using `Sort`.
- Tested different page numbers, page sizes, and sorting directions.

### Task 3 – N+1 Problem

- Enabled Hibernate SQL logging using `show-sql`.
- Reproduced the N+1 query problem.
- Observed the additional SQL queries generated when accessing related entities.
- Fixed the issue using `JOIN FETCH`