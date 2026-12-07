package com.codeguard.model;

/**
 * Aggregated domain model representing live dashboard KPIs and statistical summaries.
 */
public class DashboardMetrics {

    private int totalRepositories;
    private int totalScans;
    private int totalFilesAnalyzed;
    private int totalBugsDetected;
    private int criticalIssues;
    private int highIssues;
    private int mediumIssues;
    private int lowIssues;
    private int securityVulnerabilities;
    private int dependencyVulnerabilities;
    private int testCasesExecuted;
    private double testPassPercentage;
    private double lineCoverage;
    private double branchCoverage;
    private double qualityScore;

    public DashboardMetrics() {
    }

    public int getTotalRepositories() {
        return totalRepositories;
    }

    public void setTotalRepositories(int totalRepositories) {
        this.totalRepositories = totalRepositories;
    }

    public int getTotalScans() {
        return totalScans;
    }

    public void setTotalScans(int totalScans) {
        this.totalScans = totalScans;
    }

    public int getTotalFilesAnalyzed() {
        return totalFilesAnalyzed;
    }

    public void setTotalFilesAnalyzed(int totalFilesAnalyzed) {
        this.totalFilesAnalyzed = totalFilesAnalyzed;
    }

    public int getTotalBugsDetected() {
        return totalBugsDetected;
    }

    public void setTotalBugsDetected(int totalBugsDetected) {
        this.totalBugsDetected = totalBugsDetected;
    }

    public int getCriticalIssues() {
        return criticalIssues;
    }

    public void setCriticalIssues(int criticalIssues) {
        this.criticalIssues = criticalIssues;
    }

    public int getHighIssues() {
        return highIssues;
    }

    public void setHighIssues(int highIssues) {
        this.highIssues = highIssues;
    }

    public int getMediumIssues() {
        return mediumIssues;
    }

    public void setMediumIssues(int mediumIssues) {
        this.mediumIssues = mediumIssues;
    }

    public int getLowIssues() {
        return lowIssues;
    }

    public void setLowIssues(int lowIssues) {
        this.lowIssues = lowIssues;
    }

    public int getSecurityVulnerabilities() {
        return securityVulnerabilities;
    }

    public void setSecurityVulnerabilities(int securityVulnerabilities) {
        this.securityVulnerabilities = securityVulnerabilities;
    }

    public int getDependencyVulnerabilities() {
        return dependencyVulnerabilities;
    }

    public void setDependencyVulnerabilities(int dependencyVulnerabilities) {
        this.dependencyVulnerabilities = dependencyVulnerabilities;
    }

    public int getTestCasesExecuted() {
        return testCasesExecuted;
    }

    public void setTestCasesExecuted(int testCasesExecuted) {
        this.testCasesExecuted = testCasesExecuted;
    }

    public double getTestPassPercentage() {
        return testPassPercentage;
    }

    public void setTestPassPercentage(double testPassPercentage) {
        this.testPassPercentage = testPassPercentage;
    }

    public double getLineCoverage() {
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

    public double getQualityScore() {
        return qualityScore;
    }

    public double getOverallQualityScore() {
        return qualityScore;
    }

    public String getQualityGrade() {
        if (qualityScore >= 90) return "A";
        if (qualityScore >= 80) return "B";
        if (qualityScore >= 70) return "C";
        if (qualityScore >= 60) return "D";
        return "F";
    }

    public void setQualityScore(double qualityScore) {
        this.qualityScore = qualityScore;
    }
}
