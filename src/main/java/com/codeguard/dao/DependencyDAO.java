package com.codeguard.dao;

import com.codeguard.config.DBConnection;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.DependencyVulnerability;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for persisting and querying third-party dependency CVE vulnerabilities.
 */
public class DependencyDAO {

    public void saveAll(List<DependencyVulnerability> vulns, int repositoryId) throws DatabaseException {
        if (vulns == null || vulns.isEmpty()) return;

        String sql = """
            INSERT INTO dependency_vulnerabilities (
                repository_id, scan_id, dependency_name, group_id, artifact_id,
                current_version, vulnerability_id, severity, cvss_score,
                description, affected_version_range, recommended_version, source
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            conn.setAutoCommit(false);
            for (DependencyVulnerability v : vulns) {
                stmt.setInt(1, repositoryId);
                if (v.getScanId() > 0) stmt.setInt(2, v.getScanId()); else stmt.setNull(2, java.sql.Types.INTEGER);
                stmt.setString(3, v.getDependencyName());
                stmt.setString(4, v.getGroupId());
                stmt.setString(5, v.getArtifactId());
                stmt.setString(6, v.getCurrentVersion());
                stmt.setString(7, v.getVulnerabilityId());
                stmt.setString(8, v.getSeverity());
                stmt.setDouble(9, v.getCvssScore());
                stmt.setString(10, v.getDescription());
                stmt.setString(11, v.getAffectedVersionRange());
                stmt.setString(12, v.getRecommendedVersion());
                stmt.setString(13, v.getSource() != null ? v.getSource() : "OSV");
                stmt.addBatch();
            }

            stmt.executeBatch();
            conn.commit();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                int idx = 0;
                while (rs.next() && idx < vulns.size()) {
                    vulns.get(idx).setVulnId(rs.getInt(1));
                    vulns.get(idx).setRepositoryId(repositoryId);
                    idx++;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to batch save dependency vulnerabilities: " + e.getMessage(), e);
        }
    }

    public List<DependencyVulnerability> findByRepositoryId(int repositoryId) throws DatabaseException {
        String sql = "SELECT * FROM dependency_vulnerabilities WHERE repository_id = ? ORDER BY severity, vuln_id";
        List<DependencyVulnerability> list = new ArrayList<>();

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
            throw new DatabaseException("Failed to query dependency vulnerabilities: " + e.getMessage(), e);
        }
    }

    public List<DependencyVulnerability> findByRepositoryIdAndSeverity(int repositoryId, String severity) throws DatabaseException {
        String sql = "SELECT * FROM dependency_vulnerabilities WHERE repository_id = ? AND UPPER(severity) = ? ORDER BY vuln_id";
        List<DependencyVulnerability> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, repositoryId);
            stmt.setString(2, severity.toUpperCase());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query dependency vulnerabilities by severity: " + e.getMessage(), e);
        }
    }

    public int countByRepositoryId(int repositoryId) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM dependency_vulnerabilities WHERE repository_id = ?";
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
            throw new DatabaseException("Failed to count dependency vulnerabilities: " + e.getMessage(), e);
        }
    }

    private DependencyVulnerability mapResultSet(ResultSet rs) throws SQLException {
        DependencyVulnerability v = new DependencyVulnerability();
        v.setVulnId(rs.getInt("vuln_id"));
        v.setRepositoryId(rs.getInt("repository_id"));
        v.setScanId(rs.getInt("scan_id"));
        v.setDependencyName(rs.getString("dependency_name"));
        v.setGroupId(rs.getString("group_id"));
        v.setArtifactId(rs.getString("artifact_id"));
        v.setCurrentVersion(rs.getString("current_version"));
        v.setVulnerabilityId(rs.getString("vulnerability_id"));
        v.setSeverity(rs.getString("severity"));
        v.setCvssScore(rs.getDouble("cvss_score"));
        v.setDescription(rs.getString("description"));
        v.setAffectedVersionRange(rs.getString("affected_version_range"));
        v.setRecommendedVersion(rs.getString("recommended_version"));
        v.setSource(rs.getString("source"));
        v.setCreatedAt(rs.getTimestamp("created_at"));
        return v;
    }
}
