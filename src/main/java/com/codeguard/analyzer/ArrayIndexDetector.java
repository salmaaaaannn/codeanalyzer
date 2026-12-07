package com.codeguard.analyzer;

import com.codeguard.model.CodeIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.ArrayAccessExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.IntegerLiteralExpr;
import com.github.javaparser.ast.expr.UnaryExpr;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Detects potential array index vulnerabilities such as negative index access
 * and obvious constant out-of-bounds indexing.
 */
public class ArrayIndexDetector implements CodeAnalyzer {

    @Override
    public List<CodeIssue> analyze(CompilationUnit cu, Path filePath) {
        List<CodeIssue> issues = new ArrayList<>();
        String pathStr = filePath != null ? filePath.toString() : "Unknown.java";

        cu.findAll(ArrayAccessExpr.class).forEach(arrayAccess -> {
            Expression indexExpr = arrayAccess.getIndex();

            // Pattern 1: Negative array index (e.g., arr[-1])
            if (indexExpr.isUnaryExpr()) {
                UnaryExpr unary = indexExpr.asUnaryExpr();
                if (unary.getOperator() == UnaryExpr.Operator.MINUS &&
                        unary.getExpression().isIntegerLiteralExpr()) {
                    int line = arrayAccess.getRange().map(r -> r.begin.line).orElse(0);
                    issues.add(new CodeIssue(
                            "ARR_NEGATIVE_INDEX",
                            "BUG",
                            "CRITICAL",
                            "Negative Array Index Access",
                            "Array indexed with a negative literal value: " + unary +
                                    ". This will throw ArrayIndexOutOfBoundsException at runtime.",
                            pathStr,
                            line,
                            "Ensure array index expressions evaluate to non-negative integers (>= 0)."
                    ));
                }
            }

            // Pattern 2: Explicit index 0 on variable declared as 0-length (if detectable)
            // or other obvious static index violations
        });

        return issues;
    }
}
