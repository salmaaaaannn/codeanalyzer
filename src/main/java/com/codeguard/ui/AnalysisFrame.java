package com.codeguard.ui;

import com.codeguard.controller.AnalysisController;
import com.codeguard.model.AnalysisReport;
import com.codeguard.model.AnalysisResult;
import com.codeguard.model.CodeIssue;
import com.codeguard.model.Repository;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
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

/**
 * Main Static Code Analysis and AI Intelligence Frame for CodeGuard.
 */
public class AnalysisFrame extends JFrame {

    private static final Color BG_DARK = new Color(13, 17, 23);
    private static final Color CARD_BG = new Color(22, 27, 34);
    private static final Color TEXT_PRIMARY = new Color(201, 209, 217);
    private static final Color TEXT_MUTED = new Color(139, 148, 158);
    private static final Color BORDER_COLOR = new Color(48, 54, 61);
    private static final Color ACCENT_GREEN = new Color(46, 160, 67);
    private static final Color ACCENT_RED = new Color(248, 81, 73);

    private final Repository repository;
    private final AnalysisController controller;

    private JLabel totalIssuesVal;
    private JLabel criticalVal;
    private JLabel highVal;
    private JLabel mediumVal;
    private JLabel lowVal;
    private JLabel infoVal;

    private JButton startScanBtn;
    private JButton cancelScanBtn;
    private JProgressBar scanProgressBar;
    private JLabel scanStatusLabel;

    private AnalysisResultsPanel resultsPanel;
    private CodeViewerPanel codeViewerPanel;
    private AIExplanationPanel aiExplanationPanel;

    public AnalysisFrame(Repository repository) {
        this(repository, new AnalysisController());
    }

    public AnalysisFrame(Repository repository, AnalysisController controller) {
        this.repository = repository;
        this.controller = controller != null ? controller : new AnalysisController();

        setTitle("CodeGuard – Static Code Analysis [" + repository.getRepositoryName() + "]");
        setSize(1180, 820);
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 10));
        mainPanel.setBackground(BG_DARK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        // 1. Top Section (Nav + KPI Summary + Controls)
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setOpaque(false);

        topContainer.add(createNavBar());
        topContainer.add(Box.createVerticalStrut(10));
        topContainer.add(createKpiSummaryCards());
        topContainer.add(Box.createVerticalStrut(10));
        topContainer.add(createControlBar());

        mainPanel.add(topContainer, BorderLayout.NORTH);

        // 2. Center Section (Split view: Results Table + Details/Code/AI)
        resultsPanel = new AnalysisResultsPanel();
        codeViewerPanel = new CodeViewerPanel();
        aiExplanationPanel = new AIExplanationPanel(this.controller);

        // Lower split: Code Viewer (left) and AI Explanation (right)
        JSplitPane lowerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, codeViewerPanel, aiExplanationPanel);
        lowerSplit.setResizeWeight(0.55);
        lowerSplit.setBorder(null);
        lowerSplit.setOpaque(false);

        // Main split: Results Table (top) and Lower Details (bottom)
        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, resultsPanel, lowerSplit);
        mainSplit.setResizeWeight(0.45);
        mainSplit.setBorder(null);
        mainSplit.setOpaque(false);

        mainPanel.add(mainSplit, BorderLayout.CENTER);

        // Setup interaction listeners
        resultsPanel.setOnIssueSelected(issue -> {
            codeViewerPanel.loadSourceFile(issue.getFilePath(), issue.getLineNumber());
            aiExplanationPanel.setIssue(issue);
        });

        resultsPanel.setOnIssueDoubleClicked(issue -> {
            IssueDetailsFrame detailsFrame = new IssueDetailsFrame(issue, this.controller);
            detailsFrame.setVisible(true);
        });

        setContentPane(mainPanel);
    }

    private JPanel createNavBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);

        JButton backBtn = new JButton("← Back");
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        backBtn.addActionListener(e -> dispose());

        JLabel title = new JLabel("Static Code Analysis: " + repository.getRepositoryName());
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(TEXT_PRIMARY);

        JLabel branchLabel = new JLabel("🌿 " + repository.getBranchName() +
                (repository.getCommitHash() != null ? " (" + repository.getCommitHash().substring(0, Math.min(7, repository.getCommitHash().length())) + ")" : ""));
        branchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        branchLabel.setForeground(TEXT_MUTED);

        left.add(backBtn);
        left.add(title);
        left.add(branchLabel);

        bar.add(left, BorderLayout.WEST);
        return bar;
    }

    private JPanel createKpiSummaryCards() {
        JPanel grid = new JPanel(new GridLayout(1, 6, 10, 0));
        grid.setOpaque(false);
        grid.setPreferredSize(new Dimension(Integer.MAX_VALUE, 70));

        totalIssuesVal = new JLabel("0");
        criticalVal = new JLabel("0");
        highVal = new JLabel("0");
        mediumVal = new JLabel("0");
        lowVal = new JLabel("0");
        infoVal = new JLabel("0");

        grid.add(createCard("Total Issues", totalIssuesVal, TEXT_PRIMARY));
        grid.add(createCard("Critical", criticalVal, new Color(248, 81, 73)));
        grid.add(createCard("High", highVal, new Color(240, 136, 62)));
        grid.add(createCard("Medium", mediumVal, new Color(210, 153, 34)));
        grid.add(createCard("Low", lowVal, new Color(88, 166, 255)));
        grid.add(createCard("Info / Smells", infoVal, new Color(139, 148, 158)));

        return grid;
    }

    private JPanel createCard(String title, JLabel valueLabel, Color valColor) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        titleLbl.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(valColor);

        card.add(titleLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(valueLabel);
        return card;
    }

    private JPanel createControlBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(CARD_BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        // Left: Action buttons
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);

        startScanBtn = new JButton("▶ Start Analysis");
        startScanBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        startScanBtn.setForeground(Color.WHITE);
        startScanBtn.setBackground(ACCENT_GREEN);
        startScanBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        startScanBtn.addActionListener(e -> runAnalysis());

        cancelScanBtn = new JButton("⏹ Cancel");
        cancelScanBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cancelScanBtn.setEnabled(false);
        cancelScanBtn.addActionListener(e -> {
            controller.cancelAnalysis();
            scanStatusLabel.setText("Cancelling analysis...");
        });

        left.add(startScanBtn);
        left.add(cancelScanBtn);

        // Center / Right: Progress bar & Status
        JPanel center = new JPanel(new BorderLayout(8, 0));
        center.setOpaque(false);

        scanStatusLabel = new JLabel("Ready. Click 'Start Analysis' to scan Java files.");
        scanStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        scanStatusLabel.setForeground(TEXT_MUTED);

        scanProgressBar = new JProgressBar(0, 100);
        scanProgressBar.setPreferredSize(new Dimension(220, 18));
        scanProgressBar.setStringPainted(true);
        scanProgressBar.setValue(0);

        center.add(scanStatusLabel, BorderLayout.CENTER);
        center.add(scanProgressBar, BorderLayout.EAST);

        bar.add(left, BorderLayout.WEST);
        bar.add(center, BorderLayout.CENTER);

        return bar;
    }

    private void runAnalysis() {
        startScanBtn.setEnabled(false);
        cancelScanBtn.setEnabled(true);
        scanProgressBar.setValue(0);
        scanStatusLabel.setText("Scanning repository Java files...");

        controller.startAnalysis(repository, new AnalysisController.AnalysisViewCallback() {
            @Override
            public void onProgress(int completedFiles, int totalFiles, String currentFileName) {
                SwingUtilities.invokeLater(() -> {
                    int percent = (totalFiles > 0) ? (completedFiles * 100 / totalFiles) : 0;
                    scanProgressBar.setValue(percent);
                    scanProgressBar.setString(percent + "%");
                    scanStatusLabel.setText("Analyzing: " + currentFileName + " (" + completedFiles + "/" + totalFiles + ")");
                });
            }

            @Override
            public void onAnalysisComplete(AnalysisResult result) {
                SwingUtilities.invokeLater(() -> {
                    startScanBtn.setEnabled(true);
                    cancelScanBtn.setEnabled(false);
                    scanProgressBar.setValue(100);
                    scanProgressBar.setString("100%");

                    AnalysisReport report = result.getReport();
                    scanStatusLabel.setText("Scan completed: " + report.getTotalIssues() +
                            " issues identified across " + report.getAnalyzedFiles() + " Java files.");

                    // Update KPI cards
                    totalIssuesVal.setText(String.valueOf(report.getTotalIssues()));
                    criticalVal.setText(String.valueOf(report.getCriticalCount()));
                    highVal.setText(String.valueOf(report.getHighCount()));
                    mediumVal.setText(String.valueOf(report.getMediumCount()));
                    lowVal.setText(String.valueOf(report.getLowCount()));
                    infoVal.setText(String.valueOf(report.getInfoCount()));

                    // Update Results Table
                    resultsPanel.setIssues(result.getIssues());
                });
            }

            @Override
            public void onAnalysisError(String errorMessage) {
                SwingUtilities.invokeLater(() -> {
                    startScanBtn.setEnabled(true);
                    cancelScanBtn.setEnabled(false);
                    scanStatusLabel.setText("Analysis ended: " + errorMessage);
                    JOptionPane.showMessageDialog(AnalysisFrame.this, errorMessage, "Analysis Notice", JOptionPane.INFORMATION_MESSAGE);
                });
            }
        });
    }
}
