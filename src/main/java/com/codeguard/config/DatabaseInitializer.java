package com.codeguard.config;

import com.codeguard.exception.DatabaseException;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Initializes and validates the CodeGuard database schema without deleting or overwriting user data.
 */
public class DatabaseInitializer {

    private static final Logger LOGGER = Logger.getLogger(DatabaseInitializer.class.getName());

    public static final String[] REQUIRED_TABLES = {
            "users",
            "repositories",
            "scans",
            "issues",
            "test_cases",
            "coverage_reports",
            "code_fixes",
            "dependency_vulnerabilities",
            "security_issues",
            "ai_interactions",
            "reports",
            "analysis_history"
    };

    /**
     * Initializes all database tables if they do not already exist.
     *
     * @return true if initialization was successful, false otherwise
     */
    public static boolean initializeSchema() {
        if (!DBConnection.isAvailable()) {
            LOGGER.warning("Database is currently unreachable. Skipping schema initialization.");
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Users
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    user_id INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) NOT NULL,
                    email VARCHAR(100) NOT NULL,
                    password_hash VARCHAR(255) NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    CONSTRAINT uq_users_username UNIQUE (username),
                    CONSTRAINT uq_users_email UNIQUE (email)
                );
            """);

            // 2. Repositories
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
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    CONSTRAINT fk_repos_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
                );
            """);

            // 3. Scans
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS scans (
                    scan_id INT AUTO_INCREMENT PRIMARY KEY,
                    repository_id INT NOT NULL,
                    scan_status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
                    total_files INT DEFAULT 0,
                    analyzed_files INT DEFAULT 0,
                    total_issues INT DEFAULT 0,
                    critical_count INT DEFAULT 0,
                    high_count INT DEFAULT 0,
                    medium_count INT DEFAULT 0,
                    low_count INT DEFAULT 0,
                    info_count INT DEFAULT 0,
                    quality_score DOUBLE DEFAULT 0.0,
                    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    completed_at TIMESTAMP NULL DEFAULT NULL,
                    CONSTRAINT fk_scans_repo FOREIGN KEY (repository_id) REFERENCES repositories(repository_id) ON DELETE CASCADE
                );
            """);

            // 4. Issues
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS issues (
                    issue_id INT AUTO_INCREMENT PRIMARY KEY,
                    scan_id INT NOT NULL,
                    file_path VARCHAR(500) NOT NULL,
                    line_number INT DEFAULT NULL,
                    column_number INT DEFAULT NULL,
                    rule_id VARCHAR(100) NOT NULL,
                    issue_type VARCHAR(50) NOT NULL,
                    severity VARCHAR(50) NOT NULL,
                    title VARCHAR(255) NOT NULL,
                    description TEXT NOT NULL,
                    evidence TEXT DEFAULT NULL,
                    recommendation TEXT DEFAULT NULL,
                    detection_source VARCHAR(50) NOT NULL DEFAULT 'JAVAPARSER',
                    confidence DOUBLE DEFAULT 1.0,
                    ai_explanation MEDIUMTEXT DEFAULT NULL,
                    CONSTRAINT fk_issues_scan FOREIGN KEY (scan_id) REFERENCES scans(scan_id) ON DELETE CASCADE
                );
            """);

            // 5. Test Cases
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS test_cases (
                    test_id INT AUTO_INCREMENT PRIMARY KEY,
                    repository_id INT NOT NULL,
                    scan_id INT DEFAULT NULL,
                    test_type VARCHAR(50) NOT NULL,
                    target_class VARCHAR(255) NOT NULL,
                    target_method VARCHAR(255) DEFAULT NULL,
                    test_name VARCHAR(255) NOT NULL,
                    input_parameters TEXT DEFAULT NULL,
                    expected_result TEXT DEFAULT NULL,
                    actual_result TEXT DEFAULT NULL,
                    test_status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
                    execution_time_ms BIGINT DEFAULT 0,
                    error_message TEXT DEFAULT NULL,
                    test_code MEDIUMTEXT DEFAULT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_tests_repo FOREIGN KEY (repository_id) REFERENCES repositories(repository_id) ON DELETE CASCADE
                );
            """);

            // 6. Coverage Reports
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS coverage_reports (
                    coverage_id INT AUTO_INCREMENT PRIMARY KEY,
                    repository_id INT NOT NULL,
                    scan_id INT DEFAULT NULL,
                    line_coverage DOUBLE DEFAULT 0.00,
                    branch_coverage DOUBLE DEFAULT 0.00,
                    instruction_coverage DOUBLE DEFAULT 0.00,
                    method_coverage DOUBLE DEFAULT 0.00,
                    class_coverage DOUBLE DEFAULT 0.00,
                    total_lines INT DEFAULT 0,
                    covered_lines INT DEFAULT 0,
                    total_branches INT DEFAULT 0,
                    covered_branches INT DEFAULT 0,
                    uncovered_methods TEXT DEFAULT NULL,
                    ai_recommendations TEXT DEFAULT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_coverage_repo FOREIGN KEY (repository_id) REFERENCES repositories(repository_id) ON DELETE CASCADE
                );
            """);

            // 7. Code Fixes
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS code_fixes (
                    fix_id INT AUTO_INCREMENT PRIMARY KEY,
                    issue_id INT DEFAULT NULL,
                    repository_id INT NOT NULL,
                    file_path VARCHAR(500) NOT NULL,
                    original_code MEDIUMTEXT NOT NULL,
                    suggested_code MEDIUMTEXT NOT NULL,
                    diff_content MEDIUMTEXT DEFAULT NULL,
                    fix_description TEXT DEFAULT NULL,
                    approval_status VARCHAR(50) DEFAULT 'PENDING',
                    validation_status VARCHAR(50) DEFAULT 'NOT_TESTED',
                    validation_details TEXT DEFAULT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_fixes_repo FOREIGN KEY (repository_id) REFERENCES repositories(repository_id) ON DELETE CASCADE
                );
            """);

            // 8. Dependency Vulnerabilities
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS dependency_vulnerabilities (
                    vuln_id INT AUTO_INCREMENT PRIMARY KEY,
                    repository_id INT NOT NULL,
                    scan_id INT DEFAULT NULL,
                    dependency_name VARCHAR(255) NOT NULL,
                    group_id VARCHAR(255) DEFAULT NULL,
                    artifact_id VARCHAR(255) DEFAULT NULL,
                    current_version VARCHAR(100) NOT NULL,
                    vulnerability_id VARCHAR(100) NOT NULL,
                    severity VARCHAR(50) NOT NULL,
                    cvss_score DOUBLE DEFAULT 0.0,
                    description TEXT NOT NULL,
                    affected_version_range VARCHAR(255) DEFAULT NULL,
                    recommended_version VARCHAR(100) DEFAULT NULL,
                    source VARCHAR(50) DEFAULT 'OSV',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_dep_repo FOREIGN KEY (repository_id) REFERENCES repositories(repository_id) ON DELETE CASCADE
                );
            """);

            // 9. Security Issues
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS security_issues (
                    security_id INT AUTO_INCREMENT PRIMARY KEY,
                    repository_id INT NOT NULL,
                    scan_id INT DEFAULT NULL,
                    file_path VARCHAR(500) NOT NULL,
                    line_number INT DEFAULT NULL,
                    category VARCHAR(100) NOT NULL,
                    severity VARCHAR(50) NOT NULL,
                    title VARCHAR(255) NOT NULL,
                    description TEXT NOT NULL,
                    evidence TEXT DEFAULT NULL,
                    remediation TEXT DEFAULT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_sec_repo FOREIGN KEY (repository_id) REFERENCES repositories(repository_id) ON DELETE CASCADE
                );
            """);

            // 10. AI Interactions
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS ai_interactions (
                    interaction_id INT AUTO_INCREMENT PRIMARY KEY,
                    user_id INT NOT NULL,
                    repository_id INT DEFAULT NULL,
                    interaction_type VARCHAR(50) NOT NULL,
                    provider VARCHAR(50) NOT NULL,
                    model_used VARCHAR(100) NOT NULL,
                    prompt_text MEDIUMTEXT NOT NULL,
                    response_text MEDIUMTEXT NOT NULL,
                    latency_ms BIGINT DEFAULT 0,
                    success BOOLEAN DEFAULT TRUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_ai_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
                );
            """);

            // 11. Reports
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS reports (
                    report_id INT AUTO_INCREMENT PRIMARY KEY,
                    repository_id INT NOT NULL,
                    user_id INT NOT NULL,
                    report_type VARCHAR(50) NOT NULL,
                    format VARCHAR(20) NOT NULL,
                    file_name VARCHAR(255) NOT NULL,
                    file_path VARCHAR(500) NOT NULL,
                    quality_score DOUBLE DEFAULT 0.0,
                    summary TEXT DEFAULT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_rep_repo FOREIGN KEY (repository_id) REFERENCES repositories(repository_id) ON DELETE CASCADE,
                    CONSTRAINT fk_rep_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
                );
            """);

            // 12. Analysis History
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS analysis_history (
                    history_id INT AUTO_INCREMENT PRIMARY KEY,
                    repository_id INT NOT NULL,
                    scan_id INT NOT NULL,
                    commit_hash VARCHAR(64) DEFAULT NULL,
                    total_issues INT DEFAULT 0,
                    critical_issues INT DEFAULT 0,
                    security_issues INT DEFAULT 0,
                    test_cases_count INT DEFAULT 0,
                    coverage_percent DOUBLE DEFAULT 0.0,
                    quality_score DOUBLE DEFAULT 0.0,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    CONSTRAINT fk_hist_repo FOREIGN KEY (repository_id) REFERENCES repositories(repository_id) ON DELETE CASCADE,
                    CONSTRAINT fk_hist_scan FOREIGN KEY (scan_id) REFERENCES scans(scan_id) ON DELETE CASCADE
                );
            """);

            LOGGER.info("Database schema validated and initialized successfully.");
            return true;
        } catch (SQLException | DatabaseException e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize database schema: " + e.getMessage(), e);
            return false;
        }
    }

    /**
     * Inspects which tables currently exist in the active database.
     */
    public static Set<String> getExistingTables() {
        Set<String> tables = new HashSet<>();
        try (Connection conn = DBConnection.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            try (ResultSet rs = meta.getTables(null, null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    tables.add(rs.getString("TABLE_NAME").toLowerCase());
                }
            }
        } catch (Exception e) {
            LOGGER.warning("Could not read table metadata: " + e.getMessage());
        }
        return tables;
    }
}
