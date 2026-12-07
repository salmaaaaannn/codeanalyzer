package com.codeguard.security;

import com.codeguard.github.RepositoryScanner;
import com.codeguard.model.DependencyVulnerability;
import com.codeguard.model.SecurityIssue;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Top-level security analysis orchestrator that evaluates source code security risks
 * and audits third-party dependencies for known CVEs.
 */
public class SecurityAnalyzer {

    private final OWASPScanner owaspScanner;
    private final DependencyScanner dependencyScanner;
    private final OSVClient osvClient;

    public static class SecurityAnalysisResult {
        private final List<SecurityIssue> securityIssues;
        private final List<DependencyVulnerability> dependencyVulnerabilities;

        public SecurityAnalysisResult(List<SecurityIssue> securityIssues, List<DependencyVulnerability> dependencyVulnerabilities) {
            this.securityIssues = securityIssues != null ? securityIssues : Collections.emptyList();
            this.dependencyVulnerabilities = dependencyVulnerabilities != null ? dependencyVulnerabilities : Collections.emptyList();
        }

        public List<SecurityIssue> getSecurityIssues() { return securityIssues; }
        public List<DependencyVulnerability> getDependencyVulnerabilities() { return dependencyVulnerabilities; }
        public int getTotalRisks() { return securityIssues.size() + dependencyVulnerabilities.size(); }
    }

    public SecurityAnalyzer() {
        this.owaspScanner = new OWASPScanner();
        this.dependencyScanner = new DependencyScanner();
        this.osvClient = new OSVClient();
    }

    public SecurityAnalysisResult analyzeRepository(Path repoRoot, int repositoryId, BiConsumer<Integer, Integer> progressCallback) {
        List<SecurityIssue> secIssues = new ArrayList<>();
        List<DependencyVulnerability> depVulns = new ArrayList<>();

        if (repoRoot == null || !Files.isDirectory(repoRoot)) {
            return new SecurityAnalysisResult(secIssues, depVulns);
        }

        // 1. Dependency Vulnerability Audit
        List<DependencyScanner.DependencyItem> dependencies = dependencyScanner.scanDependencies(repoRoot);
        for (DependencyScanner.DependencyItem dep : dependencies) {
            depVulns.addAll(osvClient.queryVulnerabilities(repositoryId, dep));
        }

        // 2. Source Code Security Audit
        List<Path> javaFiles = discoverJavaFiles(repoRoot);
        int total = javaFiles.size();
        for (int i = 0; i < total; i++) {
            Path file = javaFiles.get(i);
            secIssues.addAll(owaspScanner.scanSourceFile(file, repositoryId));
            if (progressCallback != null) {
                progressCallback.accept(i + 1, total);
            }
        }

        return new SecurityAnalysisResult(secIssues, depVulns);
    }

    private List<Path> discoverJavaFiles(Path rootDir) {
        List<Path> javaFiles = new ArrayList<>();
        try {
            Files.walkFileTree(rootDir, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    if (Files.isSymbolicLink(dir)) return FileVisitResult.SKIP_SUBTREE;
                    String dirName = dir.getFileName() != null ? dir.getFileName().toString() : "";
                    if (!dir.equals(rootDir) && RepositoryScanner.isIgnoredDirectory(dirName)) {
                        return FileVisitResult.SKIP_SUBTREE;
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (Files.isRegularFile(file) && file.getFileName().toString().endsWith(".java")) {
                        javaFiles.add(file);
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException ignored) {
        }
        return javaFiles;
    }
}
