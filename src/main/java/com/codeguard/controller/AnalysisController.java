package com.codeguard.controller;

import com.codeguard.ai.AIResponse;
import com.codeguard.model.AnalysisReport;
import com.codeguard.model.AnalysisResult;
import com.codeguard.model.CodeIssue;
import com.codeguard.model.Repository;
import com.codeguard.service.AnalysisService;

import javax.swing.SwingWorker;
import java.util.List;
import java.util.function.Consumer;

/**
 * Controller bridging the Swing UI with the static analysis and AI services.
 * Executes background tasks via SwingWorker to keep the GUI responsive.
 */
public class AnalysisController {

    private final AnalysisService analysisService;
    private SwingWorker<AnalysisResult, ProgressPayload> currentScanWorker;

    public interface AnalysisViewCallback {
        void onProgress(int completedFiles, int totalFiles, String currentFileName);
        void onAnalysisComplete(AnalysisResult result);
        void onAnalysisError(String errorMessage);
    }

    private static class ProgressPayload {
        final int completed;
        final int total;
        final String file;

        ProgressPayload(int completed, int total, String file) {
            this.completed = completed;
            this.total = total;
            this.file = file;
        }
    }

    public AnalysisController() {
        this(new AnalysisService());
    }

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService != null ? analysisService : new AnalysisService();
    }

    /**
     * Initiates non-blocking background analysis of the repository.
     */
    public void startAnalysis(Repository repository, AnalysisViewCallback callback) {
        if (currentScanWorker != null && !currentScanWorker.isDone()) {
            callback.onAnalysisError("An analysis scan is already in progress.");
            return;
        }

        currentScanWorker = new SwingWorker<>() {
            @Override
            protected AnalysisResult doInBackground() throws Exception {
                return analysisService.runAnalysis(repository, (completed, total, currentFile) -> {
                    publish(new ProgressPayload(completed, total, currentFile));
                });
            }

            @Override
            protected void process(List<ProgressPayload> chunks) {
                if (chunks.isEmpty() || callback == null) return;
                ProgressPayload latest = chunks.get(chunks.size() - 1);
                callback.onProgress(latest.completed, latest.total, latest.file);
            }

            @Override
            protected void done() {
                try {
                    if (isCancelled()) {
                        callback.onAnalysisError("Analysis was cancelled by the user.");
                    } else {
                        AnalysisResult result = get();
                        callback.onAnalysisComplete(result);
                    }
                } catch (Exception e) {
                    callback.onAnalysisError("Analysis failed: " + e.getMessage());
                }
            }
        };

        currentScanWorker.execute();
    }

    public void cancelAnalysis() {
        analysisService.cancelRunningAnalysis();
        if (currentScanWorker != null && !currentScanWorker.isDone()) {
            currentScanWorker.cancel(true);
        }
    }

    /**
     * Asynchronously requests AI explanation for an issue.
     */
    public void explainIssueAsync(CodeIssue issue, String codeSnippet, Consumer<AIResponse> callback) {
        SwingWorker<AIResponse, Void> worker = new SwingWorker<>() {
            @Override
            protected AIResponse doInBackground() {
                return analysisService.explainIssue(issue, codeSnippet);
            }

            @Override
            protected void done() {
                try {
                    AIResponse response = get();
                    callback.accept(response);
                } catch (Exception e) {
                    callback.accept(AIResponse.failure("Failed to obtain AI explanation: " + e.getMessage(), "ERROR"));
                }
            }
        };
        worker.execute();
    }

    /**
     * Asynchronously requests AI code fix for an issue.
     */
    public void suggestFixAsync(CodeIssue issue, String codeSnippet, Consumer<AIResponse> callback) {
        SwingWorker<AIResponse, Void> worker = new SwingWorker<>() {
            @Override
            protected AIResponse doInBackground() {
                return analysisService.suggestFix(issue, codeSnippet);
            }

            @Override
            protected void done() {
                try {
                    AIResponse response = get();
                    callback.accept(response);
                } catch (Exception e) {
                    callback.accept(AIResponse.failure("Failed to obtain AI fix: " + e.getMessage(), "ERROR"));
                }
            }
        };
        worker.execute();
    }

    public AnalysisService getAnalysisService() {
        return analysisService;
    }
}
