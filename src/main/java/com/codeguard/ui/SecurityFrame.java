package com.codeguard.ui;

import com.codeguard.ai.AIService;
import com.codeguard.model.DependencyVulnerability;
import com.codeguard.model.Repository;
import com.codeguard.model.SecurityIssue;
import com.codeguard.security.SecurityAnalyzer;
import com.codeguard.security.SecurityReportService;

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
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Modern Swing Dashboard for Source Code Security & Dependency Vulnerability Audits.
 */
public class SecurityFrame extends JFrame {

    private static final Color BG_DARK = new Color(13, 17, 23);
    private static final Color CARD_BG = new Color(22, 27, 34);
    private static final Color TEXT_PRIMARY = new Color(201, 209, 217);
    private static final Color TEXT_MUTED = new Color(139, 148, 158);
    private static final Color BORDER_COLOR = new Color(48, 54, 61);
    private static final Color ACCENT_RED = new Color(248, 81, 73);
    private static final Color ACCENT_BLUE = new Color(88, 166, 255);

    private final Repository repository;
    private final SecurityReportService securityService;

    private JLabel totalRisksVal;
    private JLabel criticalVal;
    private JLabel highVal;
    private JLabel depVulnVal;

    private JButton startAuditBtn;
    private JProgressBar progressBar;
    private JLabel statusLabel;

    private DefaultTableModel secTableModel;
    private DefaultTableModel depTableModel;
    private List<SecurityIssue> currentSecIssues = new ArrayList<>();
    private List<DependencyVulnerability> currentDepVulns = new ArrayList<>();

    private CodeViewerPanel codeViewer;
    private JTextArea remediationArea;

    public SecurityFrame(Repository repository) {
        this.repository = repository;
        this.securityService = new SecurityReportService();

        setTitle("CodeGuard – Security & Dependency Vulnerability Scanner [" + repository.getRepositoryName() + "]");
        setSize(1180, 800);
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 10));
        mainPanel.setBackground(BG_DARK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        // Top Section: Nav + KPI + Control Bar
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setOpaque(false);

        topContainer.add(createNavBar());
        topContainer.add(Box.createVerticalStrut(10));
        topContainer.add(createKpiCards());
        topContainer.add(Box.createVerticalStrut(10));
        topContainer.add(createControlBar());

        mainPanel.add(topContainer, BorderLayout.NORTH);

        // Center: Tabbed Pane (Source Security vs Dependencies)
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(CARD_BG);
        tabs.setForeground(TEXT_PRIMARY);

        tabs.addTab("🛡️ Source Code Vulnerabilities", createSourceSecurityTab());
        tabs.addTab("📦 Dependency Vulnerabilities (CVEs)", createDependencyTab());

        mainPanel.add(tabs, BorderLayout.CENTER);
        setContentPane(mainPanel);

        // Load any previously persisted findings
        loadPersistedFindings();
    }

    private JPanel createNavBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);

        JButton backBtn = new JButton("← Back");
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        backBtn.addActionListener(e -> dispose());

        JLabel title = new JLabel("Security & Dependency Scanner: " + repository.getRepositoryName());
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(TEXT_PRIMARY);

        left.add(backBtn);
        left.add(title);
        bar.add(left, BorderLayout.WEST);
        return bar;
    }

    private JPanel createKpiCards() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 12, 0));
        grid.setOpaque(false);
        grid.setPreferredSize(new Dimension(Integer.MAX_VALUE, 70));

        totalRisksVal = new JLabel("0");
        criticalVal = new JLabel("0");
        highVal = new JLabel("0");
        depVulnVal = new JLabel("0");

        grid.add(createCard("Total Security Risks", totalRisksVal, TEXT_PRIMARY));
        grid.add(createCard("Critical Severity", criticalVal, ACCENT_RED));
        grid.add(createCard("High Severity", highVal, new Color(240, 136, 62)));
        grid.add(createCard("Dependency CVEs", depVulnVal, ACCENT_BLUE));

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

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);

        startAuditBtn = new JButton("🛡️ Run Security Audit");
        startAuditBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        startAuditBtn.setForeground(Color.WHITE);
        startAuditBtn.setBackground(ACCENT_RED);
        startAuditBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        startAuditBtn.addActionListener(e -> executeAudit());

        left.add(startAuditBtn);

        JPanel center = new JPanel(new BorderLayout(8, 0));
        center.setOpaque(false);

        statusLabel = new JLabel("Ready. Click 'Run Security Audit' to check code secrets, SQLi, and dependencies.");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(TEXT_MUTED);

        progressBar = new JProgressBar(0, 100);
        progressBar.setPreferredSize(new Dimension(200, 18));
        progressBar.setStringPainted(true);

        center.add(statusLabel, BorderLayout.CENTER);
        center.add(progressBar, BorderLayout.EAST);

        bar.add(left, BorderLayout.WEST);
        bar.add(center, BorderLayout.CENTER);

        return bar;
    }

    private JPanel createSourceSecurityTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);

        String[] cols = {"Severity", "Category", "Title", "File", "Line"};
        secTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(secTableModel);
        table.setBackground(BG_DARK);
        table.setForeground(TEXT_PRIMARY);
        table.setRowHeight(26);
        table.getColumnModel().getColumn(0).setCellRenderer(new SeverityRenderer());

        codeViewer = new CodeViewerPanel();
        remediationArea = new JTextArea("Select a security issue to view file preview and remediation guidance.");
        remediationArea.setEditable(false);
        remediationArea.setLineWrap(true);
        remediationArea.setWrapStyleWord(true);
        remediationArea.setBackground(CARD_BG);
        remediationArea.setForeground(TEXT_PRIMARY);
        remediationArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        remediationArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < currentSecIssues.size()) {
                    SecurityIssue issue = currentSecIssues.get(row);
                    codeViewer.loadSourceFile(issue.getFilePath(), issue.getLineNumber());
                    remediationArea.setText("Remediation:\n" + issue.getRemediation() + "\n\nDescription:\n" + issue.getDescription());
                }
            }
        });

        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, codeViewer, new JScrollPane(remediationArea));
        rightSplit.setResizeWeight(0.65);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(table), rightSplit);
        split.setResizeWeight(0.5);

        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDependencyTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);

        String[] cols = {"Severity", "Dependency", "Current Version", "Vulnerability ID", "CVSS", "Recommended Fix"};
        depTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(depTableModel);
        table.setBackground(BG_DARK);
        table.setForeground(TEXT_PRIMARY);
        table.setRowHeight(26);
        table.getColumnModel().getColumn(0).setCellRenderer(new SeverityRenderer());

        JTextArea depDescArea = new JTextArea("Select a vulnerable dependency to view advisory details.");
        depDescArea.setEditable(false);
        depDescArea.setLineWrap(true);
        depDescArea.setWrapStyleWord(true);
        depDescArea.setBackground(CARD_BG);
        depDescArea.setForeground(TEXT_PRIMARY);
        depDescArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        depDescArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < currentDepVulns.size()) {
                    DependencyVulnerability v = currentDepVulns.get(row);
                    depDescArea.setText("Vulnerability: " + v.getVulnerabilityId() + "\n" +
                            "Affected: " + v.getAffectedVersionRange() + "\n" +
                            "Recommended: " + v.getRecommendedVersion() + "\n\n" +
                            "Description:\n" + v.getDescription());
                }
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), new JScrollPane(depDescArea));
        split.setResizeWeight(0.65);

        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void executeAudit() {
        startAuditBtn.setEnabled(false);
        progressBar.setValue(0);
        statusLabel.setText("Running security and dependency audit...");

        SwingWorker<SecurityAnalyzer.SecurityAnalysisResult, Integer> worker = new SwingWorker<>() {
            @Override
            protected SecurityAnalyzer.SecurityAnalysisResult doInBackground() {
                return securityService.runSecurityAudit(repository, (done, total) -> {
                    int percent = (total > 0) ? (done * 100 / total) : 0;
                    publish(percent);
                });
            }

            @Override
            protected void process(List<Integer> chunks) {
                if (!chunks.isEmpty()) {
                    int p = chunks.get(chunks.size() - 1);
                    progressBar.setValue(p);
                    progressBar.setString(p + "%");
                }
            }

            @Override
            protected void done() {
                startAuditBtn.setEnabled(true);
                progressBar.setValue(100);
                progressBar.setString("100%");
                try {
                    SecurityAnalyzer.SecurityAnalysisResult result = get();
                    displayResults(result.getSecurityIssues(), result.getDependencyVulnerabilities());
                    statusLabel.setText("Audit completed: " + result.getTotalRisks() + " security findings identified.");
                } catch (Exception e) {
                    statusLabel.setText("Audit failed: " + e.getMessage());
                    JOptionPane.showMessageDialog(SecurityFrame.this, "Audit Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
    }

    private void loadPersistedFindings() {
        try {
            List<SecurityIssue> s = securityService.getSecurityIssues(repository.getRepositoryId());
            List<DependencyVulnerability> d = securityService.getDependencyVulnerabilities(repository.getRepositoryId());
            if (!s.isEmpty() || !d.isEmpty()) {
                displayResults(s, d);
                statusLabel.setText("Loaded " + (s.size() + d.size()) + " previous findings from database.");
            }
        } catch (Exception ignored) {
        }
    }

    private void displayResults(List<SecurityIssue> secList, List<DependencyVulnerability> depList) {
        this.currentSecIssues = secList != null ? secList : new ArrayList<>();
        this.currentDepVulns = depList != null ? depList : new ArrayList<>();

        secTableModel.setRowCount(0);
        for (SecurityIssue s : currentSecIssues) {
            String shortFile = s.getFilePath();
            if (shortFile != null && shortFile.contains("/")) shortFile = shortFile.substring(shortFile.lastIndexOf('/') + 1);
            secTableModel.addRow(new Object[]{s.getSeverity(), s.getCategory(), s.getTitle(), shortFile, s.getLineNumber()});
        }

        depTableModel.setRowCount(0);
        for (DependencyVulnerability d : currentDepVulns) {
            depTableModel.addRow(new Object[]{d.getSeverity(), d.getDependencyName(), d.getCurrentVersion(), d.getVulnerabilityId(), d.getCvssScore(), d.getRecommendedVersion()});
        }

        int crit = 0, high = 0;
        for (SecurityIssue s : currentSecIssues) {
            if ("CRITICAL".equalsIgnoreCase(s.getSeverity())) crit++;
            else if ("HIGH".equalsIgnoreCase(s.getSeverity())) high++;
        }
        for (DependencyVulnerability d : currentDepVulns) {
            if ("CRITICAL".equalsIgnoreCase(d.getSeverity())) crit++;
            else if ("HIGH".equalsIgnoreCase(d.getSeverity())) high++;
        }

        totalRisksVal.setText(String.valueOf(currentSecIssues.size() + currentDepVulns.size()));
        criticalVal.setText(String.valueOf(crit));
        highVal.setText(String.valueOf(high));
        depVulnVal.setText(String.valueOf(currentDepVulns.size()));
    }

    private static class SeverityRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object val, boolean isSel, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, val, isSel, hasFocus, row, col);
            if (val != null) {
                setFont(getFont().deriveFont(Font.BOLD));
                String s = val.toString().toUpperCase();
                switch (s) {
                    case "CRITICAL" -> setForeground(ACCENT_RED);
                    case "HIGH" -> setForeground(new Color(240, 136, 62));
                    case "MEDIUM" -> setForeground(new Color(210, 153, 34));
                    default -> setForeground(ACCENT_BLUE);
                }
            }
            return c;
        }
    }
}
