package com.codeguard.security;

import com.codeguard.model.SecurityIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.ObjectCreationExpr;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Detects potential Path Traversal vulnerabilities where file paths are constructed without sanitization.
 */
public class PathTraversalDetector {

    public List<SecurityIssue> analyze(CompilationUnit cu, Path filePath, int repositoryId) {
        List<SecurityIssue> issues = new ArrayList<>();
        String pathStr = filePath != null ? filePath.toString() : "Unknown.java";

        // 1. new File(path) or new FileInputStream(path)
        cu.findAll(ObjectCreationExpr.class).forEach(creation -> {
            String typeName = creation.getTypeAsString();
            int line = creation.getRange().map(r -> r.begin.line).orElse(0);

            if ("File".equals(typeName) || "FileInputStream".equals(typeName) || "FileOutputStream".equals(typeName) || "FileReader".equals(typeName)) {
                if (!creation.getArguments().isEmpty()) {
                    boolean hasVariable = creation.getArguments().stream().anyMatch(arg -> !arg.isStringLiteralExpr());
                    if (hasVariable) {
                        issues.add(new SecurityIssue(
                                repositoryId,
                                pathStr,
                                line,
                                "PATH_TRAVERSAL",
                                "MEDIUM",
                                "Potential Path Traversal in " + typeName + " Creation",
                                "Unvalidated variable path passed to " + typeName +
                                        " constructor. If derived from user input, attackers may access arbitrary files using '../' sequences.",
                                "Normalize the path using path.normalize() and verify that path.startsWith(baseDirectory)."
                        ));
                    }
                }
            }
        });

        // 2. Paths.get(...) or Path.of(...)
        cu.findAll(MethodCallExpr.class).forEach(call -> {
            String name = call.getNameAsString();
            if ("get".equals(name) || "of".equals(name)) {
                if (call.getScope().isPresent()) {
                    String scope = call.getScope().get().toString();
                    if ("Paths".equals(scope) || "Path".equals(scope)) {
                        boolean hasVariable = call.getArguments().stream().anyMatch(arg -> !arg.isStringLiteralExpr());
                        if (hasVariable) {
                            int line = call.getRange().map(r -> r.begin.line).orElse(0);
                            issues.add(new SecurityIssue(
                                    repositoryId,
                                    pathStr,
                                    line,
                                    "PATH_TRAVERSAL",
                                    "LOW",
                                    "Path Resolution with Variable Input: " + scope + "." + name + "()",
                                    "File path dynamically resolved without explicit boundary validation.",
                                    "Validate that the normalized path remains within the trusted base folder."
                            ));
                        }
                    }
                }
            }
        });

        return issues;
    }
}
