package com.codeguard.ai;

/**
 * AI-powered assistant for performing whole-file and architectural code reviews.
 */
public class AICodeReviewer {

    private final AIService aiService;

    public AICodeReviewer() {
        this(AIService.getInstance());
    }

    public AICodeReviewer(AIService aiService) {
        this.aiService = aiService != null ? aiService : AIService.getInstance();
    }

    public AIResponse review(String fileName, String codeContent) {
        return aiService.reviewCode(fileName, codeContent);
    }
}
