package com.codeguard.dao;

import com.codeguard.config.DBConnection;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

/**
 * Data Access Object for User persistence.
 * Uses PreparedStatements and try-with-resources for safe database interactions.
 */
public class UserDAO {

    private static final String INSERT_USER_SQL =
            "INSERT INTO users (username, email, password_hash) VALUES (?, ?, ?)";

    private static final String SELECT_BY_ID_SQL =
            "SELECT user_id, username, email, password_hash, created_at, updated_at FROM users WHERE user_id = ?";

    private static final String SELECT_BY_USERNAME_SQL =
            "SELECT user_id, username, email, password_hash, created_at, updated_at FROM users WHERE username = ?";

    private static final String SELECT_BY_EMAIL_SQL =
            "SELECT user_id, username, email, password_hash, created_at, updated_at FROM users WHERE email = ?";

    private static final String SELECT_BY_USERNAME_OR_EMAIL_SQL =
            "SELECT user_id, username, email, password_hash, created_at, updated_at FROM users WHERE username = ? OR email = ?";

    private static final String COUNT_BY_USERNAME_SQL =
            "SELECT COUNT(*) FROM users WHERE username = ?";

    private static final String COUNT_BY_EMAIL_SQL =
            "SELECT COUNT(*) FROM users WHERE email = ?";

    /**
     * Persists a new user record in the database.
     *
     * @param user the User to save
     * @return the saved User with generated user_id and timestamps populated
     * @throws DatabaseException if an error occurs during insertion
     */
    public User save(User user) throws DatabaseException {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_USER_SQL, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPasswordHash());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DatabaseException("Creating user failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    user.setUserId(generatedKeys.getInt(1));
                } else {
                    throw new DatabaseException("Creating user failed, no ID obtained.");
                }
            }

            // Retrieve populated timestamps
            return findById(user.getUserId()).orElse(user);

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062 || "23000".equals(e.getSQLState())) {
                throw new DatabaseException("User with this username or email already exists.", e);
            }
            throw new DatabaseException("Failed to save user: " + e.getMessage(), e);
        }
    }

    /**
     * Finds a user by their unique primary key ID.
     */
    public Optional<User> findById(int userId) throws DatabaseException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query user by ID: " + e.getMessage(), e);
        }
    }

    /**
     * Finds a user by username.
     */
    public Optional<User> findByUsername(String username) throws DatabaseException {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_USERNAME_SQL)) {

            stmt.setString(1, username.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query user by username: " + e.getMessage(), e);
        }
    }

    /**
     * Finds a user by email address.
     */
    public Optional<User> findByEmail(String email) throws DatabaseException {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_EMAIL_SQL)) {

            stmt.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query user by email: " + e.getMessage(), e);
        }
    }

    /**
     * Finds a user matching either username or email address.
     */
    public Optional<User> findByUsernameOrEmail(String identifier) throws DatabaseException {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }

        String trimmed = identifier.trim();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_USERNAME_OR_EMAIL_SQL)) {

            stmt.setString(1, trimmed);
            stmt.setString(2, trimmed.toLowerCase());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query user: " + e.getMessage(), e);
        }
    }

    /**
     * Checks if a user already exists with the given username.
     */
    public boolean existsByUsername(String username) throws DatabaseException {
        if (username == null || username.isBlank()) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_BY_USERNAME_SQL)) {

            stmt.setString(1, username.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to check username existence: " + e.getMessage(), e);
        }
    }

    /**
     * Checks if a user already exists with the given email address.
     */
    public boolean existsByEmail(String email) throws DatabaseException {
        if (email == null || email.isBlank()) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_BY_EMAIL_SQL)) {

            stmt.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to check email existence: " + e.getMessage(), e);
        }
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getTimestamp("created_at"),
                rs.getTimestamp("updated_at")
        );
    }
}
