# StudentManagement — Assignment 6 (Spring Core, Spring Boot & REST)

A beginner-friendly Spring Boot 3 REST API for managing student records using Java 21, Maven, Spring Data JPA, Bean Validation, `@ControllerAdvice` exception handling, MySQL, and Springdoc OpenAPI (Swagger UI).

## Project Structure

```text
StudentManagement/
├── pom.xml
├── database.sql
├── README.md
└── src/
    ├── main/
    │   ├── java/com/example/studentmanagement/
    │   │   ├── StudentManagementApplication.java
    │   │   ├── entity/Student.java
    │   │   ├── dto/
    │   │   │   ├── StudentRequest.java
    │   │   │   ├── StudentPatchRequest.java
    │   │   │   └── StudentResponse.java
    │   │   ├── repository/StudentRepository.java
    │   │   ├── service/StudentService.java
    │   │   ├── controller/StudentController.java
    │   │   └── exception/
    │   │       ├── StudentNotFoundException.java
    │   │       ├── InvalidRequestException.java
    │   │       └── GlobalExceptionHandler.java
    │   └── resources/application.properties
    └── test/
```

## 1. Create the MySQL Database

Run `database.sql` in MySQL Workbench or the MySQL CLI:

```sql
CREATE DATABASE IF NOT EXISTS student_management;
```

## 2. Configure Database Credentials

Edit `src/main/resources/application.properties` and set your local MySQL username and password:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/student_management?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

Hibernate (`spring.jpa.hibernate.ddl-auto=update`) automatically creates the `students` table on startup.

## 3. Run the Application

```powershell
cd D:\hcl-training\Assignments\assignment6\StudentManagement
mvn spring-boot:run
```

## 4. API Endpoints & Swagger UI

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

| Method | Endpoint | Operation |
|---|---|---|
| `GET` | `/api/students` | Get all students |
| `GET` | `/api/students/{id}` | Get student by ID |
| `POST` | `/api/students` | Create student |
| `PUT` | `/api/students/{id}` | Replace student details |
| `PATCH` | `/api/students/{id}` | Partially update student details |
| `DELETE` | `/api/students/{id}` | Delete student |

## 5. Run Verification Tests

```powershell
cd D:\hcl-training\Assignments\assignment6\StudentManagement
mvn clean test
```
