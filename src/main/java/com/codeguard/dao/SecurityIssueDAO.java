package com.codeguard.dao;

import com.codeguard.config.DBConnection;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.SecurityIssue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for persisting and querying source code security vulnerabilities.
 */
public class SecurityIssueDAO {

    public void saveAll(List<SecurityIssue> issues, int repositoryId) throws DatabaseException {
        if (issues == null || issues.isEmpty()) return;

        String sql = """
            INSERT INTO security_issues (
                repository_id, scan_id, file_path, line_number,
                category, severity, title, description, evidence, remediation
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            conn.setAutoCommit(false);
            for (SecurityIssue s : issues) {
                stmt.setInt(1, repositoryId);
                if (s.getScanId() > 0) stmt.setInt(2, s.getScanId()); else stmt.setNull(2, java.sql.Types.INTEGER);
                stmt.setString(3, s.getFilePath());
                stmt.setInt(4, s.getLineNumber());
                stmt.setString(5, s.getCategory());
                stmt.setString(6, s.getSeverity());
                stmt.setString(7, s.getTitle());
                stmt.setString(8, s.getDescription());
                stmt.setString(9, s.getEvidence());
                stmt.setString(10, s.getRemediation());
                stmt.addBatch();
            }

            stmt.executeBatch();
            conn.commit();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                int idx = 0;
                while (rs.next() && idx < issues.size()) {
                    issues.get(idx).setSecurityId(rs.getInt(1));
                    issues.get(idx).setRepositoryId(repositoryId);
                    idx++;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to batch save security issues: " + e.getMessage(), e);
        }
    }

    public List<SecurityIssue> findByRepositoryId(int repositoryId) throws DatabaseException {
        String sql = "SELECT * FROM security_issues WHERE repository_id = ? ORDER BY severity, security_id";
        List<SecurityIssue> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, repositoryId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query security issues: " + e.getMessage(), e);
        }
    }

    public List<SecurityIssue> findByRepositoryIdAndCategory(int repositoryId, String category) throws DatabaseException {
        String sql = "SELECT * FROM security_issues WHERE repository_id = ? AND UPPER(category) = ? ORDER BY severity";
        List<SecurityIssue> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, repositoryId);
            stmt.setString(2, category.toUpperCase());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query security issues by category: " + e.getMessage(), e);
        }
    }

    public int countByRepositoryId(int repositoryId) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM security_issues WHERE repository_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, repositoryId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count security issues: " + e.getMessage(), e);
        }
    }

    private SecurityIssue mapResultSet(ResultSet rs) throws SQLException {
        SecurityIssue s = new SecurityIssue();
        s.setSecurityId(rs.getInt("security_id"));
        s.setRepositoryId(rs.getInt("repository_id"));
        s.setScanId(rs.getInt("scan_id"));
        s.setFilePath(rs.getString("file_path"));
        s.setLineNumber(rs.getInt("line_number"));
        s.setCategory(rs.getString("category"));
        s.setSeverity(rs.getString("severity"));
        s.setTitle(rs.getString("title"));
        s.setDescription(rs.getString("description"));
        s.setEvidence(rs.getString("evidence"));
        s.setRemediation(rs.getString("remediation"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        return s;
    }
}
