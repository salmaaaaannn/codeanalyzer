package com.codeguard.ui;

import com.codeguard.controller.AnalysisController;
import com.codeguard.model.CodeIssue;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Detailed inspection frame for a single code issue finding.
 */
public class IssueDetailsFrame extends JFrame {

    private static final Color BG_DARK = new Color(13, 17, 23);
    private static final Color CARD_BG = new Color(22, 27, 34);
    private static final Color TEXT_PRIMARY = new Color(201, 209, 217);
    private static final Color TEXT_MUTED = new Color(139, 148, 158);
    private static final Color BORDER_COLOR = new Color(48, 54, 61);

    public IssueDetailsFrame(CodeIssue issue, AnalysisController controller) {
        setTitle("Issue Details: " + issue.getRuleId() + " - " + issue.getTitle());
        setSize(850, 620);
        setMinimumSize(new Dimension(700, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBackground(BG_DARK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Header Panel
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CARD_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel sevLabel = new JLabel("[" + issue.getSeverity() + "] " + issue.getTitle());
        sevLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        sevLabel.setForeground(getSeverityColor(issue.getSeverity()));

        JLabel subLabel = new JLabel("Rule: " + issue.getRuleId() + " | Type: " + issue.getIssueType() +
                " | " + issue.getFilePath() + ":" + issue.getLineNumber());
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLabel.setForeground(TEXT_MUTED);

        titleBox.add(sevLabel);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(subLabel);

        header.add(titleBox, BorderLayout.CENTER);
        mainPanel.add(header, BorderLayout.NORTH);

        // Tabbed Pane
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(CARD_BG);
        tabs.setForeground(TEXT_PRIMARY);

        // Tab 1: Overview
        JPanel overviewTab = new JPanel();
        overviewTab.setLayout(new BoxLayout(overviewTab, BoxLayout.Y_AXIS));
        overviewTab.setBackground(CARD_BG);
        overviewTab.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        overviewTab.add(createSectionLabel("Description:"));
        overviewTab.add(createReadonlyTextArea(issue.getDescription()));
        overviewTab.add(Box.createVerticalStrut(12));

        if (issue.getRecommendation() != null && !issue.getRecommendation().isBlank()) {
            overviewTab.add(createSectionLabel("Recommendation:"));
            overviewTab.add(createReadonlyTextArea(issue.getRecommendation()));
            overviewTab.add(Box.createVerticalStrut(12));
        }

        if (issue.getEvidence() != null && !issue.getEvidence().isBlank()) {
            overviewTab.add(createSectionLabel("Evidence:"));
            overviewTab.add(createReadonlyTextArea(issue.getEvidence()));
            overviewTab.add(Box.createVerticalStrut(12));
        }

        tabs.addTab("📋 Overview", overviewTab);

        // Tab 2: Code Viewer
        CodeViewerPanel codeViewer = new CodeViewerPanel();
        codeViewer.loadSourceFile(issue.getFilePath(), issue.getLineNumber());
        tabs.addTab("💻 Source Code", codeViewer);

        // Tab 3: AI Intelligence
        AIExplanationPanel aiPanel = new AIExplanationPanel(controller);
        aiPanel.setIssue(issue);
        tabs.addTab("🤖 AI Assistant", aiPanel);

        mainPanel.add(tabs, BorderLayout.CENTER);

        // Bottom Action Bar
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.setOpaque(false);

        JButton closeBtn = new JButton("Close");
        closeBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        closeBtn.addActionListener(e -> dispose());
        bottomBar.add(closeBtn);

        mainPanel.add(bottomBar, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT_PRIMARY);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        return label;
    }

    private JTextArea createReadonlyTextArea(String content) {
        JTextArea area = new JTextArea(content);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(new Color(13, 17, 23));
        area.setForeground(TEXT_PRIMARY);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return area;
    }

    private Color getSeverityColor(String severity) {
        if (severity == null) return TEXT_PRIMARY;
        return switch (severity.toUpperCase()) {
            case "CRITICAL" -> new Color(248, 81, 73);
            case "HIGH" -> new Color(240, 136, 62);
            case "MEDIUM" -> new Color(210, 153, 34);
            case "LOW" -> new Color(88, 166, 255);
            default -> new Color(139, 148, 158);
        };
    }
}
