package com.codeguard.ai;

import com.codeguard.model.CodeIssue;

/**
 * AI-powered assistant for generating concrete code fix recommendations.
 */
public class AIFixSuggester {

    private final AIService aiService;

    public AIFixSuggester() {
        this(AIService.getInstance());
    }

    public AIFixSuggester(AIService aiService) {
        this.aiService = aiService != null ? aiService : AIService.getInstance();
    }

    public AIResponse suggestFix(CodeIssue issue, String sourceSnippet) {
        return aiService.suggestFix(issue, sourceSnippet);
    }
}
