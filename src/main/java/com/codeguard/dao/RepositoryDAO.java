package com.codeguard.dao;

import com.codeguard.config.DBConnection;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Repository persistence.
 * Uses PreparedStatements and try-with-resources.
 */
public class RepositoryDAO {

    private static final String INSERT_REPO_SQL =
            "INSERT INTO repositories (user_id, repository_name, repository_owner, repository_url, local_path, branch_name, commit_hash, build_system) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SELECT_BY_ID_SQL =
            "SELECT repository_id, user_id, repository_name, repository_owner, repository_url, local_path, branch_name, commit_hash, build_system, created_at, updated_at " +
            "FROM repositories WHERE repository_id = ?";

    private static final String SELECT_BY_USER_ID_SQL =
            "SELECT repository_id, user_id, repository_name, repository_owner, repository_url, local_path, branch_name, commit_hash, build_system, created_at, updated_at " +
            "FROM repositories WHERE user_id = ? ORDER BY created_at DESC";

    private static final String SELECT_BY_USER_AND_URL_SQL =
            "SELECT repository_id, user_id, repository_name, repository_owner, repository_url, local_path, branch_name, commit_hash, build_system, created_at, updated_at " +
            "FROM repositories WHERE user_id = ? AND repository_url = ?";

    private static final String UPDATE_REPO_SQL =
            "UPDATE repositories SET branch_name = ?, commit_hash = ?, build_system = ?, updated_at = CURRENT_TIMESTAMP " +
            "WHERE repository_id = ?";

    private static final String DELETE_REPO_SQL =
            "DELETE FROM repositories WHERE repository_id = ?";

    /**
     * Saves a new repository record for an authenticated user.
     *
     * @param repo the Repository to persist
     * @return the saved Repository with generated ID
     * @throws DatabaseException if persistence fails or duplicate repository exists for user
     */
    public Repository save(Repository repo) throws DatabaseException {
        if (repo == null) {
            throw new IllegalArgumentException("Repository cannot be null.");
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_REPO_SQL, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, repo.getUserId());
            stmt.setString(2, repo.getRepositoryName());
            stmt.setString(3, repo.getRepositoryOwner());
            stmt.setString(4, repo.getRepositoryUrl());
            stmt.setString(5, repo.getLocalPath());
            stmt.setString(6, repo.getBranchName() != null ? repo.getBranchName() : "main");
            stmt.setString(7, repo.getCommitHash());
            stmt.setString(8, repo.getBuildSystem() != null ? repo.getBuildSystem() : "UNKNOWN");

            int affected = stmt.executeUpdate();
            if (affected == 0) {
                throw new DatabaseException("Saving repository failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    repo.setRepositoryId(generatedKeys.getInt(1));
                }
            }

            return findById(repo.getRepositoryId()).orElse(repo);

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062 || "23000".equals(e.getSQLState())) {
                throw new DatabaseException("This repository is already registered in your account.", e);
            }
            throw new DatabaseException("Failed to save repository: " + e.getMessage(), e);
        }
    }

    /**
     * Finds a repository by its unique primary key ID.
     */
    public Optional<Repository> findById(int repositoryId) throws DatabaseException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {

            stmt.setInt(1, repositoryId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToRepository(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query repository by ID: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves all repositories owned by a specific user.
     */
    public List<Repository> findByUserId(int userId) throws DatabaseException {
        List<Repository> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_USER_ID_SQL)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapResultSetToRepository(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query repositories for user " + userId + ": " + e.getMessage(), e);
        }
    }

    /**
     * Finds a repository by user ID and URL to check for duplicates.
     */
    public Optional<Repository> findByUserIdAndUrl(int userId, String repositoryUrl) throws DatabaseException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_USER_AND_URL_SQL)) {

            stmt.setInt(1, userId);
            stmt.setString(2, repositoryUrl);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToRepository(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query repository by user and URL: " + e.getMessage(), e);
        }
    }

    /**
     * Updates mutable branch, commit, and build system details.
     */
    public boolean update(Repository repo) throws DatabaseException {
        if (repo == null) return false;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_REPO_SQL)) {

            stmt.setString(1, repo.getBranchName());
            stmt.setString(2, repo.getCommitHash());
            stmt.setString(3, repo.getBuildSystem());
            stmt.setInt(4, repo.getRepositoryId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update repository: " + e.getMessage(), e);
        }
    }

    /**
     * Removes a repository database record.
     * Note: This does NOT delete the physical files from the local filesystem.
     */
    public boolean deleteById(int repositoryId) throws DatabaseException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_REPO_SQL)) {

            stmt.setInt(1, repositoryId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete repository record: " + e.getMessage(), e);
        }
    }

    private Repository mapResultSetToRepository(ResultSet rs) throws SQLException {
        return new Repository(
                rs.getInt("repository_id"),
                rs.getInt("user_id"),
                rs.getString("repository_name"),
                rs.getString("repository_owner"),
                rs.getString("repository_url"),
                rs.getString("local_path"),
                rs.getString("branch_name"),
                rs.getString("commit_hash"),
                rs.getString("build_system"),
                rs.getTimestamp("created_at"),
                rs.getTimestamp("updated_at")
        );
    }
}
