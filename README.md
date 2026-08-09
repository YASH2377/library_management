# 📚 Library Management System (LMS)

> A lightweight, layered REST backend built from scratch using **Core Java 17**, **JDBC**, **MySQL**, and JDK's built-in **HttpServer**, operating strictly without frameworks like Spring Boot.

---

## 📌 Project Overview

The **Library Management System** is a modular backend application focused on implementing core software design patterns, layered architecture, and raw database connectivity using JDBC. It provides comprehensive management for library resources (Books and Members) via RESTful HTTP APIs.

### Key Highlights
* **Framework-Free**: Built strictly with Core Java 17, JDK `HttpServer`, and JDBC (no Spring Boot, Spring Data JPA, or Hibernate).
* **Layered Architecture**: Separation of concerns across Model, DAO, Controller, Utility, and Exception layers.
* **Prepared Statements**: Prevents SQL injection through prepared statements in JDBC.
* **REST APIs**: Complete CRUD endpoints for `/api/books` and `/api/members` returning structured JSON responses.
* **Domain Exceptions & Validation**: Clean error handling mapping domain exceptions to HTTP status codes (`400`, `404`, `409`, `500`).

---

## 🏗️ Project Architecture

```text
       Postman / HTTP Client
                 │
                 ▼
       JDK HttpServer (port 8080)
                 │
  ┌──────────────┼──────────────┐
  ▼              ▼              ▼
BookController MemberController BorrowController  (Controller Layer)
  │              │              │
  │              │              ▼
  │              │        BorrowService           (Service Layer - Transactions)
  │              │    (BorrowServiceImpl)
  │              │              │
  └──────────────┴───────┬──────┘
                         ▼
             BookDAO / MemberDAO / BorrowDAO      (DAO Layer)
                 │
                 ▼
          JDBC Driver & MySQL                     (Persistence Layer)
             (library_db)
```

---

## 🛠️ Technology Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Java 17 |
| **HTTP Server** | JDK `com.sun.net.httpserver.HttpServer` (Port 8080) |
| **Database** | MySQL 8.x |
| **Persistence** | JDBC (`java.sql.*`) with explicit Transaction Control (`commit`/`rollback`) |
| **JSON Serialization** | Jackson Databind (`2.17.0`) |
| **Driver** | `mysql-connector-j` (`8.3.0`) |
| **Build Tool** | Apache Maven |
| **Configuration** | `db.properties` |

---

## 📁 Directory Structure

```text
LMS/
├── database/
│   └── schema.sql                 # Database DDL script & seed data (books, members, borrow_records)
├── docs/
│   ├── PRD(1).md                  # Product Requirements Document
│   ├── api-testing-guide.md       # API cURL & Postman testing guide
│   ├── level1-code-review.md      # Level 1 architecture review & analysis
│   └── superpowers/plans/         # Implementation plans (e.g. 2026-08-09-borrowing-system.md)
├── postman/
│   └── library-api.json           # Postman Collection v2.1.0 (Books, Members, Borrowing)
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/library/
│   │   │       ├── config/        # Database Connection Manager
│   │   │       │   └── DatabaseConnection.java
│   │   │       ├── controller/    # HTTP Controllers
│   │   │       │   ├── BookController.java
│   │   │       │   ├── MemberController.java
│   │   │       │   └── BorrowController.java
│   │   │       ├── service/       # Service Layer & Transaction Management
│   │   │       │   ├── BorrowService.java
│   │   │       │   └── BorrowServiceImpl.java
│   │   │       ├── dao/           # Data Access Object Interfaces & Impl
│   │   │       │   ├── BookDAO.java
│   │   │       │   ├── BookDAOImpl.java
│   │   │       │   ├── MemberDAO.java
│   │   │       │   ├── MemberDAOImpl.java
│   │   │       │   ├── BorrowDAO.java
│   │   │       │   └── BorrowDAOImpl.java
│   │   │       ├── dto/           # Data Transfer Objects
│   │   │       │   └── BorrowRequest.java
│   │   │       ├── exception/     # Custom Domain Exceptions
│   │   │       │   ├── BookNotFoundException.java
│   │   │       │   ├── MemberNotFoundException.java
│   │   │       │   ├── BorrowRecordNotFoundException.java
│   │   │       │   ├── BookUnavailableException.java
│   │   │       │   ├── AlreadyReturnedException.java
│   │   │       │   ├── DuplicateEmailException.java
│   │   │       │   └── ValidationException.java
│   │   │       ├── model/         # Domain Models
│   │   │       │   ├── Book.java
│   │   │       │   ├── Member.java
│   │   │       │   └── BorrowRecord.java
│   │   │       ├── util/          # JSON & HTTP Response Utilities
│   │   │       │   ├── JsonUtil.java
│   │   │       │   └── HttpResponseUtil.java
│   │   │       └── Main.java      # Application Main & HttpServer Launcher
│   │   └── resources/
│   │       └── db.properties      # Database configuration
│   └── test/                      # Unit & Integration Tests
├── pom.xml                        # Maven Project Object Model
└── README.md                      # Project Documentation
```

---

## 📡 REST API Summary

### Books API (`/api/books`)
| Method | Endpoint | Action | Status Code |
| :--- | :--- | :--- | :--- |
| **GET** | `/api/books` | Get all books (supports `page`, `size`, `sort`, `order`) | `200 OK` |
| **GET** | `/api/books/search` | Search books by `title`, `author`, or `category` | `200 OK` |
| **GET** | `/api/books/{id}` | Get book by ID | `200 OK` / `404 Not Found` |
| **POST** | `/api/books` | Add new book | `201 Created` / `400 Bad Request` / `409 Conflict` |
| **PUT** | `/api/books/{id}` | Update book | `200 OK` / `404 Not Found` / `409 Conflict` |
| **DELETE** | `/api/books/{id}` | Delete book | `204 No Content` / `404 Not Found` |

### Members API (`/api/members`)
| Method | Endpoint | Action | Status Code |
| :--- | :--- | :--- | :--- |
| **GET** | `/api/members` | Get all members (supports `page`, `size`, `sort`, `order`) | `200 OK` |
| **GET** | `/api/members/search` | Search members by `name`, `email`, or `phone` | `200 OK` |
| **GET** | `/api/members/{id}` | Get member by ID | `200 OK` / `404 Not Found` |
| **POST** | `/api/members` | Register new member | `201 Created` / `400 Bad Request` / `409 Conflict` |
| **PUT** | `/api/members/{id}` | Update member | `200 OK` / `404 Not Found` / `409 Conflict` |
| **DELETE** | `/api/members/{id}` | Delete member | `204 No Content` / `404 Not Found` |

### Borrowing API (`/api/borrow`)
| Method | Endpoint | Action | Status Code |
| :--- | :--- | :--- | :--- |
| **POST** | `/api/borrow` | Issue a book to a member | `201 Created` / `400 Bad Request` / `404 Not Found` |
| **GET** | `/api/borrow` | Get all borrow records | `200 OK` |
| **GET** | `/api/borrow/{id}` | Get borrow record by ID | `200 OK` / `404 Not Found` |
| **PUT** | `/api/borrow/{id}/return` | Return a borrowed book | `200 OK` / `400 Bad Request` / `404 Not Found` |

---

## 📖 How Pagination (LIMIT & OFFSET) Works in MySQL

Pagination allows splitting large query results into manageable pages. In MySQL:

1. **`LIMIT`**: Specifies the maximum number of rows to return per page (`size`).
2. **`OFFSET`**: Specifies the starting row index to skip before returning results.

### Offset Calculation Formula
$$\text{offset} = (\text{page} - 1) \times \text{size}$$

* **Page 1** (10 records): `LIMIT 10 OFFSET 0` (rows 1 to 10)
* **Page 2** (10 records): `LIMIT 10 OFFSET 10` (rows 11 to 20)
* **Page 3** (10 records): `LIMIT 10 OFFSET 20` (rows 21 to 30)

### SQL Query Construction
```sql
SELECT * FROM books WHERE 1=1 AND LOWER(title) LIKE ? ORDER BY title ASC LIMIT ? OFFSET ?;
```

---

## 🛡️ Protection Against SQL Injection & Sorting Whitelisting

1. **Prepared Statements with Positional Placeholders (`?`)**:
   All user-supplied search parameters (`title`, `author`, `category`, `query`) and numeric pagination bounds (`LIMIT ? OFFSET ?`) are strictly bound using `PreparedStatement` setters (`stmt.setString(...)`, `stmt.setInt(...)`). This prevents SQL Injection by separating SQL syntax from user data.

2. **Whitelisting Column Names for Dynamic `ORDER BY`**:
   SQL prepared statements do NOT allow parameter binding (`?`) for SQL keywords or column names in `ORDER BY`. To prevent SQL Injection via `sort` or `order` URL parameters:
   ```java
   private static final Set<String> ALLOWED_BOOK_SORT_COLUMNS = Set.of(
       "id", "title", "author", "isbn", "category", "quantity", "available_quantity", "created_at"
   );
   
   String validSort = ALLOWED_BOOK_SORT_COLUMNS.contains(sort.toLowerCase()) ? sort.toLowerCase() : "id";
   String validOrder = "desc".equalsIgnoreCase(order) ? "DESC" : "ASC";
   ```

---

## ⚠️ Centralized Input Validation & Field-Level Error Format

When incoming requests fail validation rules (e.g. missing title, invalid email format, non-positive quantity), the API responds with HTTP 400 Bad Request and a structured JSON error body containing a field-level `errors` object:

```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "title": "Book title is required.",
    "quantity": "Quantity must be a positive integer (> 0)."
  }
}
```

---

## ⚡ JDBC Transaction Handling (Commit & Rollback)

In relational databases (MySQL), a transaction ensures that multiple multi-step SQL operations execute as a single atomic unit (**ACID compliance**). In Level 2, book issuing and returning require modifying both `borrow_records` and `books.available_quantity`.

### How Commit and Rollback Work in Core Java JDBC

1. **Auto-Commit Mode**:
   By default, JDBC connections operate with auto-commit enabled (`conn.getAutoCommit() == true`), meaning every SQL execution is committed immediately and independently.

2. **Starting a Transaction Boundary**:
   We start a transaction boundary in `BorrowServiceImpl` by turning off auto-commit:
   ```java
   Connection conn = DatabaseConnection.getConnection();
   conn.setAutoCommit(false);
   ```

3. **Commit (`conn.commit()`)**:
   When all operations in the business transaction succeed (e.g. validating book/member availability, saving `borrow_records`, and decrementing `books.available_quantity`), `conn.commit()` is called to permanently apply all modifications to MySQL:
   ```java
   conn.commit();
   ```

4. **Rollback (`conn.rollback()`)**:
   If any operation fails or throws an exception (e.g. `BookUnavailableException` or network failure), `conn.rollback()` is executed in the `catch` block to revert ALL changes back to their original state:
   ```java
   } catch (Exception e) {
       if (conn != null) {
           conn.rollback();
       }
       throw e;
   }
   ```

5. **Resource Cleanup**:
   In the `finally` block, we reset `conn.setAutoCommit(true)` and close the connection to return it cleanly:
   ```java
   } finally {
       if (conn != null) {
           conn.setAutoCommit(true);
           conn.close();
       }
   }
   ```

---

## 🚦 Getting Started

### Prerequisites

Ensure you have the following installed on your machine:
* [Java Development Kit (JDK) 17+](https://adoptium.net/)
* [Apache Maven 3.6+](https://maven.apache.org/)
* [MySQL Community Server 8.0+](https://dev.mysql.com/downloads/mysql/)

---

### 1. Database Setup

1. Start your local **MySQL Server** on port `3306`.
2. Import the schema script to create the `library_db` database and initial seed data:

   **PowerShell (Windows):**
   ```powershell
   Get-Content database/schema.sql | mysql -u root -p
   ```

   **CMD (Windows) / Bash (Linux/macOS):**
   ```bash
   mysql -u root -p < database/schema.sql
   ```

3. Update your database credentials in `src/main/resources/db.properties`:
   ```properties
   db.url=jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   db.user=root
   db.password=YOUR_MYSQL_PASSWORD
   db.driver=com.mysql.cj.jdbc.Driver
   ```

---

### 2. Running the Server

#### Option A: Using Maven Command Line
```bash
mvn clean compile exec:java
```

#### Option B: Using an IDE (IntelliJ IDEA / Eclipse / VS Code)
1. Open the project root folder `LMS` in your IDE.
2. Locate `src/main/java/com/library/Main.java`.
3. Right-click `Main.java` and select **Run 'Main.main()'**.

The server will start at `http://localhost:8080`.

---

### 3. Postman API Testing

1. Open Postman.
2. Click **Import** $\rightarrow$ select file [postman/library-api.json](file:///f:/LMS/postman/library-api.json).
3. Execute pre-configured requests for Books, Members, and Borrowing endpoints.

---

## 🚀 Development Roadmap

- [x] **Level 1: Foundation & Basic REST API (Completed)**
  - JDBC Connection Management (`DatabaseConnection`)
  - Domain Models (`Book`, `Member`)
  - DAO Layer CRUD operations (`BookDAOImpl`, `MemberDAOImpl`)
  - JDK `HttpServer` REST Controllers (`BookController`, `MemberController`)
  - JSON Request/Response Utilities (`JsonUtil`, `HttpResponseUtil`)
  - Custom Domain Exceptions (`BookNotFoundException`, `MemberNotFoundException`, `DuplicateEmailException`, `ValidationException`)
  - Postman v2.1.0 Collection ([library-api.json](file:///f:/LMS/postman/library-api.json))

- [x] **Level 2: Borrowing Management & Transactions (Completed)**
  - Domain Model & DTO (`BorrowRecord`, `BorrowRequest`)
  - Transactional DAO methods (`BorrowDAOImpl`, `BookDAOImpl`, `MemberDAOImpl`)
  - Service Layer (`BorrowService`, `BorrowServiceImpl`)
  - Borrow & Return Workflow with JDBC Transactions (`conn.setAutoCommit(false)`, `commit()`, `rollback()`)
  - Late Fine Calculation logic ($2/day)
  - REST Controller (`BorrowController` mapped to `/api/borrow`)
  - Custom Borrowing Exceptions (`BorrowRecordNotFoundException`, `BookUnavailableException`, `AlreadyReturnedException`)

- [ ] **Level 3: Portfolio Ready**
  - Token-based Authentication & Authorization (Roles: ADMIN, MEMBER)
  - Search, Category Filters, Pagination & Sorting
  - Automated Unit & Integration Tests
  - Dockerization & Production Deployment

---

## 📜 License

This project is open-source and available under the [MIT License](LICENSE).

