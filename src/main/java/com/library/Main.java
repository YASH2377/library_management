package com.library;

import com.library.config.DatabaseConnection;
import com.library.dao.BookDAO;
import com.library.dao.BookDAOImpl;
import com.library.dao.MemberDAO;
import com.library.dao.MemberDAOImpl;
import com.library.model.Book;
import com.library.model.Member;

import java.sql.Connection;
import java.sql.Date;
import java.util.List;
import java.util.Optional;

/**
 * Standalone Level 1 Foundation Test Runner.
 * Executes database connection test and full CRUD lifecycle operations
 * for Book and Member entities.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   Library Management System — Level 1 Test Runner");
        System.out.println("==================================================");

        // 1. Test Database Connection
        System.out.println("\n[1] Testing Database Connection...");
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("--> Connection SUCCESSFUL to catalog: " + conn.getCatalog());
            }
        } catch (Exception e) {
            System.err.println("--> Connection FAILED: " + e.getMessage());
            System.err.println("Note: Ensure MySQL server is running and database 'library_db' exists.");
            System.err.println("You can configure database credentials in src/main/resources/db.properties.");
            return;
        }

        BookDAO bookDAO = new BookDAOImpl();
        MemberDAO memberDAO = new MemberDAOImpl();

        // 2. Book CRUD Operations
        System.out.println("\n[2] Testing Book CRUD Operations...");
        
        // CREATE
        Book newBook = new Book("Clean Code", "Robert C. Martin", "9780132350884", "Software Engineering", 3, 3);
        Book savedBook = bookDAO.save(newBook);
        System.out.println("--> [CREATE] Saved Book: " + savedBook);

        // READ ALL
        List<Book> allBooks = bookDAO.findAll();
        System.out.println("--> [READ ALL] Total Books in DB (" + allBooks.size() + "):");
        allBooks.forEach(b -> System.out.println("     - " + b));

        // READ BY ID & UPDATE
        Optional<Book> foundBookOpt = bookDAO.findById(savedBook.getId());
        if (foundBookOpt.isPresent()) {
            Book bookToUpdate = foundBookOpt.get();
            bookToUpdate.setCategory("Computer Science & Architecture");
            boolean updated = bookDAO.update(bookToUpdate);
            System.out.println("--> [UPDATE] Updated Book Category Success: " + updated);
        }

        // 3. Member CRUD Operations
        System.out.println("\n[3] Testing Member CRUD Operations...");
        
        // CREATE
        Member newMember = new Member("Alice Smith", "alice.smith@example.com", "987-654-3210", new Date(System.currentTimeMillis()));
        Member savedMember = memberDAO.save(newMember);
        System.out.println("--> [CREATE] Saved Member: " + savedMember);

        // READ ALL
        List<Member> allMembers = memberDAO.findAll();
        System.out.println("--> [READ ALL] Total Members in DB (" + allMembers.size() + "):");
        allMembers.forEach(m -> System.out.println("     - " + m));

        // 4. CLEANUP TEST ENTRIES
        System.out.println("\n[4] Cleaning up test records...");
        boolean bookDeleted = bookDAO.deleteById(savedBook.getId());
        boolean memberDeleted = memberDAO.deleteById(savedMember.getId());
        System.out.println("--> [DELETE] Deleted Test Book (ID: " + savedBook.getId() + "): " + bookDeleted);
        System.out.println("--> [DELETE] Deleted Test Member (ID: " + savedMember.getId() + "): " + memberDeleted);

        System.out.println("\n==================================================");
        System.out.println("   Level 1 Foundation Verification Complete!");
        System.out.println("==================================================");
    }
}
