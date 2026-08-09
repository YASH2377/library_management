# 📚 Library Management System (LMS) — Advanced Backend & Analytics

> A lightweight, layered REST backend built from scratch using **Core Java 17**, **JDBC**, **HikariCP**, **SLF4J**, **MySQL**, and JDK's built-in **HttpServer**, operating strictly without frameworks like Spring Security, Spring Boot, or ORMs.

---

## 📌 Project Overview

The **Library Management System** is an enterprise-grade modular backend application focused on software design patterns, a uniform layered architecture, raw database connectivity using JDBC, explicit transaction management (`commit`/`rollback`), **HikariCP connection pooling**, **externalized environment configuration**, **structured SLF4J logging**, **database audit logging**, **composite indexing & SQL query optimization**, and custom **JWT Authentication & RBAC**.

### Key Highlights
* **HikariCP Enterprise Connection Pooling**: Replaces raw `DriverManager` connections with `com.zaxxer:HikariCP:5.1.0` pool management for high-throughput, low-latency connection recycling.
* **Externalized Environment Configuration**: Centralized [AppConfig.java](file:///f:/LMS/src/main/java/com/library/config/AppConfig.java) with Environment Variable precedence (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `SERVER_PORT`, `FINE_PER_DAY`, `JWT_SECRET`) over `db.properties`.
* **Structured SLF4J & Audit Logging**: Zero `System.out`/`System.err` calls in production. Integrates SLF4J logger with `audit_logs` MySQL database table for security & operational tracking.
* **Database Optimization & Composite Indexing**: Explains 3NF schema design, range scan prevention, covering indexes (`idx_borrow_status_due_date`, `idx_borrow_member_status`, `idx_borrow_book_status`, `idx_books_category_title`).
* **Framework-Free Authentication & RBAC**: Custom security middleware ([SecurityHandler.java](file:///f:/LMS/src/main/java/com/library/security/SecurityHandler.java)) intercepting HTTP requests, validating JWT Bearer tokens, and enforcing `ADMIN` vs `MEMBER` role boundaries.
* **BCrypt Password Hashing**: Irreversible salted password hashing using BCrypt (Cost Factor 12) via [PasswordUtil.java](file:///f:/LMS/src/main/java/com/library/security/PasswordUtil.java).
* **Borrowing History JOINs & Advanced Reporting**: Dedicated endpoints for member/book borrowing histories (`SQL JOIN`) and analytics reports (`/api/reports/*`).
* **Automated Unit & Security Tests**: 26 passing JUnit 5 and Mockito tests (`ReportServiceTest`, `AuthServiceTest`, `SecurityHandlerTest`, `BookServiceTest`, `MemberServiceTest`, `BorrowServiceTest`).

---

## ⚡ Database Schema Analysis & Query Optimizations

### 1. Indexing Strategy & Design Rationale

| Index Name | Table | Columns | Query Optimization Rationale |
| :--- | :--- | :--- | :--- |
| `idx_borrow_status_due_date` | `borrow_records` | `(status, due_date)` | **Composite Index**: Accelerates overdue queries (`WHERE status = 'ISSUED' AND due_date < CURRENT_DATE`). Prevents full table scans on large borrowing record tables. |
| `idx_borrow_member_status` | `borrow_records` | `(member_id, status)` | **Covering / Filtering Index**: Speeds up member borrowing history lookups and active loan count aggregation. |
| `idx_borrow_book_status` | `borrow_records` | `(book_id, status)` | **Aggregate Index**: Accelerates book history JOINs and `GROUP BY book_id` reporting queries (`most-borrowed-books`). |
| `idx_books_category_title` | `books` | `(category, title)` | **Composite Search Index**: Enables fast filtering by category combined with title ordering without temporary filesort operations. |
| `idx_audit_timestamp` | `audit_logs` | `(timestamp)` | **Time-Range Index**: Accelerates audit log history retrieval and operational debugging. |

### 2. Database Normalization & Trade-offs (3NF)

* **3rd Normal Form Compliance**:
  - `books`, `members`, `users`, and `borrow_records` tables strictly maintain 3NF compliance.
  - Foreign key constraints enforce referential integrity (`borrow_records.book_id` $\rightarrow$ `books.id`, `borrow_records.member_id` $\rightarrow$ `members.id`).
* **Cached Counter Trade-off (`available_quantity`)**:
  - `available_quantity` in `books` acts as a denormalized cached state for instant availability checks ($O(1)$ lookup instead of expensive $O(N)$ aggregate subqueries).
  - Maintained under strict **JDBC Transactions** (`setAutoCommit(false)`, `commit()`, `rollback()`) to guarantee atomic quantity decrement/increment with borrow record creation/updating.

---

## 🛠️ Technology Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Java 17 |
| **HTTP Server** | JDK `com.sun.net.httpserver.HttpServer` (Default Port: 8080) |
| **Connection Pool** | HikariCP (`5.1.0`) |
| **Logging** | SLF4J (`2.0.12`) API + SimpleLogger (`2.0.12`) |
| **Password Hashing** | `at.favre.lib:bcrypt` (`0.10.2`) |
| **JWT Library** | `com.auth0:java-jwt` (`4.4.0`) |
| **Database** | MySQL 8.x |
| **Persistence** | JDBC (`java.sql.*`) with explicit Transaction Control (`commit`/`rollback`) |
| **Testing** | JUnit 5 Jupiter (`5.10.2`) + Mockito (`5.11.0`) |
| **Build Tool** | Apache Maven |

---

## 🚦 Getting Started

### 1. Database Setup
Execute DDL and DML scripts in MySQL:
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql
```

### 2. Environment Configuration
Environment variables automatically take precedence over `src/main/resources/db.properties`:
```bash
export DB_URL="jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USER="root"
export DB_PASSWORD="your_password"
export SERVER_PORT="8080"
export FINE_PER_DAY="2.00"
export JWT_SECRET="your-super-secret-jwt-key"
```

### 3. Run Unit & Integration Tests
```bash
mvn clean test
```

### 4. Start the Application Server
```bash
mvn clean compile exec:java
```
The server starts at `http://localhost:8080`.

---

## 📊 Endpoints Summary

- **Auth API**: `POST /api/auth/register`, `POST /api/auth/login`
- **Book API**: `GET /api/books`, `GET /api/books/search`, `GET /api/books/{id}`, `GET /api/books/{id}/borrow-history`, `POST /api/books`, `PUT /api/books/{id}`, `DELETE /api/books/{id}`
- **Member API**: `GET /api/members`, `GET /api/members/search`, `GET /api/members/{id}`, `GET /api/members/{id}/borrow-history`, `POST /api/members`, `PUT /api/members/{id}`, `DELETE /api/members/{id}`
- **Borrow API**: `POST /api/borrow`, `GET /api/borrow`, `GET /api/borrow/{id}`, `PUT /api/borrow/{id}/return`
- **Reports API**: `GET /api/reports/most-borrowed-books`, `GET /api/reports/currently-borrowed-books`, `GET /api/reports/overdue-books`, `GET /api/reports/total-active-members`

---

## 📜 License

This project is open-source and available under the [MIT License](LICENSE).
