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

-- 3. Seed Borrow Records
INSERT INTO borrow_records (book_id, member_id, issue_date, due_date, status, fine)
VALUES (1, 1, CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL 14 DAY), 'ISSUED', 0.00);
