package com.codeguard.ui;

import com.codeguard.controller.RepositoryController;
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
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Modern Swing Frame for GitHub Repository Management.
 * Allows entering repository URLs, initiating asynchronous cloning,
 * reviewing saved repositories, and opening detailed inspections.
 */
public class RepositoryFrame extends JFrame {

    private static final Color BG_COLOR = new Color(248, 249, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_MUTED = new Color(107, 114, 128);
    private static final Color ACCENT_RED = new Color(220, 38, 38);
    private static final Color ACCENT_RED_HOVER = new Color(185, 28, 28);
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color ERROR_COLOR = new Color(220, 38, 38);

    private final User currentUser;
    private final RepositoryController controller;

    private JTextField urlInputField;
    private JButton cloneButton;
    private JButton refreshButton;
    private JButton viewDetailsButton;
    private JButton deleteButton;
    private JProgressBar progressBar;
    private JLabel statusLabel;
    private JTable repoTable;
    private DefaultTableModel tableModel;

    private List<Repository> currentRepositories = new ArrayList<>();

    public RepositoryFrame(User currentUser, RepositoryController controller) {
        this.currentUser = currentUser;
        this.controller = controller;
        initUI();
        loadRepositories();
    }

    private void initUI() {
        setTitle("CodeGuard — Repository Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 680);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout());

        // Top Navigation Bar
        add(createTopBar(), BorderLayout.NORTH);

        // Center Content
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(BG_COLOR);
        mainContent.setBorder(BorderFactory.createEmptyBorder(20, 30, 25, 30));

        // URL Input & Clone Card
        mainContent.add(createCloneCard());
        mainContent.add(Box.createVerticalStrut(20));

        // Repository Table Card
        mainContent.add(createTableCard());

        add(mainContent, BorderLayout.CENTER);
    }

    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(CARD_BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 25, 12, 25)
        ));

        JPanel leftGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftGroup.setOpaque(false);

        JButton backDashboardBtn = new JButton("← Dashboard");
        backDashboardBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        backDashboardBtn.setForeground(TEXT_PRIMARY);
        backDashboardBtn.setBackground(Color.WHITE);
        backDashboardBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        backDashboardBtn.setFocusPainted(false);
        backDashboardBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backDashboardBtn.addActionListener(e -> {
            dispose();
            controller.openDashboard();
        });

        JLabel titleLabel = new JLabel("Repository Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titleLabel.setForeground(TEXT_PRIMARY);

        leftGroup.add(backDashboardBtn);
        leftGroup.add(titleLabel);

        JPanel rightGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightGroup.setOpaque(false);

        JLabel userBadge = new JLabel("👤 " + currentUser.getUsername());
        userBadge.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userBadge.setForeground(TEXT_MUTED);

        rightGroup.add(userBadge);

        bar.add(leftGroup, BorderLayout.WEST);
        bar.add(rightGroup, BorderLayout.EAST);
        return bar;
    }

    private JPanel createCloneCard() {
        JPanel card = createBaseCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("Clone & Register GitHub Repository");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Enter a public repository URL to clone and analyze its structure, sources, and build files.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_MUTED);

        JPanel inputRow = new JPanel(new BorderLayout(10, 0));
        inputRow.setOpaque(false);

        urlInputField = new JTextField();
        urlInputField.setPreferredSize(new Dimension(500, 38));
        urlInputField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        urlInputField.setForeground(TEXT_PRIMARY);
        urlInputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        cloneButton = new JButton("Clone Repository") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed() || getModel().isRollover()) {
                    g2.setColor(ACCENT_RED_HOVER);
                } else {
                    g2.setColor(ACCENT_RED);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        cloneButton.setPreferredSize(new Dimension(160, 38));
        cloneButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cloneButton.setForeground(Color.WHITE);
        cloneButton.setFocusPainted(false);
        cloneButton.setBorderPainted(false);
        cloneButton.setContentAreaFilled(false);
        cloneButton.setOpaque(false);
        cloneButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cloneButton.addActionListener(e -> triggerClone());

        inputRow.add(urlInputField, BorderLayout.CENTER);
        inputRow.add(cloneButton, BorderLayout.EAST);

        // Progress & Status Bar
        progressBar = new JProgressBar();
        progressBar.setVisible(false);
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        statusLabel = new JLabel("Supported formats: https://github.com/owner/repository");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(TEXT_MUTED);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(12));
        card.add(inputRow);
        card.add(Box.createVerticalStrut(8));
        card.add(progressBar);
        card.add(Box.createVerticalStrut(4));
        card.add(statusLabel);

        return card;
    }

    private JPanel createTableCard() {
        JPanel card = createBaseCard();
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Your Managed Repositories");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(TEXT_PRIMARY);

        JPanel buttonGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonGroup.setOpaque(false);

        refreshButton = new JButton("🔄 Refresh");
        refreshButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> loadRepositories());

        viewDetailsButton = new JButton("🔍 View Details & Files");
        viewDetailsButton.setFont(new Font("Segoe UI", Font.BOLD, 11));
        viewDetailsButton.setForeground(Color.WHITE);
        viewDetailsButton.setBackground(ACCENT_RED);
        viewDetailsButton.setFocusPainted(false);
        viewDetailsButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewDetailsButton.setEnabled(false);
        viewDetailsButton.addActionListener(e -> openSelectedRepository());

        deleteButton = new JButton("🗑️ Remove");
        deleteButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        deleteButton.setForeground(ERROR_COLOR);
        deleteButton.setFocusPainted(false);
        deleteButton.setEnabled(false);
        deleteButton.addActionListener(e -> deleteSelectedRepository());

        buttonGroup.add(refreshButton);
        buttonGroup.add(viewDetailsButton);
        buttonGroup.add(deleteButton);

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(buttonGroup, BorderLayout.EAST);

        // Table definition
        String[] columns = {"ID", "Repository", "Owner", "Branch", "Commit", "Build System", "Java Files", "Tests"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        repoTable = new JTable(tableModel);
        repoTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        repoTable.setRowHeight(26);
        repoTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        repoTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        repoTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = repoTable.getSelectedRow() != -1;
            viewDetailsButton.setEnabled(hasSelection);
            deleteButton.setEnabled(hasSelection);
        });

        // Double click opens details
        repoTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2 && repoTable.getSelectedRow() != -1) {
                    openSelectedRepository();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(repoTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    private void triggerClone() {
        String url = urlInputField.getText().trim();
        if (url.isEmpty()) {
            setStatusError("Please enter a GitHub repository URL.");
            return;
        }

        controller.processClone(url, currentUser.getUserId(), this);
    }

    private void openSelectedRepository() {
        int selectedRow = repoTable.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < currentRepositories.size()) {
            Repository repo = currentRepositories.get(selectedRow);
            controller.openRepositoryDetails(repo);
        }
    }

    private void deleteSelectedRepository() {
        int selectedRow = repoTable.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < currentRepositories.size()) {
            Repository repo = currentRepositories.get(selectedRow);
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Remove repository '" + repo.getRepositoryName() + "' from CodeGuard?\n" +
                    "(Local cloned files on disk will NOT be deleted).",
                    "Confirm Removal",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                controller.deleteRepository(repo.getRepositoryId(), this);
            }
        }
    }

    public void loadRepositories() {
        controller.loadUserRepositories(currentUser.getUserId(), this);
    }

    public void displayRepositories(List<Repository> repos) {
        this.currentRepositories = repos;
        tableModel.setRowCount(0);
        for (Repository r : repos) {
            String commitShort = (r.getCommitHash() != null && r.getCommitHash().length() >= 7)
                    ? r.getCommitHash().substring(0, 7) : "N/A";

            tableModel.addRow(new Object[]{
                    r.getRepositoryId(),
                    r.getRepositoryName(),
                    r.getRepositoryOwner(),
                    r.getBranchName(),
                    commitShort,
                    r.getBuildSystem(),
                    r.getJavaFiles(),
                    r.getTestFiles()
            });
        }
        viewDetailsButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    public void setCloningState(boolean cloning, String statusMessage) {
        cloneButton.setEnabled(!cloning);
        urlInputField.setEnabled(!cloning);
        refreshButton.setEnabled(!cloning);
        progressBar.setVisible(cloning);
        progressBar.setIndeterminate(cloning);
        if (cloning) {
            progressBar.setString(statusMessage != null ? statusMessage : "Cloning repository...");
            statusLabel.setText(statusMessage != null ? statusMessage : "Cloning repository from GitHub...");
            statusLabel.setForeground(TEXT_PRIMARY);
        }
    }

    public void setStatusSuccess(String message) {
        statusLabel.setText("✅ " + message);
        statusLabel.setForeground(new Color(16, 185, 129));
    }

    public void setStatusError(String message) {
        statusLabel.setText("❌ " + message);
        statusLabel.setForeground(ERROR_COLOR);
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
