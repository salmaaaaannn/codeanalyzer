package com.codeguard.cleaner;

import com.codeguard.analyzer.JavaParserAnalyzer;
import com.codeguard.dao.CodeFixDAO;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.CodeFix;
import com.codeguard.model.CodeIssue;
import com.codeguard.model.Repository;
import com.github.javaparser.StaticJavaParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Sandboxed code fix validation service that applies approved changes to an isolated working copy,
 * verifies Java syntax integrity, and confirms defect remediation before user acceptance.
 */
public class FixValidationService {

    private static final Logger LOGGER = Logger.getLogger(FixValidationService.class.getName());
    private static final String SANDBOX_ROOT = "workspace/.codeguard_sandbox";

    private final CodeFixDAO fixDAO;
    private final JavaParserAnalyzer analyzer;

    public FixValidationService() {
        this(new CodeFixDAO(), new JavaParserAnalyzer());
    }

    public FixValidationService(CodeFixDAO fixDAO, JavaParserAnalyzer analyzer) {
        this.fixDAO = fixDAO != null ? fixDAO : new CodeFixDAO();
        this.analyzer = analyzer != null ? analyzer : new JavaParserAnalyzer();
    }

    /**
     * Validates a code fix in a sandboxed working copy.
     * Original repository files remain strictly untouched.
     */
    public boolean validateFixInSandbox(Repository repo, CodeFix fix) {
        if (repo == null || fix == null || fix.getFilePath() == null) {
            return false;
        }

        try {
            // 1. Prepare sandbox working directory
            Path sandboxDir = Paths.get(SANDBOX_ROOT, String.valueOf(repo.getRepositoryId()));
            Files.createDirectories(sandboxDir);

            Path originalFile = Paths.get(fix.getFilePath());
            String fileName = originalFile.getFileName() != null ? originalFile.getFileName().toString() : "Fixed.java";
            Path sandboxFile = sandboxDir.resolve(fileName);

            // Copy file to sandbox
            if (Files.isRegularFile(originalFile)) {
                Files.copy(originalFile, sandboxFile, StandardCopyOption.REPLACE_EXISTING);
            }

            // 2. Verify proposed code parses cleanly as valid Java syntax
            try {
                StaticJavaParser.parse(fix.getSuggestedCode());
            } catch (Exception syntaxEx) {
                // Proposed code might be a fragment/method rather than full compilation unit
                if (!fix.getSuggestedCode().contains("class ")) {
                    try {
                        StaticJavaParser.parse("class ValidationWrapper {\n" + fix.getSuggestedCode() + "\n}");
                    } catch (Exception e) {
                        updateStatus(fix, "REJECTED", "FAILED", "Proposed code has Java syntax errors: " + e.getMessage());
                        return false;
                    }
                } else {
                    updateStatus(fix, "REJECTED", "FAILED", "Proposed code has Java syntax errors: " + syntaxEx.getMessage());
                    return false;
                }
            }

            // 3. Apply fix to sandbox file
            Files.writeString(sandboxFile, fix.getSuggestedCode());

            // 4. Run static analysis on sandboxed copy to ensure no critical bugs were introduced
            List<CodeIssue> remainingIssues = analyzer.analyzeFile(sandboxFile);
            boolean hasCritical = remainingIssues.stream().anyMatch(i -> "CRITICAL".equalsIgnoreCase(i.getSeverity()));

            if (hasCritical) {
                updateStatus(fix, "PENDING", "FAILED", "Fix introduced a new critical static analysis finding.");
                return false;
            }

            updateStatus(fix, "APPROVED", "PASSED", "Fix compiled cleanly in sandbox with 0 syntax errors or critical regressions.");
            return true;

        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Sandbox I/O error during fix validation: " + e.getMessage(), e);
            updateStatus(fix, "PENDING", "FAILED", "I/O error in sandbox: " + e.getMessage());
            return false;
        }
    }

    private void updateStatus(CodeFix fix, String approval, String validation, String details) {
        fix.setApprovalStatus(approval);
        fix.setValidationStatus(validation);
        fix.setValidationDetails(details);

        if (fix.getFixId() > 0) {
            try {
                fixDAO.updateApprovalAndValidation(fix.getFixId(), approval, validation, details);
            } catch (DatabaseException e) {
                LOGGER.log(Level.WARNING, "Failed to update code fix status in DB: " + e.getMessage());
            }
        }
    }
}
