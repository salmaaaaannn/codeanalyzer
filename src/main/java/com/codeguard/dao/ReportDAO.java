package com.codeguard.dao;

import com.codeguard.config.DBConnection;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.ReportRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for persisting and querying generated PDF and CSV audit reports.
 */
public class ReportDAO {

    public ReportRecord save(ReportRecord report) throws DatabaseException {
        String sql = """
            INSERT INTO reports (
                repository_id, user_id, report_type, format,
                file_name, file_path, quality_score, summary
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, report.getRepositoryId());
            stmt.setInt(2, report.getUserId());
            stmt.setString(3, report.getReportType());
            stmt.setString(4, report.getFormat());
            stmt.setString(5, report.getFileName());
            stmt.setString(6, report.getFilePath());
            stmt.setDouble(7, report.getQualityScore());
            stmt.setString(8, report.getSummary());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    report.setReportId(rs.getInt(1));
                }
            }
            return report;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to persist report record: " + e.getMessage(), e);
        }
    }

    public List<ReportRecord> findByRepositoryId(int repositoryId) throws DatabaseException {
        String sql = "SELECT * FROM reports WHERE repository_id = ? ORDER BY report_id DESC";
        List<ReportRecord> list = new ArrayList<>();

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
            throw new DatabaseException("Failed to query reports for repo id=" + repositoryId, e);
        }
    }

    public List<ReportRecord> findByUserId(int userId) throws DatabaseException {
        String sql = "SELECT * FROM reports WHERE user_id = ? ORDER BY report_id DESC";
        List<ReportRecord> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query reports for user id=" + userId, e);
        }
    }

    public Optional<ReportRecord> findById(int reportId) throws DatabaseException {
        String sql = "SELECT * FROM reports WHERE report_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, reportId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query report id=" + reportId, e);
        }
    }

    private ReportRecord mapResultSet(ResultSet rs) throws SQLException {
        ReportRecord r = new ReportRecord();
        r.setReportId(rs.getInt("report_id"));
        r.setRepositoryId(rs.getInt("repository_id"));
        r.setUserId(rs.getInt("user_id"));
        r.setReportType(rs.getString("report_type"));
        r.setFormat(rs.getString("format"));
        r.setFileName(rs.getString("file_name"));
        r.setFilePath(rs.getString("file_path"));
        r.setQualityScore(rs.getDouble("quality_score"));
        r.setSummary(rs.getString("summary"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        return r;
    }
}
