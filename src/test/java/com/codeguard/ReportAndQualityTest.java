package com.codeguard;

import com.codeguard.model.CodeIssue;
import com.codeguard.model.Repository;
import com.codeguard.model.SecurityIssue;
import com.codeguard.report.CSVReportGenerator;
import com.codeguard.report.PDFReportGenerator;
import com.codeguard.report.QualityScoreCalculator;
import com.codeguard.report.ReportService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ReportAndQualityTest {

    @Test
    @DisplayName("QualityScoreCalculator calculates correct grade and scores based on 4 dimensions")
    void testQualityScoreCalculator() {
        QualityScoreCalculator calc = new QualityScoreCalculator();

        // Perfect score: 0 bugs, 0 smells, 0 security issues, 100% test coverage
        QualityScoreCalculator.ScoreBreakdown perfect = calc.calculate(0, 0, 0, 0, 0, 100.0);
        assertEquals(30.0, perfect.getBugScore());
        assertEquals(25.0, perfect.getQualityScore());
        assertEquals(25.0, perfect.getSecurityScore());
        assertEquals(20.0, perfect.getTestScore());
        assertEquals(100.0, perfect.getTotalScore());
        assertEquals("A", perfect.getGrade());

        // Deductions test: 2 high bugs (-10), 4 smells (-2), 1 critical sec (-10), 50% cov (10)
        QualityScoreCalculator.ScoreBreakdown lower = calc.calculate(2, 0, 4, 1, 0, 50.0);
        assertEquals(20.0, lower.getBugScore());
        assertEquals(23.0, lower.getQualityScore());
        assertEquals(15.0, lower.getSecurityScore());
        assertEquals(10.0, lower.getTestScore());
        assertEquals(68.0, lower.getTotalScore());
        assertEquals("D", lower.getGrade());
    }

    @Test
    @DisplayName("CSVReportGenerator produces valid CSV content with headers and escaped fields")
    void testCSVReportGenerator() {
        CSVReportGenerator gen = new CSVReportGenerator();

        List<CodeIssue> issues = new ArrayList<>();
        CodeIssue issue = new CodeIssue();
        issue.setIssueId(101);
        issue.setFilePath("src/App.java");
        issue.setLineNumber(42);
        issue.setRuleId("NP_DEREFERENCE");
        issue.setSeverity("HIGH");
        issue.setTitle("Null pointer risk");
        issue.setDescription("May throw \"NullPointerException\"");
        issue.setRecommendation("Check if obj != null");
        issues.add(issue);

        String csv = gen.generateIssuesCsv(issues);
        assertNotNull(csv);
        assertTrue(csv.contains("Issue ID,File Path,Line,Rule ID,Severity,Title,Description,Recommendation"));
        assertTrue(csv.contains("101"));
        assertTrue(csv.contains("src/App.java"));
        assertTrue(csv.contains("\"\"NullPointerException\"\"")); // Double quote escaping check
    }

    @Test
    @DisplayName("PDFReportGenerator produces a valid PDF 1.4 byte document")
    void testPDFReportGenerator() throws IOException {
        PDFReportGenerator pdfGen = new PDFReportGenerator();

        Repository repo = new Repository();
        repo.setRepositoryName("sample-repo");
        repo.setRepositoryUrl("https://github.com/test/sample-repo.git");
        repo.setBranchName("main");

        QualityScoreCalculator.ScoreBreakdown score = new QualityScoreCalculator().calculate(0, 0, 0, 0, 0, 95.0);

        List<CodeIssue> issues = List.of(new CodeIssue("RULE", "BUG", "MEDIUM", "Bug title", "Desc", "A.java", 1, "Rec"));
        List<SecurityIssue> sec = List.of(new SecurityIssue(1, "B.java", 10, "SECRET", "HIGH", "Secret in file", "Desc", "Rec"));

        byte[] pdfBytes = pdfGen.generateAuditReport(repo, score, issues, sec);
        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 200);

        String pdfString = new String(pdfBytes);
        assertTrue(pdfString.startsWith("%PDF-1.4"));
        assertTrue(pdfString.trim().endsWith("%%EOF"));
        assertTrue(pdfString.contains("/Type /Catalog"));
        assertTrue(pdfString.contains("/Type /Pages"));
    }

    @Test
    @DisplayName("ReportService exports PDF and CSV reports to filesystem")
    void testReportService(@TempDir Path tempDir) throws IOException {
        ReportService service = new ReportService();

        Repository repo = new Repository();
        repo.setRepositoryId(1);
        repo.setRepositoryName("DemoRepo");

        Path pdfOut = tempDir.resolve("demo_report.pdf");
        Path csvOut = tempDir.resolve("demo_findings.csv");

        var score = service.computeScore(List.of(), List.of(), 85.0);

        var pdfRecord = service.exportPdfReport(repo, 1, score, List.of(), List.of(), pdfOut);
        assertTrue(Files.exists(pdfOut));
        assertTrue(Files.size(pdfOut) > 0);
        assertEquals("PDF", pdfRecord.getFormat());

        var csvRecord = service.exportCsvReport(repo, 1, List.of(), csvOut);
        assertTrue(Files.exists(csvOut));
        assertTrue(Files.size(csvOut) > 0);
        assertEquals("CSV", csvRecord.getFormat());
    }
}
