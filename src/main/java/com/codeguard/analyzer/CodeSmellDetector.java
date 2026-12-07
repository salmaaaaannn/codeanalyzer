package com.codeguard.analyzer;

import com.codeguard.model.CodeIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.AssignExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.stmt.DoStmt;
import com.github.javaparser.ast.stmt.ForEachStmt;
import com.github.javaparser.ast.stmt.ForStmt;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.stmt.SwitchStmt;
import com.github.javaparser.ast.stmt.TryStmt;
import com.github.javaparser.ast.stmt.WhileStmt;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Detects common code smells and architectural anti-patterns:
 * - Long methods (> 50 lines)
 * - Large classes (> 500 lines)
 * - Excessive parameter lists (> 5 parameters)
 * - Deep statement nesting (> 4 levels)
 * - Suspicious assignment expressions in conditionals (e.g., if (x = y))
 */
public class CodeSmellDetector implements CodeAnalyzer {

    public static final int MAX_METHOD_LINES = 50;
    public static final int MAX_CLASS_LINES = 500;
    public static final int MAX_PARAMETERS = 5;
    public static final int MAX_NESTING_DEPTH = 4;

    @Override
    public List<CodeIssue> analyze(CompilationUnit cu, Path filePath) {
        List<CodeIssue> issues = new ArrayList<>();
        String pathStr = filePath != null ? filePath.toString() : "Unknown.java";

        // 1. Large Classes
        cu.findAll(ClassOrInterfaceDeclaration.class).forEach(clazz -> {
            if (!clazz.isInterface()) {
                int lines = clazz.getRange().map(r -> r.end.line - r.begin.line + 1).orElse(0);
                if (lines > MAX_CLASS_LINES) {
                    int line = clazz.getRange().map(r -> r.begin.line).orElse(0);
                    issues.add(new CodeIssue(
                            "SMELL_LARGE_CLASS",
                            "CODE_SMELL",
                            "MEDIUM",
                            "Large Class (" + lines + " lines)",
                            "Class '" + clazz.getNameAsString() + "' has " + lines +
                                    " lines (threshold is " + MAX_CLASS_LINES + "). God classes violate the Single Responsibility Principle.",
                            pathStr,
                            line,
                            "Split '" + clazz.getNameAsString() + "' into cohesive, specialized collaborator classes."
                    ));
                }
            }
        });

        // 2. Methods: Long method, Excessive parameters, Deep nesting
        cu.findAll(MethodDeclaration.class).forEach(method -> {
            int line = method.getRange().map(r -> r.begin.line).orElse(0);
            String methodName = method.getNameAsString();

            // 2a. Long Method
            int methodLines = method.getRange().map(r -> r.end.line - r.begin.line + 1).orElse(0);
            if (methodLines > MAX_METHOD_LINES) {
                issues.add(new CodeIssue(
                        "SMELL_LONG_METHOD",
                        "CODE_SMELL",
                        "MEDIUM",
                        "Long Method (" + methodLines + " lines)",
                        "Method '" + methodName + "' spans " + methodLines +
                                " lines (threshold is " + MAX_METHOD_LINES + "). Long methods are hard to read and test.",
                        pathStr,
                        line,
                        "Extract distinct logical sub-steps of '" + methodName + "' into smaller helper methods."
                ));
            }

            // 2b. Excessive Parameters
            int paramCount = method.getParameters().size();
            if (paramCount > MAX_PARAMETERS) {
                issues.add(new CodeIssue(
                        "SMELL_EXCESSIVE_PARAMETERS",
                        "CODE_SMELL",
                        "LOW",
                        "Excessive Parameters (" + paramCount + " params)",
                        "Method '" + methodName + "' takes " + paramCount +
                                " parameters (threshold is " + MAX_PARAMETERS + "). Long parameter lists reduce readability.",
                        pathStr,
                        line,
                        "Introduce a Parameter Object or Builder Pattern to group related parameters."
                ));
            }

            // 2c. Deep Nesting
            Set<Statement> reportedStatements = new HashSet<>();
            method.findAll(Statement.class).forEach(stmt -> {
                if (isControlStructure(stmt)) {
                    int depth = calculateNestingDepth(stmt, method);
                    if (depth > MAX_NESTING_DEPTH && !reportedStatements.contains(stmt)) {
                        reportedStatements.add(stmt);
                        int stmtLine = stmt.getRange().map(r -> r.begin.line).orElse(line);
                        issues.add(new CodeIssue(
                                "SMELL_DEEP_NESTING",
                                "CODE_SMELL",
                                "MEDIUM",
                                "Deeply Nested Control Flow (" + depth + " levels)",
                                "Control structure in method '" + methodName + "' is nested " + depth +
                                        " levels deep (threshold is " + MAX_NESTING_DEPTH + "). Deep nesting complicates cognitive load.",
                                pathStr,
                                stmtLine,
                                "Use guard clauses (early returns) and extract nested blocks into standalone methods."
                        ));
                    }
                }
            });
        });

        // 3. Suspicious Assignment in Condition: if (x = y)
        cu.findAll(IfStmt.class).forEach(ifStmt -> {
            Expression cond = ifStmt.getCondition();
            for (AssignExpr assign : cond.findAll(AssignExpr.class)) {
                int line = assign.getRange().map(r -> r.begin.line).orElse(0);
                issues.add(new CodeIssue(
                        "BUG_ASSIGNMENT_IN_CONDITION",
                        "BUG",
                        "HIGH",
                        "Assignment Expression in Conditional",
                        "Assignment ('=') found inside 'if' condition: " + assign +
                                ". This is often a typographical error for equality comparison ('==').",
                        pathStr,
                        line,
                        "Replace assignment '=' with comparison '==' or move the assignment outside the conditional."
                ));
            }
        });

        return issues;
    }

    private boolean isControlStructure(Statement stmt) {
        return stmt instanceof IfStmt ||
                stmt instanceof ForStmt ||
                stmt instanceof ForEachStmt ||
                stmt instanceof WhileStmt ||
                stmt instanceof DoStmt ||
                stmt instanceof SwitchStmt ||
                stmt instanceof TryStmt;
    }

    private int calculateNestingDepth(Statement target, MethodDeclaration method) {
        int depth = 0;
        Node current = target.getParentNode().orElse(null);
        while (current != null && current != method) {
            if (current instanceof IfStmt ||
                    current instanceof ForStmt ||
                    current instanceof ForEachStmt ||
                    current instanceof WhileStmt ||
                    current instanceof DoStmt ||
                    current instanceof SwitchStmt ||
                    current instanceof TryStmt) {
                depth++;
            }
            current = current.getParentNode().orElse(null);
        }
        return depth;
    }
}
