# API Design Review – School Library

## 1. Objective

Design a RESTful API for a School Library Management System.

The API manages:
- Books
- Members
- Loans

The purpose is to understand REST resource naming, HTTP methods, status codes, idempotency and statelessness.

---

## 2. Resources

### 2.1 Books
Stores book information such as book ID, title, author and ISBN.

### 2.2 Members
Stores library member information such as member ID, name, email and phone number.

### 2.3 Loans
Stores borrowing information such as loan ID, book ID, member ID, issue date, due date and return status.

---

## 3. REST API Endpoint Design

### 3.1 Books API

| Operation | Method | Endpoint | Status Code |
|---|---|---|---|
| Get all books | GET | /api/v1/books | 200 |
| Get book by ID | GET | /api/v1/books/5 | 200 |
| Add a book | POST | /api/v1/books | 201 |
| Replace book | PUT | /api/v1/books/5 | 200 |
| Update book partially | PATCH | /api/v1/books/5 | 200 |
| Delete a book | DELETE | /api/v1/books/5 | 204 |

### 3.2 Members API

| Operation | Method | Endpoint | Status Code |
|---|---|---|---|
| Get all members | GET | /api/v1/members | 200 |
| Get member by ID | GET | /api/v1/members/10 | 200 |
| Register member | POST | /api/v1/members | 201 |
| Replace member | PUT | /api/v1/members/10 | 200 |
| Update member phone | PATCH | /api/v1/members/10 | 200 |
| Delete member | DELETE | /api/v1/members/10 | 204 |

### 3.3 Loans API

| Operation | Method | Endpoint | Status Code |
|---|---|---|---|
| Get all loans | GET | /api/v1/loans | 200 |
| Get loan by ID | GET | /api/v1/loans/20 | 200 |
| Borrow a book | POST | /api/v1/loans | 201 |
| Update loan details | PATCH | /api/v1/loans/20 | 200 |
| Return a book | PATCH | /api/v1/loans/20 | 200 |
| Delete a loan | DELETE | /api/v1/loans/20 | 204 |

Note: In a real library system, loan history should generally be preserved instead of physically deleting completed loan records.

---

## 4. Sample API Requests

### 4.1 Add a Book

Method: POST

Endpoint:
`POST /api/v1/books`

Request Body:

```json
{
  "title": "Java Programming",
  "author": "James Gosling",
  "isbn": "9781234567890"
}
```

Response: 201 Created

### 4.2 Update Member Phone Number

Method: PATCH

Endpoint:
`PATCH /api/v1/members/10`

Request Body:

```json
{
  "phone": "9876543210"
}
```

Response: 200 OK

### 4.3 Borrow a Book

Method: POST

Endpoint:
`POST /api/v1/loans`

Request Body:

```json
{
  "memberId": 10,
  "bookId": 5
}
```

Response: 201 Created

### 4.4 Return a Book

Method: PATCH

Endpoint:
`PATCH /api/v1/loans/20`

Request Body:

```json
{
  "status": "RETURNED"
}
```

Response: 200 OK

---

## 5. Common HTTP Error Status Codes

| Status Code | Meaning | Example |
|---|---|---|
| 400 | Bad Request | Invalid input |
| 401 | Unauthorized | Invalid authentication token |
| 403 | Forbidden | Insufficient permissions |
| 404 | Not Found | Book does not exist |
| 409 | Conflict | Duplicate ISBN |
| 422 | Unprocessable Entity | Borrowing limit exceeded |
| 429 | Too Many Requests | API rate limit exceeded |
| 500 | Internal Server Error | Unexpected server error |
| 503 | Service Unavailable | Service temporarily unavailable |

---

## 6. Critique of 10 Badly Designed Endpoints

| No. | Bad Endpoint | Correct Endpoint | Reason |
|---|---|---|---|
| 1 | GET /deleteBook?id=5 | DELETE /books/5 | GET should not delete |
| 2 | GET /getAllBooks | GET /books | Avoid verbs in URLs |
| 3 | POST /createMember | POST /members | POST creates a resource |
| 4 | GET /getBookById?id=5 | GET /books/5 | Use resource ID in path |
| 5 | POST /updateBook?id=5 | PUT /books/5 | PUT replaces the resource |
| 6 | POST /deleteMember?id=10 | DELETE /members/10 | Use DELETE for removal |
| 7 | GET /borrowBook?bookId=5&memberId=10 | POST /loans | Borrowing creates a loan |
| 8 | GET /books/CSE/page/0 | GET /books?category=CSE&page=0 | Use query parameters for filtering |
| 9 | GET /getMemberLoans?id=10 | GET /members/10/loans | Use nested resource naming |
| 10 | POST /returnBook?loanId=20 | PATCH /loans/20 | Update loan status using PATCH |

---

## 7. Practice Questions

### Question 1
Design the endpoint list for a school library.

Answer:
The resources are Books, Members and Loans. GET, POST, PUT, PATCH and DELETE are used according to the operation.

### Question 2
Is PUT or PATCH correct for changing only a student's phone? Why?

Answer:
PATCH is correct because it updates only a specific field without replacing the entire resource.

### Question 3
Why should DELETE be idempotent? What should the second DELETE return?

Answer:
DELETE should be idempotent so repeating the same request does not cause additional changes.

The first DELETE can return 204 No Content. The second DELETE can return 404 Not Found if the resource no longer exists. Both responses are compatible with idempotency.

---

## 8. REST Design Principles Applied

1. Use plural nouns for resource URLs.
2. Use HTTP methods to represent operations.
3. Use path parameters to identify resources.
4. Use query parameters for filtering and pagination.
5. Use API versioning such as /api/v1.
6. Follow correct HTTP status codes.
7. Maintain stateless communication.
8. Design idempotent operations wherever applicable.
9. Use consistent JSON naming conventions.
10. Provide meaningful error responses.

---

## 9. Conclusion

Designed a RESTful API for a School Library Management System.

Practised resource identification, endpoint naming, HTTP methods, status codes, idempotency and statelessness.

Reviewed 10 poorly designed endpoints and corrected them using REST design principles.