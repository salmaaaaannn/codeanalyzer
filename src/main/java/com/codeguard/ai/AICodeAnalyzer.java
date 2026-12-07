package com.codeguard.ai;

import com.codeguard.model.CodeIssue;

/**
 * AI-powered assistant for analyzing and explaining detected code issues.
 */
public class AICodeAnalyzer {

    private final AIService aiService;

    public AICodeAnalyzer() {
        this(AIService.getInstance());
    }

    public AICodeAnalyzer(AIService aiService) {
        this.aiService = aiService != null ? aiService : AIService.getInstance();
    }

    public AIResponse explain(CodeIssue issue, String sourceSnippet) {
        return aiService.explainBug(issue, sourceSnippet);
    }
}
