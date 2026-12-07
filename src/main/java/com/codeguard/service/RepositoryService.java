package com.codeguard.service;

import com.codeguard.dao.RepositoryDAO;
import com.codeguard.exception.DatabaseException;
import com.codeguard.exception.GitCloneException;
import com.codeguard.github.BranchManager;
import com.codeguard.github.GitHubURLValidator;
import com.codeguard.github.GitRepositoryManager;
import com.codeguard.github.RepositoryMetadataExtractor;
import com.codeguard.model.Repository;
import org.eclipse.jgit.lib.ProgressMonitor;

import java.io.File;
import java.util.List;
import java.util.Optional;

/**
 * Service Layer coordinating GitHub repository ingestion, branch switching,
 * filesystem metadata extraction, and database persistence.
 */
public class RepositoryService {

    private final GitRepositoryManager gitManager;
    private final RepositoryDAO repositoryDAO;
    private final BranchManager branchManager;
    private final RepositoryMetadataExtractor metadataExtractor;

    public RepositoryService() {
        this(new GitRepositoryManager(), new RepositoryDAO(), new BranchManager(), new RepositoryMetadataExtractor());
    }

    public RepositoryService(GitRepositoryManager gitManager, RepositoryDAO repositoryDAO,
                             BranchManager branchManager, RepositoryMetadataExtractor metadataExtractor) {
        this.gitManager = gitManager;
        this.repositoryDAO = repositoryDAO;
        this.branchManager = branchManager;
        this.metadataExtractor = metadataExtractor;
    }

    /**
     * Validates URL, clones the repository, extracts metadata, and persists repository record to MySQL.
     *
     * @param repoUrl GitHub URL
     * @param userId  authenticated user ID
     * @param monitor optional progress monitor
     * @return persisted Repository entity populated with metadata
     * @throws IllegalArgumentException if URL is invalid
     * @throws GitCloneException        if clone operation fails
     * @throws DatabaseException       if database persistence fails
     */
    public Repository addAndCloneRepository(String repoUrl, int userId, ProgressMonitor monitor) {
        GitHubURLValidator.validate(repoUrl);
        String normalizedUrl = GitHubURLValidator.normalizeUrl(repoUrl);

        // Check if repository was already added by this user
        Optional<Repository> existing = repositoryDAO.findByUserIdAndUrl(userId, normalizedUrl);
        if (existing.isPresent()) {
            throw new IllegalArgumentException("You have already added this repository to your account.");
        }

        // Clone repository into isolated workspace
        Repository clonedRepo = gitManager.cloneRepository(normalizedUrl, userId, monitor);

        // Persist to database
        return repositoryDAO.save(clonedRepo);
    }

    /**
     * Retrieves all repositories owned by a user, enriching each with latest directory stats.
     */
    public List<Repository> getUserRepositories(int userId) {
        List<Repository> repos = repositoryDAO.findByUserId(userId);
        for (Repository repo : repos) {
            if (repo.getLocalPath() != null && new File(repo.getLocalPath()).exists()) {
                metadataExtractor.extractMetadata(repo);
            }
        }
        return repos;
    }

    /**
     * Retrieves a single repository by ID with enriched file metadata.
     */
    public Optional<Repository> getRepositoryById(int repositoryId) {
        Optional<Repository> repoOpt = repositoryDAO.findById(repositoryId);
        repoOpt.ifPresent(repo -> {
            if (repo.getLocalPath() != null && new File(repo.getLocalPath()).exists()) {
                metadataExtractor.extractMetadata(repo);
            }
        });
        return repoOpt;
    }

    /**
     * Lists all available branches for a repository.
     */
    public List<String> getAvailableBranches(Repository repository) {
        if (repository == null || repository.getLocalPath() == null) {
            return List.of();
        }
        return branchManager.listBranches(new File(repository.getLocalPath()));
    }

    /**
     * Switches the repository's active branch, updates commit hash and metadata, and updates MySQL.
     */
    public Repository switchBranch(Repository repository, String newBranch) {
        if (repository == null || repository.getLocalPath() == null) {
            throw new IllegalArgumentException("Repository cannot be null.");
        }

        File repoDir = new File(repository.getLocalPath());
        String newCommitHash = branchManager.checkoutBranch(repoDir, newBranch);

        repository.setBranchName(newBranch);
        repository.setCommitHash(newCommitHash);

        // Re-extract file stats in case branch changed files
        metadataExtractor.extractMetadata(repository);

        repositoryDAO.update(repository);
        return repository;
    }

    /**
     * Deletes a repository record from the database.
     */
    public boolean deleteRepository(int repositoryId) {
        return repositoryDAO.deleteById(repositoryId);
    }

    public GitRepositoryManager getGitManager() {
        return gitManager;
    }

    public RepositoryDAO getRepositoryDAO() {
        return repositoryDAO;
    }
}
