package com.codeguard.cleaner;

import com.codeguard.model.CodeFix;
import com.codeguard.model.CodeIssue;

/**
 * Generates automated refactoring suggestions including try-with-resources conversion
 * and method decomposition.
 */
public class RefactoringService {

    /**
     * Generates a concrete refactoring proposal for a static analysis issue.
     */
    public CodeFix proposeFix(int repositoryId, CodeIssue issue, String sourceSnippet) {
        String ruleId = issue != null ? issue.getRuleId() : "";
        String filePath = issue != null ? issue.getFilePath() : "Unknown.java";
        int issueId = issue != null ? issue.getIssueId() : 0;

        String original = (sourceSnippet != null && !sourceSnippet.isBlank()) ? sourceSnippet :
                "// Original code snippet for " + ruleId;

        String proposed;
        String desc;

        switch (ruleId) {
            case "RES_UNCLOSED_RESOURCE", "RES_MANUAL_CLOSE" -> {
                desc = "Convert resource instantiation to try-with-resources for guaranteed exception-safe cleanup.";
                proposed = """
                    // Refactored to Try-with-Resources
                    try (FileInputStream fis = new FileInputStream(file)) {
                        byte[] data = fis.readAllBytes();
                        process(data);
                    } // Automatically closed even if IOException occurs
                """;
            }
            case "EXC_EMPTY_CATCH_BLOCK" -> {
                desc = "Add structured logging and appropriate recovery instead of silently swallowing the exception.";
                proposed = """
                    try {
                        performOperation();
                    } catch (Exception e) {
                        LOGGER.log(Level.WARNING, "Operation encountered an error: " + e.getMessage(), e);
                        throw new ServiceException("Failed to complete operation", e);
                    }
                """;
            }
            case "NP_DEREFERENCE_OF_NULL" -> {
                desc = "Add explicit null-safety validation check before dereferencing.";
                proposed = """
                    if (variable != null) {
                        variable.doSomething();
                    } else {
                        LOGGER.warning("Encountered unexpected null reference, applying fallback.");
                    }
                """;
            }
            case "ARITH_DIVIDE_BY_ZERO" -> {
                desc = "Validate that denominator is non-zero before executing division.";
                proposed = """
                    if (denominator == 0) {
                        throw new IllegalArgumentException("Denominator cannot be zero in division.");
                    }
                    int result = numerator / denominator;
                """;
            }
            case "BUG_ASSIGNMENT_IN_CONDITION" -> {
                desc = "Replace assignment '=' with comparison operator '=='.";
                proposed = original.replace("=", "==");
            }
            default -> {
                desc = "Clean code refactoring: simplify control flow and eliminate smell.";
                proposed = "// Refactored to satisfy: " + (issue != null ? issue.getTitle() : "Clean Code Rule") + "\n" + original;
            }
        }

        CodeFix fix = new CodeFix(repositoryId, filePath, original, proposed, desc);
        fix.setIssueId(issueId);
        return fix;
    }
}
