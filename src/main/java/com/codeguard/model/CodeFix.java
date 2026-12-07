package com.codeguard.model;

import java.sql.Timestamp;

/**
 * Domain model representing a suggested or validated code fix for an issue.
 */
public class CodeFix {

    private int fixId;
    private int issueId;
    private int repositoryId;
    private int scanId;
    private String filePath;
    private String originalCode;
    private String suggestedCode;
    private String diffContent;
    private String fixDescription;
    private String approvalStatus; // PENDING, APPROVED, REJECTED
    private String validationStatus; // NOT_TESTED, PASSED, FAILED
    private String validationDetails;
    private Timestamp createdAt;

    public CodeFix() {
        this.approvalStatus = "PENDING";
        this.validationStatus = "NOT_TESTED";
    }

    public CodeFix(int repositoryId, String filePath, String originalCode, String suggestedCode, String fixDescription) {
        this();
        this.repositoryId = repositoryId;
        this.filePath = filePath;
        this.originalCode = originalCode;
        this.suggestedCode = suggestedCode;
        this.fixDescription = fixDescription;
    }

    public int getFixId() {
        return fixId;
    }

    public void setFixId(int fixId) {
        this.fixId = fixId;
    }

    public int getIssueId() {
        return issueId;
    }

    public void setIssueId(int issueId) {
        this.issueId = issueId;
    }

    public int getRepositoryId() {
        return repositoryId;
    }

    public void setRepositoryId(int repositoryId) {
        this.repositoryId = repositoryId;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getOriginalCode() {
        return originalCode;
    }

    public void setOriginalCode(String originalCode) {
        this.originalCode = originalCode;
    }

    public String getSuggestedCode() {
        return suggestedCode;
    }

    public void setSuggestedCode(String suggestedCode) {
        this.suggestedCode = suggestedCode;
    }

    public String getDiffContent() {
        return diffContent;
    }

    public void setDiffContent(String diffContent) {
        this.diffContent = diffContent;
    }

    public String getFixDescription() {
        return fixDescription;
    }

    public void setFixDescription(String fixDescription) {
        this.fixDescription = fixDescription;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getValidationStatus() {
        return validationStatus;
    }

    public void setValidationStatus(String validationStatus) {
        this.validationStatus = validationStatus;
    }

    public String getValidationDetails() {
        return validationDetails;
    }

    public void setValidationDetails(String validationDetails) {
        this.validationDetails = validationDetails;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public int getScanId() {
        return scanId;
    }

    public void setScanId(int scanId) {
        this.scanId = scanId;
    }

    public String getStatus() {
        return approvalStatus;
    }

    public void setStatus(String status) {
        this.approvalStatus = status;
    }

    public String getProposedCode() {
        return suggestedCode;
    }

    public void setProposedCode(String proposedCode) {
        this.suggestedCode = proposedCode;
    }

    public String getDiffPatch() {
        return diffContent;
    }

    public void setDiffPatch(String diffPatch) {
        this.diffContent = diffPatch;
    }
}
