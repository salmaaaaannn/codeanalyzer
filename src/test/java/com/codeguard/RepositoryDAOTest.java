package com.codeguard;

import com.codeguard.config.DBConnection;
import com.codeguard.dao.RepositoryDAO;
import com.codeguard.dao.UserDAO;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.Repository;
import com.codeguard.model.User;
import com.codeguard.util.PasswordUtil;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoryDAOTest {

    private static boolean usingH2Fallback = false;
    private static int testUserId;
    private RepositoryDAO repositoryDAO;

    @BeforeAll
    static void initDatabaseEnvironment() {
        if (!DBConnection.isAvailable()) {
            DBConnection.setCustomConfig(
                    "jdbc:h2:mem:codeguard_repo_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
                    "sa",
                    ""
            );
            usingH2Fallback = true;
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

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS repositories (
                    repository_id INT AUTO_INCREMENT PRIMARY KEY,
                    user_id INT NOT NULL,
                    repository_name VARCHAR(150) NOT NULL,
                    repository_owner VARCHAR(100) NOT NULL,
                    repository_url VARCHAR(500) NOT NULL,
                    local_path VARCHAR(500) NOT NULL,
                    branch_name VARCHAR(100) NOT NULL DEFAULT 'main',
                    commit_hash VARCHAR(64) DEFAULT NULL,
                    build_system VARCHAR(50) DEFAULT 'UNKNOWN',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_repos_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
                    CONSTRAINT uq_user_repo_url UNIQUE (user_id, repository_url)
                );
            """);

            // Create a test user for foreign key
            UserDAO userDAO = new UserDAO();
            Optional<User> existing = userDAO.findByUsername("repo_test_user");
            if (existing.isPresent()) {
                testUserId = existing.get().getUserId();
            } else {
                User saved = userDAO.save(new User("repo_test_user", "repotest@example.com", PasswordUtil.hashPassword("Pass123!")));
                testUserId = saved.getUserId();
            }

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
        repositoryDAO = new RepositoryDAO();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM repositories WHERE user_id = " + testUserId);
        } catch (Exception ignored) {
        }
    }

    @Test
    @DisplayName("15. Repository insertion, retrieval by ID, and user-scoped list retrieval")
    void testSaveAndRetrieveRepository() {
        Repository repo = new Repository(testUserId, "guava", "google", "https://github.com/google/guava.git", "/tmp/guava");
        repo.setBranchName("master");
        repo.setCommitHash("1234567890abcdef1234567890abcdef12345678");
        repo.setBuildSystem("MAVEN");

        Repository saved = repositoryDAO.save(repo);
        assertNotNull(saved);
        assertTrue(saved.getRepositoryId() > 0, "Repository ID should be generated");

        // Retrieve by ID
        Optional<Repository> byId = repositoryDAO.findById(saved.getRepositoryId());
        assertTrue(byId.isPresent());
        assertEquals("guava", byId.get().getRepositoryName());
        assertEquals("google", byId.get().getRepositoryOwner());
        assertEquals("MAVEN", byId.get().getBuildSystem());

        // Retrieve by User ID
        List<Repository> userRepos = repositoryDAO.findByUserId(testUserId);
        assertEquals(1, userRepos.size());
        assertEquals(saved.getRepositoryId(), userRepos.get(0).getRepositoryId());

        // Retrieve by User ID + URL
        Optional<Repository> byUrl = repositoryDAO.findByUserIdAndUrl(testUserId, "https://github.com/google/guava.git");
        assertTrue(byUrl.isPresent());
        assertEquals(saved.getRepositoryId(), byUrl.get().getRepositoryId());
    }

    @Test
    @DisplayName("16. Duplicate repository insertion for the same user is rejected")
    void testDuplicateRepositoryRejected() {
        Repository repo1 = new Repository(testUserId, "sample", "owner", "https://github.com/owner/sample.git", "/tmp/sample1");
        Repository repo2 = new Repository(testUserId, "sample", "owner", "https://github.com/owner/sample.git", "/tmp/sample2");

        repositoryDAO.save(repo1);
        assertThrows(DatabaseException.class, () -> repositoryDAO.save(repo2));
    }

    @Test
    @DisplayName("17. Updating branch and commit hash persists changes to database")
    void testUpdateRepository() {
        Repository repo = new Repository(testUserId, "app", "owner", "https://github.com/owner/app.git", "/tmp/app");
        Repository saved = repositoryDAO.save(repo);

        saved.setBranchName("develop");
        saved.setCommitHash("new_hash_987654321");
        saved.setBuildSystem("GRADLE");

        boolean updated = repositoryDAO.update(saved);
        assertTrue(updated);

        Optional<Repository> reloaded = repositoryDAO.findById(saved.getRepositoryId());
        assertTrue(reloaded.isPresent());
        assertEquals("develop", reloaded.get().getBranchName());
        assertEquals("new_hash_987654321", reloaded.get().getCommitHash());
        assertEquals("GRADLE", reloaded.get().getBuildSystem());
    }

    @Test
    @DisplayName("18. Deleting repository by ID removes database record")
    void testDeleteRepository() {
        Repository repo = new Repository(testUserId, "to_delete", "owner", "https://github.com/owner/to_delete.git", "/tmp/del");
        Repository saved = repositoryDAO.save(repo);

        boolean deleted = repositoryDAO.deleteById(saved.getRepositoryId());
        assertTrue(deleted);

        Optional<Repository> reloaded = repositoryDAO.findById(saved.getRepositoryId());
        assertFalse(reloaded.isPresent());
    }
}
