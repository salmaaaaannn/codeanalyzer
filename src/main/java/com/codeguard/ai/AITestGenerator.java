package com.codeguard.ai;

/**
 * AI-powered generator for JUnit 5 test cases and edge scenario suites.
 */
public class AITestGenerator {

    private final AIService aiService;

    public AITestGenerator() {
        this(AIService.getInstance());
    }

    public AITestGenerator(AIService aiService) {
        this.aiService = aiService != null ? aiService : AIService.getInstance();
    }

    public AIResponse generateJUnitTests(String className, String methodSignature, String methodBody) {
        String prompt = """
            You are an expert Java testing engineer. Generate a comprehensive JUnit 5 test class
            for the following method. Include positive cases, negative cases, boundary values,
            and null pointer tests. Use standard Assertions and clean Mockito where needed.
            
            Target Class: %s
            Method Signature: %s
            
            Source Code:
            ```java
            %s
            ```
            
            Provide only production-grade, executable JUnit 5 Java code.
        """.formatted(className, methodSignature, methodBody != null ? methodBody : "// Method body");

        return aiService.generateContent(prompt, "TEST_GENERATION", 0);
    }
}
