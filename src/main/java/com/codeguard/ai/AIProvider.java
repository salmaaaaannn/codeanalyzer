package com.codeguard.ai;

import com.codeguard.model.CodeIssue;

/**
 * Common contract for LLM backends (Gemini, OpenAI, etc.).
 */
public interface AIProvider {

    /**
     * Explains a detected code issue, detailing causes, risks, and prevention.
     */
    AIResponse explainBug(CodeIssue issue, String codeSnippet);

    /**
     * Recommends a concrete, refactored code fix for the detected issue.
     */
    AIResponse suggestFix(CodeIssue issue, String codeSnippet);

    /**
     * Performs a comprehensive code review of a file or code fragment.
     */
    AIResponse reviewCode(String fileName, String codeContent);

    /**
     * Tests connectivity and API key validity against the remote provider.
     */
    boolean testConnection();

    /**
     * Executes an arbitrary prompt using the provider.
     */
    AIResponse executePrompt(String promptText);

    /**
     * Returns the human-readable identifier for this provider.
     */
    String getProviderName();
}
