package com.codeguard.dao;

import com.codeguard.config.DBConnection;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.CoverageReport;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for White Box and JaCoCo test coverage metrics.
 */
public class CoverageDAO {

    public CoverageReport save(CoverageReport report) throws DatabaseException {
        String sql = """
            INSERT INTO coverage_reports (
                repository_id, scan_id, line_coverage, branch_coverage,
                instruction_coverage, method_coverage, class_coverage,
                total_lines, covered_lines, total_branches, covered_branches,
                uncovered_methods, ai_recommendations
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, report.getRepositoryId());
            if (report.getScanId() > 0) stmt.setInt(2, report.getScanId()); else stmt.setNull(2, java.sql.Types.INTEGER);
            stmt.setDouble(3, report.getLineCoverage());
            stmt.setDouble(4, report.getBranchCoverage());
            stmt.setDouble(5, report.getInstructionCoverage());
            stmt.setDouble(6, report.getMethodCoverage());
            stmt.setDouble(7, report.getClassCoverage());
            stmt.setInt(8, report.getTotalLines());
            stmt.setInt(9, report.getCoveredLines());
            stmt.setInt(10, report.getTotalBranches());
            stmt.setInt(11, report.getCoveredBranches());
            stmt.setString(12, report.getUncoveredMethods());
            stmt.setString(13, report.getAiRecommendations());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    report.setCoverageId(rs.getInt(1));
                }
            }
            return report;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to persist coverage report: " + e.getMessage(), e);
        }
    }

    public Optional<CoverageReport> findLatestByRepositoryId(int repositoryId) throws DatabaseException {
        String sql = "SELECT * FROM coverage_reports WHERE repository_id = ? ORDER BY coverage_id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, repositoryId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query latest coverage for repo id=" + repositoryId, e);
        }
    }

    public List<CoverageReport> findByRepositoryId(int repositoryId) throws DatabaseException {
        String sql = "SELECT * FROM coverage_reports WHERE repository_id = ? ORDER BY coverage_id DESC";
        List<CoverageReport> list = new ArrayList<>();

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
            throw new DatabaseException("Failed to query coverage reports: " + e.getMessage(), e);
        }
    }

    private CoverageReport mapResultSet(ResultSet rs) throws SQLException {
        CoverageReport cr = new CoverageReport();
        cr.setCoverageId(rs.getInt("coverage_id"));
        cr.setRepositoryId(rs.getInt("repository_id"));
        cr.setScanId(rs.getInt("scan_id"));
        cr.setLineCoverage(rs.getDouble("line_coverage"));
        cr.setBranchCoverage(rs.getDouble("branch_coverage"));
        cr.setInstructionCoverage(rs.getDouble("instruction_coverage"));
        cr.setMethodCoverage(rs.getDouble("method_coverage"));
        cr.setClassCoverage(rs.getDouble("class_coverage"));
        cr.setTotalLines(rs.getInt("total_lines"));
        cr.setCoveredLines(rs.getInt("covered_lines"));
        cr.setTotalBranches(rs.getInt("total_branches"));
        cr.setCoveredBranches(rs.getInt("covered_branches"));
        cr.setUncoveredMethods(rs.getString("uncovered_methods"));
        cr.setAiRecommendations(rs.getString("ai_recommendations"));
        cr.setCreatedAt(rs.getTimestamp("created_at"));
        return cr;
    }
}
