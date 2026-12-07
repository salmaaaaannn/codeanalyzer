package com.codeguard.analyzer;

import com.codeguard.model.CodeIssue;
import com.github.javaparser.ast.CompilationUnit;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Composite detector orchestrating all bug-specific static analysis rules:
 * NullPointer, DivisionByZero, ArrayIndex, ExceptionHandling, and ResourceLeak.
 */
public class BugDetector implements CodeAnalyzer {

    private final List<CodeAnalyzer> delegates;

    public BugDetector() {
        this.delegates = List.of(
                new NullPointerDetector(),
                new DivisionByZeroDetector(),
                new ArrayIndexDetector(),
                new ExceptionHandlingDetector(),
                new ResourceLeakDetector()
        );
    }

    public BugDetector(List<CodeAnalyzer> customDelegates) {
        this.delegates = customDelegates != null ? customDelegates : List.of();
    }

    @Override
    public List<CodeIssue> analyze(CompilationUnit cu, Path filePath) {
        List<CodeIssue> allIssues = new ArrayList<>();
        for (CodeAnalyzer analyzer : delegates) {
            try {
                List<CodeIssue> results = analyzer.analyze(cu, filePath);
                if (results != null) {
                    allIssues.addAll(results);
                }
            } catch (Exception e) {
                // Safeguard against individual rule exceptions
            }
        }
        return allIssues;
    }
}
