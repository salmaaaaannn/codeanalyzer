package com.codeguard.model;

import java.sql.Timestamp;

/**
 * Domain model representing an exported audit report artifact (PDF, CSV).
 */
public class ReportRecord {

    private int reportId;
    private int repositoryId;
    private int userId;
    private String reportType; // FULL_SCAN, BUG_REPORT, SECURITY_REPORT, DEPENDENCY_REPORT, TESTING_REPORT, etc.
    private String format; // PDF, CSV
    private String fileName;
    private String filePath;
    private double qualityScore;
    private String summary;
    private Timestamp createdAt;

    public ReportRecord() {
    }

    public ReportRecord(int repositoryId, int userId, String reportType, String format,
                        String fileName, String filePath, double qualityScore, String summary) {
        this.repositoryId = repositoryId;
        this.userId = userId;
        this.reportType = reportType;
        this.format = format;
        this.fileName = fileName;
        this.filePath = filePath;
        this.qualityScore = qualityScore;
        this.summary = summary;
    }

    public int getReportId() {
        return reportId;
    }

    public void setReportId(int reportId) {
        this.reportId = reportId;
    }

    public int getRepositoryId() {
        return repositoryId;
    }

    public void setRepositoryId(int repositoryId) {
        this.repositoryId = repositoryId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public double getQualityScore() {
        return qualityScore;
    }

    public void setQualityScore(double qualityScore) {
        this.qualityScore = qualityScore;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
