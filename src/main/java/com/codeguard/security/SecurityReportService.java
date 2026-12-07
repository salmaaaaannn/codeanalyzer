package com.codeguard.security;

import com.codeguard.dao.DependencyDAO;
import com.codeguard.dao.SecurityIssueDAO;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.DependencyVulnerability;
import com.codeguard.model.Repository;
import com.codeguard.model.SecurityIssue;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service managing security audits, vulnerability tracking, and database persistence.
 */
public class SecurityReportService {

    private static final Logger LOGGER = Logger.getLogger(SecurityReportService.class.getName());

    private final SecurityAnalyzer analyzer;
    private final SecurityIssueDAO securityDAO;
    private final DependencyDAO dependencyDAO;

    public SecurityReportService() {
        this(new SecurityAnalyzer(), new SecurityIssueDAO(), new DependencyDAO());
    }

    public SecurityReportService(SecurityAnalyzer analyzer, SecurityIssueDAO securityDAO, DependencyDAO dependencyDAO) {
        this.analyzer = analyzer != null ? analyzer : new SecurityAnalyzer();
        this.securityDAO = securityDAO != null ? securityDAO : new SecurityIssueDAO();
        this.dependencyDAO = dependencyDAO != null ? dependencyDAO : new DependencyDAO();
    }

    public SecurityAnalyzer.SecurityAnalysisResult runSecurityAudit(Repository repo, BiConsumer<Integer, Integer> progressCallback) {
        if (repo == null || repo.getLocalPath() == null) {
            return new SecurityAnalyzer.SecurityAnalysisResult(List.of(), List.of());
        }

        Path repoPath = Paths.get(repo.getLocalPath());
        SecurityAnalyzer.SecurityAnalysisResult result = analyzer.analyzeRepository(repoPath, repo.getRepositoryId(), progressCallback);

        // Persist findings in database
        try {
            if (!result.getSecurityIssues().isEmpty()) {
                securityDAO.saveAll(result.getSecurityIssues(), repo.getRepositoryId());
            }
            if (!result.getDependencyVulnerabilities().isEmpty()) {
                dependencyDAO.saveAll(result.getDependencyVulnerabilities(), repo.getRepositoryId());
            }
        } catch (DatabaseException e) {
            LOGGER.log(Level.WARNING, "Failed to persist security audit results to database: " + e.getMessage());
        }

        return result;
    }

    public List<SecurityIssue> getSecurityIssues(int repositoryId) throws DatabaseException {
        return securityDAO.findByRepositoryId(repositoryId);
    }

    public List<DependencyVulnerability> getDependencyVulnerabilities(int repositoryId) throws DatabaseException {
        return dependencyDAO.findByRepositoryId(repositoryId);
    }
}
