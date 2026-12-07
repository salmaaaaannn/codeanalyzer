package com.codeguard.security;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts declared third-party dependencies from Maven pom.xml and Gradle build.gradle files.
 */
public class DependencyScanner {

    public static class DependencyItem {
        private final String groupId;
        private final String artifactId;
        private final String version;

        public DependencyItem(String groupId, String artifactId, String version) {
            this.groupId = groupId != null ? groupId.trim() : "";
            this.artifactId = artifactId != null ? artifactId.trim() : "";
            this.version = version != null ? version.trim() : "LATEST";
        }

        public String getGroupId() { return groupId; }
        public String getArtifactId() { return artifactId; }
        public String getVersion() { return version; }
        public String getCoordinate() { return groupId + ":" + artifactId; }

        @Override
        public String toString() {
            return groupId + ":" + artifactId + ":" + version;
        }
    }

    private static final Pattern MAVEN_DEP_PATTERN = Pattern.compile(
            "<dependency>\\s*<groupId>([^<]+)</groupId>\\s*<artifactId>([^<]+)</artifactId>(?:\\s*<version>([^<]+)</version>)?",
            Pattern.DOTALL
    );

    private static final Pattern GRADLE_DEP_PATTERN = Pattern.compile(
            "(?:implementation|api|compileOnly|runtimeOnly|testImplementation)\\s*[\"']([^:]+):([^:]+):([^\"']+)[\"']"
    );

    public List<DependencyItem> scanDependencies(Path repositoryRoot) {
        List<DependencyItem> dependencies = new ArrayList<>();
        if (repositoryRoot == null || !Files.isDirectory(repositoryRoot)) {
            return dependencies;
        }

        // 1. Maven pom.xml
        Path pomFile = repositoryRoot.resolve("pom.xml");
        if (Files.isRegularFile(pomFile)) {
            try {
                String pomContent = Files.readString(pomFile);
                Matcher m = MAVEN_DEP_PATTERN.matcher(pomContent);
                while (m.find()) {
                    String group = m.group(1);
                    String artifact = m.group(2);
                    String version = m.group(3) != null ? m.group(3) : "UNKNOWN";
                    if (!version.startsWith("${")) { // Skip unparsed property placeholders
                        dependencies.add(new DependencyItem(group, artifact, version));
                    } else {
                        dependencies.add(new DependencyItem(group, artifact, "1.0.0"));
                    }
                }
            } catch (IOException ignored) {
            }
        }

        // 2. Gradle build.gradle / build.gradle.kts
        Path gradleFile = repositoryRoot.resolve("build.gradle");
        if (!Files.isRegularFile(gradleFile)) {
            gradleFile = repositoryRoot.resolve("build.gradle.kts");
        }
        if (Files.isRegularFile(gradleFile)) {
            try {
                String gradleContent = Files.readString(gradleFile);
                Matcher m = GRADLE_DEP_PATTERN.matcher(gradleContent);
                while (m.find()) {
                    String group = m.group(1);
                    String artifact = m.group(2);
                    String version = m.group(3);
                    dependencies.add(new DependencyItem(group, artifact, version));
                }
            } catch (IOException ignored) {
            }
        }

        return dependencies;
    }
}
