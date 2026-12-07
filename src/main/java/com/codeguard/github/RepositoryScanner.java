package com.codeguard.github;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Scans a local repository directory tree to calculate file statistics and detect build systems.
 * Safely filters out generated, build, and version control directories.
 */
public class RepositoryScanner {

    public static final Set<String> IGNORED_DIRECTORY_NAMES = Set.of(
            ".git",
            "target",
            "build",
            ".gradle",
            "out",
            "node_modules",
            ".idea",
            ".vscode",
            ".settings",
            "bin"
    );

    /**
     * Determines whether a directory should be skipped during repository exploration.
     *
     * @param dirName directory simple name
     * @return true if ignored, false otherwise
     */
    public static boolean isIgnoredDirectory(String dirName) {
        if (dirName == null) return true;
        return IGNORED_DIRECTORY_NAMES.contains(dirName.toLowerCase());
    }

    /**
     * Checks if a file path is considered a Java test file.
     *
     * @param path the file Path
     * @return true if test file, false otherwise
     */
    public static boolean isTestFile(Path path) {
        if (path == null) return false;
        String fileName = path.getFileName().toString();
        if (!fileName.endsWith(".java")) {
            return false;
        }

        String normalizedPath = path.toString().replace(File.separatorChar, '/');
        if (normalizedPath.contains("/src/test/") || normalizedPath.contains("/test/")) {
            return true;
        }

        String baseName = fileName.substring(0, fileName.length() - 5);
        return baseName.endsWith("Test") || baseName.endsWith("Tests") ||
               baseName.endsWith("TestCase") || baseName.startsWith("Test");
    }

    /**
     * Checks if a file path is a standard Java source file (non-test).
     */
    public static boolean isJavaSourceFile(Path path) {
        if (path == null) return false;
        String fileName = path.getFileName().toString();
        return fileName.endsWith(".java") && !isTestFile(path);
    }

    /**
     * Detects build configuration from the root of the cloned repository.
     *
     * @param repoDir root repository directory
     * @return "MAVEN", "GRADLE", "BOTH", or "UNKNOWN"
     */
    public static String detectBuildSystem(Path repoDir) {
        if (repoDir == null || !Files.isDirectory(repoDir)) {
            return "UNKNOWN";
        }

        boolean hasMaven = Files.exists(repoDir.resolve("pom.xml"));
        boolean hasGradle = Files.exists(repoDir.resolve("build.gradle")) ||
                            Files.exists(repoDir.resolve("build.gradle.kts")) ||
                            Files.exists(repoDir.resolve("settings.gradle")) ||
                            Files.exists(repoDir.resolve("settings.gradle.kts"));

        if (hasMaven && hasGradle) {
            return "BOTH";
        } else if (hasMaven) {
            return "MAVEN";
        } else if (hasGradle) {
            return "GRADLE";
        } else {
            return "UNKNOWN";
        }
    }

    /**
     * Validates that a target path is strictly within the allowed workspace directory.
     * Prevents filesystem path traversal attacks.
     *
     * @param candidatePath proposed path
     * @param workspaceRoot base allowed workspace
     * @return true if candidatePath is within workspaceRoot, false otherwise
     */
    public static boolean isPathSafe(Path candidatePath, Path workspaceRoot) {
        if (candidatePath == null || workspaceRoot == null) return false;
        try {
            Path normalizedCandidate = candidatePath.toAbsolutePath().normalize();
            Path normalizedRoot = workspaceRoot.toAbsolutePath().normalize();
            return normalizedCandidate.startsWith(normalizedRoot);
        } catch (Exception e) {
            return false;
        }
    }
}
