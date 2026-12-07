package com.codeguard.model;

import java.sql.Timestamp;

/**
 * Domain entity representing an execution session of static analysis on a repository.
 */
public class AnalysisReport {

    private int scanId;
    private int repositoryId;
    private String scanStatus; // PENDING, RUNNING, COMPLETED, FAILED
    private int totalFiles;
    private int analyzedFiles;
    private int totalIssues;
    private int criticalCount;
    private int highCount;
    private int mediumCount;
    private int lowCount;
    private int infoCount;
    private Timestamp startedAt;
    private Timestamp completedAt;

    public AnalysisReport() {
        this.scanStatus = "PENDING";
    }

    public AnalysisReport(int repositoryId) {
        this();
        this.repositoryId = repositoryId;
    }

    public int getScanId() {
        return scanId;
    }

    public void setScanId(int scanId) {
        this.scanId = scanId;
    }

    public int getRepositoryId() {
        return repositoryId;
    }

    public void setRepositoryId(int repositoryId) {
        this.repositoryId = repositoryId;
    }

    public String getScanStatus() {
        return scanStatus;
    }

    public void setScanStatus(String scanStatus) {
        this.scanStatus = scanStatus;
    }

    public int getTotalFiles() {
        return totalFiles;
    }

    public void setTotalFiles(int totalFiles) {
        this.totalFiles = totalFiles;
    }

    public int getAnalyzedFiles() {
        return analyzedFiles;
    }

    public void setAnalyzedFiles(int analyzedFiles) {
        this.analyzedFiles = analyzedFiles;
    }

    public int getTotalIssues() {
        return totalIssues;
    }

    public void setTotalIssues(int totalIssues) {
        this.totalIssues = totalIssues;
    }

    public int getCriticalCount() {
        return criticalCount;
    }

    public void setCriticalCount(int criticalCount) {
        this.criticalCount = criticalCount;
    }

    public int getHighCount() {
        return highCount;
    }

    public void setHighCount(int highCount) {
        this.highCount = highCount;
    }

    public int getMediumCount() {
        return mediumCount;
    }

    public void setMediumCount(int mediumCount) {
        this.mediumCount = mediumCount;
    }

    public int getLowCount() {
        return lowCount;
    }

    public void setLowCount(int lowCount) {
        this.lowCount = lowCount;
    }

    public int getInfoCount() {
        return infoCount;
    }

    public void setInfoCount(int infoCount) {
        this.infoCount = infoCount;
    }

    public Timestamp getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Timestamp startedAt) {
        this.startedAt = startedAt;
    }

    public Timestamp getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Timestamp completedAt) {
        this.completedAt = completedAt;
    }

    /**
     * Re-aggregates count statistics based on issue list.
     */
    public void aggregateCounts(Iterable<CodeIssue> issues) {
        int total = 0, crit = 0, high = 0, med = 0, low = 0, info = 0;
        for (CodeIssue issue : issues) {
            total++;
            String sev = issue.getSeverity() != null ? issue.getSeverity().toUpperCase() : "INFO";
            switch (sev) {
                case "CRITICAL" -> crit++;
                case "HIGH" -> high++;
                case "MEDIUM" -> med++;
                case "LOW" -> low++;
                default -> info++;
            }
        }
        this.totalIssues = total;
        this.criticalCount = crit;
        this.highCount = high;
        this.mediumCount = med;
        this.lowCount = low;
        this.infoCount = info;
    }
}
