package com.codeguard.service;

import com.codeguard.dao.UserDAO;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.User;
import com.codeguard.util.PasswordUtil;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Service Layer handling Authentication, Registration, Input Validation,
 * and User Session management.
 */
public class AuthService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MIN_USERNAME_LENGTH = 3;
    private static final int MAX_USERNAME_LENGTH = 50;

    private static final String DUMMY_USERNAME = "salman";
    private static final String DUMMY_EMAIL = "salman@gmail.com";
    private static final String DUMMY_PASSWORD = "12345678";

    private final UserDAO userDAO;
    private User currentUser;

    public AuthService() {
        this(new UserDAO());
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Registers a new user account after validating all input criteria.
     *
     * @param username        chosen username (alphanumeric, 3-50 chars)
     * @param email           user's email address
     * @param password        plain text password (>= 8 characters)
     * @param confirmPassword matching password confirmation
     * @return the registered User entity
     * @throws IllegalArgumentException if validation fails
     * @throws DatabaseException        if database operation fails
     */
    public User register(String username, String email, String password, String confirmPassword) {
        validateRegistrationInputs(username, email, password, confirmPassword);

        String trimmedUsername = username.trim();
        String trimmedEmail = email.trim().toLowerCase();

        // Check for duplicates
        if (userDAO.existsByUsername(trimmedUsername)) {
            throw new IllegalArgumentException("Username is already taken. Please choose another.");
        }
        if (userDAO.existsByEmail(trimmedEmail)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        // Hash password with BCrypt
        String passwordHash = PasswordUtil.hashPassword(password);
        User newUser = new User(trimmedUsername, trimmedEmail, passwordHash);

        return userDAO.save(newUser);
    }

    /**
     * Authenticates a user using either their username or email address and password.
     * Protects account security by not revealing whether a user exists.
     *
     * @param identifier username or email
     * @param password   plain text password
     * @return the authenticated User entity
     * @throws IllegalArgumentException if inputs are invalid or credentials do not match
     * @throws DatabaseException        if database operation fails
     */
    public User login(String identifier, String password) {
        if (identifier == null || identifier.isBlank()) {
            throw new IllegalArgumentException("Username or email cannot be empty.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        String trimmedIdentifier = identifier.trim();

        // Built-in dummy user for offline/testing usage without MySQL
        if ((DUMMY_EMAIL.equalsIgnoreCase(trimmedIdentifier) || DUMMY_USERNAME.equalsIgnoreCase(trimmedIdentifier))
                && DUMMY_PASSWORD.equals(password)) {
            User dummyUser = new User(DUMMY_USERNAME, DUMMY_EMAIL, "");
            dummyUser.setUserId(1);
            this.currentUser = dummyUser;
            return dummyUser;
        }

        Optional<User> userOpt = userDAO.findByUsernameOrEmail(trimmedIdentifier);

        // Consistent error message to prevent account enumeration
        final String invalidCredentialsMsg = "Invalid username/email or password.";

        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException(invalidCredentialsMsg);
        }

        User user = userOpt.get();
        boolean passwordMatches = PasswordUtil.checkPassword(password, user.getPasswordHash());

        if (!passwordMatches) {
            throw new IllegalArgumentException(invalidCredentialsMsg);
        }

        this.currentUser = user;
        return user;
    }

    /**
     * Clears the current logged-in user session.
     */
    public void logout() {
        this.currentUser = null;
    }

    /**
     * Gets the currently authenticated user in this session.
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Checks if a user is currently authenticated.
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    private void validateRegistrationInputs(String username, String email, String password, String confirmPassword) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        String trimmedUser = username.trim();
        if (trimmedUser.length() < MIN_USERNAME_LENGTH || trimmedUser.length() > MAX_USERNAME_LENGTH) {
            throw new IllegalArgumentException(
                    "Username must be between " + MIN_USERNAME_LENGTH + " and " + MAX_USERNAME_LENGTH + " characters.");
        }
        if (!trimmedUser.matches("^[a-zA-Z0-9_.-]+$")) {
            throw new IllegalArgumentException("Username may only contain letters, numbers, periods, dashes, and underscores.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }
        String trimmedEmail = email.trim();
        if (!EMAIL_PATTERN.matcher(trimmedEmail).matches()) {
            throw new IllegalArgumentException("Invalid email format (e.g. user@example.com).");
        }

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters long.");
        }

        if (confirmPassword == null || !password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
    }
}
