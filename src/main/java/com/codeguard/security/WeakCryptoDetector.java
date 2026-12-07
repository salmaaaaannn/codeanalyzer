package com.codeguard.security;

import com.codeguard.model.SecurityIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.ObjectCreationExpr;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Detects weak cryptographic algorithms (MD5, SHA-1, DES, RC4) and insecure random generation.
 */
public class WeakCryptoDetector {

    public List<SecurityIssue> analyze(CompilationUnit cu, Path filePath, int repositoryId) {
        List<SecurityIssue> issues = new ArrayList<>();
        String pathStr = filePath != null ? filePath.toString() : "Unknown.java";

        // 1. Weak Hashes: MessageDigest.getInstance("MD5" / "SHA-1")
        cu.findAll(MethodCallExpr.class).forEach(call -> {
            if ("getInstance".equals(call.getNameAsString()) && call.getScope().isPresent()) {
                String scope = call.getScope().get().toString();
                if ("MessageDigest".equals(scope) && !call.getArguments().isEmpty()) {
                    Expression arg = call.getArgument(0);
                    if (arg.isStringLiteralExpr()) {
                        String algo = arg.asStringLiteralExpr().getValue().toUpperCase();
                        int line = call.getRange().map(r -> r.begin.line).orElse(0);

                        if ("MD5".equals(algo)) {
                            issues.add(new SecurityIssue(
                                    repositoryId,
                                    pathStr,
                                    line,
                                    "WEAK_CRYPTO",
                                    "HIGH",
                                    "Weak Hash Algorithm: MD5",
                                    "MD5 is cryptographically broken and vulnerable to collision attacks.",
                                    "Upgrade to SHA-256 (SHA-2) or SHA-3: MessageDigest.getInstance(\"SHA-256\")."
                            ));
                        } else if ("SHA-1".equals(algo) || "SHA1".equals(algo)) {
                            issues.add(new SecurityIssue(
                                    repositoryId,
                                    pathStr,
                                    line,
                                    "WEAK_CRYPTO",
                                    "MEDIUM",
                                    "Weak Hash Algorithm: SHA-1",
                                    "SHA-1 has known practical collision vulnerabilities.",
                                    "Use SHA-256, SHA-384, or SHA-512 instead."
                            ));
                        }
                    }
                }

                // 2. Weak Ciphers: Cipher.getInstance("DES" / "RC4")
                if ("Cipher".equals(scope) && !call.getArguments().isEmpty()) {
                    Expression arg = call.getArgument(0);
                    if (arg.isStringLiteralExpr()) {
                        String cipher = arg.asStringLiteralExpr().getValue().toUpperCase();
                        int line = call.getRange().map(r -> r.begin.line).orElse(0);

                        if (cipher.startsWith("DES") || cipher.startsWith("RC4") || cipher.startsWith("BLOWFISH")) {
                            issues.add(new SecurityIssue(
                                    repositoryId,
                                    pathStr,
                                    line,
                                    "WEAK_CRYPTO",
                                    "HIGH",
                                    "Insecure Symmetric Cipher: " + cipher,
                                    "Cipher algorithm '" + cipher + "' provides insufficient key length or has known structural weaknesses.",
                                    "Use AES with GCM mode: Cipher.getInstance(\"AES/GCM/NoPadding\")."
                            ));
                        }
                    }
                }
            }
        });

        // 3. Insecure Random for security tokens: new Random()
        cu.findAll(ObjectCreationExpr.class).forEach(creation -> {
            String type = creation.getTypeAsString();
            if ("Random".equals(type)) {
                int line = creation.getRange().map(r -> r.begin.line).orElse(0);
                issues.add(new SecurityIssue(
                        repositoryId,
                        pathStr,
                        line,
                        "INSECURE_RANDOM",
                        "LOW",
                        "Use of java.util.Random for Potentially Sensitive Values",
                        "java.util.Random generates predictable pseudorandom sequences unsuitable for security-sensitive tokens, IDs, or salts.",
                        "Use java.security.SecureRandom for cryptographic and security-critical random generation."
                ));
            }
        });

        return issues;
    }
}
