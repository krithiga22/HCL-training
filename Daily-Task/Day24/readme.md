# Day 24 – REST Design Principles

### 1. REST API
REST (Representational State Transfer) is an architectural style used to build APIs that allow applications to communicate using HTTP. REST APIs commonly exchange data in JSON format.

### 2. HTTP Methods
HTTP methods define the operation performed on a resource.

- **GET:** Retrieves data from the server.
- **POST:** Creates a new resource.
- **PUT:** Replaces an entire existing resource.
- **PATCH:** Updates specific fields of a resource.
- **DELETE:** Removes a resource.

### 3. Safe and Idempotent Methods
- **Safe:** A method is safe when it does not modify server resource state. Example: GET.
- **Idempotent:** Repeating the same request produces the same intended effect as performing it once. GET, PUT and DELETE are idempotent.

POST is generally not idempotent because repeated requests can create multiple resources.

### 4. HTTP Status Codes
Status codes indicate the result of an API request.

- **200 OK:** Request successful.
- **201 Created:** Resource successfully created.
- **204 No Content:** Successful request without a response body.
- **400 Bad Request:** Invalid request.
- **401 Unauthorized:** Authentication is missing or invalid.
- **403 Forbidden:** User does not have permission.
- **404 Not Found:** Requested resource does not exist.
- **409 Conflict:** Conflict with existing resource or state.
- **422 Unprocessable Entity:** Request violates a business rule.
- **429 Too Many Requests:** Rate limit exceeded.
- **500 Internal Server Error:** Unexpected server error.
- **503 Service Unavailable:** Service temporarily unavailable.

### 5. REST Resource Naming
REST APIs use resource-based URLs with plural nouns instead of action-based names.

Example:
- Good: `GET /students`
- Avoid: `GET /getAllStudents`

HTTP methods define the action, while URLs identify the resources.

### 6. Nested Resources and Query Parameters
Nested URLs represent relationships between resources.

Example: `GET /students/5/enrollments`

Query parameters are used for filtering and pagination.

Example: `GET /students?dept=IT&page=0&size=20`

### 7. API Versioning
API versioning helps manage changes without affecting existing clients.

Example: `/api/v1/students`

A new version can be introduced as `/api/v2/students`.

### 8. Statelessness
Statelessness means every request carries the information required to process it. The server does not depend on previous client session state. It helps with scalability and load balancing.

### 9. HATEOAS
HATEOAS (Hypermedia as the Engine of Application State) allows API responses to provide links to related resources and available actions, helping clients discover what they can do next.

### 10. API Design Review
Designed REST API endpoints for a School Library Management System with three resources: Books, Members and Loans.

Reviewed 10 poorly designed endpoints and corrected them using appropriate HTTP methods, resource naming and REST principles.

Also practised choosing between PUT and PATCH and understanding DELETE idempotency.

## Conclusion
Learned how to design consistent REST APIs using appropriate HTTP methods, resource URLs, status codes, idempotency and stateless communication.