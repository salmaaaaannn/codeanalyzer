package com.codeguard.analyzer;

import com.codeguard.model.CodeIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.CatchClause;
import com.github.javaparser.ast.stmt.Statement;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Detects poor exception handling practices such as empty catch blocks,
 * catching Throwable, and swallowed exceptions.
 */
public class ExceptionHandlingDetector implements CodeAnalyzer {

    @Override
    public List<CodeIssue> analyze(CompilationUnit cu, Path filePath) {
        List<CodeIssue> issues = new ArrayList<>();
        String pathStr = filePath != null ? filePath.toString() : "Unknown.java";

        cu.findAll(CatchClause.class).forEach(catchClause -> {
            int line = catchClause.getRange().map(r -> r.begin.line).orElse(0);
            String paramType = catchClause.getParameter().getTypeAsString();
            BlockStmt body = catchClause.getBody();

            // Pattern 1: Empty catch block
            if (body.isEmpty()) {
                issues.add(new CodeIssue(
                        "EXC_EMPTY_CATCH_BLOCK",
                        "BUG",
                        "HIGH",
                        "Empty Catch Block",
                        "Catch block for exception '" + paramType + "' is completely empty. Exceptions should never be silently discarded.",
                        pathStr,
                        line,
                        "Log the exception, recover appropriately, or rethrow as a checked/runtime exception."
                ));
            } else {
                List<Statement> statements = body.getStatements();
                // Pattern 2: Swallowed exception (e.g. only printStackTrace or single comment)
                if (statements.size() == 1) {
                    Statement stmt = statements.get(0);
                    if (stmt.isExpressionStmt() &&
                            stmt.asExpressionStmt().getExpression().isMethodCallExpr()) {
                        String methodName = stmt.asExpressionStmt().getExpression().asMethodCallExpr().getNameAsString();
                        if ("printStackTrace".equals(methodName)) {
                            issues.add(new CodeIssue(
                                    "EXC_PRINT_STACK_TRACE",
                                    "CODE_SMELL",
                                    "MEDIUM",
                                    "Use of printStackTrace() in Catch Block",
                                    "Exception '" + paramType + "' is only logged to standard error using printStackTrace(). This can leak system internals and bypass logging frameworks.",
                                    pathStr,
                                    line,
                                    "Use a standard logging framework (SLF4J, java.util.logging) with an appropriate severity level."
                            ));
                        }
                    }
                }
            }

            // Pattern 3: Catching Throwable
            if ("Throwable".equals(paramType)) {
                issues.add(new CodeIssue(
                        "EXC_CATCH_THROWABLE",
                        "CODE_SMELL",
                        "HIGH",
                        "Catching Generic Throwable",
                        "Catching java.lang.Throwable catches serious VirtualMachineErrors (e.g. OutOfMemoryError, StackOverflowError) that applications should rarely intercept.",
                        pathStr,
                        line,
                        "Catch specific checked or runtime exception subclasses (e.g., Exception or specific domain exceptions) instead of Throwable."
                ));
            }

            // Pattern 4: Catching NullPointerException directly
            if ("NullPointerException".equals(paramType)) {
                issues.add(new CodeIssue(
                        "EXC_CATCH_NPE",
                        "CODE_SMELL",
                        "MEDIUM",
                        "Catching NullPointerException",
                        "Catching NullPointerException directly is an anti-pattern that conceals underlying programming bugs.",
                        pathStr,
                        line,
                        "Perform explicit null checks instead of catching NullPointerException."
                ));
            }
        });

        return issues;
    }
}
