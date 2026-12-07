package com.codeguard.controller;

import com.codeguard.model.Repository;
import com.codeguard.model.User;
import com.codeguard.service.RepositoryService;
import com.codeguard.ui.DashboardFrame;
import com.codeguard.ui.RepositoryDetailsFrame;
import com.codeguard.ui.RepositoryFrame;
import org.eclipse.jgit.lib.ProgressMonitor;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.util.List;

/**
 * Controller mediating interaction between Repository UI screens and RepositoryService.
 * Executes Git network operations and database calls on background worker threads via SwingWorker.
 */
public class RepositoryController {

    private final User currentUser;
    private final RepositoryService repositoryService;
    private final AuthController authController;
    private RepositoryFrame repositoryFrame;

    public RepositoryController(User currentUser, AuthController authController) {
        this(currentUser, new RepositoryService(), authController);
    }

    public RepositoryController(User currentUser, RepositoryService repositoryService, AuthController authController) {
        this.currentUser = currentUser;
        this.repositoryService = repositoryService;
        this.authController = authController;
    }

    /**
     * Opens the Repository Management screen.
     */
    public void openRepositoryList() {
        SwingUtilities.invokeLater(() -> {
            repositoryFrame = new RepositoryFrame(currentUser, this);
            repositoryFrame.setVisible(true);
        });
    }

    /**
     * Opens the detailed inspection view for a specific repository.
     */
    public void openRepositoryDetails(Repository repository) {
        SwingUtilities.invokeLater(() -> {
            RepositoryDetailsFrame detailsFrame = new RepositoryDetailsFrame(repository, this);
            detailsFrame.setVisible(true);
        });
    }

    /**
     * Returns the user back to the main Dashboard.
     */
    public void openDashboard() {
        if (authController != null) {
            authController.openDashboard(currentUser);
        }
    }

    /**
     * Fetches repositories for the current user asynchronously.
     */
    public void loadUserRepositories(int userId, RepositoryFrame view) {
        SwingWorker<List<Repository>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Repository> doInBackground() {
                return repositoryService.getUserRepositories(userId);
            }

            @Override
            protected void done() {
                try {
                    List<Repository> repos = get();
                    view.displayRepositories(repos);
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    view.setStatusError("Failed to load repositories: " + cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    /**
     * Clones a repository asynchronously, updating the progress bar.
     */
    public void processClone(String repoUrl, int userId, RepositoryFrame view) {
        view.setCloningState(true, "Connecting to GitHub and cloning repository...");

        SwingWorker<Repository, String> worker = new SwingWorker<>() {
            @Override
            protected Repository doInBackground() {
                ProgressMonitor monitor = new ProgressMonitor() {
                    @Override
                    public void start(int totalTasks) {
                        publish("Starting clone process...");
                    }

                    @Override
                    public void beginTask(String title, int totalWork) {
                        publish(title + (totalWork > 0 ? " (" + totalWork + " items)" : ""));
                    }

                    @Override
                    public void update(int completed) {
                    }

                    @Override
                    public void endTask() {
                    }

                    @Override
                    public boolean isCancelled() {
                        return isCancelled();
                    }

                    @Override
                    public void showDuration(boolean enabled) {
                    }
                };

                return repositoryService.addAndCloneRepository(repoUrl, userId, monitor);
            }

            @Override
            protected void process(List<String> chunks) {
                if (!chunks.isEmpty()) {
                    view.setCloningState(true, chunks.get(chunks.size() - 1));
                }
            }

            @Override
            protected void done() {
                view.setCloningState(false, null);
                try {
                    Repository cloned = get();
                    view.setStatusSuccess("Cloned and registered: " + cloned.getRepositoryName() + " (" + cloned.getBuildSystem() + ")");
                    view.loadRepositories();
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    view.setStatusError(cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    /**
     * Switches the checked-out branch of a repository.
     */
    public void switchBranch(Repository repo, String newBranch, RepositoryDetailsFrame view) {
        SwingWorker<Repository, Void> worker = new SwingWorker<>() {
            @Override
            protected Repository doInBackground() {
                return repositoryService.switchBranch(repo, newBranch);
            }

            @Override
            protected void done() {
                try {
                    Repository updated = get();
                    view.updateViewAfterBranchSwitch();
                    JOptionPane.showMessageDialog(view,
                            "Successfully checked out branch '" + newBranch + "'\nCommit: " + updated.getCommitHash(),
                            "Branch Switched", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    JOptionPane.showMessageDialog(view,
                            "Failed to switch branch: " + cause.getMessage(),
                            "Branch Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    /**
     * Deletes a repository database record.
     */
    public void deleteRepository(int repoId, RepositoryFrame view) {
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return repositoryService.deleteRepository(repoId);
            }

            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        view.setStatusSuccess("Repository removed from CodeGuard.");
                        view.loadRepositories();
                    } else {
                        view.setStatusError("Could not remove repository.");
                    }
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    view.setStatusError("Delete failed: " + cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    public List<String> getAvailableBranches(Repository repository) {
        return repositoryService.getAvailableBranches(repository);
    }

    public RepositoryService getRepositoryService() {
        return repositoryService;
    }
}
