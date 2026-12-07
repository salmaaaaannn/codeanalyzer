package com.codeguard;

import com.codeguard.config.DBConnection;
import com.codeguard.dao.*;
import com.codeguard.model.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class AllDAOsIntegrationTest {

    private static TestCaseDAO testCaseDAO;
    private static CoverageDAO coverageDAO;
    private static CodeFixDAO codeFixDAO;
    private static DependencyDAO dependencyDAO;
    private static SecurityIssueDAO securityDAO;
    private static ReportDAO reportDAO;
    private static AIHistoryDAO aiHistoryDAO;
    private static DashboardDAO dashboardDAO;

    @BeforeAll
    static void setup() throws Exception {
        if (!DBConnection.isAvailable()) {
            DBConnection.setCustomConfig(
                    "jdbc:h2:mem:codeguard_all_daos_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
                    "sa",
                    ""
            );
        }

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Create schema tables for all 12 entities
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    user_id INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password_hash VARCHAR(255) NOT NULL,
                    email VARCHAR(100) UNIQUE NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    last_login TIMESTAMP NULL DEFAULT NULL
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS repositories (
                    repository_id INT AUTO_INCREMENT PRIMARY KEY,
                    user_id INT NOT NULL,
                    repo_name VARCHAR(150) NOT NULL,
                    repo_owner VARCHAR(100) NOT NULL,
                    repo_url VARCHAR(255) NOT NULL,
                    local_path VARCHAR(255) NOT NULL,
                    branch_name VARCHAR(100) DEFAULT 'main',
                    commit_hash VARCHAR(64) DEFAULT NULL,
                    build_system VARCHAR(50) DEFAULT 'UNKNOWN',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS scans (
                    scan_id INT AUTO_INCREMENT PRIMARY KEY,
                    repository_id INT NOT NULL,
                    scan_status VARCHAR(50) DEFAULT 'COMPLETED',
                    total_files INT DEFAULT 10,
                    analyzed_files INT DEFAULT 10,
                    total_issues INT DEFAULT 2,
                    critical_count INT DEFAULT 0,
                    high_count INT DEFAULT 1,
                    medium_count INT DEFAULT 1,
                    low_count INT DEFAULT 0,
                    info_count INT DEFAULT 0,
                    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    completed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS test_cases (
                    test_id INT AUTO_INCREMENT PRIMARY KEY,
                    repository_id INT NOT NULL,
                    scan_id INT NULL,
                    test_type VARCHAR(50) NOT NULL,
                    target_class VARCHAR(255) NOT NULL,
                    target_method VARCHAR(255) NOT NULL,
                    test_name VARCHAR(255) NOT NULL,
                    input_parameters TEXT,
                    expected_result TEXT,
                    actual_result TEXT,
                    test_status VARCHAR(50) DEFAULT 'PENDING',
                    execution_time_ms BIGINT DEFAULT 0,
                    error_message TEXT,
                    test_code TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS coverage_reports (
                    coverage_id INT AUTO_INCREMENT PRIMARY KEY,
                    repository_id INT NOT NULL,
                    scan_id INT NULL,
                    line_coverage DOUBLE DEFAULT 0.0,
                    branch_coverage DOUBLE DEFAULT 0.0,
                    instruction_coverage DOUBLE DEFAULT 0.0,
                    method_coverage DOUBLE DEFAULT 0.0,
                    class_coverage DOUBLE DEFAULT 0.0,
                    total_lines INT DEFAULT 0,
                    covered_lines INT DEFAULT 0,
                    total_branches INT DEFAULT 0,
                    covered_branches INT DEFAULT 0,
                    uncovered_methods TEXT,
                    ai_recommendations TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS code_fixes (
                    fix_id INT AUTO_INCREMENT PRIMARY KEY,
                    issue_id INT NULL,
                    repository_id INT NOT NULL,
                    file_path VARCHAR(255) NOT NULL,
                    original_code TEXT,
                    suggested_code TEXT,
                    diff_content TEXT,
                    fix_description TEXT,
                    approval_status VARCHAR(50) DEFAULT 'PENDING',
                    validation_status VARCHAR(50) DEFAULT 'NOT_TESTED',
                    validation_details TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS dependency_vulnerabilities (
                    vuln_id INT AUTO_INCREMENT PRIMARY KEY,
                    repository_id INT NOT NULL,
                    scan_id INT NULL,
                    dependency_name VARCHAR(150) NOT NULL,
                    group_id VARCHAR(150),
                    artifact_id VARCHAR(150),
                    current_version VARCHAR(50) NOT NULL,
                    vulnerability_id VARCHAR(100) NOT NULL,
                    severity VARCHAR(50) NOT NULL,
                    cvss_score DOUBLE DEFAULT 0.0,
                    description TEXT,
                    affected_version_range VARCHAR(100),
                    recommended_version VARCHAR(50),
                    source VARCHAR(50) DEFAULT 'OSV',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS security_issues (
                    security_id INT AUTO_INCREMENT PRIMARY KEY,
                    repository_id INT NOT NULL,
                    scan_id INT NULL,
                    file_path VARCHAR(255) NOT NULL,
                    line_number INT DEFAULT 0,
                    category VARCHAR(100) NOT NULL,
                    severity VARCHAR(50) NOT NULL,
                    title VARCHAR(255) NOT NULL,
                    description TEXT,
                    evidence TEXT,
                    remediation TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS ai_interactions (
                    interaction_id INT AUTO_INCREMENT PRIMARY KEY,
                    user_id INT NOT NULL,
                    repository_id INT NULL,
                    interaction_type VARCHAR(100) NOT NULL,
                    provider VARCHAR(50) NOT NULL,
                    model_used VARCHAR(100) NOT NULL,
                    prompt_text TEXT NOT NULL,
                    response_text TEXT NOT NULL,
                    latency_ms BIGINT DEFAULT 0,
                    success BOOLEAN DEFAULT TRUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS reports (
                    report_id INT AUTO_INCREMENT PRIMARY KEY,
                    repository_id INT NOT NULL,
                    user_id INT NOT NULL,
                    report_type VARCHAR(50) NOT NULL,
                    format VARCHAR(20) NOT NULL,
                    file_name VARCHAR(255) NOT NULL,
                    file_path VARCHAR(255) NOT NULL,
                    quality_score DOUBLE DEFAULT 0.0,
                    summary TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """);

            // Seed sample user and repository
            stmt.execute("INSERT INTO users (user_id, username, password_hash, email) VALUES (1, 'tester', 'hash', 'tester@test.com');");
            stmt.execute("INSERT INTO repositories (repository_id, user_id, repo_name, repo_owner, repo_url, local_path) VALUES (1, 1, 'repo1', 'owner', 'url', '/path');");
            stmt.execute("INSERT INTO scans (scan_id, repository_id, total_issues, high_count, medium_count) VALUES (1, 1, 2, 1, 1);");
        }

        testCaseDAO = new TestCaseDAO();
        coverageDAO = new CoverageDAO();
        codeFixDAO = new CodeFixDAO();
        dependencyDAO = new DependencyDAO();
        securityDAO = new SecurityIssueDAO();
        reportDAO = new ReportDAO();
        aiHistoryDAO = new AIHistoryDAO();
        dashboardDAO = new DashboardDAO();
    }

    @Test
    @DisplayName("TestCaseDAO persists and queries test cases correctly")
    void testTestCaseDAO() throws Exception {
        TestCase test = new TestCase(1, "BLACK_BOX", "Calculator", "add", "testAdd", "1,2", "3");
        test.setTestStatus("PASS");
        testCaseDAO.save(test);

        assertTrue(test.getTestCaseId() > 0);
        List<TestCase> list = testCaseDAO.findByRepositoryId(1);
        assertFalse(list.isEmpty());
        assertEquals("Calculator", list.get(0).getTargetClass());
    }

    @Test
    @DisplayName("CoverageDAO persists and retrieves latest coverage report")
    void testCoverageDAO() throws Exception {
        CoverageReport report = new CoverageReport(1, 85.5, 75.0, 90.0, 100.0);
        coverageDAO.save(report);

        assertTrue(report.getCoverageId() > 0);
        Optional<CoverageReport> latest = coverageDAO.findLatestByRepositoryId(1);
        assertTrue(latest.isPresent());
        assertEquals(85.5, latest.get().getLineCoverage(), 0.01);
    }

    @Test
    @DisplayName("CodeFixDAO saves fix, updates approval and validation statuses")
    void testCodeFixDAO() throws Exception {
        CodeFix fix = new CodeFix(1, "Service.java", "int a = 1;", "int a = 2;", "Increment fix");
        codeFixDAO.save(fix);

        assertTrue(fix.getFixId() > 0);
        assertEquals("PENDING", fix.getApprovalStatus());

        codeFixDAO.updateStatus(fix.getFixId(), "APPROVED");
        codeFixDAO.updateValidationStatus(fix.getFixId(), "VALIDATED");

        Optional<CodeFix> fetched = codeFixDAO.findById(fix.getFixId());
        assertTrue(fetched.isPresent());
        assertEquals("APPROVED", fetched.get().getApprovalStatus());
        assertEquals("VALIDATED", fetched.get().getValidationStatus());
    }

    @Test
    @DisplayName("DependencyDAO batch saves and retrieves CVE vulnerabilities")
    void testDependencyDAO() throws Exception {
        DependencyVulnerability vuln = new DependencyVulnerability(
                1, "log4j-core", "2.14.1", "CVE-2021-44228", "CRITICAL",
                "Log4Shell RCE", "<2.15.0", "2.17.1");
        dependencyDAO.saveAll(List.of(vuln), 1);

        List<DependencyVulnerability> list = dependencyDAO.findByRepositoryId(1);
        assertFalse(list.isEmpty());
        assertEquals("CVE-2021-44228", list.get(0).getVulnerabilityId());
    }

    @Test
    @DisplayName("SecurityIssueDAO batch saves and retrieves code security risks")
    void testSecurityDAO() throws Exception {
        SecurityIssue sec = new SecurityIssue(1, "DB.java", 15, "SQL_INJECTION", "CRITICAL",
                "SQL Injection in find()", "Dynamic SQL concatenation", "Use PreparedStatement");
        securityDAO.saveAll(List.of(sec), 1);

        List<SecurityIssue> list = securityDAO.findByRepositoryId(1);
        assertFalse(list.isEmpty());
        assertEquals("SQL_INJECTION", list.get(0).getCategory());
    }

    @Test
    @DisplayName("ReportDAO persists and queries PDF/CSV audit reports")
    void testReportDAO() throws Exception {
        ReportRecord record = new ReportRecord(1, 1, "FULL_AUDIT", "PDF", "audit.pdf", "/tmp/audit.pdf", 92.5, "Clean scan");
        reportDAO.save(record);

        assertTrue(record.getReportId() > 0);
        List<ReportRecord> reports = reportDAO.findByRepositoryId(1);
        assertFalse(reports.isEmpty());
        assertEquals("PDF", reports.get(0).getFormat());
    }

    @Test
    @DisplayName("AIHistoryDAO audits prompts, responses, and latency metrics")
    void testAIHistoryDAO() throws Exception {
        AIInteraction item = new AIInteraction();
        item.setUserId(1);
        item.setRepositoryId(1);
        item.setInteractionType("BUG_EXPLANATION");
        item.setProvider("GEMINI");
        item.setModelUsed("gemini-1.5-flash");
        item.setPromptText("Explain NPE in line 10");
        item.setResponseText("NPE occurs when referencing a null object.");
        item.setLatencyMs(450);
        item.setSuccess(true);

        aiHistoryDAO.save(item);
        assertTrue(item.getInteractionId() > 0);

        List<AIInteraction> logs = aiHistoryDAO.findByUserId(1);
        assertFalse(logs.isEmpty());
        assertEquals("BUG_EXPLANATION", logs.get(0).getInteractionType());
    }

    @Test
    @DisplayName("DashboardDAO aggregates user-scoped KPIs across tables")
    void testDashboardDAO() throws Exception {
        DashboardMetrics metrics = dashboardDAO.getMetricsForUser(1);
        assertNotNull(metrics);
        assertEquals(1, metrics.getTotalRepositories());
        assertTrue(metrics.getTotalScans() >= 1);
        assertNotNull(metrics.getQualityGrade());
    }
}
