package com.codeguard.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Result bundle containing the scan report, detected findings, and any file parsing notices.
 */
public class AnalysisResult {

    private final AnalysisReport report;
    private final List<CodeIssue> issues;
    private final List<String> notices;

    public AnalysisResult(AnalysisReport report) {
        this.report = report;
        this.issues = new ArrayList<>();
        this.notices = new ArrayList<>();
    }

    public AnalysisResult(AnalysisReport report, List<CodeIssue> issues, List<String> notices) {
        this.report = report;
        this.issues = issues != null ? issues : new ArrayList<>();
        this.notices = notices != null ? notices : new ArrayList<>();
    }

    public AnalysisReport getReport() {
        return report;
    }

    public List<CodeIssue> getIssues() {
        return Collections.unmodifiableList(issues);
    }

    public void addIssue(CodeIssue issue) {
        if (issue != null) {
            this.issues.add(issue);
        }
    }

    public void addIssues(List<CodeIssue> newIssues) {
        if (newIssues != null) {
            this.issues.addAll(newIssues);
        }
    }

    public List<String> getNotices() {
        return Collections.unmodifiableList(notices);
    }

    public void addNotice(String notice) {
        if (notice != null && !notice.isBlank()) {
            this.notices.add(notice);
        }
    }
}
