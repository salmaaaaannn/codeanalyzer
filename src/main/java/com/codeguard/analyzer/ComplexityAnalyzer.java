package com.codeguard.analyzer;

import com.codeguard.model.CodeIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.ConditionalExpr;
import com.github.javaparser.ast.stmt.CatchClause;
import com.github.javaparser.ast.stmt.DoStmt;
import com.github.javaparser.ast.stmt.ForEachStmt;
import com.github.javaparser.ast.stmt.ForStmt;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.SwitchEntry;
import com.github.javaparser.ast.stmt.WhileStmt;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Calculates McCabe Cyclomatic Complexity for methods:
 * Complexity = 1 + Decision Points (if, for, while, do, case, catch, &&, ||, ?:).
 * Flags methods that exceed recommended maintainability thresholds (> 10).
 */
public class ComplexityAnalyzer implements CodeAnalyzer {

    public static final int THRESHOLD_WARNING = 10;
    public static final int THRESHOLD_CRITICAL = 20;

    @Override
    public List<CodeIssue> analyze(CompilationUnit cu, Path filePath) {
        List<CodeIssue> issues = new ArrayList<>();
        String pathStr = filePath != null ? filePath.toString() : "Unknown.java";

        cu.findAll(MethodDeclaration.class).forEach(method -> {
            int complexity = calculateComplexity(method);
            int line = method.getRange().map(r -> r.begin.line).orElse(0);
            String methodName = method.getDeclarationAsString(false, false, true);

            if (complexity > THRESHOLD_CRITICAL) {
                issues.add(new CodeIssue(
                        "METRIC_CYCLOMATIC_COMPLEXITY_CRITICAL",
                        "CODE_SMELL",
                        "HIGH",
                        "Excessive Cyclomatic Complexity (" + complexity + ")",
                        "Method '" + methodName + "' has a cyclomatic complexity of " + complexity +
                                " (threshold is " + THRESHOLD_WARNING + "). High complexity impedes testing and maintainability.",
                        pathStr,
                        line,
                        "Decompose '" + method.getNameAsString() + "' into smaller helper methods or apply Polymorphism / Strategy pattern."
                ));
            } else if (complexity > THRESHOLD_WARNING) {
                issues.add(new CodeIssue(
                        "METRIC_CYCLOMATIC_COMPLEXITY",
                        "CODE_SMELL",
                        "MEDIUM",
                        "High Cyclomatic Complexity (" + complexity + ")",
                        "Method '" + methodName + "' has a cyclomatic complexity of " + complexity +
                                " (threshold is " + THRESHOLD_WARNING + ").",
                        pathStr,
                        line,
                        "Extract complex branching logic or guard clauses into private helper methods."
                ));
            }
        });

        return issues;
    }

    /**
     * Calculates cyclomatic complexity for a given method declaration.
     *
     * @param method JavaParser MethodDeclaration
     * @return McCabe cyclomatic complexity score (minimum 1)
     */
    public int calculateComplexity(MethodDeclaration method) {
        int decisionPoints = 0;

        // If statements
        decisionPoints += method.findAll(IfStmt.class).size();

        // For & ForEach loops
        decisionPoints += method.findAll(ForStmt.class).size();
        decisionPoints += method.findAll(ForEachStmt.class).size();

        // While & Do-While loops
        decisionPoints += method.findAll(WhileStmt.class).size();
        decisionPoints += method.findAll(DoStmt.class).size();

        // Catch clauses
        decisionPoints += method.findAll(CatchClause.class).size();

        // Switch entries with labels (exclude default labels)
        for (SwitchEntry entry : method.findAll(SwitchEntry.class)) {
            if (!entry.getLabels().isEmpty()) {
                decisionPoints += entry.getLabels().size();
            }
        }

        // Ternary operator ?:
        decisionPoints += method.findAll(ConditionalExpr.class).size();

        // Logical AND (&&) and OR (||)
        for (BinaryExpr bin : method.findAll(BinaryExpr.class)) {
            BinaryExpr.Operator op = bin.getOperator();
            if (op == BinaryExpr.Operator.AND || op == BinaryExpr.Operator.OR) {
                decisionPoints++;
            }
        }

        return 1 + decisionPoints;
    }
}
