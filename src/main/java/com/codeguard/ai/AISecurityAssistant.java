package com.codeguard.ai;

/**
 * AI-powered assistant for explaining security vulnerabilities, CVEs, secrets, and injection risks.
 */
public class AISecurityAssistant {

    private final AIService aiService;

    public AISecurityAssistant() {
        this(AIService.getInstance());
    }

    public AISecurityAssistant(AIService aiService) {
        this.aiService = aiService != null ? aiService : AIService.getInstance();
    }

    public AIResponse explainVulnerability(String cveId, String component, String description) {
        String prompt = """
            You are a cybersecurity expert specializing in application security and dependency CVEs.
            Provide an executive explanation and remediation guide for the following security risk:
            
            Vulnerability / CVE: %s
            Affected Component: %s
            Description: %s
            
            Explain:
            1. Threat Model & Exploitability (How an attacker could exploit this).
            2. Impact (Confidentiality, Integrity, Availability).
            3. Exact Remediation Steps (Patched version, configuration mitigation, or code replacement).
        """.formatted(cveId != null ? cveId : "Security Flaw",
                      component != null ? component : "Source Component",
                      description != null ? description : "");

        return aiService.generateContent(prompt, "SECURITY_EXPLANATION", 0);
    }
}
