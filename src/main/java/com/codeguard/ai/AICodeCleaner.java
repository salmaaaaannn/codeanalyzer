package com.codeguard.ai;

/**
 * AI-powered assistant for automated code refactoring, modernization, and readability improvements.
 */
public class AICodeCleaner {

    private final AIService aiService;

    public AICodeCleaner() {
        this(AIService.getInstance());
    }

    public AICodeCleaner(AIService aiService) {
        this.aiService = aiService != null ? aiService : AIService.getInstance();
    }

    public AIResponse suggestRefactoring(String fileName, String codeSnippet, String issueDescription) {
        String prompt = """
            You are a senior Java software architect and clean code specialist.
            Refactor and clean the following Java snippet to resolve: "%s".
            
            Follow these rules:
            1. Ensure Java 17+ best practices (try-with-resources, enhanced switch, var, records).
            2. Eliminate resource leaks, unhandled exceptions, and dead code.
            3. Maintain full backwards compatibility and method contracts.
            
            File: %s
            
            Code Snippet:
            ```java
            %s
            ```
            
            Return the clean refactored code followed by a bulleted explanation of improvements.
        """.formatted(issueDescription != null ? issueDescription : "General code smell / quality defect",
                      fileName != null ? fileName : "Target.java",
                      codeSnippet != null ? codeSnippet : "");

        return aiService.generateContent(prompt, "CODE_CLEANING", 0);
    }
}
