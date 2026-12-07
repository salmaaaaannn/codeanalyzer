package com.codeguard.report;

import com.codeguard.dao.ReportDAO;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.CodeIssue;
import com.codeguard.model.ReportRecord;
import com.codeguard.model.Repository;
import com.codeguard.model.SecurityIssue;
import com.codeguard.report.QualityScoreCalculator.ScoreBreakdown;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service orchestrating report creation (PDF / CSV), quality scoring, and report history tracking.
 */
public class ReportService {

    private static final Logger LOGGER = Logger.getLogger(ReportService.class.getName());

    private final QualityScoreCalculator scoreCalculator;
    private final PDFReportGenerator pdfGenerator;
    private final CSVReportGenerator csvGenerator;
    private final ReportDAO reportDAO;

    public ReportService() {
        this(new QualityScoreCalculator(), new PDFReportGenerator(), new CSVReportGenerator(), new ReportDAO());
    }

    public ReportService(QualityScoreCalculator scoreCalculator,
                         PDFReportGenerator pdfGenerator,
                         CSVReportGenerator csvGenerator,
                         ReportDAO reportDAO) {
        this.scoreCalculator = scoreCalculator != null ? scoreCalculator : new QualityScoreCalculator();
        this.pdfGenerator = pdfGenerator != null ? pdfGenerator : new PDFReportGenerator();
        this.csvGenerator = csvGenerator != null ? csvGenerator : new CSVReportGenerator();
        this.reportDAO = reportDAO != null ? reportDAO : new ReportDAO();
    }

    /**
     * Computes the normalized 0-100 quality health score for a repository.
     */
    public ScoreBreakdown computeScore(List<CodeIssue> issues, List<SecurityIssue> securityIssues, double testCoverage) {
        int highBugs = 0;
        int mediumBugs = 0;
        int codeSmells = 0;

        if (issues != null) {
            for (CodeIssue issue : issues) {
                String sev = issue.getSeverity() != null ? issue.getSeverity().toUpperCase() : "LOW";
                if ("HIGH".equals(sev) || "CRITICAL".equals(sev)) {
                    highBugs++;
                } else if ("MEDIUM".equals(sev)) {
                    mediumBugs++;
                } else {
                    codeSmells++;
                }
            }
        }

        int critSec = 0;
        int highSec = 0;
        if (securityIssues != null) {
            for (SecurityIssue sec : securityIssues) {
                String sev = sec.getSeverity() != null ? sec.getSeverity().toUpperCase() : "MEDIUM";
                if ("CRITICAL".equals(sev)) critSec++;
                else if ("HIGH".equals(sev)) highSec++;
            }
        }

        return scoreCalculator.calculate(highBugs, mediumBugs, codeSmells, critSec, highSec, testCoverage);
    }

    /**
     * Exports a complete PDF report to disk and logs the report record into MySQL.
     */
    public ReportRecord exportPdfReport(Repository repo, int userId, ScoreBreakdown score,
                                        List<CodeIssue> issues, List<SecurityIssue> secIssues,
                                        Path targetFilePath) throws IOException {
        byte[] pdfBytes = pdfGenerator.generateAuditReport(repo, score, issues, secIssues);
        if (targetFilePath.getParent() != null) {
            Files.createDirectories(targetFilePath.getParent());
        }
        Files.write(targetFilePath, pdfBytes);

        String summary = String.format("PDF Audit Report (Score: %.1f, Grade: %s, Defects: %d, Security: %d)",
                score != null ? score.getTotalScore() : 0.0,
                score != null ? score.getGrade() : "N/A",
                issues != null ? issues.size() : 0,
                secIssues != null ? secIssues.size() : 0);

        ReportRecord record = new ReportRecord(
                repo != null ? repo.getRepositoryId() : 0,
                userId > 0 ? userId : 1,
                "FULL_AUDIT",
                "PDF",
                targetFilePath.getFileName().toString(),
                targetFilePath.toAbsolutePath().toString(),
                score != null ? score.getTotalScore() : 0.0,
                summary
        );

        try {
            return reportDAO.save(record);
        } catch (DatabaseException e) {
            LOGGER.log(Level.FINE, "Could not save report record to DB: " + e.getMessage());
            return record;
        }
    }

    /**
     * Exports a CSV report to disk and logs the record.
     */
    public ReportRecord exportCsvReport(Repository repo, int userId, List<CodeIssue> issues, Path targetFilePath) throws IOException {
        String csvContent = csvGenerator.generateIssuesCsv(issues);
        if (targetFilePath.getParent() != null) {
            Files.createDirectories(targetFilePath.getParent());
        }
        Files.writeString(targetFilePath, csvContent);

        ReportRecord record = new ReportRecord(
                repo != null ? repo.getRepositoryId() : 0,
                userId > 0 ? userId : 1,
                "STATIC_FINDINGS",
                "CSV",
                targetFilePath.getFileName().toString(),
                targetFilePath.toAbsolutePath().toString(),
                100.0,
                "CSV Export of " + (issues != null ? issues.size() : 0) + " static analysis findings."
        );

        try {
            return reportDAO.save(record);
        } catch (DatabaseException e) {
            LOGGER.log(Level.FINE, "Could not save CSV report record: " + e.getMessage());
            return record;
        }
    }

    public List<ReportRecord> getReportsForRepository(int repoId) {
        try {
            return reportDAO.findByRepositoryId(repoId);
        } catch (DatabaseException e) {
            LOGGER.log(Level.WARNING, "Failed to load reports for repo " + repoId, e);
            return new ArrayList<>();
        }
    }

    public QualityScoreCalculator getScoreCalculator() { return scoreCalculator; }
    public PDFReportGenerator getPdfGenerator() { return pdfGenerator; }
    public CSVReportGenerator getCsvGenerator() { return csvGenerator; }
    public ReportDAO getReportDAO() { return reportDAO; }
}
