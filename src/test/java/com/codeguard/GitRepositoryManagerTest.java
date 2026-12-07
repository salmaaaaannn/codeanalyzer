package com.codeguard;

import com.codeguard.github.BranchManager;
import com.codeguard.github.RepositoryMetadataExtractor;
import com.codeguard.model.Repository;
import org.eclipse.jgit.api.Git;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GitRepositoryManagerTest {

    @Test
    @DisplayName("14. Local JGit integration: repository initialization, branch management, and metadata extraction")
    void testLocalGitOperationsAndMetadata(@TempDir Path tempRepoDir) throws Exception {
        File repoFolder = tempRepoDir.toFile();

        // 1. Initialize a local Git repository
        try (Git git = Git.init().setDirectory(repoFolder).call()) {
            assertNotNull(git);

            // 2. Create sample Maven build file and Java source/test files
            Path pom = tempRepoDir.resolve("pom.xml");
            Files.writeString(pom, "<project></project>");

            Path srcDir = tempRepoDir.resolve("src/main/java/com/example");
            Files.createDirectories(srcDir);
            Files.writeString(srcDir.resolve("App.java"), "public class App {}");

            Path testDir = tempRepoDir.resolve("src/test/java/com/example");
            Files.createDirectories(testDir);
            Files.writeString(testDir.resolve("AppTest.java"), "public class AppTest {}");

            // 3. Commit files
            git.add().addFilepattern(".").call();
            git.commit().setMessage("Initial commit").call();

            // 4. Test BranchManager
            BranchManager branchManager = new BranchManager();
            String currentBranch = branchManager.getCurrentBranch(repoFolder);
            assertNotNull(currentBranch);
            assertFalse(currentBranch.isEmpty());

            String commitHash = branchManager.getCurrentCommitHash(repoFolder);
            assertNotNull(commitHash);
            assertEquals(40, commitHash.length(), "Commit hash should be 40-character SHA-1 hex");

            // Create and checkout a new local branch
            git.branchCreate().setName("develop").call();
            List<String> branches = branchManager.listBranches(repoFolder);
            assertTrue(branches.contains("develop"), "Branch list should contain develop");

            String newCommit = branchManager.checkoutBranch(repoFolder, "develop");
            assertEquals(commitHash, newCommit, "Commit hash should match after branch switch");
            assertEquals("develop", branchManager.getCurrentBranch(repoFolder));

            // 5. Test RepositoryMetadataExtractor
            RepositoryMetadataExtractor extractor = new RepositoryMetadataExtractor();
            Repository repoModel = new Repository(1, "test-repo", "owner", "https://github.com/owner/test-repo.git", repoFolder.getAbsolutePath());
            extractor.extractMetadata(repoModel);

            assertEquals("MAVEN", repoModel.getBuildSystem());
            assertEquals(1, repoModel.getJavaFiles(), "Should find 1 Java source file");
            assertEquals(1, repoModel.getTestFiles(), "Should find 1 Java test file");
            assertEquals(3, repoModel.getTotalFiles(), "Total files should be 3 (pom.xml, App.java, AppTest.java)");
            assertTrue(repoModel.getSizeBytes() > 0, "Disk size should be greater than 0");
        }
    }
}
