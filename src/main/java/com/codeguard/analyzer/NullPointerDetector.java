package com.codeguard.analyzer;

import com.codeguard.model.CodeIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.NullLiteralExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.Statement;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Detects potential Null Pointer dereference patterns using AST control flow and expression inspections.
 */
public class NullPointerDetector implements CodeAnalyzer {

    @Override
    public List<CodeIssue> analyze(CompilationUnit cu, Path filePath) {
        List<CodeIssue> issues = new ArrayList<>();
        String pathStr = filePath != null ? filePath.toString() : "Unknown.java";

        // Pattern 1: Dereference inside `if (x == null)` block
        cu.findAll(IfStmt.class).forEach(ifStmt -> {
            Expression cond = ifStmt.getCondition();
            if (cond.isBinaryExpr()) {
                BinaryExpr bin = cond.asBinaryExpr();
                if (bin.getOperator() == BinaryExpr.Operator.EQUALS) {
                    String nullVar = null;
                    if (bin.getLeft().isNameExpr() && bin.getRight().isNullLiteralExpr()) {
                        nullVar = bin.getLeft().asNameExpr().getNameAsString();
                    } else if (bin.getRight().isNameExpr() && bin.getLeft().isNullLiteralExpr()) {
                        nullVar = bin.getRight().asNameExpr().getNameAsString();
                    }

                    if (nullVar != null) {
                        Statement thenStmt = ifStmt.getThenStmt();
                        for (MethodCallExpr call : thenStmt.findAll(MethodCallExpr.class)) {
                            if (call.getScope().isPresent() && call.getScope().get().isNameExpr()) {
                                if (call.getScope().get().asNameExpr().getNameAsString().equals(nullVar)) {
                                    int line = call.getRange().map(r -> r.begin.line).orElse(0);
                                    issues.add(new CodeIssue(
                                            "NP_DEREFERENCE_OF_NULL",
                                            "BUG",
                                            "CRITICAL",
                                            "Guaranteed Null Pointer Dereference",
                                            "Variable '" + nullVar + "' is dereferenced inside a block where it is confirmed to be null.",
                                            pathStr,
                                            line,
                                            "Avoid dereferencing '" + nullVar + "' when null, or throw an exception / return early."
                                    ));
                                }
                            }
                        }
                    }
                }
            }
        });

        // Pattern 2: Method chained directly on nullable calls: e.g. System.getProperty(...).trim() or map.get(...).method()
        cu.findAll(MethodCallExpr.class).forEach(call -> {
            if (call.getScope().isPresent() && call.getScope().get().isMethodCallExpr()) {
                MethodCallExpr innerCall = call.getScope().get().asMethodCallExpr();
                String innerName = innerCall.getNameAsString();
                if ("getProperty".equals(innerName) || "get".equals(innerName)) {
                    int line = call.getRange().map(r -> r.begin.line).orElse(0);
                    issues.add(new CodeIssue(
                            "NP_NULL_RETURN_DEREFERENCE",
                            "BUG",
                            "HIGH",
                            "Chained Call on Potentially Null Return Value",
                            "Method '" + call.getNameAsString() + "' is invoked directly on the return value of '" + innerName + "()', which can return null.",
                            pathStr,
                            line,
                            "Assign the result to an intermediate variable and check for null before invoking methods on it."
                    ));
                }
            }
        });

        return issues;
    }
}
