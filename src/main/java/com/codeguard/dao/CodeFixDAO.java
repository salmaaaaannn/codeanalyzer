package com.codeguard.dao;

import com.codeguard.config.DBConnection;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.CodeFix;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for persisting AI code cleaning, refactoring suggestions, and sandbox validation.
 */
public class CodeFixDAO {

    public CodeFix createFix(CodeFix fix) throws DatabaseException {
        return save(fix);
    }

    public CodeFix save(CodeFix fix) throws DatabaseException {
        String sql = """
            INSERT INTO code_fixes (
                issue_id, repository_id, file_path, original_code,
                suggested_code, diff_content, fix_description,
                approval_status, validation_status, validation_details
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (fix.getIssueId() > 0) stmt.setInt(1, fix.getIssueId()); else stmt.setNull(1, java.sql.Types.INTEGER);
            stmt.setInt(2, fix.getRepositoryId());
            stmt.setString(3, fix.getFilePath());
            stmt.setString(4, fix.getOriginalCode());
            stmt.setString(5, fix.getSuggestedCode());
            stmt.setString(6, fix.getDiffContent());
            stmt.setString(7, fix.getFixDescription());
            stmt.setString(8, fix.getApprovalStatus());
            stmt.setString(9, fix.getValidationStatus());
            stmt.setString(10, fix.getValidationDetails());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    fix.setFixId(rs.getInt(1));
                }
            }
            return fix;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to persist code fix: " + e.getMessage(), e);
        }
    }

    public void updateApprovalAndValidation(int fixId, String approvalStatus, String validationStatus, String details)
            throws DatabaseException {
        String sql = """
            UPDATE code_fixes SET
                approval_status = ?,
                validation_status = ?,
                validation_details = ?
            WHERE fix_id = ?
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, approvalStatus);
            stmt.setString(2, validationStatus);
            stmt.setString(3, details);
            stmt.setInt(4, fixId);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update code fix status id=" + fixId, e);
        }
    }

    public void updateStatus(int fixId, String status) throws DatabaseException {
        String sql = "UPDATE code_fixes SET approval_status = ? WHERE fix_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, fixId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update status for fix id=" + fixId, e);
        }
    }

    public void updateValidationStatus(int fixId, String validationStatus) throws DatabaseException {
        String sql = "UPDATE code_fixes SET validation_status = ? WHERE fix_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, validationStatus);
            stmt.setInt(2, fixId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update validation status for fix id=" + fixId, e);
        }
    }

    public void updateProposedCode(int fixId, String proposedCode, String diffContent) throws DatabaseException {
        String sql = "UPDATE code_fixes SET suggested_code = ?, diff_content = ? WHERE fix_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, proposedCode);
            stmt.setString(2, diffContent);
            stmt.setInt(3, fixId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update proposed code for fix id=" + fixId, e);
        }
    }

    public List<CodeFix> findByRepositoryId(int repositoryId) throws DatabaseException {
        String sql = "SELECT * FROM code_fixes WHERE repository_id = ? ORDER BY fix_id DESC";
        List<CodeFix> list = new ArrayList<>();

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
            throw new DatabaseException("Failed to query code fixes: " + e.getMessage(), e);
        }
    }

    public Optional<CodeFix> findById(int fixId) throws DatabaseException {
        String sql = "SELECT * FROM code_fixes WHERE fix_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, fixId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query code fix id=" + fixId, e);
        }
    }

    private CodeFix mapResultSet(ResultSet rs) throws SQLException {
        CodeFix fix = new CodeFix();
        fix.setFixId(rs.getInt("fix_id"));
        fix.setIssueId(rs.getInt("issue_id"));
        fix.setRepositoryId(rs.getInt("repository_id"));
        fix.setFilePath(rs.getString("file_path"));
        fix.setOriginalCode(rs.getString("original_code"));
        fix.setSuggestedCode(rs.getString("suggested_code"));
        fix.setDiffContent(rs.getString("diff_content"));
        fix.setFixDescription(rs.getString("fix_description"));
        fix.setApprovalStatus(rs.getString("approval_status"));
        fix.setValidationStatus(rs.getString("validation_status"));
        fix.setValidationDetails(rs.getString("validation_details"));
        fix.setCreatedAt(rs.getTimestamp("created_at"));
        return fix;
    }
}
