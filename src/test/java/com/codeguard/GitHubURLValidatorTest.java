package com.codeguard;

import com.codeguard.github.GitHubURLValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GitHubURLValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "https://github.com/torvalds/linux",
            "https://github.com/torvalds/linux.git",
            "https://github.com/spring-projects/spring-boot/",
            "http://github.com/apache/kafka",
            "https://www.github.com/google/guava.git"
    })
    @DisplayName("1. Valid GitHub URLs are accepted")
    void testValidGitHubUrls(String url) {
        assertTrue(GitHubURLValidator.isValid(url), "URL should be valid: " + url);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "   ",
            "https://gitlab.com/owner/repo",
            "https://bitbucket.org/owner/repo",
            "https://github.com",
            "https://github.com/onlyowner",
            "ftp://github.com/owner/repo",
            "not-a-valid-url"
    })
    @DisplayName("2. Invalid and non-GitHub URLs are rejected")
    void testInvalidUrls(String url) {
        assertFalse(GitHubURLValidator.isValid(url), "URL should be invalid: " + url);
    }

    @Test
    @DisplayName("3. Repository owner extraction works accurately")
    void testExtractOwner() {
        assertEquals("google", GitHubURLValidator.extractOwner("https://github.com/google/guava"));
        assertEquals("spring-projects", GitHubURLValidator.extractOwner("https://github.com/spring-projects/spring-boot.git"));
        assertEquals("apache", GitHubURLValidator.extractOwner("https://www.github.com/apache/maven/"));
    }

    @Test
    @DisplayName("4. Repository name extraction strips optional .git suffix")
    void testExtractRepositoryName() {
        assertEquals("guava", GitHubURLValidator.extractRepositoryName("https://github.com/google/guava"));
        assertEquals("spring-boot", GitHubURLValidator.extractRepositoryName("https://github.com/spring-projects/spring-boot.git"));
        assertEquals("maven", GitHubURLValidator.extractRepositoryName("https://www.github.com/apache/maven/"));
    }

    @Test
    @DisplayName("5. Unsupported URL formats and keywords throw IllegalArgumentException")
    void testUnsupportedUrlFormats() {
        // SSH format not supported initially
        assertThrows(IllegalArgumentException.class, () ->
                GitHubURLValidator.validate("git@github.com:owner/repo.git"));

        // Reserved GitHub keyword
        assertThrows(IllegalArgumentException.class, () ->
                GitHubURLValidator.validate("https://github.com/settings/profile"));

        // GitLab URL
        assertThrows(IllegalArgumentException.class, () ->
                GitHubURLValidator.validate("https://gitlab.com/apache/kafka"));
    }

    @Test
    @DisplayName("6. URL normalization produces standard clone URL ending with .git")
    void testNormalizeUrl() {
        assertEquals("https://github.com/google/guava.git",
                GitHubURLValidator.normalizeUrl("https://github.com/google/guava"));
        assertEquals("https://github.com/google/guava.git",
                GitHubURLValidator.normalizeUrl("https://github.com/google/guava/"));
        assertEquals("https://github.com/google/guava.git",
                GitHubURLValidator.normalizeUrl("https://www.github.com/google/guava.git"));
    }
}
