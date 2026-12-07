package com.codeguard;

import com.codeguard.config.DBConnection;
import com.codeguard.controller.AuthController;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Main application entry point for CodeGuard.
 * Initializes desktop Look and Feel and launches the GUI on the Event Dispatch Thread.
 */
public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        LOGGER.info("Starting CodeGuard Desktop Application...");

        // Handle optional command-line arguments
        if (args != null && args.length > 0) {
            String arg = args[0].trim().toLowerCase();
            if (arg.equals("--help") || arg.equals("-h")) {
                System.out.println("CodeGuard v1.0.0 - GitHub Repository Analyzer & Automated Testing System");
                System.out.println("Usage:");
                System.out.println("  mvn exec:java                              Launch desktop Java Swing GUI");
                System.out.println("  java -cp <classpath> com.codeguard.Main   Run CodeGuard application");
                System.out.println();
                System.out.println("Options:");
                System.out.println("  --help, -h       Display this help message");
                System.out.println("  --version, -v    Display application version");
                System.out.println("  --test-db        Verify MySQL database connectivity");
                return;
            } else if (arg.equals("--version") || arg.equals("-v")) {
                System.out.println("CodeGuard v1.0.0 (Core Java 17+, Swing Desktop Application)");
                return;
            } else if (arg.equals("--seed-user")) {
                seedDummyUser("salman", "salman@gmail.com", "12345678");
                return;
            } else if (arg.equals("--add-user") && args.length >= 4) {
                seedDummyUser(args[1], args[2], args[3]);
                return;
            } else if (arg.equals("--test-db")) {
                boolean dbOnline = DBConnection.isAvailable();
                System.out.println("Database URL:    " + DBConnection.getDbUrl());
                System.out.println("Database Status: " + (dbOnline ? "CONNECTED (MySQL 8+)" : "UNAVAILABLE (MySQL offline or unreachable)"));
                return;
            }
        }

        // Check if running in a headless environment without a display
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            LOGGER.warning("Headless environment detected! Java Swing desktop interface requires a graphical display session.");
            System.out.println("CodeGuard: Swing GUI cannot open in headless environment. Please run in an interactive desktop session.");
            return;
        }

        // Set modern system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Unable to set System Look and Feel, using default Swing L&F", e);
        }

        // Check database accessibility on startup (non-fatal warning if offline)
        new Thread(() -> {
            boolean dbOnline = DBConnection.isAvailable();
            if (dbOnline) {
                LOGGER.info("Successfully connected to CodeGuard database at: " + DBConnection.getDbUrl());
            } else {
                LOGGER.warning("Could not connect to MySQL database at startup. " +
                        "Ensure MySQL is running and database 'codeguard_db' is created.");
            }
        }, "DB-Startup-Check").start();

        // Launch UI on Swing Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            AuthController controller = new AuthController();
            controller.start();
        });
    }

    private static void seedDummyUser(String username, String email, String password) {
        System.out.println("Seeding user into CodeGuard database...");
        System.out.println("  Username: " + username);
        System.out.println("  Email:    " + email);
        try {
            com.codeguard.service.AuthService authService = new com.codeguard.service.AuthService();
            com.codeguard.model.User user = authService.register(username, email, password, password);
            System.out.println("SUCCESS: User registered successfully! User ID: " + user.getUserId());
        } catch (IllegalArgumentException e) {
            System.out.println("NOTICE: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Database Notice: " + e.getMessage());
            System.out.println("The user is also pre-configured in database.sql. Import database.sql when MySQL is ready:");
            System.out.println("  mysql -u root -p < database.sql");
        }
    }
}
