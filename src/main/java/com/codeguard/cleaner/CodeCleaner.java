package com.codeguard.cleaner;

import com.codeguard.dao.CodeFixDAO;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.CodeFix;
import com.codeguard.model.CodeIssue;
import com.codeguard.model.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * High-level orchestrator for automated code cleaning, refactoring proposals,
 * diff computation, and isolated sandbox validation.
 */
public class CodeCleaner {

    private static final Logger LOGGER = Logger.getLogger(CodeCleaner.class.getName());

    private final FormattingService formattingService;
    private final RefactoringService refactoringService;
    private final FixValidationService fixValidationService;
    private final CodeDiffViewer diffViewer;
    private final CodeFixDAO fixDAO;

    public CodeCleaner() {
        this(new FormattingService(), new RefactoringService(), new FixValidationService(), new CodeDiffViewer(), new CodeFixDAO());
    }

    public CodeCleaner(FormattingService formattingService,
                       RefactoringService refactoringService,
                       FixValidationService fixValidationService,
                       CodeDiffViewer diffViewer,
                       CodeFixDAO fixDAO) {
        this.formattingService = formattingService != null ? formattingService : new FormattingService();
        this.refactoringService = refactoringService != null ? refactoringService : new RefactoringService();
        this.fixValidationService = fixValidationService != null ? fixValidationService : new FixValidationService();
        this.diffViewer = diffViewer != null ? diffViewer : new CodeDiffViewer();
        this.fixDAO = fixDAO != null ? fixDAO : new CodeFixDAO();
    }

    /**
     * Formats source code: normalizes indentation, removes unused imports and trailing spaces.
     */
    public String cleanSource(String sourceCode) {
        if (sourceCode == null || sourceCode.isBlank()) {
            return sourceCode;
        }
        String noUnused = formattingService.removeUnusedImports(sourceCode);
        return formattingService.formatIndentation(noUnused);
    }

    /**
     * Proposes fixes for a collection of detected code issues in a repository.
     */
    public List<CodeFix> generateProposals(Repository repo, List<CodeIssue> issues) {
        List<CodeFix> fixes = new ArrayList<>();
        if (repo == null || issues == null) {
            return fixes;
        }

        for (CodeIssue issue : issues) {
            String snippet = null;
            if (issue.getFilePath() != null) {
                Path p = Paths.get(issue.getFilePath());
                if (Files.exists(p) && Files.isRegularFile(p)) {
                    try {
                        snippet = Files.readString(p);
                    } catch (IOException e) {
                        LOGGER.log(Level.WARNING, "Failed to read file for issue: " + issue.getFilePath(), e);
                    }
                }
            }

            CodeFix fix = refactoringService.proposeFix(repo.getRepositoryId(), issue, snippet);
            fix.setScanId(issue.getScanId());
            String diff = diffViewer.computeUnifiedDiff(fix.getOriginalCode(), fix.getProposedCode(), fix.getFilePath());
            fix.setDiffPatch(diff);

            // Persist fix proposal
            try {
                fixDAO.createFix(fix);
            } catch (DatabaseException e) {
                LOGGER.log(Level.FINE, "Could not persist fix to DB (offline/in-memory mode): " + e.getMessage());
            }
            fixes.add(fix);
        }
        return fixes;
    }

    /**
     * Validates an approved fix in the isolated sandbox without touching original source files.
     */
    public boolean validateFix(Repository repo, CodeFix fix) {
        boolean valid = fixValidationService.validateFixInSandbox(repo, fix);
        try {
            fixDAO.updateValidationStatus(fix.getFixId(), valid ? "VALIDATED" : "FAILED_VALIDATION");
        } catch (DatabaseException e) {
            LOGGER.log(Level.FINE, "Could not update fix status: " + e.getMessage());
        }
        return valid;
    }

    /**
     * Loads saved fixes for a given repository.
     */
    public List<CodeFix> getFixesForRepository(int repoId) {
        try {
            return fixDAO.findByRepositoryId(repoId);
        } catch (DatabaseException e) {
            LOGGER.log(Level.WARNING, "Failed to load fixes for repo " + repoId, e);
            return new ArrayList<>();
        }
    }

    public FormattingService getFormattingService() {
        return formattingService;
    }

    public RefactoringService getRefactoringService() {
        return refactoringService;
    }

    public FixValidationService getFixValidationService() {
        return fixValidationService;
    }

    public CodeDiffViewer getDiffViewer() {
        return diffViewer;
    }

    public CodeFixDAO getFixDAO() {
        return fixDAO;
    }
}
