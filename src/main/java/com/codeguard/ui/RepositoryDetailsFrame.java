package com.codeguard.ui;

import com.codeguard.controller.RepositoryController;
import com.codeguard.model.Repository;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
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
import java.io.File;
import java.util.List;

/**
 * Modern Swing Frame displaying comprehensive repository metadata, branch switching controls,
 * file statistics, and the interactive directory tree explorer.
 */
public class RepositoryDetailsFrame extends JFrame {

    private static final Color BG_COLOR = new Color(248, 249, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_MUTED = new Color(107, 114, 128);
    private static final Color ACCENT_RED = new Color(220, 38, 38);
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color DISABLED_BG = new Color(243, 244, 246);
    private static final Color DISABLED_TEXT = new Color(156, 163, 175);

    private final Repository repository;
    private final RepositoryController controller;

    private JComboBox<String> branchComboBox;
    private JLabel commitHashLabel;
    private JLabel selectedFileLabel;
    private RepositoryTreePanel treePanel;

    public RepositoryDetailsFrame(Repository repository, RepositoryController controller) {
        this.repository = repository;
        this.controller = controller;
        initUI();
    }

    private void initUI() {
        setTitle("CodeGuard — Repository: " + repository.getRepositoryName());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1040, 720);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout());

        // Top Navigation Bar
        add(createTopBar(), BorderLayout.NORTH);

        // Main Center Content Split: Left Info + Stats, Right Tree Explorer
        JPanel centerPanel = new JPanel(new BorderLayout(20, 0));
        centerPanel.setBackground(BG_COLOR);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Left Column: Details & Metric Cards
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        leftPanel.setPreferredSize(new Dimension(500, 600));

        leftPanel.add(createHeaderCard());
        leftPanel.add(Box.createVerticalStrut(15));
        leftPanel.add(createStatsGrid());
        leftPanel.add(Box.createVerticalStrut(15));
        leftPanel.add(createActionsCard());

        // Right Column: Directory Tree Explorer
        JPanel rightPanel = createTreeCard();

        centerPanel.add(leftPanel, BorderLayout.WEST);
        centerPanel.add(rightPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(CARD_BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 25, 12, 25)
        ));

        JPanel leftGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftGroup.setOpaque(false);

        JButton backButton = new JButton("← Back to Repositories");
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        backButton.setForeground(TEXT_PRIMARY);
        backButton.setBackground(Color.WHITE);
        backButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> {
            dispose();
            controller.openRepositoryList();
        });

        JLabel titleLabel = new JLabel("Repository Inspection: " + repository.getRepositoryOwner() + " / " + repository.getRepositoryName());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(TEXT_PRIMARY);

        leftGroup.add(backButton);
        leftGroup.add(titleLabel);

        bar.add(leftGroup, BorderLayout.WEST);
        return bar;
    }

    private JPanel createHeaderCard() {
        JPanel card = createBaseCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel repoName = new JLabel(repository.getRepositoryName());
        repoName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        repoName.setForeground(ACCENT_RED);

        JLabel urlLabel = new JLabel("🔗 " + repository.getRepositoryUrl());
        urlLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        urlLabel.setForeground(TEXT_MUTED);

        JLabel pathLabel = new JLabel("📁 Local: " + repository.getLocalPath());
        pathLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        pathLabel.setForeground(TEXT_MUTED);

        // Branch Selection Dropdown Row
        JPanel branchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        branchRow.setOpaque(false);

        JLabel branchIcon = new JLabel("🌿 Branch:");
        branchIcon.setFont(new Font("Segoe UI", Font.BOLD, 12));
        branchIcon.setForeground(TEXT_PRIMARY);

        branchComboBox = new JComboBox<>();
        branchComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        branchComboBox.setPreferredSize(new Dimension(180, 30));

        // Populate branches
        List<String> branches = controller.getAvailableBranches(repository);
        if (branches.isEmpty() && repository.getBranchName() != null) {
            branchComboBox.addItem(repository.getBranchName());
        } else {
            for (String b : branches) {
                branchComboBox.addItem(b);
            }
            if (repository.getBranchName() != null) {
                branchComboBox.setSelectedItem(repository.getBranchName());
            }
        }

        JButton switchBranchBtn = new JButton("Switch");
        switchBranchBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        switchBranchBtn.setForeground(Color.WHITE);
        switchBranchBtn.setBackground(ACCENT_RED);
        switchBranchBtn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        switchBranchBtn.setFocusPainted(false);
        switchBranchBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        switchBranchBtn.addActionListener(e -> {
            String selectedBranch = (String) branchComboBox.getSelectedItem();
            if (selectedBranch != null && !selectedBranch.equals(repository.getBranchName())) {
                controller.switchBranch(repository, selectedBranch, this);
            }
        });

        branchRow.add(branchIcon);
        branchRow.add(branchComboBox);
        branchRow.add(switchBranchBtn);

        String commit = repository.getCommitHash();
        String displayCommit = (commit != null && commit.length() >= 7) ? commit.substring(0, 7) : "N/A";
        commitHashLabel = new JLabel("Commit: " + displayCommit + " (" + (commit != null ? commit : "") + ")");
        commitHashLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        commitHashLabel.setForeground(TEXT_MUTED);

        card.add(repoName);
        card.add(Box.createVerticalStrut(4));
        card.add(urlLabel);
        card.add(Box.createVerticalStrut(2));
        card.add(pathLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(branchRow);
        card.add(Box.createVerticalStrut(4));
        card.add(commitHashLabel);

        return card;
    }

    private JPanel createStatsGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 3, 12, 12));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        grid.add(createMiniStat("Build System", repository.getBuildSystem(), "⚙️"));
        grid.add(createMiniStat("Java Sources", String.valueOf(repository.getJavaFiles()), "☕"));
        grid.add(createMiniStat("Test Files", String.valueOf(repository.getTestFiles()), "🧪"));
        grid.add(createMiniStat("Total Files", String.valueOf(repository.getTotalFiles()), "📄"));
        grid.add(createMiniStat("Directories", String.valueOf(repository.getTotalDirectories()), "📁"));
        grid.add(createMiniStat("Disk Size", repository.getFormattedSize(), "💾"));

        return grid;
    }

    private JPanel createMiniStat(String label, String value, String icon) {
        JPanel card = createBaseCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel topLabel = new JLabel(icon + " " + label);
        topLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        topLabel.setForeground(TEXT_MUTED);

        JLabel valLabel = new JLabel(value != null ? value : "0");
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        valLabel.setForeground(TEXT_PRIMARY);

        card.add(topLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(valLabel);
        return card;
    }

    private JPanel createActionsCard() {
        JPanel card = createBaseCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel actionHeader = new JLabel("Repository Deep-Dive Modules");
        actionHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
        actionHeader.setForeground(TEXT_PRIMARY);

        JPanel btnGrid = new JPanel(new GridLayout(3, 2, 6, 6));
        btnGrid.setOpaque(false);
        btnGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JButton analyzeBtn = createActionButton("🔍 Static Analysis", ACCENT_RED);
        JButton securityBtn = createActionButton("🛡️ Security & CVEs", new Color(185, 28, 28));
        JButton testingBtn = createActionButton("🧪 Testing & JaCoCo", new Color(30, 64, 175));
        JButton cleanerBtn = createActionButton("🧹 Code Cleaning", new Color(124, 58, 237));
        JButton archBtn = createActionButton("🏛️ Architecture", new Color(5, 150, 105));
        JButton reportsBtn = createActionButton("📊 Audit Reports", new Color(13, 148, 136));

        analyzeBtn.addActionListener(e -> new AnalysisFrame(repository).setVisible(true));
        securityBtn.addActionListener(e -> new SecurityFrame(repository).setVisible(true));
        testingBtn.addActionListener(e -> new TestingFrame(repository).setVisible(true));
        cleanerBtn.addActionListener(e -> new CleanerFrame(repository).setVisible(true));
        archBtn.addActionListener(e -> new ArchitectureFrame(repository).setVisible(true));
        reportsBtn.addActionListener(e -> new ReportsFrame(repository).setVisible(true));

        btnGrid.add(analyzeBtn);
        btnGrid.add(securityBtn);
        btnGrid.add(testingBtn);
        btnGrid.add(cleanerBtn);
        btnGrid.add(archBtn);
        btnGrid.add(reportsBtn);

        selectedFileLabel = new JLabel("Selected File: (Click a file in the directory tree)");
        selectedFileLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        selectedFileLabel.setForeground(TEXT_MUTED);

        card.add(actionHeader);
        card.add(Box.createVerticalStrut(8));
        card.add(btnGrid);
        card.add(Box.createVerticalStrut(8));
        card.add(selectedFileLabel);

        return card;
    }

    private JButton createActionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        return btn;
    }

    private JPanel createTreeCard() {
        JPanel card = createBaseCard();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel title = new JLabel("Repository Directory Explorer");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(TEXT_PRIMARY);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        treePanel = new RepositoryTreePanel();
        if (repository.getLocalPath() != null) {
            treePanel.loadRepository(new File(repository.getLocalPath()));
        }

        treePanel.setOnFileSelected(file -> {
            if (file != null) {
                selectedFileLabel.setText("Selected: " + file.getName() + " (" + file.length() + " bytes)");
            }
        });

        card.add(title, BorderLayout.NORTH);
        card.add(treePanel, BorderLayout.CENTER);

        return card;
    }

    public void updateViewAfterBranchSwitch() {
        String commit = repository.getCommitHash();
        String displayCommit = (commit != null && commit.length() >= 7) ? commit.substring(0, 7) : "N/A";
        commitHashLabel.setText("Commit: " + displayCommit + " (" + (commit != null ? commit : "") + ")");

        // Reload tree
        if (repository.getLocalPath() != null) {
            treePanel.loadRepository(new File(repository.getLocalPath()));
        }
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
}
