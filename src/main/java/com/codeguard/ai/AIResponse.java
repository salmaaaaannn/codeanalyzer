package com.codeguard.ai;

/**
 * Standardized response object for AI API interactions.
 */
public class AIResponse {

    private final boolean success;
    private final String content;
    private final String errorMessage;
    private final String provider;
    private final String modelUsed;

    public AIResponse(boolean success, String content, String errorMessage, String provider, String modelUsed) {
        this.success = success;
        this.content = content != null ? content : "";
        this.errorMessage = errorMessage != null ? errorMessage : "";
        this.provider = provider != null ? provider : "UNKNOWN";
        this.modelUsed = modelUsed != null ? modelUsed : "UNKNOWN";
    }

    public static AIResponse success(String content, String provider, String modelUsed) {
        return new AIResponse(true, content, null, provider, modelUsed);
    }

    public static AIResponse failure(String errorMessage, String provider) {
        return new AIResponse(false, null, errorMessage, provider, "none");
    }

    public boolean isSuccess() {
        return success;
    }

    public String getContent() {
        return content;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public String getProvider() {
        return provider;
    }

    public String getModelUsed() {
        return modelUsed;
    }

    @Override
    public String toString() {
        return success ? "[" + provider + ":" + modelUsed + "] " + content :
                "[" + provider + " ERROR] " + errorMessage;
    }
}
