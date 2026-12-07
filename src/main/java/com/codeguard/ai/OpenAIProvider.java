package com.codeguard.ai;

import com.codeguard.model.CodeIssue;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * OpenAI API integration (GPT-4o-mini / GPT-3.5-turbo) using Java HTTP Client and Gson.
 */
public class OpenAIProvider implements AIProvider {

    private static final Logger LOGGER = Logger.getLogger(OpenAIProvider.class.getName());
    private static final String ENDPOINT = "https://api.openai.com/v1/chat/completions";

    private final HttpClient httpClient;
    private final Gson gson;
    private final String apiKey;
    private final String model;

    public OpenAIProvider() {
        this(AIConfig.getOpenaiApiKey(), AIConfig.getOpenaiModel());
    }

    public OpenAIProvider(String apiKey, String model) {
        this.apiKey = apiKey != null ? apiKey : "";
        this.model = (model != null && !model.isBlank()) ? model : "gpt-4o-mini";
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
        return "OpenAI (" + model + ")";
    }

    public AIResponse executePrompt(String promptText) {
        if (apiKey.isBlank()) {
            return AIResponse.failure("OpenAI API key is not configured.", "OPENAI");
        }

        try {
            JsonObject message = new JsonObject();
            message.addProperty("role", "user");
            message.addProperty("content", promptText);

            JsonArray messages = new JsonArray();
            messages.add(message);

            JsonObject payload = new JsonObject();
            payload.addProperty("model", model);
            payload.add("messages", messages);
            payload.addProperty("temperature", 0.2);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ENDPOINT))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(Duration.ofSeconds(AIConfig.getTimeoutSeconds()))
                    .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(payload)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonObject json = gson.fromJson(response.body(), JsonObject.class);
                if (json.has("choices")) {
                    JsonArray choices = json.getAsJsonArray("choices");
                    if (!choices.isEmpty()) {
                        JsonObject first = choices.get(0).getAsJsonObject();
                        JsonObject msg = first.getAsJsonObject("message");
                        if (msg != null && msg.has("content")) {
                            return AIResponse.success(msg.get("content").getAsString(), "OPENAI", model);
                        }
                    }
                }
                return AIResponse.failure("No text returned in OpenAI choices.", "OPENAI");
            } else {
                String errorMsg = "OpenAI API error (HTTP " + response.statusCode() + "): ";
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
                return AIResponse.failure(errorMsg, "OPENAI");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return AIResponse.failure("Request was interrupted.", "OPENAI");
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to communicate with OpenAI API", e);
            return AIResponse.failure("OpenAI communication error: " + e.getMessage(), "OPENAI");
        }
    }
}
