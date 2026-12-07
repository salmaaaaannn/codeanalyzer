package com.codeguard.model;

import java.sql.Timestamp;

/**
 * Domain model representing an audited interaction with external AI providers.
 */
public class AIInteraction {

    private int interactionId;
    private int userId;
    private Integer repositoryId;
    private String interactionType; // BUG_EXPLANATION, FIX_SUGGESTION, TEST_GENERATION, CODE_REVIEW, etc.
    private String provider; // GEMINI, OPENAI, MOCK
    private String modelUsed;
    private String promptText;
    private String responseText;
    private long latencyMs;
    private boolean success;
    private Timestamp createdAt;

    public AIInteraction() {
        this.success = true;
    }

    public AIInteraction(int userId, Integer repositoryId, String interactionType,
                         String provider, String modelUsed, String promptText,
                         String responseText, long latencyMs, boolean success) {
        this.userId = userId;
        this.repositoryId = repositoryId;
        this.interactionType = interactionType;
        this.provider = provider;
        this.modelUsed = modelUsed;
        this.promptText = promptText;
        this.responseText = responseText;
        this.latencyMs = latencyMs;
        this.success = success;
    }

    public int getInteractionId() {
        return interactionId;
    }

    public void setInteractionId(int interactionId) {
        this.interactionId = interactionId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Integer getRepositoryId() {
        return repositoryId;
    }

    public void setRepositoryId(Integer repositoryId) {
        this.repositoryId = repositoryId;
    }

    public String getInteractionType() {
        return interactionType;
    }

    public void setInteractionType(String interactionType) {
        this.interactionType = interactionType;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getModelUsed() {
        return modelUsed;
    }

    public void setModelUsed(String modelUsed) {
        this.modelUsed = modelUsed;
    }

    public String getPromptText() {
        return promptText;
    }

    public void setPromptText(String promptText) {
        this.promptText = promptText;
    }

    public String getResponseText() {
        return responseText;
    }

    public void setResponseText(String responseText) {
        this.responseText = responseText;
    }

    public long getLatencyMs() {
        return latencyMs;
    }

    public void setLatencyMs(long latencyMs) {
        this.latencyMs = latencyMs;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
