package com.codeguard.model;

import java.sql.Timestamp;

/**
 * Domain model representing White Box and JaCoCo test execution coverage metrics.
 */
public class CoverageReport {

    private int coverageId;
    private int repositoryId;
    private int scanId;
    private double lineCoverage;
    private double branchCoverage;
    private double instructionCoverage;
    private double methodCoverage;
    private double classCoverage;
    private int totalLines;
    private int coveredLines;
    private int totalBranches;
    private int coveredBranches;
    private String uncoveredMethods;
    private String aiRecommendations;
    private Timestamp createdAt;

    public CoverageReport() {
    }

    public CoverageReport(int repositoryId, double lineCoverage, double branchCoverage,
                          double methodCoverage, double classCoverage) {
        this.repositoryId = repositoryId;
        this.lineCoverage = lineCoverage;
        this.branchCoverage = branchCoverage;
        this.methodCoverage = methodCoverage;
        this.classCoverage = classCoverage;
    }

    public int getCoverageId() {
        return coverageId;
    }

    public void setCoverageId(int coverageId) {
        this.coverageId = coverageId;
    }

    public int getRepositoryId() {
        return repositoryId;
    }

    public void setRepositoryId(int repositoryId) {
        this.repositoryId = repositoryId;
    }

    public int getScanId() {
        return scanId;
    }

    public void setScanId(int scanId) {
        this.scanId = scanId;
    }

    public double getLineCoverage() {
        return lineCoverage;
    }

    public double getLineCoveragePercent() {
        return lineCoverage;
    }

    public void setLineCoverage(double lineCoverage) {
        this.lineCoverage = lineCoverage;
    }

    public double getBranchCoverage() {
        return branchCoverage;
    }

    public void setBranchCoverage(double branchCoverage) {
        this.branchCoverage = branchCoverage;
    }

    public double getInstructionCoverage() {
        return instructionCoverage;
    }

    public void setInstructionCoverage(double instructionCoverage) {
        this.instructionCoverage = instructionCoverage;
    }

    public double getMethodCoverage() {
        return methodCoverage;
    }

    public void setMethodCoverage(double methodCoverage) {
        this.methodCoverage = methodCoverage;
    }

    public double getClassCoverage() {
        return classCoverage;
    }

    public void setClassCoverage(double classCoverage) {
        this.classCoverage = classCoverage;
    }

    public int getTotalLines() {
        return totalLines;
    }

    public void setTotalLines(int totalLines) {
        this.totalLines = totalLines;
    }

    public int getCoveredLines() {
        return coveredLines;
    }

    public void setCoveredLines(int coveredLines) {
        this.coveredLines = coveredLines;
    }

    public int getTotalBranches() {
        return totalBranches;
    }

    public void setTotalBranches(int totalBranches) {
        this.totalBranches = totalBranches;
    }

    public int getCoveredBranches() {
        return coveredBranches;
    }

    public void setCoveredBranches(int coveredBranches) {
        this.coveredBranches = coveredBranches;
    }

    public String getUncoveredMethods() {
        return uncoveredMethods;
    }

    public void setUncoveredMethods(String uncoveredMethods) {
        this.uncoveredMethods = uncoveredMethods;
    }

    public String getAiRecommendations() {
        return aiRecommendations;
    }

    public void setAiRecommendations(String aiRecommendations) {
        this.aiRecommendations = aiRecommendations;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
