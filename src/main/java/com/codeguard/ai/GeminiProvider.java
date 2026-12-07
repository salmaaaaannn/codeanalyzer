package com.codeguard.ai;

import com.codeguard.model.CodeIssue;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Google Gemini API integration using standard Java HTTP Client and Gson.
 */
public class GeminiProvider implements AIProvider {

    private static final Logger LOGGER = Logger.getLogger(GeminiProvider.class.getName());
    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/";

    private final HttpClient httpClient;
    private final Gson gson;
    private final String apiKey;
    private final String model;

    public GeminiProvider() {
        this(AIConfig.getGeminiApiKey(), AIConfig.getGeminiModel());
    }

    public GeminiProvider(String apiKey, String model) {
        this.apiKey = apiKey != null ? apiKey : "";
        this.model = (model != null && !model.isBlank()) ? model : "gemini-1.5-flash";
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.gson = new Gson();
    }

    @Override
    public AIResponse explainBug(CodeIssue issue, String codeSnippet) {
        String prompt = AIPromptManager.buildBugExplanationPrompt(issue, codeSnippet);
        return executePrompt(prompt);
    }

    @Override
    public AIResponse suggestFix(CodeIssue issue, String codeSnippet) {
        String prompt = AIPromptManager.buildFixSuggestionPrompt(issue, codeSnippet);
        return executePrompt(prompt);
    }

    @Override
    public AIResponse reviewCode(String fileName, String codeContent) {
        String prompt = AIPromptManager.buildCodeReviewPrompt(fileName, codeContent);
        return executePrompt(prompt);
    }

    @Override
    public boolean testConnection() {
        if (apiKey.isBlank()) {
            return false;
        }
        AIResponse response = executePrompt("Respond with 'OK' if you can read this message.");
        return response.isSuccess();
    }

    @Override
    public String getProviderName() {
        return "Google Gemini (" + model + ")";
    }

    /**
     * Sends prompt payload to Gemini REST API and extracts text response.
     */
    public AIResponse executePrompt(String promptText) {
        if (apiKey.isBlank()) {
            return AIResponse.failure("Gemini API key is not configured.", "GEMINI");
        }

        try {
            String endpoint = BASE_URL + model + ":generateContent?key=" + apiKey;

            // Build request payload
            JsonObject textPart = new JsonObject();
            textPart.addProperty("text", promptText);

            JsonArray parts = new JsonArray();
            parts.add(textPart);

            JsonObject contentObj = new JsonObject();
            contentObj.add("parts", parts);

            JsonArray contents = new JsonArray();
            contents.add(contentObj);

            JsonObject payload = new JsonObject();
            payload.add("contents", contents);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(AIConfig.getTimeoutSeconds()))
                    .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(payload)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonObject jsonResponse = gson.fromJson(response.body(), JsonObject.class);
                if (jsonResponse.has("candidates")) {
                    JsonArray candidates = jsonResponse.getAsJsonArray("candidates");
                    if (!candidates.isEmpty()) {
                        JsonObject firstCandidate = candidates.get(0).getAsJsonObject();
                        JsonObject content = firstCandidate.getAsJsonObject("content");
                        if (content != null && content.has("parts")) {
                            JsonArray resParts = content.getAsJsonArray("parts");
                            if (!resParts.isEmpty()) {
                                String text = resParts.get(0).getAsJsonObject().get("text").getAsString();
                                return AIResponse.success(text, "GEMINI", model);
                            }
                        }
                    }
                }
                return AIResponse.failure("No text candidate returned from Gemini.", "GEMINI");
            } else {
                String errorMsg = "Gemini API error (HTTP " + response.statusCode() + "): ";
                try {
                    JsonObject errJson = gson.fromJson(response.body(), JsonObject.class);
                    if (errJson.has("error") && errJson.getAsJsonObject("error").has("message")) {
                        errorMsg += errJson.getAsJsonObject("error").get("message").getAsString();
                    } else {
                        errorMsg += response.body();
                    }
                } catch (Exception e) {
                    errorMsg += response.body();
                }
                return AIResponse.failure(errorMsg, "GEMINI");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return AIResponse.failure("Request was interrupted.", "GEMINI");
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to communicate with Gemini API", e);
            return AIResponse.failure("Gemini communication error: " + e.getMessage(), "GEMINI");
        }
    }
}
