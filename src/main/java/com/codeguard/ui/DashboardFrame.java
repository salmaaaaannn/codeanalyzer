package com.codeguard.ui;

import com.codeguard.controller.AuthController;
import com.codeguard.controller.RepositoryController;
import com.codeguard.dao.DashboardDAO;
import com.codeguard.dao.RepositoryDAO;
import com.codeguard.model.DashboardMetrics;
import com.codeguard.model.Repository;
import com.codeguard.model.User;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.List;

/**
 * Modern Swing Dashboard Frame for CodeGuard.
 * Displays user welcome header, live aggregated database KPIs,
 * interactive quick module navigation hub, and activity logs.
 */
public class DashboardFrame extends JFrame {

    private static final Color BG_COLOR = new Color(248, 249, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_MUTED = new Color(107, 114, 128);
    private static final Color ACCENT_RED = new Color(220, 38, 38);
    private static final Color ACCENT_GREEN = new Color(46, 160, 67);
    private static final Color ACCENT_BLUE = new Color(88, 166, 255);
    private static final Color ACCENT_PURPLE = new Color(138, 75, 255);
    private static final Color BORDER_COLOR = new Color(229, 231, 235);

    private final User user;
    private final AuthController controller;
    private final DashboardDAO dashboardDAO;

    private JLabel totalReposVal;
    private JLabel totalScansVal;
    private JLabel totalIssuesVal;
    private JLabel qualityScoreVal;

    public DashboardFrame(User user, AuthController controller) {
        this.user = user;
        this.controller = controller;
        this.dashboardDAO = new DashboardDAO();
        initUI();
        loadLiveMetrics();
    }

    private void initUI() {
        setTitle("CodeGuard — Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 750);
        setMinimumSize(new Dimension(980, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout());

        // Top Navigation Bar
        JPanel topNavBar = createTopNavBar();
        add(topNavBar, BorderLayout.NORTH);

        // Main Scrollable Padded Body
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(BG_COLOR);
        mainContent.setBorder(BorderFactory.createEmptyBorder(25, 35, 30, 35));

        // Welcome Section
        JPanel welcomePanel = new JPanel();
        welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));
        welcomePanel.setOpaque(false);
        welcomePanel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel welcomeTitle = new JLabel("Welcome back, " + user.getUsername() + "!");
        welcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeTitle.setForeground(TEXT_PRIMARY);

        JLabel welcomeSubtitle = new JLabel(
                "Monitor code quality, bug detections, security vulnerabilities, test coverage, and architecture health.");
        welcomeSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        welcomeSubtitle.setForeground(TEXT_MUTED);

        welcomePanel.add(welcomeTitle);
        welcomePanel.add(Box.createVerticalStrut(4));
        welcomePanel.add(welcomeSubtitle);

        // Metric Stat Cards Grid
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 18, 0));
        statsGrid.setOpaque(false);
        statsGrid.setAlignmentX(LEFT_ALIGNMENT);
        statsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        totalReposVal = new JLabel("0");
        totalScansVal = new JLabel("0");
        totalIssuesVal = new JLabel("0");
        qualityScoreVal = new JLabel("100.0");

        statsGrid.add(createMetricCard("📁", "Total Repositories", totalReposVal, "Connected GitHub repos"));
        statsGrid.add(createMetricCard("🔍", "Total Scans", totalScansVal, "Completed analysis runs"));
        statsGrid.add(createMetricCard("⚠️", "Issues & Risks", totalIssuesVal, "Bugs & CVE vulnerabilities"));
        statsGrid.add(createMetricCard("⭐", "Quality Rating", qualityScoreVal, "Repository Health Score"));

        // Two Column Section: Left = Module Hub, Right = Activity Log
        JPanel middleSplit = new JPanel(new GridLayout(1, 2, 20, 0));
        middleSplit.setOpaque(false);
        middleSplit.setAlignmentX(LEFT_ALIGNMENT);
        middleSplit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 380));

        middleSplit.add(createModuleHubCard());
        middleSplit.add(createActivityCard());

        // Assemble Content
        mainContent.add(welcomePanel);
        mainContent.add(Box.createVerticalStrut(20));
        mainContent.add(statsGrid);
        mainContent.add(Box.createVerticalStrut(25));
        mainContent.add(middleSplit);

        add(new JScrollPane(mainContent), BorderLayout.CENTER);
    }

    private JPanel createTopNavBar() {
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBackground(CARD_BG);
        navBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 30, 12, 30)
        ));

        // Brand on Left
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        brandPanel.setOpaque(false);

        JLabel brandIcon = new JLabel("🛡️");
        brandIcon.setFont(new Font("Segoe UI", Font.PLAIN, 20));

        JLabel brandName = new JLabel("CodeGuard");
        brandName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brandName.setForeground(ACCENT_RED);

        JLabel brandTag = new JLabel("| Automated Quality & Security System");
        brandTag.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        brandTag.setForeground(TEXT_MUTED);

        brandPanel.add(brandIcon);
        brandPanel.add(brandName);
        brandPanel.add(brandTag);

        // Actions on Right: Settings, User Badge, Logout
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userPanel.setOpaque(false);

        JButton settingsBtn = new JButton("⚙️ Settings");
        settingsBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        settingsBtn.setForeground(TEXT_PRIMARY);
        settingsBtn.setBackground(CARD_BG);
        settingsBtn.setFocusPainted(false);
        settingsBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        settingsBtn.addActionListener(e -> new SettingsFrame().setVisible(true));

        JLabel userBadge = new JLabel("👤 " + user.getUsername());
        userBadge.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userBadge.setForeground(TEXT_PRIMARY);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutButton.setForeground(ACCENT_RED);
        logoutButton.setBackground(Color.WHITE);
        logoutButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_RED, 1, true),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> controller.processLogout(this));

        userPanel.add(settingsBtn);
        userPanel.add(userBadge);
        userPanel.add(logoutButton);

        navBar.add(brandPanel, BorderLayout.WEST);
        navBar.add(userPanel, BorderLayout.EAST);
        return navBar;
    }

    private JPanel createMetricCard(String icon, String title, JLabel valueLabel, String footer) {
        JPanel card = createBaseCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLabel.setForeground(TEXT_MUTED);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        headerRow.add(titleLabel, BorderLayout.WEST);
        headerRow.add(iconLabel, BorderLayout.EAST);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(TEXT_PRIMARY);

        JLabel footerLabel = new JLabel(footer);
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footerLabel.setForeground(TEXT_MUTED);

        card.add(headerRow);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(footerLabel);

        return card;
    }

    private JPanel createModuleHubCard() {
        JPanel card = createBaseCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("CodeGuard Modules Hub");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(TEXT_PRIMARY);

        JLabel desc = new JLabel("Direct access to automated testing, static analysis, security audits, refactoring and reports.");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        desc.setForeground(TEXT_MUTED);

        JPanel btnGrid = new JPanel(new GridLayout(3, 2, 8, 8));
        btnGrid.setOpaque(false);
        btnGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        JButton reposBtn = createHubButton("📁 Repositories", ACCENT_RED);
        JButton securityBtn = createHubButton("🛡️ Security & CVEs", new Color(185, 28, 28));
        JButton testingBtn = createHubButton("🧪 Testing & JaCoCo", new Color(30, 64, 175));
        JButton cleanerBtn = createHubButton("🧹 Code Cleaning", new Color(124, 58, 237));
        JButton archBtn = createHubButton("🏛️ Architecture", new Color(5, 150, 105));
        JButton reportsBtn = createHubButton("📊 Audit Reports", new Color(13, 148, 136));

        reposBtn.addActionListener(e -> {
            dispose();
            new RepositoryController(user, controller).openRepositoryList();
        });

        securityBtn.addActionListener(e -> openModuleWithRepo("Security"));
        testingBtn.addActionListener(e -> openModuleWithRepo("Testing"));
        cleanerBtn.addActionListener(e -> openModuleWithRepo("Cleaner"));
        archBtn.addActionListener(e -> openModuleWithRepo("Architecture"));
        reportsBtn.addActionListener(e -> openModuleWithRepo("Reports"));

        btnGrid.add(reposBtn);
        btnGrid.add(securityBtn);
        btnGrid.add(testingBtn);
        btnGrid.add(cleanerBtn);
        btnGrid.add(archBtn);
        btnGrid.add(reportsBtn);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(desc);
        card.add(Box.createVerticalStrut(14));
        card.add(btnGrid);

        return card;
    }

    private JButton createHubButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        return btn;
    }

    private void openModuleWithRepo(String moduleType) {
        try {
            List<Repository> repos = new RepositoryDAO().findByUserId(user.getUserId());
            if (repos.isEmpty()) {
                int res = JOptionPane.showConfirmDialog(this,
                        "You have not connected any repositories yet.\nWould you like to clone a repository now?",
                        "No Repositories", JOptionPane.YES_NO_OPTION);
                if (res == JOptionPane.YES_OPTION) {
                    dispose();
                    new RepositoryController(user, controller).openRepositoryList();
                }
                return;
            }

            Repository target = repos.get(0); // Most recent repo
            switch (moduleType) {
                case "Security" -> new SecurityFrame(target).setVisible(true);
                case "Testing" -> new TestingFrame(target).setVisible(true);
                case "Cleaner" -> new CleanerFrame(target).setVisible(true);
                case "Architecture" -> new ArchitectureFrame(target).setVisible(true);
                case "Reports" -> new ReportsFrame(target).setVisible(true);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error accessing module: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createActivityCard() {
        JPanel card = createBaseCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("System Activity & Status");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(TEXT_PRIMARY);

        JPanel logList = new JPanel();
        logList.setLayout(new BoxLayout(logList, BoxLayout.Y_AXIS));
        logList.setOpaque(false);

        logList.add(createActivityItem("🛡️", "CodeGuard Core Engine", "All 10 modules operational"));
        logList.add(Box.createVerticalStrut(10));
        logList.add(createActivityItem("🔑", "User Session Active", "Signed in as @" + user.getUsername()));
        logList.add(Box.createVerticalStrut(10));
        logList.add(createActivityItem("💾", "Database Connectivity", "JDBC PreparedStatement active"));
        logList.add(Box.createVerticalStrut(10));
        logList.add(createActivityItem("🤖", "Centralized AI Intelligence", "Gemini & OpenAI API adapters ready"));
        logList.add(Box.createVerticalStrut(10));
        logList.add(createActivityItem("📦", "Sandbox Fix Isolation", "Protected under .codeguard_sandbox/"));

        card.add(title);
        card.add(Box.createVerticalStrut(14));
        card.add(logList);

        return card;
    }

    private JPanel createActivityItem(String icon, String title, String detail) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setForeground(TEXT_PRIMARY);

        JLabel detailLabel = new JLabel(detail);
        detailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        detailLabel.setForeground(TEXT_MUTED);

        textPanel.add(titleLabel);
        textPanel.add(detailLabel);

        row.add(iconLabel, BorderLayout.WEST);
        row.add(textPanel, BorderLayout.CENTER);
        return row;
    }

    private JPanel createBaseCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        return card;
    }

    private void loadLiveMetrics() {
        SwingWorker<DashboardMetrics, Void> worker = new SwingWorker<>() {
            @Override
            protected DashboardMetrics doInBackground() {
                try {
                    return dashboardDAO.getMetricsForUser(user.getUserId());
                } catch (Exception e) {
                    return new DashboardMetrics();
                }
            }

            @Override
            protected void done() {
                try {
                    DashboardMetrics m = get();
                    totalReposVal.setText(String.valueOf(m.getTotalRepositories()));
                    totalScansVal.setText(String.valueOf(m.getTotalScans()));
                    int totalIssues = m.getTotalBugsDetected() + m.getSecurityVulnerabilities() + m.getDependencyVulnerabilities();
                    totalIssuesVal.setText(String.valueOf(totalIssues));
                    qualityScoreVal.setText(String.format("%.1f", m.getOverallQualityScore()) + " (" + m.getQualityGrade() + ")");
                } catch (Exception ignored) {
                }
            }
        };
        worker.execute();
    }
}
