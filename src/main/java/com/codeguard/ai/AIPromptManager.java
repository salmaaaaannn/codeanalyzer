package com.codeguard.ai;

import com.codeguard.model.CodeIssue;

/**
 * Prompt engineering manager that constructs optimized prompts for LLM queries.
 */
public class AIPromptManager {

    private AIPromptManager() {
    }

    public static String buildBugExplanationPrompt(CodeIssue issue, String codeSnippet) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are CodeGuard, an expert senior Java architect and static analysis specialist.\n\n");
        sb.append("Please analyze and explain the following static analysis finding:\n\n");
        sb.append("Rule ID: ").append(issue.getRuleId()).append("\n");
        sb.append("Severity: ").append(issue.getSeverity()).append("\n");
        sb.append("Title: ").append(issue.getTitle()).append("\n");
        sb.append("File: ").append(issue.getFilePath()).append(" (Line ").append(issue.getLineNumber()).append(")\n");
        sb.append("Static Analysis Description: ").append(issue.getDescription()).append("\n");

        if (issue.getRecommendation() != null && !issue.getRecommendation().isBlank()) {
            sb.append("Engine Recommendation: ").append(issue.getRecommendation()).append("\n");
        }

        if (codeSnippet != null && !codeSnippet.isBlank()) {
            sb.append("\nCode Context:\n```java\n").append(codeSnippet).append("\n```\n");
        }

        sb.append("\nPlease provide a clear, concise explanation structured as follows:\n");
        sb.append("1. **Root Cause Analysis**: Why does this pattern cause a bug or code smell in Java?\n");
        sb.append("2. **Potential Runtime Impact**: What happens at runtime (exceptions, memory leaks, performance degradation)?\n");
        sb.append("3. **Recommended Fix Strategy**: Best practice Java solution to resolve this issue.\n");

        return sb.toString();
    }

    public static String buildFixSuggestionPrompt(CodeIssue issue, String codeSnippet) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are CodeGuard, an expert Java refactoring assistant.\n\n");
        sb.append("Given the following issue and code snippet, provide a refactored fix:\n\n");
        sb.append("Issue: [").append(issue.getSeverity()).append("] ").append(issue.getTitle()).append(" (Rule: ").append(issue.getRuleId()).append(")\n");
        sb.append("File: ").append(issue.getFilePath()).append(" Line: ").append(issue.getLineNumber()).append("\n");

        if (codeSnippet != null && !codeSnippet.isBlank()) {
            sb.append("\nOriginal Code:\n```java\n").append(codeSnippet).append("\n```\n");
        }

        sb.append("\nPlease output:\n");
        sb.append("1. **Refactored Code**: Provide the clean, modern Java fix in a fenced ```java code block.\n");
        sb.append("2. **Key Changes**: Brief bullet points explaining what was changed and why.\n");

        return sb.toString();
    }

    public static String buildCodeReviewPrompt(String fileName, String codeContent) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are CodeGuard, an expert software architect conducting a code review.\n\n");
        sb.append("Please review the following Java file: ").append(fileName).append("\n\n");
        sb.append("```java\n").append(codeContent).append("\n```\n\n");
        sb.append("Provide a professional review covering:\n");
        sb.append("- Architecture & Design Patterns (SOLID principles, OOP structure)\n");
        sb.append("- Error Handling & Resource Management\n");
        sb.append("- Readability, Naming Conventions, and Code Smells\n");
        sb.append("- Top 3 Priority Improvements\n");

        return sb.toString();
    }
}
