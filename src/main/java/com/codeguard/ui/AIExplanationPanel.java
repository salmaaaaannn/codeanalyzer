package com.codeguard.ui;

import com.codeguard.ai.AIConfig;
import com.codeguard.ai.AIResponse;
import com.codeguard.controller.AnalysisController;
import com.codeguard.model.CodeIssue;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * AI-powered assistant panel providing deep explanation and fix recommendations for findings.
 */
public class AIExplanationPanel extends JPanel {

    private static final Color CARD_BG = new Color(22, 27, 34);
    private static final Color TEXT_PRIMARY = new Color(201, 209, 217);
    private static final Color TEXT_MUTED = new Color(139, 148, 158);
    private static final Color ACCENT_PURPLE = new Color(138, 75, 255);
    private static final Color ACCENT_BLUE = new Color(88, 166, 255);
    private static final Color ACCENT_GREEN = new Color(46, 160, 67);
    private static final Color BORDER_COLOR = new Color(48, 54, 61);

    private final AnalysisController controller;
    private final JLabel providerBadge;
    private final JTextArea outputArea;
    private final JProgressBar progressBar;
    private final JButton explainBtn;
    private final JButton suggestFixBtn;
    private final JButton copyBtn;

    private CodeIssue currentIssue;
    private String currentSnippet;

    public AIExplanationPanel(AnalysisController controller) {
        this.controller = controller != null ? controller : new AnalysisController();

        setLayout(new BorderLayout());
        setBackground(CARD_BG);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        // Top Toolbar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        leftTitle.setOpaque(false);
        JLabel titleLabel = new JLabel("🤖 AI Code Intelligence");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(TEXT_PRIMARY);

        providerBadge = new JLabel(getProviderBadgeText());
        providerBadge.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        providerBadge.setForeground(AIConfig.isConfigured() ? ACCENT_GREEN : TEXT_MUTED);

        leftTitle.add(titleLabel);
        leftTitle.add(providerBadge);

        // Buttons
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actionRow.setOpaque(false);

        explainBtn = createActionButton("✨ Explain Finding", ACCENT_PURPLE);
        suggestFixBtn = createActionButton("🛠️ Suggest Fix", ACCENT_BLUE);
        copyBtn = createActionButton("📋 Copy", BORDER_COLOR);

        explainBtn.addActionListener(e -> requestExplanation());
        suggestFixBtn.addActionListener(e -> requestFix());
        copyBtn.addActionListener(e -> copyOutputToClipboard());

        actionRow.add(explainBtn);
        actionRow.add(suggestFixBtn);
        actionRow.add(copyBtn);

        topBar.add(leftTitle, BorderLayout.WEST);
        topBar.add(actionRow, BorderLayout.EAST);

        // Progress bar (initially invisible)
        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
        progressBar.setPreferredSize(new Dimension(100, 4));

        JPanel headerContainer = new JPanel();
        headerContainer.setLayout(new BoxLayout(headerContainer, BoxLayout.Y_AXIS));
        headerContainer.setOpaque(false);
        headerContainer.add(topBar);
        headerContainer.add(Box.createVerticalStrut(6));
        headerContainer.add(progressBar);

        add(headerContainer, BorderLayout.NORTH);

        // Content Area
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setBackground(new Color(13, 17, 23));
        outputArea.setForeground(TEXT_PRIMARY);
        outputArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        outputArea.setText("Select an issue above and click '✨ Explain Finding' or '🛠️ Suggest Fix'.\n" +
                "CodeGuard uses Google Gemini or OpenAI to provide deep explanations and refactor suggestions.");

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        add(scrollPane, BorderLayout.CENTER);
        updateButtonStates();
    }

    public void setIssue(CodeIssue issue) {
        this.currentIssue = issue;
        this.currentSnippet = extractSnippet(issue);

        if (issue == null) {
            outputArea.setText("No issue selected.");
        } else if (issue.getAiExplanation() != null && !issue.getAiExplanation().isBlank()) {
            outputArea.setText(issue.getAiExplanation());
        } else {
            outputArea.setText("Issue: [" + issue.getSeverity() + "] " + issue.getTitle() + "\n" +
                    "Rule: " + issue.getRuleId() + "\n" +
                    "Description: " + issue.getDescription() + "\n\n" +
                    "Click '✨ Explain Finding' to generate an AI explanation or '🛠️ Suggest Fix' for concrete code.");
        }

        updateButtonStates();
    }

    private void requestExplanation() {
        if (currentIssue == null) return;

        setLoading(true);
        outputArea.setText("Querying AI for root cause explanation and risk analysis...");

        controller.explainIssueAsync(currentIssue, currentSnippet, response -> {
            SwingUtilities.invokeLater(() -> {
                setLoading(false);
                if (response.isSuccess()) {
                    outputArea.setText(response.getContent());
                    currentIssue.setAiExplanation(response.getContent());
                } else {
                    outputArea.setText("AI Request Failed:\n" + response.getErrorMessage());
                }
            });
        });
    }

    private void requestFix() {
        if (currentIssue == null) return;

        setLoading(true);
        outputArea.setText("Querying AI for recommended refactored code fix...");

        controller.suggestFixAsync(currentIssue, currentSnippet, response -> {
            SwingUtilities.invokeLater(() -> {
                setLoading(false);
                if (response.isSuccess()) {
                    outputArea.setText(response.getContent());
                } else {
                    outputArea.setText("AI Request Failed:\n" + response.getErrorMessage());
                }
            });
        });
    }

    private void copyOutputToClipboard() {
        String text = outputArea.getText();
        if (text != null && !text.isBlank()) {
            StringSelection sel = new StringSelection(text);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, sel);
            copyBtn.setText("Copied!");
            new javax.swing.Timer(1500, e -> copyBtn.setText("📋 Copy")).start();
        }
    }

    private void setLoading(boolean loading) {
        progressBar.setVisible(loading);
        explainBtn.setEnabled(!loading && currentIssue != null);
        suggestFixBtn.setEnabled(!loading && currentIssue != null);
    }

    private void updateButtonStates() {
        boolean hasIssue = (currentIssue != null);
        explainBtn.setEnabled(hasIssue);
        suggestFixBtn.setEnabled(hasIssue);
        providerBadge.setText(getProviderBadgeText());
        providerBadge.setForeground(AIConfig.isConfigured() ? ACCENT_GREEN : TEXT_MUTED);
    }

    private String getProviderBadgeText() {
        if (!AIConfig.isConfigured()) {
            return "[Offline Mode]";
        }
        return "[" + AIConfig.getProvider() + ": " + AIConfig.getActiveModel() + "]";
    }

    private String extractSnippet(CodeIssue issue) {
        if (issue == null || issue.getFilePath() == null) return "";
        try {
            java.nio.file.Path p = Paths.get(issue.getFilePath());
            if (Files.exists(p)) {
                List<String> lines = Files.readAllLines(p);
                int target = issue.getLineNumber() - 1;
                int start = Math.max(0, target - 5);
                int end = Math.min(lines.size(), target + 6);
                StringBuilder sb = new StringBuilder();
                for (int i = start; i < end; i++) {
                    sb.append(i + 1 == issue.getLineNumber() ? ">>> " : "    ");
                    sb.append(lines.get(i)).append("\n");
                }
                return sb.toString();
            }
        } catch (Exception ignored) {
        }
        return issue.getEvidence() != null ? issue.getEvidence() : "";
    }

    private JButton createActionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
