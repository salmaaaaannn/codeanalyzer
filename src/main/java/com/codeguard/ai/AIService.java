package com.codeguard.ai;

import com.codeguard.model.CodeIssue;

import java.util.logging.Logger;

/**
 * Centralized, pluggable AI Service orchestrating code intelligence requests
 * across all CodeGuard modules. Static analysis runs independently even if AI is disabled.
 */
public class AIService {

    private static final Logger LOGGER = Logger.getLogger(AIService.class.getName());
    private static AIService instance;

    private AIProvider activeProvider;

    public AIService() {
        refreshProvider();
    }

    public static synchronized AIService getInstance() {
        if (instance == null) {
            instance = new AIService();
        }
        return instance;
    }

    public synchronized void setCustomProvider(AIProvider provider) {
        this.activeProvider = provider;
    }

    public synchronized void refreshProvider() {
        if (!AIConfig.isConfigured()) {
            this.activeProvider = null;
            return;
        }

        switch (AIConfig.getProvider()) {
            case GEMINI -> this.activeProvider = new GeminiProvider();
            case OPENAI -> this.activeProvider = new OpenAIProvider();
            case NONE -> this.activeProvider = null;
        }
    }

    public boolean isConfigured() {
        return activeProvider != null && AIConfig.isConfigured();
    }

    public String getActiveProviderDescription() {
        if (activeProvider == null) {
            return "No AI provider configured (Offline mode)";
        }
        return activeProvider.getProviderName();
    }

    public AIResponse explainBug(CodeIssue issue, String codeSnippet) {
        if (!isConfigured()) {
            return AIResponse.failure(
                    "AI intelligence is currently disabled or no API key is provided. Configure GEMINI_API_KEY or OPENAI_API_KEY in application.properties or environment variables to enable AI explanations.",
                    "NONE"
            );
        }
        return activeProvider.explainBug(issue, codeSnippet);
    }

    public AIResponse suggestFix(CodeIssue issue, String codeSnippet) {
        if (!isConfigured()) {
            return AIResponse.failure(
                    "AI intelligence is currently disabled. Please configure an AI API key to enable automated fix suggestions.",
                    "NONE"
            );
        }
        return activeProvider.suggestFix(issue, codeSnippet);
    }

    public AIResponse reviewCode(String fileName, String codeContent) {
        if (!isConfigured()) {
            return AIResponse.failure(
                    "AI intelligence is currently disabled. Please configure an AI API key to enable AI Code Review.",
                    "NONE"
            );
        }
        return activeProvider.reviewCode(fileName, codeContent);
    }

    public AIResponse generateContent(String prompt) {
        return generateContent(prompt, "GENERAL", 0);
    }

    public AIResponse generateContent(String prompt, String interactionType, int repositoryId) {
        if (!isConfigured()) {
            return AIResponse.failure(
                    "AI intelligence is currently disabled. Please configure an AI API key.",
                    "NONE"
            );
        }

        long start = System.currentTimeMillis();
        AIResponse response = activeProvider.executePrompt(prompt);
        long latency = System.currentTimeMillis() - start;

        // Audit interaction to database if possible
        try {
            com.codeguard.dao.AIHistoryDAO historyDAO = new com.codeguard.dao.AIHistoryDAO();
            com.codeguard.model.AIInteraction interaction = new com.codeguard.model.AIInteraction();
            interaction.setInteractionType(interactionType != null ? interactionType : "PROMPT");
            interaction.setProvider(AIConfig.getProvider().name());
            interaction.setModelUsed(activeProvider.getProviderName());
            interaction.setPromptText(prompt);
            interaction.setResponseText(response.isSuccess() ? response.getContent() : response.getErrorMessage());
            interaction.setLatencyMs(latency);
            interaction.setSuccess(response.isSuccess());
            interaction.setRepositoryId(repositoryId > 0 ? repositoryId : null);
            interaction.setUserId(1); // Default/system user context
            historyDAO.save(interaction);
        } catch (Exception e) {
            LOGGER.fine("Could not record AI interaction audit log: " + e.getMessage());
        }

        return response;
    }

    public boolean testConnection() {
        if (!isConfigured()) {
            return false;
        }
        return activeProvider.testConnection();
    }
}
