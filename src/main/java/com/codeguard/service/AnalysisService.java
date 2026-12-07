package com.codeguard.service;

import com.codeguard.ai.AIResponse;
import com.codeguard.ai.AIService;
import com.codeguard.analyzer.AnalysisCoordinator;
import com.codeguard.dao.IssueDAO;
import com.codeguard.dao.ScanDAO;
import com.codeguard.exception.AnalysisException;
import com.codeguard.exception.DatabaseException;
import com.codeguard.github.RepositoryScanner;
import com.codeguard.model.AnalysisReport;
import com.codeguard.model.AnalysisResult;
import com.codeguard.model.CodeIssue;
import com.codeguard.model.Repository;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service managing static analysis lifecycles, scan persistence, and AI intelligence routing.
 */
public class AnalysisService {

    private static final Logger LOGGER = Logger.getLogger(AnalysisService.class.getName());

    private final ScanDAO scanDAO;
    private final IssueDAO issueDAO;
    private final AnalysisCoordinator coordinator;
    private final AIService aiService;

    public AnalysisService() {
        this(new ScanDAO(), new IssueDAO(), new AnalysisCoordinator(), AIService.getInstance());
    }

    public AnalysisService(ScanDAO scanDAO, IssueDAO issueDAO, AnalysisCoordinator coordinator, AIService aiService) {
        this.scanDAO = scanDAO != null ? scanDAO : new ScanDAO();
        this.issueDAO = issueDAO != null ? issueDAO : new IssueDAO();
        this.coordinator = coordinator != null ? coordinator : new AnalysisCoordinator();
        this.aiService = aiService != null ? aiService : AIService.getInstance();
    }

    /**
     * Discovers all Java source files in the given directory tree, excluding ignored folders.
     */
    public List<Path> discoverJavaFiles(Path rootDir) {
        if (rootDir == null || !Files.isDirectory(rootDir)) {
            return Collections.emptyList();
        }

        List<Path> javaFiles = new ArrayList<>();
        try {
            Files.walkFileTree(rootDir, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    if (Files.isSymbolicLink(dir)) {
                        return FileVisitResult.SKIP_SUBTREE;
                    }
                    String dirName = dir.getFileName() != null ? dir.getFileName().toString() : "";
                    if (!dir.equals(rootDir) && RepositoryScanner.isIgnoredDirectory(dirName)) {
                        return FileVisitResult.SKIP_SUBTREE;
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (Files.isRegularFile(file) && file.getFileName().toString().endsWith(".java")) {
                        javaFiles.add(file);
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Error scanning directory tree: " + rootDir, e);
        }

        return javaFiles;
    }

    /**
     * Executes end-to-end static code analysis on the repository.
     */
    public AnalysisResult runAnalysis(Repository repository, AnalysisCoordinator.ProgressCallback callback)
            throws AnalysisException, DatabaseException {

        if (repository == null || repository.getLocalPath() == null || repository.getLocalPath().isBlank()) {
            throw new AnalysisException("Repository local path is missing or invalid.");
        }

        Path repoDir = Paths.get(repository.getLocalPath());
        if (!Files.isDirectory(repoDir)) {
            throw new AnalysisException("Repository path does not exist on disk: " + repoDir);
        }

        List<Path> javaFiles = discoverJavaFiles(repoDir);

        // 1. Initialize Scan record in DB
        AnalysisReport report = new AnalysisReport(repository.getRepositoryId());
        report.setTotalFiles(javaFiles.size());
        report.setScanStatus("RUNNING");
        report.setStartedAt(new Timestamp(System.currentTimeMillis()));

        try {
            report = scanDAO.save(report);
        } catch (DatabaseException e) {
            LOGGER.log(Level.WARNING, "Failed to create initial scan record, continuing in-memory: " + e.getMessage());
        }

        // 2. Run analysis coordinator
        AnalysisResult result = coordinator.analyzeFiles(repository.getRepositoryId(), javaFiles, callback);
        AnalysisReport finalReport = result.getReport();
        finalReport.setScanId(report.getScanId());

        // 3. Persist findings to database
        try {
            if (finalReport.getScanId() > 0) {
                scanDAO.update(finalReport);
                issueDAO.saveAll(result.getIssues(), finalReport.getScanId());
            }
        } catch (DatabaseException e) {
            LOGGER.log(Level.SEVERE, "Failed to persist analysis results to database: " + e.getMessage(), e);
        }

        return result;
    }

    public void cancelRunningAnalysis() {
        coordinator.cancel();
    }

    public List<AnalysisReport> getScanHistory(int repositoryId) throws DatabaseException {
        return scanDAO.findByRepositoryId(repositoryId);
    }

    public Optional<AnalysisReport> getScanById(int scanId) throws DatabaseException {
        return scanDAO.findById(scanId);
    }

    public List<CodeIssue> getScanIssues(int scanId) throws DatabaseException {
        return issueDAO.findByScanId(scanId);
    }

    public List<CodeIssue> getScanIssuesBySeverity(int scanId, String severity) throws DatabaseException {
        return issueDAO.findByScanIdAndSeverity(scanId, severity);
    }

    public AIResponse explainIssue(CodeIssue issue, String codeSnippet) {
        AIResponse response = aiService.explainBug(issue, codeSnippet);
        if (response.isSuccess() && issue != null && issue.getIssueId() > 0) {
            try {
                issueDAO.updateAiExplanation(issue.getIssueId(), response.getContent());
                issue.setAiExplanation(response.getContent());
            } catch (DatabaseException e) {
                LOGGER.log(Level.WARNING, "Failed to persist AI explanation for issue id=" + issue.getIssueId(), e);
            }
        }
        return response;
    }

    public AIResponse suggestFix(CodeIssue issue, String codeSnippet) {
        return aiService.suggestFix(issue, codeSnippet);
    }

    public AIService getAiService() {
        return aiService;
    }
}
