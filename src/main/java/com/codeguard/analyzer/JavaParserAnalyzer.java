package com.codeguard.analyzer;

import com.codeguard.model.CodeIssue;
import com.github.javaparser.ParseProblemException;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Primary static analysis orchestrator for Java files using JavaParser AST generation.
 * Parses source code and invokes all configured rule detectors.
 */
public class JavaParserAnalyzer {

    private static final Logger LOGGER = Logger.getLogger(JavaParserAnalyzer.class.getName());

    private final List<CodeAnalyzer> analyzers;

    public JavaParserAnalyzer() {
        this.analyzers = List.of(
                new BugDetector(),
                new ComplexityAnalyzer(),
                new CodeSmellDetector(),
                new UnusedImportDetector(),
                new DuplicateDetector()
        );
    }

    public JavaParserAnalyzer(List<CodeAnalyzer> customAnalyzers) {
        this.analyzers = customAnalyzers != null ? customAnalyzers : List.of();
    }

    /**
     * Parses and analyzes a single Java source file on disk.
     *
     * @param filePath path to the .java file
     * @return List of detected issues
     */
    public List<CodeIssue> analyzeFile(Path filePath) {
        if (filePath == null || !Files.isRegularFile(filePath)) {
            return Collections.emptyList();
        }

        try {
            String source = Files.readString(filePath);
            return analyzeSource(source, filePath.toString());
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to read file for analysis: " + filePath, e);
            List<CodeIssue> ioIssues = new ArrayList<>();
            ioIssues.add(new CodeIssue(
                    "IO_READ_ERROR",
                    "BUG",
                    "LOW",
                    "File Read Error",
                    "Could not read source file: " + e.getMessage(),
                    filePath.toString(),
                    1,
                    "Verify file permissions and readability."
            ));
            return ioIssues;
        }
    }

    /**
     * Parses and analyzes Java source code from a raw string.
     *
     * @param sourceCode  Java source code string
     * @param virtualPath path label for reporting
     * @return List of detected issues
     */
    public List<CodeIssue> analyzeSource(String sourceCode, String virtualPath) {
        List<CodeIssue> results = new ArrayList<>();
        String pathStr = (virtualPath != null && !virtualPath.isBlank()) ? virtualPath : "Source.java";

        if (sourceCode == null || sourceCode.isBlank()) {
            return results;
        }

        CompilationUnit cu;
        try {
            cu = StaticJavaParser.parse(sourceCode);
        } catch (ParseProblemException e) {
            LOGGER.log(Level.INFO, "Syntax parse error in: " + pathStr + ": " + e.getMessage());
            int line = 1;
            if (!e.getProblems().isEmpty() && e.getProblems().get(0).getLocation().isPresent()) {
                line = e.getProblems().get(0).getLocation().get().getBegin().getRange()
                        .map(r -> r.begin.line).orElse(1);
            }
            results.add(new CodeIssue(
                    "SYNTAX_PARSE_ERROR",
                    "BUG",
                    "HIGH",
                    "Java Compilation Syntax Error",
                    "File could not be parsed: " + e.getProblems().get(0).getMessage(),
                    pathStr,
                    line,
                    "Fix Java syntax errors in the source file."
            ));
            return results;
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Unexpected error parsing: " + pathStr, e);
            return results;
        }

        Path path = Paths.get(pathStr);
        for (CodeAnalyzer analyzer : analyzers) {
            try {
                List<CodeIssue> issues = analyzer.analyze(cu, path);
                if (issues != null) {
                    results.addAll(issues);
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Analyzer " + analyzer.getClass().getSimpleName() + " threw an exception on " + pathStr, e);
            }
        }

        return results;
    }
}
