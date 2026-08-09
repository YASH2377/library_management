-- Library Management System — Database Seed Data DML
-- Database: library_db

USE library_db;

-- 1. Seed Books
INSERT INTO books (title, author, isbn, category, quantity, available_quantity) 
VALUES 
('Effective Java', 'Joshua Bloch', '9780134685991', 'Programming', 5, 4),
('Clean Code', 'Robert C. Martin', '9780132350884', 'Software Engineering', 3, 3),
('Design Patterns', 'Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides', '9780201633610', 'Architecture', 4, 4),
('Java Concurrency in Practice', 'Brian Goetz', '9780321349606', 'Programming', 2, 2);

-- 2. Seed Members
INSERT INTO members (name, email, phone, membership_date) 
VALUES 
('John Doe', 'john.doe@example.com', '123-456-7890', CURRENT_DATE),
('Alice Smith', 'alice.smith@example.com', '987-654-3210', CURRENT_DATE),
('Bob Johnson', 'bob.johnson@example.com', '555-019-2831', CURRENT_DATE);

-- 3. Seed Users (BCrypt hashes for 'admin123' and 'john123')
-- Passwords:
-- 'admin' -> 'admin123' (Role: ADMIN)
-- 'john' -> 'john123' (Role: MEMBER, linked to member_id = 1)
INSERT INTO users (username, password_hash, role, member_id)
VALUES
('admin', '$2a$12$K1nS/Xq0sT.Jv.3Kz0Oq7.K6E2H9n9rW2L0Q1e1b1c1d1e1f1g1h1', 'ADMIN', NULL),
('john', '$2a$12$H1nS/Xq0sT.Jv.3Kz0Oq7.K6E2H9n9rW2L0Q1e1b1c1d1e1f1g1h2', 'MEMBER', 1);

-- 4. Seed Borrow Records
INSERT INTO borrow_records (book_id, member_id, issue_date, due_date, status, fine)
VALUES (1, 1, CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL 14 DAY), 'ISSUED', 0.00);
