package com.codeguard.testing;

import com.codeguard.model.CoverageReport;

import java.nio.file.Path;

/**
 * Top-level orchestrator for White Box testing and coverage inspection.
 */
public class WhiteBoxTester {

    private final CoverageAnalyzer coverageAnalyzer;

    public WhiteBoxTester() {
        this.coverageAnalyzer = new CoverageAnalyzer();
    }

    public CoverageReport runWhiteBoxAnalysis(Path repositoryRoot, int repositoryId, int testCasesCount) {
        return coverageAnalyzer.analyzeCoverage(repositoryRoot, repositoryId, testCasesCount);
    }
}
