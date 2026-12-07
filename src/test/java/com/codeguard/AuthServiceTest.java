package com.codeguard;

import com.codeguard.dao.UserDAO;
import com.codeguard.model.User;
import com.codeguard.service.AuthService;
import com.codeguard.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserDAO userDAO;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userDAO);
    }

    @Test
    @DisplayName("1. Successful registration creates and saves user with hashed password")
    void testRegistrationSuccess() {
        when(userDAO.existsByUsername("alice_dev")).thenReturn(false);
        when(userDAO.existsByEmail("alice@example.com")).thenReturn(false);
        when(userDAO.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setUserId(1);
            user.setCreatedAt(Timestamp.from(Instant.now()));
            return user;
        });

        User registered = authService.register("alice_dev", "alice@example.com", "SecretPass123!", "SecretPass123!");

        assertNotNull(registered);
        assertEquals(1, registered.getUserId());
        assertEquals("alice_dev", registered.getUsername());
        assertEquals("alice@example.com", registered.getEmail());
        assertTrue(PasswordUtil.checkPassword("SecretPass123!", registered.getPasswordHash()));

        verify(userDAO).save(any(User.class));
    }

    @Test
    @DisplayName("2. Registration fails when password and confirmation mismatch")
    void testRegistrationPasswordConfirmationMismatch() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.register("alice_dev", "alice@example.com", "Password123!", "DifferentPass123!"));

        assertTrue(ex.getMessage().contains("Passwords do not match"));
        verify(userDAO, never()).save(any());
    }

    @Test
    @DisplayName("3. Registration fails on invalid email format")
    void testRegistrationInvalidEmail() {
        assertThrows(IllegalArgumentException.class, () ->
                authService.register("alice_dev", "invalid-email-address", "Password123!", "Password123!"));

        assertThrows(IllegalArgumentException.class, () ->
                authService.register("alice_dev", "alice@", "Password123!", "Password123!"));

        assertThrows(IllegalArgumentException.class, () ->
                authService.register("alice_dev", "@domain.com", "Password123!", "Password123!"));

        verify(userDAO, never()).save(any());
    }

    @Test
    @DisplayName("4. Registration fails on empty or whitespace inputs")
    void testRegistrationEmptyInputs() {
        // Empty username
        assertThrows(IllegalArgumentException.class, () ->
                authService.register("", "alice@example.com", "Password123!", "Password123!"));

        // Null username
        assertThrows(IllegalArgumentException.class, () ->
                authService.register(null, "alice@example.com", "Password123!", "Password123!"));

        // Empty email
        assertThrows(IllegalArgumentException.class, () ->
                authService.register("alice", "", "Password123!", "Password123!"));

        // Empty password
        assertThrows(IllegalArgumentException.class, () ->
                authService.register("alice", "alice@example.com", "", ""));
    }

    @Test
    @DisplayName("5. Registration fails when password is shorter than 8 characters")
    void testRegistrationPasswordTooShort() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.register("alice_dev", "alice@example.com", "Short1", "Short1"));

        assertTrue(ex.getMessage().contains("at least 8 characters"));
        verify(userDAO, never()).save(any());
    }

    @Test
    @DisplayName("6. Registration rejects duplicate username")
    void testRegistrationDuplicateUsername() {
        when(userDAO.existsByUsername("existing_user")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.register("existing_user", "new@example.com", "Password123!", "Password123!"));

        assertTrue(ex.getMessage().contains("Username is already taken"));
        verify(userDAO, never()).save(any());
    }

    @Test
    @DisplayName("7. Registration rejects duplicate email")
    void testRegistrationDuplicateEmail() {
        when(userDAO.existsByUsername("brand_new_user")).thenReturn(false);
        when(userDAO.existsByEmail("taken@example.com")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.register("brand_new_user", "taken@example.com", "Password123!", "Password123!"));

        assertTrue(ex.getMessage().contains("An account with this email already exists"));
        verify(userDAO, never()).save(any());
    }

    @Test
    @DisplayName("8. Successful login authenticates user and populates session")
    void testLoginSuccess() {
        String plainPassword = "MySecretPassword1!";
        String hash = PasswordUtil.hashPassword(plainPassword);
        User storedUser = new User(10, "bob_coder", "bob@example.com", hash, null, null);

        when(userDAO.findByUsernameOrEmail("bob_coder")).thenReturn(Optional.of(storedUser));

        User loggedIn = authService.login("bob_coder", plainPassword);

        assertNotNull(loggedIn);
        assertEquals("bob_coder", loggedIn.getUsername());
        assertEquals("bob@example.com", loggedIn.getEmail());
        assertTrue(authService.isLoggedIn());
        assertEquals(loggedIn, authService.getCurrentUser());
    }

    @Test
    @DisplayName("9. Login fails with generic error when account does not exist")
    void testLoginAccountNotFound() {
        when(userDAO.findByUsernameOrEmail("unknown_user")).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.login("unknown_user", "AnyPassword123!"));

        assertEquals("Invalid username/email or password.", ex.getMessage(),
                "Must use generic error message to prevent account enumeration");
        assertFalse(authService.isLoggedIn());
    }

    @Test
    @DisplayName("10. Login fails with generic error when password does not match")
    void testLoginWrongPassword() {
        String correctHash = PasswordUtil.hashPassword("CorrectPass123!");
        User storedUser = new User(10, "bob_coder", "bob@example.com", correctHash, null, null);

        when(userDAO.findByUsernameOrEmail("bob_coder")).thenReturn(Optional.of(storedUser));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.login("bob_coder", "WrongPassword999!"));

        assertEquals("Invalid username/email or password.", ex.getMessage(),
                "Must use generic error message to prevent account enumeration");
        assertFalse(authService.isLoggedIn());
    }

    @Test
    @DisplayName("11. Login rejects empty username/email or empty password")
    void testLoginEmptyInputs() {
        assertThrows(IllegalArgumentException.class, () -> authService.login("", "Password123!"));
        assertThrows(IllegalArgumentException.class, () -> authService.login("bob", ""));
    }

    @Test
    @DisplayName("12. Logout clears active session state")
    void testLogoutClearsSession() {
        String plainPassword = "Password123!";
        User storedUser = new User(5, "charlie", "charlie@example.com", PasswordUtil.hashPassword(plainPassword), null, null);
        when(userDAO.findByUsernameOrEmail("charlie")).thenReturn(Optional.of(storedUser));

        authService.login("charlie", plainPassword);
        assertTrue(authService.isLoggedIn());

        authService.logout();
        assertFalse(authService.isLoggedIn());
        assertNull(authService.getCurrentUser());
    }

    @Test
    @DisplayName("13. Built-in dummy user logs in without database lookup")
    void testBuiltInDummyUserLogin() {
        User loggedIn = authService.login("salman@gmail.com", "12345678");

        assertNotNull(loggedIn);
        assertEquals("salman", loggedIn.getUsername());
        assertEquals("salman@gmail.com", loggedIn.getEmail());
        assertTrue(authService.isLoggedIn());
        verify(userDAO, never()).findByUsernameOrEmail(anyString());
    }
}
