package com.codeguard.report;

import com.codeguard.model.CodeIssue;
import com.codeguard.model.DependencyVulnerability;
import com.codeguard.model.SecurityIssue;
import com.codeguard.model.TestCase;

import java.io.StringWriter;
import java.util.List;

/**
 * Generates RFC-4180 compliant CSV reports for CodeGuard findings, security vulnerabilities, and test runs.
 */
public class CSVReportGenerator {

    public String generateIssuesCsv(List<CodeIssue> issues) {
        StringWriter sw = new StringWriter();
        sw.append("Issue ID,File Path,Line,Rule ID,Severity,Title,Description,Recommendation\n");

        if (issues != null) {
            for (CodeIssue issue : issues) {
                sw.append(escape(String.valueOf(issue.getIssueId()))).append(",")
                  .append(escape(issue.getFilePath())).append(",")
                  .append(escape(String.valueOf(issue.getLineNumber()))).append(",")
                  .append(escape(issue.getRuleId())).append(",")
                  .append(escape(issue.getSeverity())).append(",")
                  .append(escape(issue.getTitle())).append(",")
                  .append(escape(issue.getDescription())).append(",")
                  .append(escape(issue.getRecommendation())).append("\n");
            }
        }
        return sw.toString();
    }

    public String generateSecurityCsv(List<SecurityIssue> issues, List<DependencyVulnerability> vulns) {
        StringWriter sw = new StringWriter();
        sw.append("Category,Component/File,Vulnerability ID,Severity,Description,Recommendation\n");

        if (issues != null) {
            for (SecurityIssue sec : issues) {
                sw.append("SOURCE_CODE,")
                  .append(escape(sec.getFilePath())).append(",")
                  .append(escape(sec.getRuleId())).append(",")
                  .append(escape(sec.getSeverity())).append(",")
                  .append(escape(sec.getTitle())).append(",")
                  .append(escape(sec.getRecommendation())).append("\n");
            }
        }

        if (vulns != null) {
            for (DependencyVulnerability v : vulns) {
                sw.append("DEPENDENCY_CVE,")
                  .append(escape(v.getDependencyName() + ":" + v.getCurrentVersion())).append(",")
                  .append(escape(v.getCveId())).append(",")
                  .append(escape(v.getSeverity())).append(",")
                  .append(escape(v.getDescription())).append(",")
                  .append(escape(v.getRecommendedVersion() != null ? "Upgrade to " + v.getRecommendedVersion() : "Apply patch")).append("\n");
            }
        }

        return sw.toString();
    }

    public String generateTestsCsv(List<TestCase> tests) {
        StringWriter sw = new StringWriter();
        sw.append("Test ID,Class Name,Method Name,Status,Duration (ms),Assertion\n");

        if (tests != null) {
            for (TestCase t : tests) {
                sw.append(escape(String.valueOf(t.getTestCaseId()))).append(",")
                  .append(escape(t.getClassName())).append(",")
                  .append(escape(t.getMethodName())).append(",")
                  .append(escape(t.getExecutionStatus())).append(",")
                  .append(escape(String.valueOf(t.getExecutionTimeMs()))).append(",")
                  .append(escape(t.getExpectedOutput())).append("\n");
            }
        }
        return sw.toString();
    }

    private String escape(String val) {
        if (val == null) return "\"\"";
        String s = val.replace("\"", "\"\"");
        return "\"" + s + "\"";
    }
}
