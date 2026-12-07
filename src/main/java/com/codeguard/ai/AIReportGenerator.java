package com.codeguard.ai;

/**
 * AI-powered generator for executive summaries, code health insights, and quality roadmaps.
 */
public class AIReportGenerator {

    private final AIService aiService;

    public AIReportGenerator() {
        this(AIService.getInstance());
    }

    public AIReportGenerator(AIService aiService) {
        this.aiService = aiService != null ? aiService : AIService.getInstance();
    }

    public AIResponse generateExecutiveSummary(String repoName, int totalBugs, int securityRisks, int testCoveragePercent, double qualityScore) {
        String prompt = """
            You are a Chief Technology Officer and Principal Software Architect reviewing a repository code audit.
            Generate an executive repository health summary based on the following metrics:
            
            Repository Name: %s
            Total Bugs & Defects Detected: %d
            Security & Dependency Risks: %d
            Test Line Coverage: %d%%
            Overall Quality Score: %.1f / 100
            
            Structure the report into:
            1. Executive Assessment (Overall code quality & stability posture).
            2. High Priority Risks & Technical Debt (Key areas needing urgent attention).
            3. Recommended 30-Day Engineering Action Plan.
        """.formatted(repoName != null ? repoName : "Repository", totalBugs, securityRisks, testCoveragePercent, qualityScore);

        return aiService.generateContent(prompt, "EXECUTIVE_REPORT", 0);
    }
}
