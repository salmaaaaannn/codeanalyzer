package com.codeguard.analyzer;

import com.codeguard.model.CodeIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.DoubleLiteralExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.IntegerLiteralExpr;
import com.github.javaparser.ast.expr.LongLiteralExpr;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Detects division by zero and modulo by zero arithmetic vulnerabilities.
 */
public class DivisionByZeroDetector implements CodeAnalyzer {

    @Override
    public List<CodeIssue> analyze(CompilationUnit cu, Path filePath) {
        List<CodeIssue> issues = new ArrayList<>();
        String pathStr = filePath != null ? filePath.toString() : "Unknown.java";

        cu.findAll(BinaryExpr.class).forEach(binExpr -> {
            BinaryExpr.Operator op = binExpr.getOperator();
            if (op == BinaryExpr.Operator.DIVIDE || op == BinaryExpr.Operator.REMAINDER) {
                Expression right = binExpr.getRight();

                if (isZeroLiteral(right)) {
                    int line = binExpr.getRange().map(r -> r.begin.line).orElse(0);
                    String operationName = (op == BinaryExpr.Operator.DIVIDE) ? "Division" : "Modulo";

                    issues.add(new CodeIssue(
                            "ARITH_DIVIDE_BY_ZERO",
                            "BUG",
                            "CRITICAL",
                            operationName + " by Literal Zero",
                            operationName + " by zero causes an ArithmeticException at runtime.",
                            pathStr,
                            line,
                            "Validate that the denominator is non-zero before performing division or modulo."
                    ));
                }
            }
        });

        return issues;
    }

    private boolean isZeroLiteral(Expression expr) {
        if (expr.isIntegerLiteralExpr()) {
            return "0".equals(expr.asIntegerLiteralExpr().getValue());
        }
        if (expr.isLongLiteralExpr()) {
            String val = expr.asLongLiteralExpr().getValue().toLowerCase().replace("l", "");
            return "0".equals(val);
        }
        if (expr.isDoubleLiteralExpr()) {
            return "0.0".equals(expr.asDoubleLiteralExpr().getValue()) ||
                   "0.".equals(expr.asDoubleLiteralExpr().getValue()) ||
                   "0".equals(expr.asDoubleLiteralExpr().getValue());
        }
        return false;
    }
}
