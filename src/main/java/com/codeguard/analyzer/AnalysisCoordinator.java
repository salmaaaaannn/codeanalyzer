package com.codeguard.analyzer;

import com.codeguard.model.AnalysisReport;
import com.codeguard.model.AnalysisResult;
import com.codeguard.model.CodeIssue;

import java.nio.file.Path;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * High-performance concurrent coordinator that analyzes sets of Java source files
 * using a thread pool (ExecutorService). Reports progress and aggregates findings.
 */
public class AnalysisCoordinator {

    private static final Logger LOGGER = Logger.getLogger(AnalysisCoordinator.class.getName());

    private final JavaParserAnalyzer analyzer;
    private final int threadPoolSize;
    private final AtomicBoolean isCancelled = new AtomicBoolean(false);

    @FunctionalInterface
    public interface ProgressCallback {
        void onProgress(int completedFiles, int totalFiles, String currentFileName);
    }

    public AnalysisCoordinator() {
        this.analyzer = new JavaParserAnalyzer();
        int cores = Runtime.getRuntime().availableProcessors();
        this.threadPoolSize = Math.max(2, Math.min(cores, 8));
    }

    public AnalysisCoordinator(JavaParserAnalyzer analyzer, int threadPoolSize) {
        this.analyzer = analyzer != null ? analyzer : new JavaParserAnalyzer();
        this.threadPoolSize = Math.max(1, threadPoolSize);
    }

    /**
     * Signals the running analysis to cancel gracefully.
     */
    public void cancel() {
        isCancelled.set(true);
    }

    public boolean isCancelled() {
        return isCancelled.get();
    }

    public void reset() {
        isCancelled.set(false);
    }

    /**
     * Concurrently analyzes a list of Java files and compiles an AnalysisResult.
     *
     * @param repositoryId database repository ID
     * @param javaFiles    list of file paths to analyze
     * @param callback     optional progress update listener
     * @return populated AnalysisResult
     */
    public AnalysisResult analyzeFiles(int repositoryId, List<Path> javaFiles, ProgressCallback callback) {
        if (isCancelled.get()) {
            AnalysisReport report = new AnalysisReport(repositoryId);
            report.setStartedAt(new Timestamp(System.currentTimeMillis()));
            report.setScanStatus("CANCELLED");
            report.setCompletedAt(new Timestamp(System.currentTimeMillis()));
            return new AnalysisResult(report);
        }

        AnalysisReport report = new AnalysisReport(repositoryId);
        report.setStartedAt(new Timestamp(System.currentTimeMillis()));
        report.setScanStatus("RUNNING");

        if (javaFiles == null || javaFiles.isEmpty()) {
            report.setTotalFiles(0);
            report.setAnalyzedFiles(0);
            report.setScanStatus("COMPLETED");
            report.setCompletedAt(new Timestamp(System.currentTimeMillis()));
            return new AnalysisResult(report);
        }

        int total = javaFiles.size();
        report.setTotalFiles(total);

        ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);
        List<CodeIssue> collectedIssues = Collections.synchronizedList(new ArrayList<>());
        List<String> notices = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger completedCounter = new AtomicInteger(0);

        List<Future<List<CodeIssue>>> futures = new ArrayList<>();

        for (Path file : javaFiles) {
            Callable<List<CodeIssue>> task = () -> {
                if (isCancelled.get()) {
                    return Collections.emptyList();
                }

                String fileName = file.getFileName() != null ? file.getFileName().toString() : file.toString();
                List<CodeIssue> fileIssues;
                try {
                    fileIssues = analyzer.analyzeFile(file);
                } catch (Exception ex) {
                    notices.add("Error analyzing " + fileName + ": " + ex.getMessage());
                    fileIssues = Collections.emptyList();
                }

                int currentDone = completedCounter.incrementAndGet();
                if (callback != null) {
                    try {
                        callback.onProgress(currentDone, total, fileName);
                    } catch (Exception ignored) {
                    }
                }
                return fileIssues;
            };

            futures.add(executor.submit(task));
        }

        // Await task completions
        executor.shutdown();
        try {
            for (Future<List<CodeIssue>> future : futures) {
                if (isCancelled.get()) {
                    break;
                }
                try {
                    List<CodeIssue> issues = future.get();
                    if (issues != null) {
                        collectedIssues.addAll(issues);
                    }
                } catch (ExecutionException e) {
                    LOGGER.log(Level.WARNING, "Worker execution failure during analysis", e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    isCancelled.set(true);
                    break;
                }
            }

            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        // Deduplicate findings
        Set<CodeIssue> uniqueIssues = new HashSet<>(collectedIssues);
        List<CodeIssue> finalIssues = new ArrayList<>(uniqueIssues);

        report.setAnalyzedFiles(completedCounter.get());
        report.aggregateCounts(finalIssues);
        report.setCompletedAt(new Timestamp(System.currentTimeMillis()));

        if (isCancelled.get()) {
            report.setScanStatus("CANCELLED");
        } else {
            report.setScanStatus("COMPLETED");
        }

        return new AnalysisResult(report, finalIssues, new ArrayList<>(notices));
    }
}
