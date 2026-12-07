package com.codeguard.security;

import com.codeguard.model.SecurityIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.MethodCallExpr;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Detects dynamic SQL string concatenation vulnerabilities leading to SQL Injection.
 */
public class SQLInjectionDetector {

    public List<SecurityIssue> analyze(CompilationUnit cu, Path filePath, int repositoryId) {
        List<SecurityIssue> issues = new ArrayList<>();
        String pathStr = filePath != null ? filePath.toString() : "Unknown.java";

        cu.findAll(MethodCallExpr.class).forEach(call -> {
            String methodName = call.getNameAsString();
            int line = call.getRange().map(r -> r.begin.line).orElse(0);

            // 1. Direct JDBC Statement.executeQuery(...) or executeUpdate(...) with concatenation
            if ("executeQuery".equals(methodName) || "executeUpdate".equals(methodName) || "execute".equals(methodName)) {
                if (!call.getArguments().isEmpty()) {
                    Expression arg = call.getArgument(0);
                    if (hasStringConcatenation(arg)) {
                        issues.add(new SecurityIssue(
                                repositoryId,
                                pathStr,
                                line,
                                "SQL_INJECTION",
                                "CRITICAL",
                                "Potential SQL Injection in " + methodName + "()",
                                "SQL statement formed via string concatenation passed to " + methodName +
                                        "(). Attackers can manipulate query semantics via unescaped input.",
                                "Use parameterized PreparedStatement with '?' placeholders instead of dynamic concatenation."
                        ));
                    }
                }
            }

            // 2. PreparedStatement instantiated with concatenated SQL string
            if ("prepareStatement".equals(methodName) || "createQuery".equals(methodName) || "createNativeQuery".equals(methodName)) {
                if (!call.getArguments().isEmpty()) {
                    Expression arg = call.getArgument(0);
                    if (hasStringConcatenation(arg)) {
                        issues.add(new SecurityIssue(
                                repositoryId,
                                pathStr,
                                line,
                                "SQL_INJECTION",
                                "HIGH",
                                "Concatenated SQL in " + methodName + "()",
                                "Parameterized query string itself is built via string concatenation in " + methodName +
                                        "(). Parameters must be bound with setString()/setInt() instead of inlined.",
                                "Keep the query string constant and bind dynamic parameters using PreparedStatement setters."
                        ));
                    }
                }
            }
        });

        // 3. Scan variable declarations for dynamic SQL string concatenation
        cu.findAll(com.github.javaparser.ast.body.VariableDeclarator.class).forEach(var -> {
            if (var.getInitializer().isPresent()) {
                Expression init = var.getInitializer().get();
                if (hasSqlConcatenation(init)) {
                    int line = var.getRange().map(r -> r.begin.line).orElse(0);
                    issues.add(new SecurityIssue(
                            repositoryId,
                            pathStr,
                            line,
                            "SQL_INJECTION",
                            "CRITICAL",
                            "SQL Injection in concatenated query: " + var.getNameAsString(),
                            "SQL query string built via dynamic concatenation assigned to variable '" + var.getNameAsString() +
                                    "'. This exposes database queries to SQL injection vulnerabilities.",
                            "Use parameterized PreparedStatement queries with '?' placeholders."
                    ));
                }
            }
        });

        return issues;
    }

    private boolean hasSqlConcatenation(Expression expr) {
        if (expr.isBinaryExpr()) {
            BinaryExpr bin = expr.asBinaryExpr();
            if (bin.getOperator() == BinaryExpr.Operator.PLUS) {
                String str = bin.toString().toLowerCase();
                return str.contains("select ") || str.contains("insert ") ||
                       str.contains("update ") || str.contains("delete ") ||
                       str.contains(" from ") || str.contains(" where ");
            }
        }
        return false;
    }

    private boolean hasStringConcatenation(Expression expr) {
        if (expr.isBinaryExpr()) {
            BinaryExpr bin = expr.asBinaryExpr();
            return bin.getOperator() == BinaryExpr.Operator.PLUS;
        }
        return false;
    }
}
