package com.codeguard;

import com.codeguard.config.DBConnection;
import com.codeguard.dao.UserDAO;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.User;
import com.codeguard.util.PasswordUtil;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserDAOTest {

    private static boolean usingH2Fallback = false;
    private UserDAO userDAO;

    @BeforeAll
    static void initDatabaseEnvironment() {
        if (!DBConnection.isAvailable()) {
            // MySQL server is not active on default host/port.
            // Switch to an embedded MySQL-compatible H2 database to verify full SQL semantics.
            System.out.println("[INFO] Live MySQL server not detected. Initializing embedded H2 test database (MySQL Mode)...");
            DBConnection.setCustomConfig(
                    "jdbc:h2:mem:codeguard_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
                    "sa",
                    ""
            );
            usingH2Fallback = true;
        } else {
            System.out.println("[INFO] Connected to active MySQL database: " + DBConnection.getDbUrl());
        }

        // Initialize schema for test execution
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    user_id INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) NOT NULL UNIQUE,
                    email VARCHAR(100) NOT NULL UNIQUE,
                    password_hash VARCHAR(255) NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);
        } catch (Exception e) {
            throw new RuntimeException("Failed to prepare test database schema", e);
        }
    }

    @AfterAll
    static void tearDown() {
        if (usingH2Fallback) {
            DBConnection.resetToDefaultConfig();
        }
    }

    @BeforeEach
    void setUp() {
        userDAO = new UserDAO();
        // Clean up test data between runs
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM users WHERE username LIKE 'test_%'");
        } catch (Exception ignored) {
        }
    }

    @Test
    @DisplayName("1. Database connection is active and valid")
    void testDatabaseConnection() throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            assertNotNull(conn, "Connection must not be null");
            assertTrue(conn.isValid(3), "Connection should be valid within timeout");
        }
    }

    @Test
    @DisplayName("2. User registration and retrieval by ID, username, and email")
    void testUserRegistrationAndRetrieval() {
        String plainPassword = "TestPassword123!";
        String hash = PasswordUtil.hashPassword(plainPassword);
        User newUser = new User("test_john", "test_john@example.com", hash);

        User saved = userDAO.save(newUser);
        assertNotNull(saved);
        assertTrue(saved.getUserId() > 0, "Generated user_id must be assigned");

        // Retrieve by ID
        Optional<User> byId = userDAO.findById(saved.getUserId());
        assertTrue(byId.isPresent());
        assertEquals("test_john", byId.get().getUsername());
        assertEquals("test_john@example.com", byId.get().getEmail());

        // Retrieve by Username
        Optional<User> byUsername = userDAO.findByUsername("test_john");
        assertTrue(byUsername.isPresent());
        assertEquals(saved.getUserId(), byUsername.get().getUserId());

        // Retrieve by Email
        Optional<User> byEmail = userDAO.findByEmail("test_john@example.com");
        assertTrue(byEmail.isPresent());
        assertEquals(saved.getUserId(), byEmail.get().getUserId());

        // Retrieve by either
        Optional<User> byEither = userDAO.findByUsernameOrEmail("test_john");
        assertTrue(byEither.isPresent());
        assertEquals(saved.getUserId(), byEither.get().getUserId());
    }

    @Test
    @DisplayName("3. Duplicate username is rejected by unique constraint")
    void testDuplicateUsernameRejection() {
        String hash = PasswordUtil.hashPassword("Password123!");
        User user1 = new User("test_unique_user", "test_user1@example.com", hash);
        User user2 = new User("test_unique_user", "test_user2@example.com", hash);

        userDAO.save(user1);
        assertThrows(DatabaseException.class, () -> userDAO.save(user2));
    }

    @Test
    @DisplayName("4. Duplicate email is rejected by unique constraint")
    void testDuplicateEmailRejection() {
        String hash = PasswordUtil.hashPassword("Password123!");
        User user1 = new User("test_user_a", "test_shared@example.com", hash);
        User user2 = new User("test_user_b", "test_shared@example.com", hash);

        userDAO.save(user1);
        assertThrows(DatabaseException.class, () -> userDAO.save(user2));
    }

    @Test
    @DisplayName("5. Correct password hash storage: plain text is never stored in DB")
    void testPasswordHashStorage() {
        String plainPassword = "RawSecretPassword!2026";
        String hash = PasswordUtil.hashPassword(plainPassword);
        User user = new User("test_security_check", "test_sec@example.com", hash);

        User saved = userDAO.save(user);
        Optional<User> retrieved = userDAO.findById(saved.getUserId());

        assertTrue(retrieved.isPresent());
        assertNotEquals(plainPassword, retrieved.get().getPasswordHash(), "Plaintext password must not be stored in DB");
        assertTrue(retrieved.get().getPasswordHash().startsWith("$2a$") ||
                   retrieved.get().getPasswordHash().startsWith("$2b$") ||
                   retrieved.get().getPasswordHash().startsWith("$2y$"), "Stored hash must be valid BCrypt format");
        assertTrue(PasswordUtil.checkPassword(plainPassword, retrieved.get().getPasswordHash()));
    }

    @Test
    @DisplayName("6. existsByUsername and existsByEmail return accurate booleans")
    void testExistsByUsernameAndEmail() {
        assertFalse(userDAO.existsByUsername("test_nonexistent"));
        assertFalse(userDAO.existsByEmail("test_nonexistent@example.com"));

        User user = new User("test_exists_check", "test_exists@example.com", PasswordUtil.hashPassword("Pass123!"));
        userDAO.save(user);

        assertTrue(userDAO.existsByUsername("test_exists_check"));
        assertTrue(userDAO.existsByEmail("test_exists@example.com"));
    }
}
