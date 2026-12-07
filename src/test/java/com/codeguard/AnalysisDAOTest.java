package com.codeguard;

import com.codeguard.config.DBConnection;
import com.codeguard.dao.IssueDAO;
import com.codeguard.dao.ScanDAO;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.AnalysisReport;
import com.codeguard.model.CodeIssue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalysisDAOTest {

    private static boolean usingH2Fallback = false;
    private ScanDAO scanDAO;
    private IssueDAO issueDAO;

    @BeforeAll
    static void initDatabaseEnvironment() {
        if (!DBConnection.isAvailable()) {
            DBConnection.setCustomConfig(
                    "jdbc:h2:mem:codeguard_analysis_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
                    "sa",
                    ""
            );
            usingH2Fallback = true;
        }

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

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
                    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    completed_at TIMESTAMP NULL DEFAULT NULL
                );
            """);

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
                    ai_explanation TEXT DEFAULT NULL
                );
            """);
        } catch (Exception e) {
            throw new RuntimeException("Failed to prepare test schema: " + e.getMessage(), e);
        }
    }

    @BeforeEach
    void setUp() throws Exception {
        scanDAO = new ScanDAO();
        issueDAO = new IssueDAO();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM issues");
            stmt.execute("DELETE FROM scans");
        }
    }

    @Test
    @DisplayName("ScanDAO persists new scan and updates completion stats")
    void testScanLifecycle() throws DatabaseException {
        AnalysisReport report = new AnalysisReport(101);
        report.setTotalFiles(25);
        report.setScanStatus("RUNNING");
        report.setStartedAt(new Timestamp(System.currentTimeMillis()));

        AnalysisReport saved = scanDAO.save(report);
        assertTrue(saved.getScanId() > 0);

        Optional<AnalysisReport> fetched = scanDAO.findById(saved.getScanId());
        assertTrue(fetched.isPresent());
        assertEquals("RUNNING", fetched.get().getScanStatus());
        assertEquals(25, fetched.get().getTotalFiles());

        // Update scan
        saved.setScanStatus("COMPLETED");
        saved.setAnalyzedFiles(25);
        saved.setTotalIssues(3);
        saved.setCriticalCount(1);
        saved.setHighCount(1);
        saved.setMediumCount(1);
        saved.setCompletedAt(new Timestamp(System.currentTimeMillis()));

        scanDAO.update(saved);

        Optional<AnalysisReport> updated = scanDAO.findById(saved.getScanId());
        assertTrue(updated.isPresent());
        assertEquals("COMPLETED", updated.get().getScanStatus());
        assertEquals(3, updated.get().getTotalIssues());
        assertEquals(1, updated.get().getCriticalCount());
    }

    @Test
    @DisplayName("IssueDAO batch inserts and queries findings by scan and severity")
    void testIssueBatchAndQueries() throws DatabaseException {
        AnalysisReport report = new AnalysisReport(101);
        report = scanDAO.save(report);
        int scanId = report.getScanId();

        CodeIssue i1 = new CodeIssue("RULE_NPE", "BUG", "CRITICAL", "Null Dereference", "Desc", "A.java", 10, "Fix");
        CodeIssue i2 = new CodeIssue("RULE_ZERO", "BUG", "CRITICAL", "Divide by zero", "Desc", "B.java", 20, "Fix");
        CodeIssue i3 = new CodeIssue("RULE_SMELL", "CODE_SMELL", "LOW", "Long method", "Desc", "C.java", 30, "Fix");

        issueDAO.saveAll(List.of(i1, i2, i3), scanId);

        List<CodeIssue> allIssues = issueDAO.findByScanId(scanId);
        assertEquals(3, allIssues.size());

        List<CodeIssue> criticalIssues = issueDAO.findByScanIdAndSeverity(scanId, "CRITICAL");
        assertEquals(2, criticalIssues.size());

        // Update AI explanation
        int firstIssueId = allIssues.get(0).getIssueId();
        issueDAO.updateAiExplanation(firstIssueId, "AI suggests adding an explicit null check.");

        List<CodeIssue> refreshed = issueDAO.findByScanId(scanId);
        CodeIssue updatedIssue = refreshed.stream()
                .filter(i -> i.getIssueId() == firstIssueId)
                .findFirst()
                .orElseThrow();
        assertEquals("AI suggests adding an explicit null check.", updatedIssue.getAiExplanation());
    }
}
