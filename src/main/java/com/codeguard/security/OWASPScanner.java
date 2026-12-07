package com.codeguard.security;

import com.codeguard.model.SecurityIssue;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Composite scanner executing OWASP Top 10 source code vulnerability detectors.
 */
public class OWASPScanner {

    private static final Logger LOGGER = Logger.getLogger(OWASPScanner.class.getName());

    private final SecretDetector secretDetector;
    private final SQLInjectionDetector sqlDetector;
    private final PathTraversalDetector pathDetector;
    private final WeakCryptoDetector cryptoDetector;

    public OWASPScanner() {
        this.secretDetector = new SecretDetector();
        this.sqlDetector = new SQLInjectionDetector();
        this.pathDetector = new PathTraversalDetector();
        this.cryptoDetector = new WeakCryptoDetector();
    }

    public List<SecurityIssue> scanSourceFile(Path file, int repositoryId) {
        List<SecurityIssue> issues = new ArrayList<>();
        if (file == null || !Files.isRegularFile(file)) return issues;

        try {
            String source = Files.readString(file);
            CompilationUnit cu = StaticJavaParser.parse(source);

            issues.addAll(secretDetector.analyze(cu, file, repositoryId));
            issues.addAll(sqlDetector.analyze(cu, file, repositoryId));
            issues.addAll(pathDetector.analyze(cu, file, repositoryId));
            issues.addAll(cryptoDetector.analyze(cu, file, repositoryId));
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to read file for security scan: " + file, e);
        } catch (Exception e) {
            // Syntax error or parse issue — continue smoothly
        }

        return issues;
    }
}
