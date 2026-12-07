package com.codeguard.controller;

import com.codeguard.exception.DatabaseException;
import com.codeguard.model.User;
import com.codeguard.service.AuthService;
import com.codeguard.ui.DashboardFrame;
import com.codeguard.ui.LoginFrame;
import com.codeguard.ui.RegisterFrame;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Controller mediating user interaction between Swing UI Frames and AuthService.
 * Offloads database queries to background threads using SwingWorker to maintain UI responsiveness.
 */
public class AuthController {

    private final AuthService authService;
    private LoginFrame loginFrame;
    private RegisterFrame registerFrame;
    private DashboardFrame dashboardFrame;

    public AuthController() {
        this(new AuthService());
    }

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Starts the application by displaying the Login screen.
     */
    public void start() {
        SwingUtilities.invokeLater(() -> {
            loginFrame = new LoginFrame(this);
            loginFrame.setVisible(true);
        });
    }

    /**
     * Navigates from Login to Registration screen.
     */
    public void openRegistration(JFrame currentFrame) {
        if (currentFrame != null) {
            currentFrame.dispose();
        }
        SwingUtilities.invokeLater(() -> {
            registerFrame = new RegisterFrame(this);
            registerFrame.setVisible(true);
        });
    }

    /**
     * Navigates from Registration back to Login screen.
     */
    public void openLogin(JFrame currentFrame) {
        if (currentFrame != null) {
            currentFrame.dispose();
        }
        SwingUtilities.invokeLater(() -> {
            loginFrame = new LoginFrame(this);
            loginFrame.setVisible(true);
        });
    }

    /**
     * Processes user login asynchronously via SwingWorker.
     */
    public void processLogin(String identifier, String password, LoginFrame view) {
        view.setLoading(true);
        view.clearErrorMessage();

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() {
                return authService.login(identifier, password);
            }

            @Override
            protected void done() {
                view.setLoading(false);
                try {
                    User user = get();
                    view.dispose();
                    openDashboard(user);
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    String message = cause.getMessage();
                    if (cause instanceof DatabaseException) {
                        view.showErrorMessage("Database Error: " + message);
                    } else {
                        view.showErrorMessage(message != null ? message : "Invalid credentials.");
                    }
                }
            }
        };

        worker.execute();
    }

    /**
     * Processes user registration asynchronously via SwingWorker.
     */
    public void processRegistration(String username, String email, String password, String confirmPassword, RegisterFrame view) {
        view.setLoading(true);
        view.clearErrorMessage();

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() {
                return authService.register(username, email, password, confirmPassword);
            }

            @Override
            protected void done() {
                view.setLoading(false);
                try {
                    User registeredUser = get();
                    JOptionPane.showMessageDialog(
                            view,
                            "Account successfully created! Please log in with your credentials.",
                            "Registration Successful",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    view.dispose();
                    openLogin(null);
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    String message = cause.getMessage();
                    view.showErrorMessage(message != null ? message : "Registration failed.");
                }
            }
        };

        worker.execute();
    }

    /**
     * Opens the Dashboard frame for the authenticated user.
     */
    public void openDashboard(User user) {
        SwingUtilities.invokeLater(() -> {
            dashboardFrame = new DashboardFrame(user, this);
            dashboardFrame.setVisible(true);
        });
    }

    /**
     * Handles user logout and returns to Login screen.
     */
    public void processLogout(DashboardFrame view) {
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to log out of CodeGuard?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            authService.logout();
            if (view != null) {
                view.dispose();
            }
            openLogin(null);
        }
    }

    public AuthService getAuthService() {
        return authService;
    }
}
