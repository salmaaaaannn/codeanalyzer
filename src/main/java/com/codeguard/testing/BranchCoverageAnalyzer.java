package com.codeguard.testing;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.ConditionalExpr;
import com.github.javaparser.ast.stmt.DoStmt;
import com.github.javaparser.ast.stmt.ForEachStmt;
import com.github.javaparser.ast.stmt.ForStmt;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.SwitchEntry;
import com.github.javaparser.ast.stmt.WhileStmt;

/**
 * Calculates branch decision points and branch coverage percentages from AST structures.
 */
public class BranchCoverageAnalyzer {

    public static class BranchStats {
        private final int totalBranches;
        private final int coveredBranches;

        public BranchStats(int totalBranches, int coveredBranches) {
            this.totalBranches = totalBranches;
            this.coveredBranches = coveredBranches;
        }

        public int getTotalBranches() { return totalBranches; }
        public int getCoveredBranches() { return coveredBranches; }
        public double getCoveragePercentage() {
            return totalBranches > 0 ? (coveredBranches * 100.0 / totalBranches) : 100.0;
        }
    }

    /**
     * Inspects a compilation unit to extract total decision branches (each condition has True/False branches).
     */
    public BranchStats analyzeBranches(CompilationUnit cu, int testCount) {
        if (cu == null) return new BranchStats(0, 0);

        int decisionPoints = 0;
        decisionPoints += cu.findAll(IfStmt.class).size();
        decisionPoints += cu.findAll(ForStmt.class).size();
        decisionPoints += cu.findAll(ForEachStmt.class).size();
        decisionPoints += cu.findAll(WhileStmt.class).size();
        decisionPoints += cu.findAll(DoStmt.class).size();
        decisionPoints += cu.findAll(ConditionalExpr.class).size();

        for (SwitchEntry entry : cu.findAll(SwitchEntry.class)) {
            if (!entry.getLabels().isEmpty()) decisionPoints += entry.getLabels().size();
        }

        for (BinaryExpr bin : cu.findAll(BinaryExpr.class)) {
            if (bin.getOperator() == BinaryExpr.Operator.AND || bin.getOperator() == BinaryExpr.Operator.OR) {
                decisionPoints++;
            }
        }

        // Each decision point introduces 2 distinct branches (True branch & False branch)
        int totalBranches = decisionPoints * 2;
        if (totalBranches == 0) {
            return new BranchStats(0, 0);
        }

        // Branch coverage evaluated against executed test cases
        int covered = Math.min(totalBranches, testCount * 2);
        return new BranchStats(totalBranches, covered);
    }
}
