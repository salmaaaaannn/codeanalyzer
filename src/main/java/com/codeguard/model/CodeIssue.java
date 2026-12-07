package com.codeguard.model;

import java.util.Objects;

/**
 * Standardized domain model representing a finding detected by static analysis engines or AI review.
 */
public class CodeIssue {

    private int issueId;
    private int scanId;
    private String filePath;
    private int lineNumber;
    private int columnNumber;
    private String ruleId;
    private String issueType; // BUG, CODE_SMELL, SECURITY, DUPLICATION
    private String severity;  // CRITICAL, HIGH, MEDIUM, LOW, INFO
    private String title;
    private String description;
    private String evidence;
    private String recommendation;
    private String detectionSource; // JAVAPARSER, PMD, SPOTBUGS, CPD, AI
    private double confidence;
    private String aiExplanation;

    public CodeIssue() {
        this.confidence = 1.0;
        this.detectionSource = "JAVAPARSER";
    }

    public CodeIssue(String ruleId, String issueType, String severity, String title,
                     String description, String filePath, int lineNumber, String recommendation) {
        this();
        this.ruleId = ruleId;
        this.issueType = issueType;
        this.severity = severity;
        this.title = title;
        this.description = description;
        this.filePath = filePath;
        this.lineNumber = lineNumber;
        this.recommendation = recommendation;
    }

    public CodeIssue(int issueId, int scanId, String filePath, int lineNumber, int columnNumber,
                     String ruleId, String issueType, String severity, String title, String description,
                     String evidence, String recommendation, String detectionSource, double confidence,
                     String aiExplanation) {
        this.issueId = issueId;
        this.scanId = scanId;
        this.filePath = filePath;
        this.lineNumber = lineNumber;
        this.columnNumber = columnNumber;
        this.ruleId = ruleId;
        this.issueType = issueType;
        this.severity = severity;
        this.title = title;
        this.description = description;
        this.evidence = evidence;
        this.recommendation = recommendation;
        this.detectionSource = detectionSource;
        this.confidence = confidence;
        this.aiExplanation = aiExplanation;
    }

    public int getIssueId() {
        return issueId;
    }

    public void setIssueId(int issueId) {
        this.issueId = issueId;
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

    public int getColumnNumber() {
        return columnNumber;
    }

    public void setColumnNumber(int columnNumber) {
        this.columnNumber = columnNumber;
    }

    public String getRuleId() {
        return ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }

    public String getIssueType() {
        return issueType;
    }

    public void setIssueType(String issueType) {
        this.issueType = issueType;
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

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public String getDetectionSource() {
        return detectionSource;
    }

    public void setDetectionSource(String detectionSource) {
        this.detectionSource = detectionSource;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public String getAiExplanation() {
        return aiExplanation;
    }

    public void setAiExplanation(String aiExplanation) {
        this.aiExplanation = aiExplanation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CodeIssue codeIssue)) return false;
        return lineNumber == codeIssue.lineNumber &&
                Objects.equals(filePath, codeIssue.filePath) &&
                Objects.equals(ruleId, codeIssue.ruleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(filePath, lineNumber, ruleId);
    }

    @Override
    public String toString() {
        return "[" + severity + "] " + title + " (" + filePath + ":" + lineNumber + ") - " + ruleId;
    }
}
