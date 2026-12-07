package com.codeguard.github;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validates GitHub repository URLs and extracts repository owner and repository name.
 * Strictly enforces official GitHub HTTPS repository structures.
 */
public final class GitHubURLValidator {

    private static final Pattern GITHUB_URL_PATTERN = Pattern.compile(
            "^https?://(?:www\\.)?github\\.com/([a-zA-Z0-9_.-]+)/([a-zA-Z0-9_.-]+?)(?:\\.git)?/?$");

    private GitHubURLValidator() {
        // Prevent instantiation
    }

    /**
     * Checks whether the provided URL is a valid GitHub repository URL.
     *
     * @param url the URL string to test
     * @return true if valid, false otherwise
     */
    public static boolean isValid(String url) {
        if (url == null || url.isBlank()) {
            return false;
        }
        Matcher matcher = GITHUB_URL_PATTERN.matcher(url.trim());
        if (!matcher.matches()) {
            return false;
        }
        String owner = matcher.group(1);
        String repo = matcher.group(2);
        // Exclude reserved GitHub keywords
        return !isReservedOwner(owner) && !repo.isBlank();
    }

    /**
     * Validates the GitHub URL, throwing an informative IllegalArgumentException if invalid.
     *
     * @param url the URL string to validate
     * @throws IllegalArgumentException if the URL is null, blank, malformed, or not a GitHub repository
     */
    public static void validate(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("GitHub repository URL cannot be empty.");
        }
        String trimmed = url.trim();
        if (!trimmed.toLowerCase().startsWith("http://") && !trimmed.toLowerCase().startsWith("https://")) {
            throw new IllegalArgumentException("URL must start with http:// or https://");
        }
        if (!trimmed.toLowerCase().contains("github.com")) {
            throw new IllegalArgumentException("Only GitHub repositories (github.com) are currently supported.");
        }
        Matcher matcher = GITHUB_URL_PATTERN.matcher(trimmed);
        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "Invalid GitHub repository URL format. Expected: https://github.com/owner/repository");
        }
        String owner = matcher.group(1);
        if (isReservedOwner(owner)) {
            throw new IllegalArgumentException("Invalid repository owner: '" + owner + "' is a reserved keyword.");
        }
    }

    /**
     * Extracts the repository owner (user or organization name) from the URL.
     *
     * @param url valid GitHub repository URL
     * @return owner string
     * @throws IllegalArgumentException if URL is invalid
     */
    public static String extractOwner(String url) {
        validate(url);
        Matcher matcher = GITHUB_URL_PATTERN.matcher(url.trim());
        if (matcher.matches()) {
            return matcher.group(1);
        }
        throw new IllegalArgumentException("Failed to extract owner from URL: " + url);
    }

    /**
     * Extracts the repository name from the URL (stripping any trailing .git).
     *
     * @param url valid GitHub repository URL
     * @return repository name string
     * @throws IllegalArgumentException if URL is invalid
     */
    public static String extractRepositoryName(String url) {
        validate(url);
        Matcher matcher = GITHUB_URL_PATTERN.matcher(url.trim());
        if (matcher.matches()) {
            return matcher.group(2);
        }
        throw new IllegalArgumentException("Failed to extract repository name from URL: " + url);
    }

    /**
     * Produces a normalized, canonical clone URL ending with .git.
     *
     * @param url valid GitHub URL
     * @return normalized URL e.g. https://github.com/owner/repo.git
     */
    public static String normalizeUrl(String url) {
        String owner = extractOwner(url);
        String repo = extractRepositoryName(url);
        return "https://github.com/" + owner + "/" + repo + ".git";
    }

    private static boolean isReservedOwner(String owner) {
        if (owner == null) return true;
        String lower = owner.toLowerCase();
        return lower.equals("settings") || lower.equals("explore") ||
               lower.equals("marketplace") || lower.equals("pricing") ||
               lower.equals("about") || lower.equals("features");
    }
}
