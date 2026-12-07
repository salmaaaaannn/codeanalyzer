package com.codeguard.dao;

import com.codeguard.config.DBConnection;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.CodeIssue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for batch persisting and querying static analysis findings.
 */
public class IssueDAO {

    public void saveAll(List<CodeIssue> issues, int scanId) throws DatabaseException {
        if (issues == null || issues.isEmpty()) {
            return;
        }

        String sql = """
            INSERT INTO issues (
                scan_id, file_path, line_number, column_number, rule_id,
                issue_type, severity, title, description, evidence,
                recommendation, detection_source, confidence, ai_explanation
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            conn.setAutoCommit(false);
            for (CodeIssue issue : issues) {
                stmt.setInt(1, scanId);
                stmt.setString(2, issue.getFilePath());
                stmt.setInt(3, issue.getLineNumber());
                stmt.setInt(4, issue.getColumnNumber());
                stmt.setString(5, issue.getRuleId());
                stmt.setString(6, issue.getIssueType());
                stmt.setString(7, issue.getSeverity());
                stmt.setString(8, issue.getTitle());
                stmt.setString(9, issue.getDescription());
                stmt.setString(10, issue.getEvidence());
                stmt.setString(11, issue.getRecommendation());
                stmt.setString(12, issue.getDetectionSource() != null ? issue.getDetectionSource() : "JAVAPARSER");
                stmt.setDouble(13, issue.getConfidence());
                stmt.setString(14, issue.getAiExplanation());
                stmt.addBatch();
            }

            stmt.executeBatch();
            conn.commit();

            // Populate generated issue IDs
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                int idx = 0;
                while (rs.next() && idx < issues.size()) {
                    issues.get(idx).setIssueId(rs.getInt(1));
                    issues.get(idx).setScanId(scanId);
                    idx++;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to batch save analysis issues: " + e.getMessage(), e);
        }
    }

    public List<CodeIssue> findByScanId(int scanId) throws DatabaseException {
        String sql = "SELECT * FROM issues WHERE scan_id = ? ORDER BY severity, line_number";
        List<CodeIssue> results = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, scanId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapResultSetToIssue(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query issues for scan id=" + scanId + ": " + e.getMessage(), e);
        }
    }

    public List<CodeIssue> findByRepositoryId(int repositoryId) throws DatabaseException {
        String sql = """
            SELECT i.* FROM issues i
            JOIN scans s ON i.scan_id = s.scan_id
            WHERE s.repository_id = ?
            ORDER BY i.severity, i.line_number
        """;
        List<CodeIssue> results = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, repositoryId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapResultSetToIssue(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query issues for repo id=" + repositoryId + ": " + e.getMessage(), e);
        }
    }

    public List<CodeIssue> findByScanIdAndSeverity(int scanId, String severity) throws DatabaseException {
        String sql = "SELECT * FROM issues WHERE scan_id = ? AND UPPER(severity) = ? ORDER BY line_number";
        List<CodeIssue> results = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, scanId);
            stmt.setString(2, severity.toUpperCase());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapResultSetToIssue(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query issues by severity: " + e.getMessage(), e);
        }
    }

    public void updateAiExplanation(int issueId, String aiExplanation) throws DatabaseException {
        String sql = "UPDATE issues SET ai_explanation = ? WHERE issue_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, aiExplanation);
            stmt.setInt(2, issueId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update AI explanation for issue id=" + issueId + ": " + e.getMessage(), e);
        }
    }

    public void deleteByScanId(int scanId) throws DatabaseException {
        String sql = "DELETE FROM issues WHERE scan_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, scanId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete issues for scan id=" + scanId + ": " + e.getMessage(), e);
        }
    }

    private CodeIssue mapResultSetToIssue(ResultSet rs) throws SQLException {
        CodeIssue issue = new CodeIssue();
        issue.setIssueId(rs.getInt("issue_id"));
        issue.setScanId(rs.getInt("scan_id"));
        issue.setFilePath(rs.getString("file_path"));
        issue.setLineNumber(rs.getInt("line_number"));
        issue.setColumnNumber(rs.getInt("column_number"));
        issue.setRuleId(rs.getString("rule_id"));
        issue.setIssueType(rs.getString("issue_type"));
        issue.setSeverity(rs.getString("severity"));
        issue.setTitle(rs.getString("title"));
        issue.setDescription(rs.getString("description"));
        issue.setEvidence(rs.getString("evidence"));
        issue.setRecommendation(rs.getString("recommendation"));
        issue.setDetectionSource(rs.getString("detection_source"));
        issue.setConfidence(rs.getDouble("confidence"));
        issue.setAiExplanation(rs.getString("ai_explanation"));
        return issue;
    }
}
