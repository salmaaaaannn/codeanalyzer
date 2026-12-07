package com.codeguard.github;

import com.codeguard.exception.GitCloneException;
import com.codeguard.model.Repository;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.lib.NullProgressMonitor;
import org.eclipse.jgit.lib.ProgressMonitor;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages cloning and local caching of public GitHub repositories using JGit.
 * Enforces workspace containment and prevents filesystem path traversal.
 */
public class GitRepositoryManager {

    private static final Logger LOGGER = Logger.getLogger(GitRepositoryManager.class.getName());

    private final Path workspaceRoot;
    private final BranchManager branchManager;
    private final RepositoryMetadataExtractor metadataExtractor;

    public GitRepositoryManager() {
        this(Path.of("workspace", "repositories"));
    }

    public GitRepositoryManager(Path workspaceRoot) {
        this.workspaceRoot = workspaceRoot.toAbsolutePath().normalize();
        this.branchManager = new BranchManager();
        this.metadataExtractor = new RepositoryMetadataExtractor();
        ensureWorkspaceExists();
    }

    private void ensureWorkspaceExists() {
        try {
            if (!Files.exists(workspaceRoot)) {
                Files.createDirectories(workspaceRoot);
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to create workspace directory: " + workspaceRoot, e);
        }
    }

    /**
     * Clones a public GitHub repository into the controlled workspace.
     * If the repository was already cloned, it inspects and reuses the existing clone safely.
     *
     * @param repoUrl GitHub repository URL
     * @param userId  authenticated user's ID
     * @param monitor optional JGit progress monitor (e.g. for GUI progress reporting)
     * @return fully populated Repository entity
     * @throws GitCloneException if cloning or validation fails
     */
    public Repository cloneRepository(String repoUrl, int userId, ProgressMonitor monitor) throws GitCloneException {
        GitHubURLValidator.validate(repoUrl);

        String owner = GitHubURLValidator.extractOwner(repoUrl);
        String repoName = GitHubURLValidator.extractRepositoryName(repoUrl);
        String normalizedUrl = GitHubURLValidator.normalizeUrl(repoUrl);

        // Target directory format: owner_repository
        String dirName = (owner + "_" + repoName).replaceAll("[^a-zA-Z0-9_.-]", "_");
        Path targetDir = workspaceRoot.resolve(dirName).normalize();

        // Security check: Path Traversal Prevention
        if (!RepositoryScanner.isPathSafe(targetDir, workspaceRoot)) {
            throw new GitCloneException("Access Denied: Destination path breaches workspace sandbox.");
        }

        File destination = targetDir.toFile();
        ProgressMonitor safeMonitor = (monitor != null) ? monitor : NullProgressMonitor.INSTANCE;

        if (destination.exists() && new File(destination, ".git").exists()) {
            LOGGER.info("Repository directory already exists: " + destination.getAbsolutePath() + ". Reusing existing clone.");
        } else {
            try {
                LOGGER.info("Cloning repository: " + normalizedUrl + " into " + destination.getAbsolutePath());
                try (Git git = Git.cloneRepository()
                        .setURI(normalizedUrl)
                        .setDirectory(destination)
                        .setProgressMonitor(safeMonitor)
                        .setCloneAllBranches(true)
                        .call()) {
                    LOGGER.info("Successfully cloned " + normalizedUrl);
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Failed to clone repository from " + normalizedUrl, e);
                throw new GitCloneException("Failed to clone repository: " + e.getMessage(), e);
            }
        }

        // Extract Git revision information
        String currentBranch = branchManager.getCurrentBranch(destination);
        String currentCommit = branchManager.getCurrentCommitHash(destination);

        Repository repository = new Repository(userId, repoName, owner, normalizedUrl, destination.getAbsolutePath());
        repository.setBranchName(currentBranch);
        repository.setCommitHash(currentCommit);

        // Inspect file and build metadata
        return metadataExtractor.extractMetadata(repository);
    }

    public Path getWorkspaceRoot() {
        return workspaceRoot;
    }

    public BranchManager getBranchManager() {
        return branchManager;
    }

    public RepositoryMetadataExtractor getMetadataExtractor() {
        return metadataExtractor;
    }
}
