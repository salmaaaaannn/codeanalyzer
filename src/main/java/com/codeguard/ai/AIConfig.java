package com.codeguard.ai;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Configuration manager for AI integrations (Google Gemini & OpenAI).
 * Supports loading from environment variables, local properties, or classpath.
 */
public class AIConfig {

    private static final Logger LOGGER = Logger.getLogger(AIConfig.class.getName());

    public enum AIProviderType {
        NONE,
        GEMINI,
        OPENAI
    }

    private static AIProviderType provider = AIProviderType.GEMINI;
    private static String geminiApiKey = "";
    private static String openaiApiKey = "";
    private static String geminiModel = "gemini-1.5-flash";
    private static String openaiModel = "gpt-4o-mini";
    private static int timeoutSeconds = 20;

    static {
        loadConfiguration();
    }

    private AIConfig() {
    }

    public static synchronized void loadConfiguration() {
        Properties properties = new Properties();

        // 1. Try local application.properties
        File localFile = new File("application.properties");
        if (localFile.exists()) {
            try (InputStream in = new FileInputStream(localFile)) {
                properties.load(in);
            } catch (IOException e) {
                LOGGER.log(Level.WARNING, "Failed to read local application.properties for AI config", e);
            }
        } else {
            // 2. Classpath
            try (InputStream in = AIConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
                if (in != null) {
                    properties.load(in);
                }
            } catch (IOException e) {
                LOGGER.log(Level.WARNING, "Failed to read classpath application.properties for AI config", e);
            }
        }

        // 3. Environment variables take precedence
        String envProvider = System.getenv("CODEGUARD_AI_PROVIDER");
        String envGeminiKey = System.getenv("GEMINI_API_KEY");
        String envOpenAiKey = System.getenv("OPENAI_API_KEY");
        String envGeminiModel = System.getenv("GEMINI_MODEL");
        String envOpenAiModel = System.getenv("OPENAI_MODEL");

        geminiApiKey = (envGeminiKey != null && !envGeminiKey.isBlank()) ? envGeminiKey :
                properties.getProperty("ai.gemini.key", "");

        openaiApiKey = (envOpenAiKey != null && !envOpenAiKey.isBlank()) ? envOpenAiKey :
                properties.getProperty("ai.openai.key", "");

        geminiModel = (envGeminiModel != null && !envGeminiModel.isBlank()) ? envGeminiModel :
                properties.getProperty("ai.gemini.model", "gemini-1.5-flash");

        openaiModel = (envOpenAiModel != null && !envOpenAiModel.isBlank()) ? envOpenAiModel :
                properties.getProperty("ai.openai.model", "gpt-4o-mini");

        String selectedProvider = (envProvider != null && !envProvider.isBlank()) ? envProvider :
                properties.getProperty("ai.provider", "GEMINI");

        try {
            provider = AIProviderType.valueOf(selectedProvider.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            provider = AIProviderType.GEMINI;
        }

        String timeoutProp = properties.getProperty("ai.timeout.seconds");
        if (timeoutProp != null) {
            try {
                timeoutSeconds = Integer.parseInt(timeoutProp.trim());
            } catch (NumberFormatException ignored) {
                timeoutSeconds = 20;
            }
        }
    }

    public static synchronized void setConfig(AIProviderType newProvider, String apiKey, String model) {
        provider = newProvider;
        if (newProvider == AIProviderType.GEMINI) {
            geminiApiKey = apiKey;
            if (model != null && !model.isBlank()) geminiModel = model;
        } else if (newProvider == AIProviderType.OPENAI) {
            openaiApiKey = apiKey;
            if (model != null && !model.isBlank()) openaiModel = model;
        }
    }

    public static AIProviderType getProvider() {
        return provider;
    }

    public static String getGeminiApiKey() {
        return geminiApiKey;
    }

    public static String getOpenaiApiKey() {
        return openaiApiKey;
    }

    public static String getGeminiModel() {
        return geminiModel;
    }

    public static String getOpenaiModel() {
        return openaiModel;
    }

    public static int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    /**
     * Checks whether an API key is available for the currently selected provider.
     */
    public static boolean isConfigured() {
        return switch (provider) {
            case GEMINI -> geminiApiKey != null && !geminiApiKey.isBlank();
            case OPENAI -> openaiApiKey != null && !openaiApiKey.isBlank();
            case NONE -> false;
        };
    }

    public static String getActiveApiKey() {
        return switch (provider) {
            case GEMINI -> geminiApiKey;
            case OPENAI -> openaiApiKey;
            case NONE -> "";
        };
    }

    public static String getActiveModel() {
        return switch (provider) {
            case GEMINI -> geminiModel;
            case OPENAI -> openaiModel;
            case NONE -> "none";
        };
    }
}
