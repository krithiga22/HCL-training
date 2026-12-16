# Day 25 – RESTful Books API

## 1. Objective

Built a RESTful Books API using Spring Boot to understand CRUD operations, request/response handling, search, content negotiation, and partial updates.

## 2. Concepts Learned

### REST API
- REST APIs allow clients to communicate with backend applications using HTTP.
- Resources are identified using URLs.
- HTTP methods define the operations performed on resources.

### HTTP Methods

| Method | Purpose |
|---|---|
| GET | Retrieve book details |
| POST | Create a new book |
| PUT | Update all book details |
| PATCH | Update selected book fields |
| DELETE | Delete a book |

### HTTP Status Codes

| Status Code | Meaning |
|---|---|
| 200 OK | Request successful |
| 201 Created | Resource created |
| 204 No Content | Resource deleted successfully |
| 404 Not Found | Resource does not exist |
| 405 Method Not Allowed | HTTP method is not supported for the URL |

### Spring Boot Annotations

- `@RestController` – Creates a REST controller.
- `@RequestMapping` – Defines the base URL.
- `@GetMapping` – Handles GET requests.
- `@PostMapping` – Handles POST requests.
- `@PutMapping` – Handles PUT requests.
- `@PatchMapping` – Handles PATCH requests.
- `@DeleteMapping` – Handles DELETE requests.
- `@PathVariable` – Reads values from the URL.
- `@RequestParam` – Reads query parameters.
- `@RequestBody` – Converts incoming JSON into a Java object.
- `@Service` – Marks the service layer.

### DTO (Data Transfer Object)

DTOs transfer data between the client and application.

- `BookRequest` – Receives book details.
- `BookResponse` – Sends book details to the client.
- `BookPatchRequest` – Receives only the fields that need updating.

### ResponseEntity

`ResponseEntity` helps control HTTP status codes and response bodies.

Example:
- `ResponseEntity.ok()` – Returns 200.
- `ResponseEntity.created()` – Returns 201 and a Location header.
- `ResponseEntity.noContent()` – Returns 204.
- `ResponseEntity.notFound()` – Returns 404.

### In-Memory Storage

- Used `LinkedHashMap` to store book objects temporarily.
- Generated book IDs using an incrementing variable.
- No SQL or database connection is required for this hands-on.
- Data is lost when the Spring Boot application restarts.

### Search Using Query Parameters

Implemented book search using:
- Title
- Author ID

Example:

`GET /api/v1/books/search?title=Java`

`GET /api/v1/books/search?authorId=101`

### Content Negotiation

- Used the `Accept` header to request JSON or XML responses.
- Added the Jackson XML dependency.
- `application/json` requests JSON responses.
- `application/xml` requests XML responses.

### PATCH – Partial Update

- PATCH updates only selected fields.
- Created `BookPatchRequest` with nullable fields.
- The service updates only the fields provided by the client.
- Other existing book details remain unchanged.

Example request:

```json
{
  "price": 550.0
}
```

## 3. Project Structure

```text
books-api/
└── src/main/java/com/hcl/booksapi/
    ├── BooksApiApplication.java
    ├── controller/
    │   └── BookController.java
    ├── service/
    │   └── BookService.java
    ├── dto/
    │   ├── BookRequest.java
    │   ├── BookResponse.java
    │   └── BookPatchRequest.java
    └── model/
        └── Book.java
```

## 4. API Endpoints

Base URL: `http://localhost:8080/api/v1/books`

| Method | Endpoint | Operation |
|---|---|---|
| GET | `/` | Get all books |
| GET | `/{id}` | Get a book by ID |
| POST | `/` | Create a book |
| PUT | `/{id}` | Update all book details |
| PATCH | `/{id}` | Partially update a book |
| DELETE | `/{id}` | Delete a book |
| GET | `/search?title=Java` | Search books by title |
| GET | `/search?authorId=101` | Search books by author |

## 5. Testing

Tested API endpoints using Postman.

- Sent JSON request bodies.
- Tested GET, POST, PUT, PATCH and DELETE.
- Tested search using query parameters.
- Checked HTTP status codes.
- Tested JSON and XML response formats using the Accept header.

## 6. Key Takeaways

- Understood how a REST API works in Spring Boot.
- Learned the difference between PUT and PATCH.
- Understood the role of Controller, Service, Model and DTO.
- Learned how to handle request bodies, path variables and query parameters.
- Understood HTTP status codes and ResponseEntity.
- Learned content negotiation using JSON and XML.
- Understood temporary in-memory storage using Java collections.
- Practised API testing using Postman.

## 7. Tools and Technologies

- Java 21
- Spring Boot
- Maven
- Spring Web
- Jackson XML
- VS Code
- Postman

