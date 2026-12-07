package com.codeguard;

import com.codeguard.github.RepositoryScanner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoryScannerTest {

    @Test
    @DisplayName("7. Build system detection identifies Maven, Gradle, Both, and Unknown")
    void testBuildSystemDetection(@TempDir Path tempDir) throws IOException {
        // Initially empty directory
        assertEquals("UNKNOWN", RepositoryScanner.detectBuildSystem(tempDir));

        // Create pom.xml -> MAVEN
        Path pom = tempDir.resolve("pom.xml");
        Files.createFile(pom);
        assertEquals("MAVEN", RepositoryScanner.detectBuildSystem(tempDir));

        // Add build.gradle -> BOTH
        Path gradle = tempDir.resolve("build.gradle");
        Files.createFile(gradle);
        assertEquals("BOTH", RepositoryScanner.detectBuildSystem(tempDir));

        // Remove pom.xml -> GRADLE
        Files.delete(pom);
        assertEquals("GRADLE", RepositoryScanner.detectBuildSystem(tempDir));
    }

    @Test
    @DisplayName("8. File filtering distinguishes Java sources, test files, and ignored directories")
    void testFileFiltering() {
        // Ignored directories
        assertTrue(RepositoryScanner.isIgnoredDirectory(".git"));
        assertTrue(RepositoryScanner.isIgnoredDirectory("target"));
        assertTrue(RepositoryScanner.isIgnoredDirectory("build"));
        assertTrue(RepositoryScanner.isIgnoredDirectory(".gradle"));
        assertTrue(RepositoryScanner.isIgnoredDirectory("node_modules"));
        assertFalse(RepositoryScanner.isIgnoredDirectory("src"));
        assertFalse(RepositoryScanner.isIgnoredDirectory("main"));

        // Java Test Files
        assertTrue(RepositoryScanner.isTestFile(Path.of("src/test/java/com/example/MyServiceTest.java")));
        assertTrue(RepositoryScanner.isTestFile(Path.of("src/test/java/com/example/UserTests.java")));
        assertTrue(RepositoryScanner.isTestFile(Path.of("src/test/java/com/example/PaymentTestCase.java")));
        assertTrue(RepositoryScanner.isTestFile(Path.of("src/test/java/com/example/TestHelper.java")));

        // Standard Java Sources (non-test)
        assertTrue(RepositoryScanner.isJavaSourceFile(Path.of("src/main/java/com/example/MyService.java")));
        assertTrue(RepositoryScanner.isJavaSourceFile(Path.of("src/main/java/com/example/App.java")));
        assertFalse(RepositoryScanner.isJavaSourceFile(Path.of("src/test/java/com/example/MyServiceTest.java")));
        assertFalse(RepositoryScanner.isJavaSourceFile(Path.of("pom.xml")));
        assertFalse(RepositoryScanner.isJavaSourceFile(Path.of("README.md")));
    }

    @Test
    @DisplayName("9. Repository path validation strictly prevents path traversal")
    void testRepositoryPathValidation(@TempDir Path workspaceDir) {
        Path validSubdir = workspaceDir.resolve("owner_repo");
        assertTrue(RepositoryScanner.isPathSafe(validSubdir, workspaceDir));

        Path deepSubdir = workspaceDir.resolve("owner_repo/nested/folder");
        assertTrue(RepositoryScanner.isPathSafe(deepSubdir, workspaceDir));

        // Malicious path traversal attempts
        Path traversalPath1 = workspaceDir.resolve("../../../etc/passwd");
        assertFalse(RepositoryScanner.isPathSafe(traversalPath1, workspaceDir));

        Path traversalPath2 = Path.of("/etc/shadow");
        assertFalse(RepositoryScanner.isPathSafe(traversalPath2, workspaceDir));
    }
}
