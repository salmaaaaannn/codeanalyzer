package com.codeguard.model;

import java.sql.Timestamp;

/**
 * Domain model representing a security risk detected in application source code.
 */
public class SecurityIssue {

    private int securityId;
    private int repositoryId;
    private int scanId;
    private String filePath;
    private int lineNumber;
    private String category; // HARDCODED_SECRET, SQL_INJECTION, PATH_TRAVERSAL, WEAK_CRYPTO, INSECURE_RANDOM
    private String severity; // CRITICAL, HIGH, MEDIUM, LOW
    private String title;
    private String description;
    private String evidence;
    private String remediation;
    private Timestamp createdAt;

    public SecurityIssue() {
        this.severity = "HIGH";
    }

    public SecurityIssue(int repositoryId, String filePath, int lineNumber, String category,
                         String severity, String title, String description, String remediation) {
        this();
        this.repositoryId = repositoryId;
        this.filePath = filePath;
        this.lineNumber = lineNumber;
        this.category = category;
        this.severity = severity;
        this.title = title;
        this.description = description;
        this.remediation = remediation;
    }

    public int getSecurityId() {
        return securityId;
    }

    public void setSecurityId(int securityId) {
        this.securityId = securityId;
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

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEvidence() {
        return evidence;
    }

    public void setEvidence(String evidence) {
        this.evidence = evidence;
    }

    public String getRemediation() {
        return remediation;
    }

    public void setRemediation(String remediation) {
        this.remediation = remediation;
    }

    public String getRuleId() {
        return category;
    }

    public String getRecommendation() {
        return remediation;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "[" + severity + "] " + category + ": " + title + " (" + filePath + ":" + lineNumber + ")";
    }
}
