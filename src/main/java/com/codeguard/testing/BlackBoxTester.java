package com.codeguard.testing;

import com.codeguard.github.RepositoryScanner;
import com.codeguard.model.TestCase;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Top-level orchestrator for Black Box testing workflows.
 */
public class BlackBoxTester {

    private final TestCaseGenerator generator;
    private final JUnitTestRunner runner;
    private final TestResultAnalyzer analyzer;

    public BlackBoxTester() {
        this.generator = new TestCaseGenerator();
        this.runner = new JUnitTestRunner();
        this.analyzer = new TestResultAnalyzer();
    }

    /**
     * Discovers Java classes, generates candidate Black Box test scenarios, and executes them.
     */
    public List<TestCase> runBlackBoxTests(Path repositoryRoot, int repositoryId, BiConsumer<Integer, Integer> progressCallback) {
        List<TestCase> generatedCases = new ArrayList<>();
        if (repositoryRoot == null || !Files.isDirectory(repositoryRoot)) return generatedCases;

        List<Path> javaFiles = discoverJavaFiles(repositoryRoot);
        for (Path file : javaFiles) {
            try {
                String source = Files.readString(file);
                CompilationUnit cu = StaticJavaParser.parse(source);

                for (ClassOrInterfaceDeclaration clazz : cu.findAll(ClassOrInterfaceDeclaration.class)) {
                    if (clazz.isInterface() || clazz.isAbstract()) continue;
                    String className = clazz.getNameAsString();

                    for (MethodDeclaration method : clazz.getMethods()) {
                        if (method.isPublic() && !method.isStatic()) {
                            generatedCases.addAll(generator.generateTestScenarios(repositoryId, className, method));
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }

        // Limit execution batch to prevent long stalls
        int maxToRun = Math.min(generatedCases.size(), 30);
        List<TestCase> executedCases = new ArrayList<>();

        for (int i = 0; i < maxToRun; i++) {
            TestCase tc = generatedCases.get(i);
            executedCases.add(runner.executeTestCase(tc));
            if (progressCallback != null) {
                progressCallback.accept(i + 1, maxToRun);
            }
        }

        return executedCases;
    }

    public TestResultAnalyzer.TestExecutionSummary summarize(List<TestCase> cases) {
        return analyzer.analyzeResults(cases);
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
                    if (Files.isRegularFile(file) && RepositoryScanner.isJavaSourceFile(file)) {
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
