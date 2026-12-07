package com.codeguard;

import com.codeguard.ai.AICodeAnalyzer;
import com.codeguard.ai.AICodeReviewer;
import com.codeguard.ai.AIConfig;
import com.codeguard.ai.AIFixSuggester;
import com.codeguard.ai.AIPromptManager;
import com.codeguard.ai.AIProvider;
import com.codeguard.ai.AIResponse;
import com.codeguard.ai.AIService;
import com.codeguard.model.CodeIssue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AIServiceTest {

    private AIService aiService;

    @BeforeEach
    void setUp() {
        aiService = new AIService();
    }

    @AfterEach
    void tearDown() {
        AIConfig.setConfig(AIConfig.AIProviderType.NONE, "", "");
        aiService.refreshProvider();
    }

    @Test
    @DisplayName("AIPromptManager constructs structured prompts containing issue context")
    void testPromptManager() {
        CodeIssue issue = new CodeIssue(
                "NP_DEREFERENCE", "BUG", "CRITICAL", "Null Dereference",
                "Dereferencing null", "Test.java", 42, "Check null"
        );

        String prompt = AIPromptManager.buildBugExplanationPrompt(issue, "String x = null; x.length();");
        assertTrue(prompt.contains("NP_DEREFERENCE"));
        assertTrue(prompt.contains("CRITICAL"));
        assertTrue(prompt.contains("Test.java"));
        assertTrue(prompt.contains("x.length()"));

        String fixPrompt = AIPromptManager.buildFixSuggestionPrompt(issue, "String x = null;");
        assertTrue(fixPrompt.contains("Refactored Code"));

        String reviewPrompt = AIPromptManager.buildCodeReviewPrompt("Service.java", "class Service {}");
        assertTrue(reviewPrompt.contains("Service.java"));
    }

    @Test
    @DisplayName("AIService returns informative failure message when AI is unconfigured (offline mode)")
    void testOfflineModeWhenUnconfigured() {
        AIConfig.setConfig(AIConfig.AIProviderType.NONE, "", "");
        aiService.refreshProvider();

        assertFalse(aiService.isConfigured());

        CodeIssue issue = new CodeIssue("TEST", "BUG", "LOW", "Test", "Desc", "A.java", 1, "Rec");
        AIResponse response = aiService.explainBug(issue, "code");

        assertFalse(response.isSuccess());
        assertTrue(response.getErrorMessage().contains("disabled"));
    }

    @Test
    @DisplayName("AIService routes calls to active custom AIProvider when configured")
    void testCustomProviderDelegation() {
        AIProvider mockProvider = new AIProvider() {
            @Override
            public AIResponse explainBug(CodeIssue issue, String codeSnippet) {
                return AIResponse.success("Explained: " + issue.getTitle(), "MOCK", "mock-model");
            }

            @Override
            public AIResponse suggestFix(CodeIssue issue, String codeSnippet) {
                return AIResponse.success("Fix: Use Optional", "MOCK", "mock-model");
            }

            @Override
            public AIResponse reviewCode(String fileName, String codeContent) {
                return AIResponse.success("Review: Excellent architecture", "MOCK", "mock-model");
            }

            @Override
            public boolean testConnection() {
                return true;
            }

            @Override
            public AIResponse executePrompt(String promptText) {
                return AIResponse.success("Prompt Response: " + promptText, "MOCK", "mock-model");
            }

            @Override
            public String getProviderName() {
                return "MockProvider";
            }
        };

        AIConfig.setConfig(AIConfig.AIProviderType.GEMINI, "test-api-key", "gemini-1.5-flash");
        aiService.setCustomProvider(mockProvider);

        assertTrue(aiService.isConfigured());
        assertEquals("MockProvider", aiService.getActiveProviderDescription());
        assertTrue(aiService.testConnection());

        CodeIssue issue = new CodeIssue("RULE", "BUG", "HIGH", "Memory Leak", "Desc", "A.java", 1, "Fix");

        AIResponse explainRes = aiService.explainBug(issue, "leak()");
        assertTrue(explainRes.isSuccess());
        assertEquals("Explained: Memory Leak", explainRes.getContent());

        AIResponse fixRes = aiService.suggestFix(issue, "leak()");
        assertTrue(fixRes.isSuccess());
        assertEquals("Fix: Use Optional", fixRes.getContent());

        AIResponse reviewRes = aiService.reviewCode("App.java", "class App {}");
        assertTrue(reviewRes.isSuccess());
        assertEquals("Review: Excellent architecture", reviewRes.getContent());
    }

    @Test
    @DisplayName("Helper facades delegate to AIService correctly")
    void testHelperFacades() {
        AIProvider mockProvider = new AIProvider() {
            @Override
            public AIResponse explainBug(CodeIssue issue, String codeSnippet) {
                return AIResponse.success("Facade Explanation", "MOCK", "v1");
            }

            @Override
            public AIResponse suggestFix(CodeIssue issue, String codeSnippet) {
                return AIResponse.success("Facade Fix", "MOCK", "v1");
            }

            @Override
            public AIResponse reviewCode(String fileName, String codeContent) {
                return AIResponse.success("Facade Review", "MOCK", "v1");
            }

            @Override
            public AIResponse executePrompt(String promptText) {
                return AIResponse.success("Facade Executed: " + promptText, "MOCK", "v1");
            }

            @Override
            public boolean testConnection() {
                return true;
            }

            @Override
            public String getProviderName() {
                return "Mock";
            }
        };

        AIConfig.setConfig(AIConfig.AIProviderType.GEMINI, "valid-key", "gemini-1.5-flash");
        aiService.setCustomProvider(mockProvider);

        AICodeAnalyzer analyzer = new AICodeAnalyzer(aiService);
        AIFixSuggester suggester = new AIFixSuggester(aiService);
        AICodeReviewer reviewer = new AICodeReviewer(aiService);

        CodeIssue issue = new CodeIssue("R1", "BUG", "LOW", "T1", "D1", "F1.java", 1, "Rec");

        assertEquals("Facade Explanation", analyzer.explain(issue, "").getContent());
        assertEquals("Facade Fix", suggester.suggestFix(issue, "").getContent());
        assertEquals("Facade Review", reviewer.review("F.java", "").getContent());
    }
}
