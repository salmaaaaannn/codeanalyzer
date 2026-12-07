package com.codeguard.model;

import java.sql.Timestamp;
import java.util.Objects;

/**
 * Domain model representing a cloned and managed GitHub Repository in CodeGuard.
 */
public class Repository {

    private int repositoryId;
    private int userId;
    private String repositoryName;
    private String repositoryOwner;
    private String repositoryUrl;
    private String localPath;
    private String branchName;
    private String commitHash;
    private String buildSystem; // MAVEN, GRADLE, BOTH, UNKNOWN
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Transient inspection statistics
    private int totalFiles;
    private int javaFiles;
    private int testFiles;
    private int totalDirectories;
    private long sizeBytes;

    public Repository() {
        this.branchName = "main";
        this.buildSystem = "UNKNOWN";
    }

    public Repository(int userId, String repositoryName, String repositoryOwner, String repositoryUrl, String localPath) {
        this();
        this.userId = userId;
        this.repositoryName = repositoryName;
        this.repositoryOwner = repositoryOwner;
        this.repositoryUrl = repositoryUrl;
        this.localPath = localPath;
    }

    public Repository(int repositoryId, int userId, String repositoryName, String repositoryOwner,
                      String repositoryUrl, String localPath, String branchName, String commitHash,
                      String buildSystem, Timestamp createdAt, Timestamp updatedAt) {
        this.repositoryId = repositoryId;
        this.userId = userId;
        this.repositoryName = repositoryName;
        this.repositoryOwner = repositoryOwner;
        this.repositoryUrl = repositoryUrl;
        this.localPath = localPath;
        this.branchName = branchName;
        this.commitHash = commitHash;
        this.buildSystem = buildSystem;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public String getRepositoryName() {
        return repositoryName;
    }

    public String getName() {
        return repositoryName;
    }

    public void setRepositoryName(String repositoryName) {
        this.repositoryName = repositoryName;
    }

    public String getRepositoryOwner() {
        return repositoryOwner;
    }

    public void setRepositoryOwner(String repositoryOwner) {
        this.repositoryOwner = repositoryOwner;
    }

    public String getRepositoryUrl() {
        return repositoryUrl;
    }

    public void setRepositoryUrl(String repositoryUrl) {
        this.repositoryUrl = repositoryUrl;
    }

    public String getLocalPath() {
        return localPath;
    }

    public void setLocalPath(String localPath) {
        this.localPath = localPath;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getCommitHash() {
        return commitHash;
    }

    public void setCommitHash(String commitHash) {
        this.commitHash = commitHash;
    }

    public String getBuildSystem() {
        return buildSystem;
    }

    public void setBuildSystem(String buildSystem) {
        this.buildSystem = buildSystem;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getTotalFiles() {
        return totalFiles;
    }

    public void setTotalFiles(int totalFiles) {
        this.totalFiles = totalFiles;
    }

    public int getJavaFiles() {
        return javaFiles;
    }

    public void setJavaFiles(int javaFiles) {
        this.javaFiles = javaFiles;
    }

    public int getTestFiles() {
        return testFiles;
    }

    public void setTestFiles(int testFiles) {
        this.testFiles = testFiles;
    }

    public int getTotalDirectories() {
        return totalDirectories;
    }

    public void setTotalDirectories(int totalDirectories) {
        this.totalDirectories = totalDirectories;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public void setSizeBytes(long sizeBytes) {
        this.sizeBytes = sizeBytes;
    }

    public String getFormattedSize() {
        if (sizeBytes < 1024) return sizeBytes + " B";
        if (sizeBytes < 1024 * 1024) return String.format("%.1f KB", sizeBytes / 1024.0);
        return String.format("%.2f MB", sizeBytes / (1024.0 * 1024.0));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Repository that)) return false;
        return repositoryId == that.repositoryId &&
                userId == that.userId &&
                Objects.equals(repositoryUrl, that.repositoryUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(repositoryId, userId, repositoryUrl);
    }

    @Override
    public String toString() {
        return "Repository{" +
                "repositoryId=" + repositoryId +
                ", name='" + repositoryName + '\'' +
                ", owner='" + repositoryOwner + '\'' +
                ", branch='" + branchName + '\'' +
                ", commit='" + (commitHash != null && commitHash.length() > 7 ? commitHash.substring(0, 7) : commitHash) + '\'' +
                ", buildSystem='" + buildSystem + '\'' +
                '}';
    }
}
