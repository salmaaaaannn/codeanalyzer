package com.codeguard.dao;

import com.codeguard.config.DBConnection;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.AnalysisReport;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for persisting and querying static analysis scan executions.
 */
public class ScanDAO {

    public AnalysisReport save(AnalysisReport report) throws DatabaseException {
        String sql = """
            INSERT INTO scans (
                repository_id, scan_status, total_files, analyzed_files, total_issues,
                critical_count, high_count, medium_count, low_count, info_count,
                started_at, completed_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, report.getRepositoryId());
            stmt.setString(2, report.getScanStatus());
            stmt.setInt(3, report.getTotalFiles());
            stmt.setInt(4, report.getAnalyzedFiles());
            stmt.setInt(5, report.getTotalIssues());
            stmt.setInt(6, report.getCriticalCount());
            stmt.setInt(7, report.getHighCount());
            stmt.setInt(8, report.getMediumCount());
            stmt.setInt(9, report.getLowCount());
            stmt.setInt(10, report.getInfoCount());

            Timestamp started = report.getStartedAt() != null ? report.getStartedAt() : new Timestamp(System.currentTimeMillis());
            stmt.setTimestamp(11, started);
            stmt.setTimestamp(12, report.getCompletedAt());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    report.setScanId(rs.getInt(1));
                }
            }

            return report;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to persist analysis scan: " + e.getMessage(), e);
        }
    }

    public void update(AnalysisReport report) throws DatabaseException {
        String sql = """
            UPDATE scans SET
                scan_status = ?,
                total_files = ?,
                analyzed_files = ?,
                total_issues = ?,
                critical_count = ?,
                high_count = ?,
                medium_count = ?,
                low_count = ?,
                info_count = ?,
                completed_at = ?
            WHERE scan_id = ?
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, report.getScanStatus());
            stmt.setInt(2, report.getTotalFiles());
            stmt.setInt(3, report.getAnalyzedFiles());
            stmt.setInt(4, report.getTotalIssues());
            stmt.setInt(5, report.getCriticalCount());
            stmt.setInt(6, report.getHighCount());
            stmt.setInt(7, report.getMediumCount());
            stmt.setInt(8, report.getLowCount());
            stmt.setInt(9, report.getInfoCount());
            stmt.setTimestamp(10, report.getCompletedAt());
            stmt.setInt(11, report.getScanId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update scan id=" + report.getScanId() + ": " + e.getMessage(), e);
        }
    }

    public Optional<AnalysisReport> findById(int scanId) throws DatabaseException {
        String sql = "SELECT * FROM scans WHERE scan_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, scanId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToReport(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query scan id=" + scanId + ": " + e.getMessage(), e);
        }
    }

    public List<AnalysisReport> findByRepositoryId(int repositoryId) throws DatabaseException {
        String sql = "SELECT * FROM scans WHERE repository_id = ? ORDER BY started_at DESC";
        List<AnalysisReport> reports = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, repositoryId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reports.add(mapResultSetToReport(rs));
                }
            }
            return reports;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query scans for repo id=" + repositoryId + ": " + e.getMessage(), e);
        }
    }

    public void delete(int scanId) throws DatabaseException {
        String sql = "DELETE FROM scans WHERE scan_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, scanId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete scan id=" + scanId + ": " + e.getMessage(), e);
        }
    }

    private AnalysisReport mapResultSetToReport(ResultSet rs) throws SQLException {
        AnalysisReport report = new AnalysisReport();
        report.setScanId(rs.getInt("scan_id"));
        report.setRepositoryId(rs.getInt("repository_id"));
        report.setScanStatus(rs.getString("scan_status"));
        report.setTotalFiles(rs.getInt("total_files"));
        report.setAnalyzedFiles(rs.getInt("analyzed_files"));
        report.setTotalIssues(rs.getInt("total_issues"));
        report.setCriticalCount(rs.getInt("critical_count"));
        report.setHighCount(rs.getInt("high_count"));
        report.setMediumCount(rs.getInt("medium_count"));
        report.setLowCount(rs.getInt("low_count"));
        report.setInfoCount(rs.getInt("info_count"));
        report.setStartedAt(rs.getTimestamp("started_at"));
        report.setCompletedAt(rs.getTimestamp("completed_at"));
        return report;
    }
}
