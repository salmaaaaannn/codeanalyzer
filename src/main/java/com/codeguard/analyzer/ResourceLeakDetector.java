package com.codeguard.analyzer;

import com.codeguard.model.CodeIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import com.github.javaparser.ast.stmt.TryStmt;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Detects potential resource leaks where AutoCloseable resources (streams, readers,
 * writers, sockets, connections) are instantiated without try-with-resources or explicit closure.
 */
public class ResourceLeakDetector implements CodeAnalyzer {

    private static final Set<String> CLOSEABLE_TYPES = new HashSet<>(Arrays.asList(
            "FileInputStream", "FileOutputStream", "FileReader", "FileWriter",
            "BufferedReader", "BufferedWriter", "InputStream", "OutputStream",
            "ByteArrayInputStream", "ByteArrayOutputStream", "DataInputStream", "DataOutputStream",
            "ObjectInputStream", "ObjectOutputStream", "ZipInputStream", "ZipOutputStream",
            "Connection", "Statement", "PreparedStatement", "ResultSet",
            "Socket", "ServerSocket"
    ));

    @Override
    public List<CodeIssue> analyze(CompilationUnit cu, Path filePath) {
        List<CodeIssue> issues = new ArrayList<>();
        String pathStr = filePath != null ? filePath.toString() : "Unknown.java";

        cu.findAll(MethodDeclaration.class).forEach(method -> {
            // Find all try-with-resources resource declarations
            Set<String> tryWithResourcesVars = new HashSet<>();
            for (TryStmt tryStmt : method.findAll(TryStmt.class)) {
                for (Expression res : tryStmt.getResources()) {
                    if (res.isVariableDeclarationExpr()) {
                        for (VariableDeclarator vd : res.asVariableDeclarationExpr().getVariables()) {
                            tryWithResourcesVars.add(vd.getNameAsString());
                        }
                    }
                }
            }

            // Find all variable declarations creating closeable types
            for (VariableDeclarationExpr varDecl : method.findAll(VariableDeclarationExpr.class)) {
                for (VariableDeclarator vd : varDecl.getVariables()) {
                    String typeName = vd.getTypeAsString();
                    // Strip generics if present
                    int genericIdx = typeName.indexOf('<');
                    if (genericIdx > 0) {
                        typeName = typeName.substring(0, genericIdx);
                    }

                    if (CLOSEABLE_TYPES.contains(typeName)) {
                        String varName = vd.getNameAsString();
                        // If already managed in try-with-resources, it's safe
                        if (tryWithResourcesVars.contains(varName)) {
                            continue;
                        }

                        // Check if close() is called on this variable anywhere in the method
                        boolean closeCalled = method.findAll(MethodCallExpr.class).stream().anyMatch(call -> {
                            if ("close".equals(call.getNameAsString()) && call.getScope().isPresent()) {
                                Expression scope = call.getScope().get();
                                return scope.isNameExpr() && scope.asNameExpr().getNameAsString().equals(varName);
                            }
                            return false;
                        });

                        int line = vd.getRange().map(r -> r.begin.line).orElse(0);

                        if (!closeCalled) {
                            issues.add(new CodeIssue(
                                    "RES_UNCLOSED_RESOURCE",
                                    "BUG",
                                    "HIGH",
                                    "Unclosed AutoCloseable Resource: " + typeName,
                                    "Resource '" + varName + "' of type '" + typeName +
                                            "' is allocated without being managed by try-with-resources and is never closed.",
                                    pathStr,
                                    line,
                                    "Enclose '" + varName + "' in a try-with-resources statement: try (" + typeName + " " + varName + " = ...) { ... }"
                            ));
                        } else {
                            // Close was called manually, but try-with-resources is preferred
                            issues.add(new CodeIssue(
                                    "RES_MANUAL_CLOSE",
                                    "CODE_SMELL",
                                    "LOW",
                                    "Manual Resource Closure - Prefer Try-with-Resources",
                                    "Resource '" + varName + "' of type '" + typeName +
                                            "' is manually closed instead of using try-with-resources, risking leaks if exceptions occur before close().",
                                    pathStr,
                                    line,
                                    "Refactor to use try-with-resources for automatic, exception-safe cleanup."
                            ));
                        }
                    }
                }
            }
        });

        return issues;
    }
}
