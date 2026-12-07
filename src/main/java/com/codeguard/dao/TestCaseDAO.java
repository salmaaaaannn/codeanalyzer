package com.codeguard.dao;

import com.codeguard.config.DBConnection;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.TestCase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for persisting and retrieving automated test cases.
 */
public class TestCaseDAO {

    public TestCase save(TestCase tc) throws DatabaseException {
        String sql = """
            INSERT INTO test_cases (
                repository_id, scan_id, test_type, target_class, target_method,
                test_name, input_parameters, expected_result, actual_result,
                test_status, execution_time_ms, error_message, test_code
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, tc.getRepositoryId());
            if (tc.getScanId() > 0) stmt.setInt(2, tc.getScanId()); else stmt.setNull(2, java.sql.Types.INTEGER);
            stmt.setString(3, tc.getTestType());
            stmt.setString(4, tc.getTargetClass());
            stmt.setString(5, tc.getTargetMethod());
            stmt.setString(6, tc.getTestName());
            stmt.setString(7, tc.getInputParameters());
            stmt.setString(8, tc.getExpectedResult());
            stmt.setString(9, tc.getActualResult());
            stmt.setString(10, tc.getTestStatus());
            stmt.setLong(11, tc.getExecutionTimeMs());
            stmt.setString(12, tc.getErrorMessage());
            stmt.setString(13, tc.getTestCode());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    tc.setTestId(rs.getInt(1));
                }
            }
            return tc;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save test case: " + e.getMessage(), e);
        }
    }

    public void saveAll(List<TestCase> cases, int repositoryId) throws DatabaseException {
        if (cases == null || cases.isEmpty()) return;

        String sql = """
            INSERT INTO test_cases (
                repository_id, scan_id, test_type, target_class, target_method,
                test_name, input_parameters, expected_result, actual_result,
                test_status, execution_time_ms, error_message, test_code
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            conn.setAutoCommit(false);
            for (TestCase tc : cases) {
                stmt.setInt(1, repositoryId);
                if (tc.getScanId() > 0) stmt.setInt(2, tc.getScanId()); else stmt.setNull(2, java.sql.Types.INTEGER);
                stmt.setString(3, tc.getTestType());
                stmt.setString(4, tc.getTargetClass());
                stmt.setString(5, tc.getTargetMethod());
                stmt.setString(6, tc.getTestName());
                stmt.setString(7, tc.getInputParameters());
                stmt.setString(8, tc.getExpectedResult());
                stmt.setString(9, tc.getActualResult());
                stmt.setString(10, tc.getTestStatus());
                stmt.setLong(11, tc.getExecutionTimeMs());
                stmt.setString(12, tc.getErrorMessage());
                stmt.setString(13, tc.getTestCode());
                stmt.addBatch();
            }

            stmt.executeBatch();
            conn.commit();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                int idx = 0;
                while (rs.next() && idx < cases.size()) {
                    cases.get(idx).setTestId(rs.getInt(1));
                    cases.get(idx).setRepositoryId(repositoryId);
                    idx++;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to batch save test cases: " + e.getMessage(), e);
        }
    }

    public List<TestCase> findByRepositoryId(int repositoryId) throws DatabaseException {
        String sql = "SELECT * FROM test_cases WHERE repository_id = ? ORDER BY test_id DESC";
        List<TestCase> list = new ArrayList<>();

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
            throw new DatabaseException("Failed to query test cases: " + e.getMessage(), e);
        }
    }

    public List<TestCase> findByRepositoryIdAndType(int repositoryId, String testType) throws DatabaseException {
        String sql = "SELECT * FROM test_cases WHERE repository_id = ? AND test_type = ? ORDER BY test_id DESC";
        List<TestCase> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, repositoryId);
            stmt.setString(2, testType);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to query test cases by type: " + e.getMessage(), e);
        }
    }

    public void updateTestResult(int testId, String status, String actualResult, long executionTimeMs, String errorMessage)
            throws DatabaseException {
        String sql = """
            UPDATE test_cases SET
                test_status = ?,
                actual_result = ?,
                execution_time_ms = ?,
                error_message = ?
            WHERE test_id = ?
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setString(2, actualResult);
            stmt.setLong(3, executionTimeMs);
            stmt.setString(4, errorMessage);
            stmt.setInt(5, testId);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update test result id=" + testId + ": " + e.getMessage(), e);
        }
    }

    private TestCase mapResultSet(ResultSet rs) throws SQLException {
        TestCase tc = new TestCase();
        tc.setTestId(rs.getInt("test_id"));
        tc.setRepositoryId(rs.getInt("repository_id"));
        tc.setScanId(rs.getInt("scan_id"));
        tc.setTestType(rs.getString("test_type"));
        tc.setTargetClass(rs.getString("target_class"));
        tc.setTargetMethod(rs.getString("target_method"));
        tc.setTestName(rs.getString("test_name"));
        tc.setInputParameters(rs.getString("input_parameters"));
        tc.setExpectedResult(rs.getString("expected_result"));
        tc.setActualResult(rs.getString("actual_result"));
        tc.setTestStatus(rs.getString("test_status"));
        tc.setExecutionTimeMs(rs.getLong("execution_time_ms"));
        tc.setErrorMessage(rs.getString("error_message"));
        tc.setTestCode(rs.getString("test_code"));
        tc.setCreatedAt(rs.getTimestamp("created_at"));
        return tc;
    }
}
