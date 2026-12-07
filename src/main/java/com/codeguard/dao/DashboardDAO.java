package com.codeguard.dao;

import com.codeguard.config.DBConnection;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.DashboardMetrics;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object for compiling live user-scoped dashboard statistics and KPIs.
 */
public class DashboardDAO {

    /**
     * Aggregates live metrics from MySQL for the authenticated user's repositories.
     * Enforces user isolation so users never see other users' metrics.
     */
    public DashboardMetrics getMetricsForUser(int userId) throws DatabaseException {
        DashboardMetrics metrics = new DashboardMetrics();

        try (Connection conn = DBConnection.getConnection()) {

            // 1. Total Repositories
            String repoSql = "SELECT COUNT(*) FROM repositories WHERE user_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(repoSql)) {
                stmt.setInt(1, userId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) metrics.setTotalRepositories(rs.getInt(1));
                }
            }

            // 2. Scan Statistics (Files, Total Issues, Severities)
            String scanSql = """
                SELECT 
                    COUNT(s.scan_id) as total_scans,
                    COALESCE(SUM(s.analyzed_files), 0) as total_files,
                    COALESCE(SUM(s.total_issues), 0) as total_issues,
                    COALESCE(SUM(s.critical_count), 0) as crit,
                    COALESCE(SUM(s.high_count), 0) as high,
                    COALESCE(SUM(s.medium_count), 0) as med,
                    COALESCE(SUM(s.low_count), 0) as low
                FROM scans s
                JOIN repositories r ON s.repository_id = r.repository_id
                WHERE r.user_id = ?
            """;
            try (PreparedStatement stmt = conn.prepareStatement(scanSql)) {
                stmt.setInt(1, userId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        metrics.setTotalScans(rs.getInt("total_scans"));
                        metrics.setTotalFilesAnalyzed(rs.getInt("total_files"));
                        metrics.setTotalBugsDetected(rs.getInt("total_issues"));
                        metrics.setCriticalIssues(rs.getInt("crit"));
                        metrics.setHighIssues(rs.getInt("high"));
                        metrics.setMediumIssues(rs.getInt("med"));
                        metrics.setLowIssues(rs.getInt("low"));
                    }
                }
            }

            // 3. Security Vulnerabilities
            String secSql = """
                SELECT COUNT(*) FROM security_issues s
                JOIN repositories r ON s.repository_id = r.repository_id
                WHERE r.user_id = ?
            """;
            try (PreparedStatement stmt = conn.prepareStatement(secSql)) {
                stmt.setInt(1, userId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) metrics.setSecurityVulnerabilities(rs.getInt(1));
                }
            }

            // 4. Dependency Vulnerabilities
            String depSql = """
                SELECT COUNT(*) FROM dependency_vulnerabilities d
                JOIN repositories r ON d.repository_id = r.repository_id
                WHERE r.user_id = ?
            """;
            try (PreparedStatement stmt = conn.prepareStatement(depSql)) {
                stmt.setInt(1, userId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) metrics.setDependencyVulnerabilities(rs.getInt(1));
                }
            }

            // 5. Test Case Statistics
            String testSql = """
                SELECT 
                    COUNT(*) as total_tests,
                    COALESCE(SUM(CASE WHEN test_status = 'PASS' THEN 1 ELSE 0 END), 0) as passed_tests
                FROM test_cases t
                JOIN repositories r ON t.repository_id = r.repository_id
                WHERE r.user_id = ?
            """;
            try (PreparedStatement stmt = conn.prepareStatement(testSql)) {
                stmt.setInt(1, userId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        int total = rs.getInt("total_tests");
                        int passed = rs.getInt("passed_tests");
                        metrics.setTestCasesExecuted(total);
                        metrics.setTestPassPercentage(total > 0 ? (passed * 100.0 / total) : 0.0);
                    }
                }
            }

            // 6. Test Coverage (Average across latest repo coverage)
            String covSql = """
                SELECT 
                    COALESCE(AVG(c.line_coverage), 0.0) as avg_line,
                    COALESCE(AVG(c.branch_coverage), 0.0) as avg_branch
                FROM coverage_reports c
                JOIN repositories r ON c.repository_id = r.repository_id
                WHERE r.user_id = ?
            """;
            try (PreparedStatement stmt = conn.prepareStatement(covSql)) {
                stmt.setInt(1, userId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        metrics.setLineCoverage(rs.getDouble("avg_line"));
                        metrics.setBranchCoverage(rs.getDouble("avg_branch"));
                    }
                }
            }

            // 7. Indicative Quality Score Calculation:
            // Bug Analysis (30%), Code Quality (25%), Security (25%), Test Coverage (20%)
            metrics.setQualityScore(calculateIndicativeScore(metrics));

            return metrics;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query dashboard metrics: " + e.getMessage(), e);
        }
    }

    private double calculateIndicativeScore(DashboardMetrics m) {
        if (m.getTotalScans() == 0 && m.getTotalRepositories() == 0) {
            return 0.0;
        }

        // Bug penalty: deduct based on critical/high/medium
        double bugScore = Math.max(0.0, 100.0 - (m.getCriticalIssues() * 15.0 + m.getHighIssues() * 8.0 + m.getMediumIssues() * 3.0));

        // Code quality: base from non-critical issues count
        double qualityScore = Math.max(0.0, 100.0 - (m.getLowIssues() * 2.0));

        // Security penalty
        double secScore = Math.max(0.0, 100.0 - (m.getSecurityVulnerabilities() * 12.0 + m.getDependencyVulnerabilities() * 8.0));

        // Coverage score
        double covScore = m.getLineCoverage();

        double finalScore = (bugScore * 0.30) + (qualityScore * 0.25) + (secScore * 0.25) + (covScore * 0.20);
        return Math.round(finalScore * 10.0) / 10.0;
    }
}
