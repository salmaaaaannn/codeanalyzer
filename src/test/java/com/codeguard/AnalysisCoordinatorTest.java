package com.codeguard;

import com.codeguard.analyzer.AnalysisCoordinator;
import com.codeguard.analyzer.JavaParserAnalyzer;
import com.codeguard.model.AnalysisResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalysisCoordinatorTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("AnalysisCoordinator analyzes files concurrently and triggers progress callback")
    void testConcurrentAnalysis() throws IOException {
        // Create 3 sample files
        Path f1 = tempDir.resolve("FileOne.java");
        Files.writeString(f1, """
            class FileOne {
                void m() {
                    int a = 10 / 0;
                }
            }
        """);

        Path f2 = tempDir.resolve("FileTwo.java");
        Files.writeString(f2, """
            class FileTwo {
                void m() {
                    int[] arr = new int[5];
                    int x = arr[-1];
                }
            }
        """);

        Path f3 = tempDir.resolve("FileThree.java");
        Files.writeString(f3, """
            class FileThree {
                void clean() {
                    int ok = 42;
                }
            }
        """);

        AnalysisCoordinator coordinator = new AnalysisCoordinator(new JavaParserAnalyzer(), 2);
        AtomicInteger progressCalls = new AtomicInteger(0);

        AnalysisResult result = coordinator.analyzeFiles(1, List.of(f1, f2, f3), (done, total, file) -> {
            progressCalls.incrementAndGet();
        });

        assertNotNull(result);
        assertEquals(3, result.getReport().getTotalFiles());
        assertEquals(3, result.getReport().getAnalyzedFiles());
        assertEquals("COMPLETED", result.getReport().getScanStatus());
        assertEquals(3, progressCalls.get());
        assertTrue(result.getIssues().size() >= 2);
    }

    @Test
    @DisplayName("AnalysisCoordinator handles empty file list cleanly")
    void testEmptyFileList() {
        AnalysisCoordinator coordinator = new AnalysisCoordinator();
        AnalysisResult result = coordinator.analyzeFiles(1, List.of(), null);

        assertNotNull(result);
        assertEquals(0, result.getReport().getTotalFiles());
        assertEquals(0, result.getIssues().size());
        assertEquals("COMPLETED", result.getReport().getScanStatus());
    }

    @Test
    @DisplayName("AnalysisCoordinator respects cancellation signal")
    void testCancellation() {
        AnalysisCoordinator coordinator = new AnalysisCoordinator();
        coordinator.cancel();
        assertTrue(coordinator.isCancelled());

        AnalysisResult result = coordinator.analyzeFiles(1, List.of(Path.of("Dummy.java")), null);
        assertEquals("CANCELLED", result.getReport().getScanStatus());
    }
}
