package com.codeguard.dao;

import com.codeguard.config.DBConnection;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.AIInteraction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for auditing all Gemini and OpenAI queries and responses.
 */
public class AIHistoryDAO {

    public AIInteraction save(AIInteraction item) throws DatabaseException {
        String sql = """
            INSERT INTO ai_interactions (
                user_id, repository_id, interaction_type, provider,
                model_used, prompt_text, response_text, latency_ms, success
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, item.getUserId());
            if (item.getRepositoryId() != null && item.getRepositoryId() > 0) {
                stmt.setInt(2, item.getRepositoryId());
            } else {
                stmt.setNull(2, java.sql.Types.INTEGER);
            }
            stmt.setString(3, item.getInteractionType());
            stmt.setString(4, item.getProvider());
            stmt.setString(5, item.getModelUsed());
            stmt.setString(6, item.getPromptText());
            stmt.setString(7, item.getResponseText());
            stmt.setLong(8, item.getLatencyMs());
            stmt.setBoolean(9, item.isSuccess());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    item.setInteractionId(rs.getInt(1));
                }
            }
            return item;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to persist AI interaction log: " + e.getMessage(), e);
        }
    }

    public List<AIInteraction> findByUserId(int userId) throws DatabaseException {
        String sql = "SELECT * FROM ai_interactions WHERE user_id = ? ORDER BY interaction_id DESC";
        List<AIInteraction> list = new ArrayList<>();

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
            throw new DatabaseException("Failed to query AI interactions for user id=" + userId, e);
        }
    }

    public List<AIInteraction> findByRepositoryId(int repositoryId) throws DatabaseException {
        String sql = "SELECT * FROM ai_interactions WHERE repository_id = ? ORDER BY interaction_id DESC";
        List<AIInteraction> list = new ArrayList<>();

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
            throw new DatabaseException("Failed to query AI interactions for repo id=" + repositoryId, e);
        }
    }

    private AIInteraction mapResultSet(ResultSet rs) throws SQLException {
        AIInteraction item = new AIInteraction();
        item.setInteractionId(rs.getInt("interaction_id"));
        item.setUserId(rs.getInt("user_id"));
        int repoId = rs.getInt("repository_id");
        if (!rs.wasNull()) {
            item.setRepositoryId(repoId);
        }
        item.setInteractionType(rs.getString("interaction_type"));
        item.setProvider(rs.getString("provider"));
        item.setModelUsed(rs.getString("model_used"));
        item.setPromptText(rs.getString("prompt_text"));
        item.setResponseText(rs.getString("response_text"));
        item.setLatencyMs(rs.getLong("latency_ms"));
        item.setSuccess(rs.getBoolean("success"));
        item.setCreatedAt(rs.getTimestamp("created_at"));
        return item;
    }
}
