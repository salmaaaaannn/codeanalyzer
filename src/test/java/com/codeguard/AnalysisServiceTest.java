package com.codeguard;

import com.codeguard.ai.AIProvider;
import com.codeguard.ai.AIResponse;
import com.codeguard.ai.AIService;
import com.codeguard.analyzer.AnalysisCoordinator;
import com.codeguard.dao.IssueDAO;
import com.codeguard.dao.ScanDAO;
import com.codeguard.exception.AnalysisException;
import com.codeguard.model.AnalysisReport;
import com.codeguard.model.AnalysisResult;
import com.codeguard.model.CodeIssue;
import com.codeguard.model.Repository;
import com.codeguard.service.AnalysisService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AnalysisServiceTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("discoverJavaFiles finds .java files and skips ignored folders")
    void testDiscoverJavaFiles() throws IOException {
        // Create standard files
        Path src = Files.createDirectories(tempDir.resolve("src/main/java"));
        Path f1 = Files.writeString(src.resolve("App.java"), "class App {}");
        Path f2 = Files.writeString(src.resolve("Helper.java"), "class Helper {}");

        // Create ignored folder
        Path target = Files.createDirectories(tempDir.resolve("target"));
        Files.writeString(target.resolve("Ignored.java"), "class Ignored {}");

        // Create git folder
        Path gitDir = Files.createDirectories(tempDir.resolve(".git"));
        Files.writeString(gitDir.resolve("Commit.java"), "class Commit {}");

        AnalysisService service = new AnalysisService();
        List<Path> discovered = service.discoverJavaFiles(tempDir);

        assertEquals(2, discovered.size());
        assertTrue(discovered.contains(f1));
        assertTrue(discovered.contains(f2));
    }

    @Test
    @DisplayName("runAnalysis validates repository local path existence")
    void testRunAnalysisValidation() {
        AnalysisService service = new AnalysisService();
        Repository repo = new Repository();
        repo.setLocalPath("/non/existent/path/12345");

        assertThrows(AnalysisException.class, () -> service.runAnalysis(repo, null));
    }

    @Test
    @DisplayName("runAnalysis completes scan and persists report and issues")
    void testRunAnalysisExecution() throws Exception {
        Path src = Files.createDirectories(tempDir.resolve("src"));
        Files.writeString(src.resolve("Main.java"), """
            class Main {
                void test() {
                    int a = 10 / 0;
                }
            }
        """);

        ScanDAO mockScanDAO = Mockito.mock(ScanDAO.class);
        IssueDAO mockIssueDAO = Mockito.mock(IssueDAO.class);
        AIService mockAIService = Mockito.mock(AIService.class);

        when(mockScanDAO.save(any())).thenAnswer(invocation -> {
            AnalysisReport r = invocation.getArgument(0);
            r.setScanId(42);
            return r;
        });

        AnalysisService service = new AnalysisService(mockScanDAO, mockIssueDAO, new AnalysisCoordinator(), mockAIService);

        Repository repo = new Repository(1, "TestRepo", "owner", "https://github.com/owner/repo", tempDir.toString());
        repo.setRepositoryId(10);

        AnalysisResult result = service.runAnalysis(repo, null);

        assertNotNull(result);
        assertEquals(42, result.getReport().getScanId());
        assertEquals(1, result.getReport().getTotalFiles());
        assertTrue(result.getIssues().size() >= 1);

        verify(mockScanDAO).save(any());
        verify(mockScanDAO).update(any());
        verify(mockIssueDAO).saveAll(any(), anyInt());
    }

    @Test
    @DisplayName("explainIssue and suggestFix delegate to AIService")
    void testAIQueries() throws Exception {
        ScanDAO mockScanDAO = Mockito.mock(ScanDAO.class);
        IssueDAO mockIssueDAO = Mockito.mock(IssueDAO.class);
        AIService mockAIService = Mockito.mock(AIService.class);

        when(mockAIService.explainBug(any(), any())).thenReturn(AIResponse.success("Explained", "MOCK", "v1"));
        when(mockAIService.suggestFix(any(), any())).thenReturn(AIResponse.success("Fix Code", "MOCK", "v1"));

        AnalysisService service = new AnalysisService(mockScanDAO, mockIssueDAO, new AnalysisCoordinator(), mockAIService);

        CodeIssue issue = new CodeIssue("R1", "BUG", "CRITICAL", "Title", "Desc", "A.java", 1, "Rec");
        issue.setIssueId(99);

        AIResponse explainRes = service.explainIssue(issue, "snippet");
        assertTrue(explainRes.isSuccess());
        assertEquals("Explained", explainRes.getContent());
        assertEquals("Explained", issue.getAiExplanation());
        verify(mockIssueDAO).updateAiExplanation(99, "Explained");

        AIResponse fixRes = service.suggestFix(issue, "snippet");
        assertTrue(fixRes.isSuccess());
        assertEquals("Fix Code", fixRes.getContent());
    }
}
