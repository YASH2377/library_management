# 📚 Library Management System (LMS) — Level 2 Backend

> A lightweight, layered REST backend built from scratch using **Core Java 17**, **JDBC**, **MySQL**, and JDK's built-in **HttpServer**, operating strictly without frameworks like Spring Boot or ORMs.

---

## 📌 Project Overview

The **Library Management System** is a modular backend application focused on implementing core software design patterns, a uniform layered architecture, raw database connectivity using JDBC, and explicit transaction management (`commit`/`rollback`). It provides comprehensive management for library resources (Books, Members, and Borrowing/Returning operations) via RESTful HTTP APIs.

### Key Highlights
* **Framework-Free**: Built strictly with Core Java 17, JDK `HttpServer`, and JDBC (no Spring Boot, Spring Data JPA, or Hibernate).
* **Strict Layered Architecture**: Clear separation of concerns: `Controller` (HTTP & Routing) $\rightarrow$ `Service` (Business Rules & Transactions) $\rightarrow$ `DAO` (JDBC & Prepared Statements) $\rightarrow$ `MySQL`.
* **Explicit JDBC Transactions**: Atomically updates `borrow_records` and `books.available_quantity` within a single connection boundary (`setAutoCommit(false)`, `commit()`, `rollback()`).
* **SQL Injection Prevention**: All queries use `PreparedStatement` positional placeholders (`?`). Dynamic sorting parameters use strict column whitelisting.
* **Pagination & Search**: Supports `LIMIT`/`OFFSET` pagination (`page`, `size`, `sort`, `order`) and partial search (`title`, `author`, `category`, `query`).
* **Centralized Field-Level Validation & Error Handling**: Returns standardized 400/404/409 JSON responses with field-specific `errors` maps.
* **Automated Unit Tests**: Built with **JUnit 5** and **Mockito 5** testing `BookService`, `MemberService`, and `BorrowService`.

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
  ▼              ▼              ▼
BookService    MemberService  BorrowService       (Service Layer - Business Logic & Transactions)
(BookServiceImpl) (MemberServiceImpl) (BorrowServiceImpl)
  │              │              │
  └──────────────┴───────┬──────┘
                         ▼
             BookDAO / MemberDAO / BorrowDAO      (DAO Layer - Prepared Statements)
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
| **Testing** | JUnit 5 Jupiter (`5.10.2`) + Mockito (`5.11.0`) |
| **Driver** | `mysql-connector-j` (`8.3.0`) |
| **Build Tool** | Apache Maven |
| **Configuration** | `db.properties` |

---

## 📁 Directory Structure

```text
LMS/
├── database/
│   ├── schema.sql                 # Pure DDL database schema (tables & indexes)
│   └── seed.sql                   # Sample DML seed data (books, members, borrow_records)
├── docs/
│   ├── api.md                     # Complete REST API Specification
│   ├── PRD(1).md                  # Product Requirements Document
│   └── superpowers/plans/         # Feature Implementation Plans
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
│   │   │       ├── service/       # Business Services & Transactions
│   │   │       │   ├── BookService.java
│   │   │       │   ├── BookServiceImpl.java
│   │   │       │   ├── MemberService.java
│   │   │       │   ├── MemberServiceImpl.java
│   │   │       │   ├── BorrowService.java
│   │   │       │   └── BorrowServiceImpl.java
│   │   │       ├── dao/           # Data Access Objects & JDBC
│   │   │       │   ├── BookDAO.java
│   │   │       │   ├── BookDAOImpl.java
│   │   │       │   ├── MemberDAO.java
│   │   │       │   ├── MemberDAOImpl.java
│   │   │       │   ├── BorrowDAO.java
│   │   │       │   └── BorrowDAOImpl.java
│   │   │       ├── dto/           # Data Transfer Objects
│   │   │       │   ├── PageResponse.java
│   │   │       │   └── BorrowRequest.java
│   │   │       ├── exception/     # Custom Domain Exceptions
│   │   │       │   ├── BookNotFoundException.java
│   │   │       │   ├── MemberNotFoundException.java
│   │   │       │   ├── BorrowRecordNotFoundException.java
│   │   │       │   ├── BookUnavailableException.java
│   │   │       │   ├── AlreadyReturnedException.java
│   │   │       │   ├── DuplicateIsbnException.java
│   │   │       │   ├── DuplicateEmailException.java
│   │   │       │   ├── InvalidQueryParamException.java
│   │   │       │   └── ValidationException.java
│   │   │       ├── model/         # Domain Models
│   │   │       │   ├── Book.java
│   │   │       │   ├── Member.java
│   │   │       │   └── BorrowRecord.java
│   │   │       ├── util/          # JSON, Query Parsing, & Response Utilities
│   │   │       │   ├── JsonUtil.java
│   │   │       │   ├── HttpQueryUtil.java
│   │   │       │   └── HttpResponseUtil.java
│   │   │       └── Main.java      # Application Main & HttpServer Launcher
│   │   └── resources/
│   │       └── db.properties      # Database credentials
│   └── test/                      # Unit & Integration Tests
│       └── java/com/library/service/
│           ├── BookServiceTest.java
│           ├── MemberServiceTest.java
│           └── BorrowServiceTest.java
├── pom.xml                        # Maven dependencies & build configuration
└── README.md                      # Project Documentation
```

---

## 📡 REST API Summary

Full endpoint specifications are documented in [docs/api.md](file:///f:/LMS/docs/api.md).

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

## ⚡ JDBC Transaction Handling (Commit & Rollback)

Multi-step database operations (issuing/returning books) require modifying both `borrow_records` and `books.available_quantity`. In `BorrowServiceImpl`:

1. **Transaction Start**: `conn.setAutoCommit(false);`
2. **Commit**: `conn.commit();` when all steps succeed.
3. **Rollback**: `conn.rollback();` in `catch` block if any exception occurs.
4. **Cleanup**: Restore `conn.setAutoCommit(true)` and close `conn` in `finally`.

---

## 🚦 Getting Started

### 1. Database Setup
Execute the DDL and DML scripts in MySQL:
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql
```

### 2. Configure Credentials
Update `src/main/resources/db.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=YOUR_MYSQL_PASSWORD
db.driver=com.mysql.cj.jdbc.Driver
```

### 3. Run Unit Tests
```bash
mvn test
```

### 4. Start the Application Server
```bash
mvn clean compile exec:java
```
The server starts at `http://localhost:8080`.

---

## ✅ Level 2 Completion Checklist

- [x] **Layered Architecture**: Uniform `Controller` $\rightarrow$ `Service` $\rightarrow$ `DAO` $\rightarrow$ `MySQL` structure across Books, Members, and Borrowing.
- [x] **Borrowing & Return Workflow**: Issue available books, verify member & stock, set issue/due dates, calculate late fines ($2/day), prevent duplicate returns.
- [x] **JDBC Transactions**: Multi-statement operations execute atomically with `commit()` and `rollback()`.
- [x] **Pagination & Search**: `LIMIT`/`OFFSET` pagination and partial term searching.
- [x] **SQL Injection Protection**: Prepared statements for values; Whitelisted column names for dynamic `ORDER BY`.
- [x] **Field-Level Validation & Standard Errors**: Consistent JSON error formatting with field-specific error maps.
- [x] **Unit Testing**: Suite of JUnit 5 and Mockito tests covering core service logic.
- [x] **Database Scripts**: Separated pure DDL (`database/schema.sql`) and sample seed data (`database/seed.sql`).
- [x] **API Documentation & Postman**: Full endpoint specification in `docs/api.md` and complete Postman v2.1.0 collection in `postman/library-api.json`.
- [x] **GitHub Readiness**: Clean commit history, zero build warnings/errors, and production-grade documentation.

---

## 📜 License

This project is open-source and available under the [MIT License](LICENSE).
