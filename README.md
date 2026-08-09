# 📚 Library Management System (LMS) — Core Java Enterprise REST Backend

> A lightweight, layered REST backend built from scratch using **Core Java 17**, **JDBC**, **HikariCP**, **SLF4J**, **MySQL**, and JDK's built-in **HttpServer**, operating strictly without frameworks like Spring Security, Spring Boot, or ORMs.

---

## 📌 Project Overview

The **Library Management System** is an enterprise-grade modular backend application focused on software design patterns, a uniform layered architecture, raw database connectivity using JDBC, explicit transaction management (`commit`/`rollback`), **HikariCP connection pooling**, **externalized environment configuration**, **structured SLF4J logging**, **database audit logging**, **composite indexing & SQL query optimization**, **Docker containerization**, and custom **JWT Authentication & RBAC**.

### Key Highlights
* **Framework-Free Architecture**: Core Java 17 + JDBC + HikariCP + JDK `HttpServer`. Zero Spring or Hibernate magic.
* **HikariCP Connection Pooling**: High-throughput pool management via `com.zaxxer:HikariCP:5.1.0` in [DatabaseConnection.java](file:///f:/LMS/src/main/java/com/library/config/DatabaseConnection.java).
* **Externalized Environment Configuration**: Centralized [AppConfig.java](file:///f:/LMS/src/main/java/com/library/config/AppConfig.java) with Environment Variable precedence (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `SERVER_PORT`, `FINE_PER_DAY`, `JWT_SECRET`) over `db.properties`.
* **Structured SLF4J & Audit Logging**: Integrated SLF4J logger with `audit_logs` MySQL database table for security & operational tracking.
* **Database Optimization & Composite Indexing**: 3NF schema design, range scan prevention, covering indexes (`idx_borrow_status_due_date`, `idx_borrow_member_status`, `idx_borrow_book_status`, `idx_books_category_title`).
* **Authentication & RBAC**: Custom security middleware ([SecurityHandler.java](file:///f:/LMS/src/main/java/com/library/security/SecurityHandler.java)) validating JWT Bearer tokens and enforcing `ADMIN` vs `MEMBER` role boundaries.
* **BCrypt Password Hashing**: Irreversible salted password hashing using BCrypt (Cost Factor 12) via [PasswordUtil.java](file:///f:/LMS/src/main/java/com/library/security/PasswordUtil.java).
* **Borrowing History JOINs & Advanced Reporting**: Dedicated endpoints for member/book borrowing histories (`SQL JOIN`) and analytics reports (`/api/reports/*`).
* **Docker Containerization**: Multi-stage `Dockerfile` and `docker-compose.yml` orchestrating the Core Java REST API with MySQL 8.
* **Technical Interview Assets**: Includes a 5-minute live interview demo plan ([docs/interview_demo_plan.md](file:///f:/LMS/docs/interview_demo_plan.md)) and 10 deep-dive technical Q&As ([docs/interview_questions.md](file:///f:/LMS/docs/interview_questions.md)).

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
| **Containerization** | Docker + docker-compose |
| **Testing** | JUnit 5 Jupiter (`5.10.2`) + Mockito (`5.11.0`) |
| **Build Tool** | Apache Maven |

---

## 🚦 Getting Started & Deployment

### Option A: Local Deployment (Maven + MySQL)

1. **Database Setup**:
   Execute DDL and DML scripts in MySQL:
   ```bash
   mysql -u root -p < database/schema.sql
   mysql -u root -p < database/seed.sql
   ```

2. **Environment Configuration**:
   Environment variables automatically take precedence over `src/main/resources/db.properties`:
   ```bash
   export DB_URL="jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   export DB_USER="root"
   export DB_PASSWORD="your_password"
   export SERVER_PORT="8080"
   export FINE_PER_DAY="2.00"
   export JWT_SECRET="your-super-secret-jwt-key"
   ```

3. **Run Unit & Integration Tests**:
   ```bash
   mvn clean test
   ```

4. **Start Application Server**:
   ```bash
   mvn clean compile exec:java
   ```
   The server starts at `http://localhost:8080`.

---

### Option B: Docker Container Deployment

Run the complete multi-container stack (Core Java REST API + MySQL 8) with a single command:
```bash
docker-compose up --build
```

---

## 📊 Endpoints Summary

- **Auth API**: `POST /api/auth/register`, `POST /api/auth/login`
- **Book API**: `GET /api/books`, `GET /api/books/search`, `GET /api/books/{id}`, `GET /api/books/{id}/borrow-history`, `POST /api/books`, `PUT /api/books/{id}`, `DELETE /api/books/{id}`
- **Member API**: `GET /api/members`, `GET /api/members/search`, `GET /api/members/{id}`, `GET /api/members/{id}/borrow-history`, `POST /api/members`, `PUT /api/members/{id}`, `DELETE /api/members/{id}`
- **Borrow API**: `POST /api/borrow`, `GET /api/borrow`, `GET /api/borrow/{id}`, `PUT /api/borrow/{id}/return`
- **Reports API**: `GET /api/reports/most-borrowed-books`, `GET /api/reports/currently-borrowed-books`, `GET /api/reports/overdue-books`, `GET /api/reports/total-active-members`

---

## ✅ Feature Completion Checklist

| Level | Requirement / Feature | Status |
| :--- | :--- | :---: |
| **BASIC** | Layered Architecture (Controller $\rightarrow$ Service $\rightarrow$ DAO $\rightarrow$ Persistence) | **COMPLETED** |
| **BASIC** | Full CRUD on Books and Members | **COMPLETED** |
| **BASIC** | Database Schema (`books`, `members`) & Seed DML Scripts | **COMPLETED** |
| **BASIC** | Raw JDBC Connectivity (`java.sql.*`) | **COMPLETED** |
| **INTERMEDIATE** | Book & Member Multi-Field Search (`title`, `author`, `category`) | **COMPLETED** |
| **INTERMEDIATE** | SQL Pagination (`LIMIT` / `OFFSET`) & Dynamic Whitelisted Sorting | **COMPLETED** |
| **INTERMEDIATE** | Input Validation & Custom Exception Hierarchy | **COMPLETED** |
| **INTERMEDIATE** | Centralized JSON Error Handler & Consistent HTTP Status Codes | **COMPLETED** |
| **INTERMEDIATE** | SQL Injection Prevention via PreparedStatement | **COMPLETED** |
| **ADVANCED** | Complete Book Borrowing System & Due Date Calculation | **COMPLETED** |
| **ADVANCED** | Explicit JDBC Transactions (`setAutoCommit(false)`, `commit()`, `rollback()`) | **COMPLETED** |
| **ADVANCED** | Framework-Free JWT Authentication & Role-Based Access Control (RBAC) | **COMPLETED** |
| **ADVANCED** | BCrypt Salted Password Hashing (Cost Factor 12) | **COMPLETED** |
| **ADVANCED** | Enterprise HikariCP Connection Pooling (`com.zaxxer:HikariCP`) | **COMPLETED** |
| **ADVANCED** | Externalized AppConfig Manager (Environment Variables > `db.properties`) | **COMPLETED** |
| **ADVANCED** | Structured SLF4J Logging & `audit_logs` Database Audit Trail | **COMPLETED** |
| **ADVANCED** | SQL JOIN Borrowing History Endpoints (`/api/members/{id}/borrow-history`, `/api/books/{id}/borrow-history`) | **COMPLETED** |
| **ADVANCED** | Library Analytics & Reporting API (`/api/reports/*`) | **COMPLETED** |
| **ADVANCED** | Multi-Stage Dockerfile & `docker-compose.yml` Containerization | **COMPLETED** |
| **ADVANCED** | 5-Minute Technical Interview Live Demo Plan ([docs/interview_demo_plan.md](file:///f:/LMS/docs/interview_demo_plan.md)) | **COMPLETED** |
| **ADVANCED** | 10 Technical Interview Q&A Guide ([docs/interview_questions.md](file:///f:/LMS/docs/interview_questions.md)) | **COMPLETED** |

---

## 📜 License

This project is open-source and available under the [MIT License](LICENSE).
