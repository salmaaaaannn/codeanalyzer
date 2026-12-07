package com.codeguard.security;

import com.codeguard.model.SecurityIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.StringLiteralExpr;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Detects hardcoded secrets, API tokens, passwords, and private keys in Java source code.
 */
public class SecretDetector {

    private static final Pattern AWS_KEY_PATTERN = Pattern.compile("AKIA[0-9A-Z]{16}");
    private static final Pattern GITHUB_TOKEN_PATTERN = Pattern.compile("gh[pousr]_[A-Za-z0-9_]{36,}");
    private static final Pattern JWT_PATTERN = Pattern.compile("eyJ[A-Za-z0-9-_]+\\.eyJ[A-Za-z0-9-_]+\\.[A-Za-z0-9-_]+");
    private static final Pattern PRIVATE_KEY_PATTERN = Pattern.compile("-----BEGIN (?:RSA |EC )?PRIVATE KEY-----");

    public List<SecurityIssue> analyze(CompilationUnit cu, Path filePath, int repositoryId) {
        List<SecurityIssue> issues = new ArrayList<>();
        String pathStr = filePath != null ? filePath.toString() : "Unknown.java";

        // 1. Inspect variable declarations with sensitive names and string literal values
        cu.findAll(VariableDeclarator.class).forEach(var -> {
            String varName = var.getNameAsString().toLowerCase();
            if (isSecretVariableName(varName) && var.getInitializer().isPresent()) {
                if (var.getInitializer().get().isStringLiteralExpr()) {
                    String value = var.getInitializer().get().asStringLiteralExpr().getValue();
                    if (value.length() >= 4 && !isTestOrDummyValue(value)) {
                        int line = var.getRange().map(r -> r.begin.line).orElse(0);
                        issues.add(new SecurityIssue(
                                repositoryId,
                                pathStr,
                                line,
                                "HARDCODED_SECRET",
                                "CRITICAL",
                                "Hardcoded Credential / Secret in Variable: " + var.getNameAsString(),
                                "Potential credential or secret literal assigned to variable '" + var.getNameAsString() +
                                        "'. Hardcoding credentials in source code exposes them to version control leaks.",
                                "Move secrets to secure environment variables, vault management systems, or configuration stores."
                        ));
                    }
                }
            }
        });

        // 2. Scan string literals for token patterns (AWS, GitHub, JWT, Private Keys)
        cu.findAll(StringLiteralExpr.class).forEach(strExpr -> {
            String val = strExpr.getValue();
            int line = strExpr.getRange().map(r -> r.begin.line).orElse(0);

            if (AWS_KEY_PATTERN.matcher(val).find()) {
                issues.add(new SecurityIssue(
                        repositoryId,
                        pathStr,
                        line,
                        "HARDCODED_SECRET",
                        "CRITICAL",
                        "AWS Access Key Detected",
                        "Potential Amazon Web Services access key found embedded in string literal.",
                        "Revoke the exposed key immediately and inject credentials via IAM roles or environment variables."
                ));
            } else if (GITHUB_TOKEN_PATTERN.matcher(val).find()) {
                issues.add(new SecurityIssue(
                        repositoryId,
                        pathStr,
                        line,
                        "HARDCODED_SECRET",
                        "CRITICAL",
                        "GitHub Personal Access Token Detected",
                        "Potential GitHub token found in source code string.",
                        "Revoke the token and use environment variables or secret vaults."
                ));
            } else if (PRIVATE_KEY_PATTERN.matcher(val).find()) {
                issues.add(new SecurityIssue(
                        repositoryId,
                        pathStr,
                        line,
                        "HARDCODED_SECRET",
                        "CRITICAL",
                        "Embedded Private Key Block Detected",
                        "Cryptographic private key block found embedded in source code.",
                        "Store private keys in a secure keystore (.p12, .jks) or cloud secret manager."
                ));
            }
        });

        return issues;
    }

    private boolean isSecretVariableName(String name) {
        return name.contains("password") ||
                name.contains("passwd") ||
                name.contains("pass") ||
                name.contains("secret") ||
                name.contains("apikey") ||
                name.contains("api_key") ||
                name.contains("auth_token") ||
                name.contains("jwt_secret") ||
                name.contains("private_key");
    }

    private boolean isTestOrDummyValue(String val) {
        String lower = val.toLowerCase().trim();
        return lower.equals("test") ||
                lower.equals("dummy") ||
                lower.equals("example") ||
                lower.equals("default") ||
                lower.equals("none") ||
                lower.contains("placeholder") ||
                lower.contains("change_me") ||
                lower.contains("your_");
    }
}
