package com.codeguard;

import com.codeguard.dao.RepositoryDAO;
import com.codeguard.github.BranchManager;
import com.codeguard.github.GitRepositoryManager;
import com.codeguard.github.RepositoryMetadataExtractor;
import com.codeguard.model.Repository;
import com.codeguard.service.RepositoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RepositoryServiceTest {

    @Mock
    private GitRepositoryManager gitManager;

    @Mock
    private RepositoryDAO repositoryDAO;

    @Mock
    private BranchManager branchManager;

    @Mock
    private RepositoryMetadataExtractor metadataExtractor;

    private RepositoryService repositoryService;

    @BeforeEach
    void setUp() {
        repositoryService = new RepositoryService(gitManager, repositoryDAO, branchManager, metadataExtractor);
    }

    @Test
    @DisplayName("10. Duplicate repository handling rejects already registered repository")
    void testDuplicateRepositoryRejected() {
        String url = "https://github.com/google/guava";
        int userId = 1;

        Repository existing = new Repository(userId, "guava", "google", "https://github.com/google/guava.git", "/tmp/guava");
        when(repositoryDAO.findByUserIdAndUrl(userId, "https://github.com/google/guava.git"))
                .thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                repositoryService.addAndCloneRepository(url, userId, null));

        assertTrue(ex.getMessage().contains("already added"));
        verify(gitManager, never()).cloneRepository(anyString(), anyInt(), any());
        verify(repositoryDAO, never()).save(any());
    }

    @Test
    @DisplayName("11. Successful clone and save pipeline")
    void testAddAndCloneRepositorySuccess() {
        String url = "https://github.com/spring-projects/spring-boot";
        int userId = 1;
        String normalizedUrl = "https://github.com/spring-projects/spring-boot.git";

        when(repositoryDAO.findByUserIdAndUrl(userId, normalizedUrl)).thenReturn(Optional.empty());

        Repository cloned = new Repository(userId, "spring-boot", "spring-projects", normalizedUrl, "/tmp/spring-boot");
        cloned.setBranchName("main");
        cloned.setCommitHash("abcdef1234567890");
        cloned.setBuildSystem("GRADLE");

        when(gitManager.cloneRepository(eq(normalizedUrl), eq(userId), any())).thenReturn(cloned);
        when(repositoryDAO.save(cloned)).thenAnswer(invocation -> {
            Repository r = invocation.getArgument(0);
            r.setRepositoryId(42);
            return r;
        });

        Repository result = repositoryService.addAndCloneRepository(url, userId, null);

        assertNotNull(result);
        assertEquals(42, result.getRepositoryId());
        assertEquals("spring-boot", result.getRepositoryName());
        verify(gitManager).cloneRepository(eq(normalizedUrl), eq(userId), any());
        verify(repositoryDAO).save(cloned);
    }

    @Test
    @DisplayName("12. Branch switching updates branch, commit hash, and database record")
    void testSwitchBranchSuccess() {
        Repository repo = new Repository(10, 1, "my-app", "user", "https://github.com/user/my-app.git",
                "/tmp/my-app", "main", "old_commit_hash", "MAVEN", null, null);

        when(branchManager.checkoutBranch(any(File.class), eq("feature-auth")))
                .thenReturn("new_commit_hash_123");
        when(metadataExtractor.extractMetadata(repo)).thenReturn(repo);
        when(repositoryDAO.update(repo)).thenReturn(true);

        Repository updated = repositoryService.switchBranch(repo, "feature-auth");

        assertEquals("feature-auth", updated.getBranchName());
        assertEquals("new_commit_hash_123", updated.getCommitHash());
        verify(branchManager).checkoutBranch(any(File.class), eq("feature-auth"));
        verify(repositoryDAO).update(repo);
    }

    @Test
    @DisplayName("13. Deleting repository calls RepositoryDAO.deleteById")
    void testDeleteRepository() {
        when(repositoryDAO.deleteById(5)).thenReturn(true);

        boolean deleted = repositoryService.deleteRepository(5);

        assertTrue(deleted);
        verify(repositoryDAO).deleteById(5);
    }
}
