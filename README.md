# 📚 Library Management System (LMS) — Level 3 (Auth & RBAC)

> A lightweight, layered REST backend built from scratch using **Core Java 17**, **JDBC**, **MySQL**, and JDK's built-in **HttpServer**, operating strictly without frameworks like Spring Security, Spring Boot, or ORMs.

---

## 📌 Project Overview

The **Library Management System** is a modular backend application focused on implementing core software design patterns, a uniform layered architecture, raw database connectivity using JDBC, explicit transaction management (`commit`/`rollback`), and custom **JWT-based Authentication & Role-Based Access Control (RBAC)** without Spring Security.

### Key Highlights
* **Framework-Free Authentication & RBAC**: Custom security middleware ([SecurityHandler.java](file:///f:/LMS/src/main/java/com/library/security/SecurityHandler.java)) intercepting HTTP requests, validating JWT Bearer tokens, and enforcing `ADMIN` vs `MEMBER` role boundaries.
* **BCrypt Password Hashing**: Irreversible salted password hashing using BCrypt (Cost Factor 12) via [PasswordUtil.java](file:///f:/LMS/src/main/java/com/library/security/PasswordUtil.java). Passwords are NEVER stored in plain text.
* **Stateless JWT Tokens**: HMAC-SHA256 signed JSON Web Tokens issued by [JwtUtil.java](file:///f:/LMS/src/main/java/com/library/security/JwtUtil.java) with 24-hour expiration bounds.
* **Strict Layered Architecture**: Clear separation of concerns: `SecurityHandler` $\rightarrow$ `Controller` $\rightarrow$ `Service` $\rightarrow$ `DAO` $\rightarrow$ `MySQL`.
* **Explicit JDBC Transactions**: Atomic book issuing and returns using `setAutoCommit(false)`, `commit()`, and `rollback()`.
* **Prepared Statements & Column Whitelisting**: Positional SQL `?` placeholders and dynamic `ORDER BY` whitelist verification.
* **Automated Unit & Security Tests**: Built with **JUnit 5** and **Mockito 5** testing `AuthService`, `SecurityHandler`, `BookService`, `MemberService`, and `BorrowService`.

---

## 🏗️ Architecture & Authentication Flow

```text
       Postman / Client Request
                 │
                 ▼
       JDK HttpServer (port 8080)
                 │
                 ▼
          SecurityHandler (Authentication & RBAC Filter)
     ┌───────────┴───────────┐
     │ 1. Validate Token     │  401 Unauthorized (if missing/invalid JWT)
     │ 2. Check User Role    │  403 Forbidden (if MEMBER attempts ADMIN action)
     └───────────┬───────────┘
                 ▼ (Authorized)
  ┌──────────────┼──────────────┐
  ▼              ▼              ▼
AuthController BookController MemberController BorrowController (Controller Layer)
  │              │              │
  ▼              ▼              ▼
AuthService    BookService    MemberService  BorrowService      (Service Layer)
  │              │              │              │
  └──────────────┴───────┬──────┴──────────────┘
                         ▼
             UserDAO / BookDAO / MemberDAO / BorrowDAO          (DAO Layer)
                         │
                         ▼
                  JDBC & MySQL Database                         (Persistence Layer)
```

### Complete Authentication & Authorization Flow

1. **User Registration (`POST /api/auth/register`)**:
   Client submits `username`, `password`, `role` (`ADMIN` / `MEMBER`), and optional member details.
   The `AuthService` validates the input, ensures `username` uniqueness, hashes the raw password using `PasswordUtil` (BCrypt cost 12), saves the `User` record to MySQL, and returns a signed JWT token.

2. **User Login (`POST /api/auth/login`)**:
   Client submits `username` and `password`.
   `AuthService` fetches the `User` from the database and verifies the raw password against the stored BCrypt hash via `PasswordUtil.verifyPassword()`. If valid, it returns an `AuthResponse` containing a 24-hour JWT token.

3. **Protected API Request**:
   Client includes `Authorization: Bearer <token>` header in HTTP requests.
   `SecurityHandler` intercepts the request, verifies the JWT signature and expiration via `JwtUtil.validateToken()`, and extracts the `UserPrincipal` (`userId`, `username`, `role`).

4. **Role Enforcement**:
   - `ADMIN` role is required for write operations on Books (`POST`, `PUT`, `DELETE /api/books`), and all Member management (`/api/members`).
   - `MEMBER` or `ADMIN` role is permitted for Book reading (`GET /api/books`) and Borrowing operations (`/api/borrow`).
   - Requests failing token verification receive **`401 Unauthorized`**. Requests failing role checks receive **`403 Forbidden`**.

---

## 🔐 Password Hashing & Security Concepts

### Why Passwords Must NEVER Be Stored in Plain Text

1. **Database Breaches**: If an attacker gains read access to the database (via SQL Injection, backup exposure, or insider threat), plain-text passwords immediately compromise all user accounts across services.
2. **Reversible Encryption vs One-Way Hashing**: Standard encryption (AES, RSA) relies on a secret key. If the key is leaked, all passwords can be decrypted. One-way cryptographically secure hashing functions are irreversible by mathematical design.
3. **Rainbow Table Attacks & Salt**: Fast hashes (MD5, SHA-256) without unique salts are vulnerable to precomputed hash dictionary lookups (Rainbow Tables).
4. **BCrypt Adaptive Hashing**: BCrypt incorporates a cryptographically secure random 128-bit salt per password and an adjustable work factor (cost 12 = $2^{12} = 4096$ hashing rounds). This renders dictionary attacks and GPU brute-forcing computationally prohibitive.

---

## 🚨 Production Safety Warnings

> [!CAUTION]
> 1. **Transport Layer Security (HTTPS/TLS Mandatory)**: In this demo environment, HTTP is used for simplicity. In production, **HTTPS (TLS 1.3)** must be strictly enforced. Otherwise, JWT tokens and credentials sent in HTTP request headers can be intercepted over the network via Man-in-the-Middle (MitM) packet sniffing.
> 2. **JWT Secret Management**: The JWT signing key in `JwtUtil` defaults to a hardcoded fallback string for development. In production, inject a cryptographically random 256-bit secret string via environment variables (`System.getenv("JWT_SECRET")`).
> 3. **Token Revocation & Logout Strategy**: Stateless JWTs cannot be invalidated server-side prior to expiration without maintaining a token blacklist (e.g. in Redis) or using short-lived access tokens paired with refresh tokens.
> 4. **BCrypt Cost Scaling**: Cost factor 12 provides a ~250ms hashing delay on modern CPUs, balancing server throughput with brute-force defense. Re-evaluate cost factors periodically as hardware speeds advance.

---

## 🛠️ Technology Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Java 17 |
| **HTTP Server** | JDK `com.sun.net.httpserver.HttpServer` (Port 8080) |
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

### 2. Configure Credentials
Update `src/main/resources/db.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=YOUR_MYSQL_PASSWORD
db.driver=com.mysql.cj.jdbc.Driver
```

### 3. Run Unit & Security Tests
```bash
mvn test
```

### 4. Start the Application Server
```bash
mvn clean compile exec:java
```
The server starts at `http://localhost:8080`.

---

## ✅ Level 3 Completion Checklist

- [x] **`users` Table Schema**: Added DDL in `database/schema.sql` with foreign keys to `members`.
- [x] **User Registration & Login**: `POST /api/auth/register` and `POST /api/auth/login`.
- [x] **BCrypt Password Hashing**: Irreversible salted hashing via `PasswordUtil.java` (Cost 12). Plain-text passwords are never stored.
- [x] **Token-Based REST Auth**: Stateless JWT generation and verification via `JwtUtil.java`.
- [x] **Role-Based Access Control**: Enforced `ADMIN` vs `MEMBER` role boundaries.
- [x] **Separate Security Architecture**: Decoupled `SecurityHandler` middleware keeping auth out of controllers.
- [x] **HTTP Error Standard**: 401 Unauthorized for missing/invalid tokens; 403 Forbidden for unauthorized role access.
- [x] **Automated Unit & Security Tests**: 20 passing JUnit 5 & Mockito tests (`AuthServiceTest`, `SecurityHandlerTest`, `BookServiceTest`, `MemberServiceTest`, `BorrowServiceTest`).
- [x] **API Docs & Postman Collection**: Updated `docs/api.md` and `postman/library-api.json` for Level 3.
- [x] **Production Safety & Educational Guides**: Clear documentation of Auth Flow, Password Hashing, and Production Warnings.

---

## 📜 License

This project is open-source and available under the [MIT License](LICENSE).
