-- =====================================================================
-- CodeGuard Complete Database Initialization Script
-- Database Name: codeguard_db
-- Target: MySQL 8.0+ / H2 In-Memory Compatibility
-- =====================================================================

CREATE DATABASE IF NOT EXISTS codeguard_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE codeguard_db;

-- =====================================================================
-- 1. Table: users (Authentication & Multi-User Isolation)
-- =====================================================================
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);

-- =====================================================================
-- 2. Table: repositories (Cloned GitHub Repositories)
-- =====================================================================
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
    CONSTRAINT fk_repos_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT uq_user_repo_url UNIQUE (user_id, repository_url)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_repos_user_id ON repositories(user_id);
CREATE INDEX idx_repos_name ON repositories(repository_name);

-- =====================================================================
-- 3. Table: scans (Static Analysis Execution Sessions)
-- =====================================================================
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_scans_repo_id ON scans(repository_id);
CREATE INDEX idx_scans_status ON scans(scan_status);

-- =====================================================================
-- 4. Table: issues (AST Static Analysis Bug & Smell Findings)
-- =====================================================================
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_issues_scan_id ON issues(scan_id);
CREATE INDEX idx_issues_severity ON issues(severity);
CREATE INDEX idx_issues_rule ON issues(rule_id);

-- =====================================================================
-- 5. Table: test_cases (Black Box & AI Test Generation Executions)
-- =====================================================================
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_tests_repo_id ON test_cases(repository_id);
CREATE INDEX idx_tests_status ON test_cases(test_status);

-- =====================================================================
-- 6. Table: coverage_reports (White Box & JaCoCo Coverage Results)
-- =====================================================================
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_coverage_repo_id ON coverage_reports(repository_id);

-- =====================================================================
-- 7. Table: code_fixes (AI Code Cleaning, Refactoring & Validation)
-- =====================================================================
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_fixes_repo_id ON code_fixes(repository_id);
CREATE INDEX idx_fixes_status ON code_fixes(approval_status);

-- =====================================================================
-- 8. Table: dependency_vulnerabilities (OWASP & OSV Dependency CVEs)
-- =====================================================================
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_dep_repo_id ON dependency_vulnerabilities(repository_id);
CREATE INDEX idx_dep_severity ON dependency_vulnerabilities(severity);

-- =====================================================================
-- 9. Table: security_issues (Source Code Security Vulnerabilities)
-- =====================================================================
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_sec_repo_id ON security_issues(repository_id);
CREATE INDEX idx_sec_category ON security_issues(category);
CREATE INDEX idx_sec_severity ON security_issues(severity);

-- =====================================================================
-- 10. Table: ai_interactions (AI Audit Trail & History)
-- =====================================================================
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_ai_user_id ON ai_interactions(user_id);
CREATE INDEX idx_ai_type ON ai_interactions(interaction_type);

-- =====================================================================
-- 11. Table: reports (Generated PDF & CSV Audit Exports)
-- =====================================================================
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_rep_repo_id ON reports(repository_id);
CREATE INDEX idx_rep_user_id ON reports(user_id);

-- =====================================================================
-- 12. Table: analysis_history (Repository Historical Trends)
-- =====================================================================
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_hist_repo_id ON analysis_history(repository_id);

-- =====================================================================
-- 13. Seed Data: Default Test & Development Users
-- =====================================================================
-- Credentials:
--   Username: salman
--   Email:    salman@gmail.com
--   Password: 12345678 (BCrypt hash with work factor 12)
INSERT INTO users (username, email, password_hash)
VALUES ('salman', 'salman@gmail.com', '$2a$12$qoAXBGB4.B5wBbTvQr8qBeMbjbJ02bzp7Hrmcw3fTVAoM4o6pI5nS')
ON DUPLICATE KEY UPDATE
    password_hash = VALUES(password_hash);

