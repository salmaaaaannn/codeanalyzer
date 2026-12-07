package com.codeguard.ui;

import com.codeguard.ai.AIReportGenerator;
import com.codeguard.ai.AIResponse;
import com.codeguard.dao.CoverageDAO;
import com.codeguard.dao.IssueDAO;
import com.codeguard.dao.SecurityIssueDAO;
import com.codeguard.model.CodeIssue;
import com.codeguard.model.CoverageReport;
import com.codeguard.model.ReportRecord;
import com.codeguard.model.Repository;
import com.codeguard.model.SecurityIssue;
import com.codeguard.report.QualityScoreCalculator.ScoreBreakdown;
import com.codeguard.report.ReportService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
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
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Modern Swing Dashboard for Quality Health Scoring, PDF/CSV Report Generation,
 * History Tracking, and AI Executive Summaries.
 */
public class ReportsFrame extends JFrame {

    private static final Color BG_DARK = new Color(13, 17, 23);
    private static final Color CARD_BG = new Color(22, 27, 34);
    private static final Color TEXT_PRIMARY = new Color(201, 209, 217);
    private static final Color TEXT_MUTED = new Color(139, 148, 158);
    private static final Color BORDER_COLOR = new Color(48, 54, 61);
    private static final Color ACCENT_GREEN = new Color(46, 160, 67);
    private static final Color ACCENT_RED = new Color(248, 81, 73);
    private static final Color ACCENT_BLUE = new Color(88, 166, 255);
    private static final Color ACCENT_PURPLE = new Color(138, 75, 255);
    private static final Color ACCENT_YELLOW = new Color(210, 153, 34);

    private final Repository repository;
    private final ReportService reportService;
    private final IssueDAO issueDAO;
    private final SecurityIssueDAO securityDAO;
    private final CoverageDAO coverageDAO;
    private final AIReportGenerator aiReportGen;

    private JLabel overallScoreVal;
    private JLabel letterGradeVal;
    private JProgressBar bugScoreBar;
    private JProgressBar qualityScoreBar;
    private JProgressBar secScoreBar;
    private JProgressBar testScoreBar;

    private DefaultTableModel reportsHistoryModel;
    private JTable reportsTable;
    private List<ReportRecord> currentReportRecords = new ArrayList<>();

    private JTextArea previewArea;
    private JTextArea aiSummaryArea;
    private JLabel statusLabel;
    private JProgressBar actionProgress;

    private List<CodeIssue> cachedIssues = new ArrayList<>();
    private List<SecurityIssue> cachedSecIssues = new ArrayList<>();
    private ScoreBreakdown currentScoreBreakdown;

    public ReportsFrame(Repository repository) {
        this.repository = repository;
        this.reportService = new ReportService();
        this.issueDAO = new IssueDAO();
        this.securityDAO = new SecurityIssueDAO();
        this.coverageDAO = new CoverageDAO();
        this.aiReportGen = new AIReportGenerator();

        setTitle("CodeGuard — Quality Score & Audit Reports [" + (repository != null ? repository.getName() : "Workspace") + "]");
        setSize(1240, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();
        loadDataAndComputeScore();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top Panel: Header & Quality Score Card
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(BG_DARK);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_DARK);

        JLabel titleLabel = new JLabel("Audit Reports & Repository Health Index");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Export pure Core Java PDF audit reports, CSV defect matrices, and generate AI executive assessments");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(TEXT_MUTED);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(BG_DARK);
        titleBox.add(titleLabel);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(subtitleLabel);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionsPanel.setBackground(BG_DARK);

        JButton exportPdfBtn = createStyledButton("Generate PDF Report", ACCENT_GREEN);
        JButton exportCsvBtn = createStyledButton("Export CSV", ACCENT_BLUE);
        JButton aiSummaryBtn = createStyledButton("Generate AI Assessment", ACCENT_PURPLE);
        JButton refreshBtn = createStyledButton("Refresh", CARD_BG);

        exportPdfBtn.addActionListener(e -> generatePdfReport());
        exportCsvBtn.addActionListener(e -> generateCsvReport());
        aiSummaryBtn.addActionListener(e -> generateAIAssessment());
        refreshBtn.addActionListener(e -> loadDataAndComputeScore());

        actionsPanel.add(exportPdfBtn);
        actionsPanel.add(exportCsvBtn);
        actionsPanel.add(aiSummaryBtn);
        actionsPanel.add(refreshBtn);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(actionsPanel, BorderLayout.EAST);

        // Quality Score Breakdown Banner
        JPanel scoreBanner = createScoreBanner();

        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(scoreBanner, BorderLayout.SOUTH);

        root.add(topPanel, BorderLayout.NORTH);

        // Center: SplitPane with Report History on Left, Preview / AI Summary on Right
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setBackground(BG_DARK);
        splitPane.setDividerLocation(480);
        splitPane.setContinuousLayout(true);
        splitPane.setBorder(null);

        // Left: Report History Table
        JPanel leftPanel = new JPanel(new BorderLayout(0, 8));
        leftPanel.setBackground(CARD_BG);
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        JLabel historyTitle = new JLabel("Audit Report History");
        historyTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        historyTitle.setForeground(TEXT_PRIMARY);
        leftPanel.add(historyTitle, BorderLayout.NORTH);

        String[] cols = {"ID", "Type", "Format", "Score", "Created"};
        reportsHistoryModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        reportsTable = new JTable(reportsHistoryModel);
        reportsTable.setBackground(CARD_BG);
        reportsTable.setForeground(TEXT_PRIMARY);
        reportsTable.setGridColor(BORDER_COLOR);
        reportsTable.setRowHeight(26);
        reportsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reportsTable.getTableHeader().setBackground(BG_DARK);
        reportsTable.getTableHeader().setForeground(TEXT_MUTED);

        reportsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = reportsTable.getSelectedRow();
                if (r >= 0 && r < currentReportRecords.size()) {
                    showReportDetails(currentReportRecords.get(r));
                }
            }
        });

        leftPanel.add(new JScrollPane(reportsTable), BorderLayout.CENTER);

        // Right: Tabbed Preview & AI Executive Summary
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(CARD_BG);
        tabbedPane.setForeground(TEXT_PRIMARY);

        previewArea = new JTextArea();
        previewArea.setBackground(CARD_BG);
        previewArea.setForeground(TEXT_PRIMARY);
        previewArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        previewArea.setEditable(false);
        previewArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        aiSummaryArea = new JTextArea();
        aiSummaryArea.setBackground(CARD_BG);
        aiSummaryArea.setForeground(new Color(220, 225, 255));
        aiSummaryArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        aiSummaryArea.setLineWrap(true);
        aiSummaryArea.setWrapStyleWord(true);
        aiSummaryArea.setEditable(false);
        aiSummaryArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tabbedPane.addTab("Report Document Preview", new JScrollPane(previewArea));
        tabbedPane.addTab("AI Executive Summary", new JScrollPane(aiSummaryArea));

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(tabbedPane);

        root.add(splitPane, BorderLayout.CENTER);

        // Bottom status
        JPanel bottomBar = new JPanel(new BorderLayout(8, 0));
        bottomBar.setBackground(BG_DARK);

        statusLabel = new JLabel("Ready.");
        statusLabel.setForeground(TEXT_MUTED);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        actionProgress = new JProgressBar();
        actionProgress.setPreferredSize(new Dimension(220, 16));
        actionProgress.setVisible(false);

        bottomBar.add(statusLabel, BorderLayout.WEST);
        bottomBar.add(actionProgress, BorderLayout.EAST);

        root.add(bottomBar, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel createScoreBanner() {
        JPanel banner = new JPanel(new BorderLayout(15, 0));
        banner.setBackground(CARD_BG);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        // Big Score on Left
        JPanel scoreBox = new JPanel();
        scoreBox.setLayout(new BoxLayout(scoreBox, BoxLayout.Y_AXIS));
        scoreBox.setBackground(CARD_BG);

        JLabel scoreTitle = new JLabel("HEALTH SCORE");
        scoreTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        scoreTitle.setForeground(TEXT_MUTED);

        overallScoreVal = new JLabel("100.0");
        overallScoreVal.setFont(new Font("Segoe UI", Font.BOLD, 32));
        overallScoreVal.setForeground(ACCENT_GREEN);

        letterGradeVal = new JLabel("GRADE: A");
        letterGradeVal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        letterGradeVal.setForeground(ACCENT_GREEN);

        scoreBox.add(scoreTitle);
        scoreBox.add(overallScoreVal);
        scoreBox.add(letterGradeVal);

        banner.add(scoreBox, BorderLayout.WEST);

        // 4 Dimension Progress Bars in Center
        JPanel barsPanel = new JPanel(new GridLayout(2, 2, 16, 8));
        barsPanel.setBackground(CARD_BG);

        bugScoreBar = createSubScoreBar(30);
        qualityScoreBar = createSubScoreBar(25);
        secScoreBar = createSubScoreBar(25);
        testScoreBar = createSubScoreBar(20);

        barsPanel.add(wrapBar("Bugs & Defects (Max 30)", bugScoreBar, ACCENT_RED));
        barsPanel.add(wrapBar("Code Quality (Max 25)", qualityScoreBar, ACCENT_BLUE));
        barsPanel.add(wrapBar("Security & CVEs (Max 25)", secScoreBar, ACCENT_YELLOW));
        barsPanel.add(wrapBar("Test Coverage (Max 20)", testScoreBar, ACCENT_PURPLE));

        banner.add(barsPanel, BorderLayout.CENTER);
        return banner;
    }

    private JPanel wrapBar(String title, JProgressBar bar, Color barColor) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setBackground(CARD_BG);
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(TEXT_MUTED);
        bar.setForeground(barColor);
        p.add(lbl, BorderLayout.NORTH);
        p.add(bar, BorderLayout.CENTER);
        return p;
    }

    private JProgressBar createSubScoreBar(int max) {
        JProgressBar bar = new JProgressBar(0, max);
        bar.setValue(max);
        bar.setStringPainted(true);
        bar.setBackground(BG_DARK);
        bar.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        return bar;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        return btn;
    }

    private void loadDataAndComputeScore() {
        if (repository == null) return;

        actionProgress.setVisible(true);
        actionProgress.setIndeterminate(true);
        statusLabel.setText("Computing normalized quality score and loading report records...");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                try {
                    cachedIssues = issueDAO.findByRepositoryId(repository.getRepositoryId());
                } catch (Exception e) {
                    cachedIssues = new ArrayList<>();
                }

                try {
                    cachedSecIssues = securityDAO.findByRepositoryId(repository.getRepositoryId());
                } catch (Exception e) {
                    cachedSecIssues = new ArrayList<>();
                }

                double coverage = 0.0;
                try {
                    var repOpt = coverageDAO.findLatestByRepositoryId(repository.getRepositoryId());
                    if (repOpt.isPresent()) {
                        coverage = repOpt.get().getLineCoveragePercent();
                    }
                } catch (Exception ignored) {
                }

                currentScoreBreakdown = reportService.computeScore(cachedIssues, cachedSecIssues, coverage);
                currentReportRecords = reportService.getReportsForRepository(repository.getRepositoryId());
                return null;
            }

            @Override
            protected void done() {
                actionProgress.setVisible(false);
                statusLabel.setText("Quality score computed.");
                updateScoreUI(currentScoreBreakdown);
                populateReportsHistory();
            }
        };
        worker.execute();
    }

    private void updateScoreUI(ScoreBreakdown breakdown) {
        if (breakdown == null) return;

        overallScoreVal.setText(String.format("%.1f", breakdown.getTotalScore()));
        letterGradeVal.setText("GRADE: " + breakdown.getGrade());

        if (breakdown.getTotalScore() >= 80) {
            overallScoreVal.setForeground(ACCENT_GREEN);
            letterGradeVal.setForeground(ACCENT_GREEN);
        } else if (breakdown.getTotalScore() >= 60) {
            overallScoreVal.setForeground(ACCENT_YELLOW);
            letterGradeVal.setForeground(ACCENT_YELLOW);
        } else {
            overallScoreVal.setForeground(ACCENT_RED);
            letterGradeVal.setForeground(ACCENT_RED);
        }

        bugScoreBar.setValue((int) Math.round(breakdown.getBugScore()));
        bugScoreBar.setString(String.format("%.1f / 30", breakdown.getBugScore()));

        qualityScoreBar.setValue((int) Math.round(breakdown.getQualityScore()));
        qualityScoreBar.setString(String.format("%.1f / 25", breakdown.getQualityScore()));

        secScoreBar.setValue((int) Math.round(breakdown.getSecurityScore()));
        secScoreBar.setString(String.format("%.1f / 25", breakdown.getSecurityScore()));

        testScoreBar.setValue((int) Math.round(breakdown.getTestScore()));
        testScoreBar.setString(String.format("%.1f / 20", breakdown.getTestScore()));
    }

    private void populateReportsHistory() {
        reportsHistoryModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        for (ReportRecord r : currentReportRecords) {
            String dateStr = r.getCreatedAt() != null ? sdf.format(r.getCreatedAt()) : "Recently";
            reportsHistoryModel.addRow(new Object[]{
                    r.getReportId(),
                    r.getReportType(),
                    r.getFormat(),
                    String.format("%.1f", r.getQualityScore()),
                    dateStr
            });
        }
        if (!currentReportRecords.isEmpty()) {
            reportsTable.setRowSelectionInterval(0, 0);
        }
    }

    private void showReportDetails(ReportRecord record) {
        if (record == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(record.getReportType()).append(" (").append(record.getFormat()).append(") ===\n");
        sb.append("File: ").append(record.getFileName()).append("\n");
        sb.append("Path: ").append(record.getFilePath()).append("\n");
        sb.append("Quality Score: ").append(record.getQualityScore()).append("\n\n");
        sb.append("Summary:\n").append(record.getSummary()).append("\n\n");

        if (record.getFilePath() != null && Files.exists(Path.of(record.getFilePath()))) {
            try {
                if ("CSV".equalsIgnoreCase(record.getFormat())) {
                    sb.append("--- Content Preview ---\n");
                    sb.append(Files.readString(Path.of(record.getFilePath())));
                } else {
                    sb.append("[PDF Document saved successfully at: ").append(record.getFilePath()).append("]");
                }
            } catch (Exception ignored) {
            }
        }

        previewArea.setText(sb.toString());
        previewArea.setCaretPosition(0);
    }

    private void generatePdfReport() {
        if (repository == null) return;

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(repository.getName() + "_CodeGuard_Audit_Report.pdf"));
        fc.setFileFilter(new FileNameExtensionFilter("PDF Documents (*.pdf)", "pdf"));
        int res = fc.showSaveDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) return;

        File chosen = fc.getSelectedFile();
        if (!chosen.getName().toLowerCase().endsWith(".pdf")) {
            chosen = new File(chosen.getAbsolutePath() + ".pdf");
        }
        final File finalFile = chosen;

        actionProgress.setVisible(true);
        actionProgress.setIndeterminate(true);
        statusLabel.setText("Compiling pure Core Java PDF 1.4 report...");

        SwingWorker<ReportRecord, Void> worker = new SwingWorker<>() {
            @Override
            protected ReportRecord doInBackground() throws Exception {
                return reportService.exportPdfReport(
                        repository,
                        repository.getUserId(),
                        currentScoreBreakdown,
                        cachedIssues,
                        cachedSecIssues,
                        finalFile.toPath()
                );
            }

            @Override
            protected void done() {
                actionProgress.setVisible(false);
                try {
                    ReportRecord saved = get();
                    statusLabel.setText("PDF report exported successfully to: " + finalFile.getName());
                    JOptionPane.showMessageDialog(ReportsFrame.this,
                            "PDF report generated successfully!\nLocation: " + finalFile.getAbsolutePath(),
                            "Report Exported", JOptionPane.INFORMATION_MESSAGE);
                    loadDataAndComputeScore();
                } catch (Exception e) {
                    statusLabel.setText("Failed to export PDF: " + e.getMessage());
                    JOptionPane.showMessageDialog(ReportsFrame.this, "Export Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void generateCsvReport() {
        if (repository == null) return;

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(repository.getName() + "_findings.csv"));
        fc.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        int res = fc.showSaveDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) return;

        File chosen = fc.getSelectedFile();
        if (!chosen.getName().toLowerCase().endsWith(".csv")) {
            chosen = new File(chosen.getAbsolutePath() + ".csv");
        }
        final File finalFile = chosen;

        actionProgress.setVisible(true);
        actionProgress.setIndeterminate(true);
        statusLabel.setText("Exporting findings to CSV...");

        SwingWorker<ReportRecord, Void> worker = new SwingWorker<>() {
            @Override
            protected ReportRecord doInBackground() throws Exception {
                return reportService.exportCsvReport(
                        repository,
                        repository.getUserId(),
                        cachedIssues,
                        finalFile.toPath()
                );
            }

            @Override
            protected void done() {
                actionProgress.setVisible(false);
                try {
                    get();
                    statusLabel.setText("CSV findings exported to: " + finalFile.getName());
                    JOptionPane.showMessageDialog(ReportsFrame.this,
                            "CSV exported successfully!\nLocation: " + finalFile.getAbsolutePath(),
                            "Exported", JOptionPane.INFORMATION_MESSAGE);
                    loadDataAndComputeScore();
                } catch (Exception e) {
                    statusLabel.setText("Error exporting CSV: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void generateAIAssessment() {
        if (repository == null) return;

        actionProgress.setVisible(true);
        actionProgress.setIndeterminate(true);
        statusLabel.setText("Querying AI for executive codebase health assessment...");

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() {
                double score = currentScoreBreakdown != null ? currentScoreBreakdown.getTotalScore() : 85.0;
                int bugs = cachedIssues.size();
                int sec = cachedSecIssues.size();
                int cov = currentScoreBreakdown != null ? (int) Math.round(currentScoreBreakdown.getTestScore() * 5.0) : 0;

                AIResponse resp = aiReportGen.generateExecutiveSummary(repository.getName(), bugs, sec, cov, score);
                if (resp.isSuccess()) {
                    return resp.getContent();
                } else {
                    return "AI Executive Summary Unavailable: " + resp.getErrorMessage() +
                            "\n\nNote: Core static analysis, PDF exports, and metrics work 100% offline without AI.";
                }
            }

            @Override
            protected void done() {
                actionProgress.setVisible(false);
                try {
                    String res = get();
                    aiSummaryArea.setText(res);
                    aiSummaryArea.setCaretPosition(0);
                    statusLabel.setText("AI Executive assessment generated.");
                } catch (Exception e) {
                    statusLabel.setText("AI Error: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }
}
