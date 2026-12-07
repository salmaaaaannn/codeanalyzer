package com.codeguard.github;

import com.codeguard.exception.GitCloneException;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.ListBranchCommand;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.Ref;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevWalk;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages Git branch operations including listing available branches,
 * switching/checking out revisions, and querying current commit hashes.
 */
public class BranchManager {

    private static final Logger LOGGER = Logger.getLogger(BranchManager.class.getName());

    /**
     * Lists all available local and remote branches for a repository.
     *
     * @param repoDir local repository root directory
     * @return List of clean branch names (e.g. ["main", "dev", "feature-x"])
     */
    public List<String> listBranches(File repoDir) {
        if (repoDir == null || !repoDir.exists()) {
            return Collections.emptyList();
        }

        try (Git git = Git.open(repoDir)) {
            List<Ref> branchRefs = git.branchList()
                    .setListMode(ListBranchCommand.ListMode.ALL)
                    .call();

            Set<String> cleanNames = new LinkedHashSet<>();
            for (Ref ref : branchRefs) {
                String name = ref.getName();
                if (name.startsWith("refs/heads/")) {
                    cleanNames.add(name.substring("refs/heads/".length()));
                } else if (name.startsWith("refs/remotes/origin/")) {
                    String remoteName = name.substring("refs/remotes/origin/".length());
                    if (!remoteName.equals("HEAD")) {
                        cleanNames.add(remoteName);
                    }
                }
            }
            return new ArrayList<>(cleanNames);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to list branches for repository at: " + repoDir, e);
            return Collections.emptyList();
        }
    }

    /**
     * Retrieves the current branch name of the repository.
     *
     * @param repoDir local repository root directory
     * @return current branch name (e.g. "main" or "master")
     */
    public String getCurrentBranch(File repoDir) {
        if (repoDir == null || !repoDir.exists()) {
            return "unknown";
        }
        try (Git git = Git.open(repoDir)) {
            Repository repo = git.getRepository();
            String branch = repo.getBranch();
            return (branch != null && !branch.isBlank()) ? branch : "main";
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to get current branch", e);
            return "unknown";
        }
    }

    /**
     * Retrieves the latest commit hash (SHA-1) of the current HEAD.
     *
     * @param repoDir local repository root directory
     * @return 40-character commit hash string or empty string on failure
     */
    public String getCurrentCommitHash(File repoDir) {
        if (repoDir == null || !repoDir.exists()) {
            return "";
        }
        try (Git git = Git.open(repoDir)) {
            Repository repo = git.getRepository();
            ObjectId head = repo.resolve("HEAD");
            if (head != null) {
                return head.getName();
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to resolve current commit hash", e);
        }
        return "";
    }

    /**
     * Checks out a specific branch in the repository.
     *
     * @param repoDir    local repository root directory
     * @param branchName branch to switch to
     * @return updated commit hash of the checked-out branch
     * @throws GitCloneException if checkout fails
     */
    public String checkoutBranch(File repoDir, String branchName) throws GitCloneException {
        if (repoDir == null || !repoDir.exists()) {
            throw new GitCloneException("Repository directory does not exist.");
        }
        if (branchName == null || branchName.isBlank()) {
            throw new GitCloneException("Branch name cannot be empty.");
        }

        try (Git git = Git.open(repoDir)) {
            // Check if local branch already exists
            List<Ref> localBranches = git.branchList().call();
            boolean localExists = localBranches.stream()
                    .anyMatch(ref -> ref.getName().equals("refs/heads/" + branchName));

            if (localExists) {
                git.checkout().setName(branchName).call();
            } else {
                // Create local tracking branch from remote
                git.checkout()
                        .setCreateBranch(true)
                        .setName(branchName)
                        .setStartPoint("origin/" + branchName)
                        .call();
            }

            return getCurrentCommitHash(repoDir);
        } catch (Exception e) {
            throw new GitCloneException("Failed to checkout branch '" + branchName + "': " + e.getMessage(), e);
        }
    }
}
