package com.codeguard.ui;

import com.codeguard.ai.AIService;
import com.codeguard.cleaner.CodeCleaner;
import com.codeguard.cleaner.CodeDiffViewer;
import com.codeguard.dao.CodeFixDAO;
import com.codeguard.dao.IssueDAO;
import com.codeguard.model.CodeFix;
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
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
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
import java.awt.GridLayout;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Modern Swing UI for Automated Code Cleaning, Unified Diff Viewer,
 * Refactoring Recommendations, and Sandboxed Fix Validation.
 */
public class CleanerFrame extends JFrame {

    private static final Color BG_DARK = new Color(13, 17, 23);
    private static final Color CARD_BG = new Color(22, 27, 34);
    private static final Color TEXT_PRIMARY = new Color(201, 209, 217);
    private static final Color TEXT_MUTED = new Color(139, 148, 158);
    private static final Color BORDER_COLOR = new Color(48, 54, 61);
    private static final Color ACCENT_GREEN = new Color(46, 160, 67);
    private static final Color ACCENT_RED = new Color(248, 81, 73);
    private static final Color ACCENT_BLUE = new Color(88, 166, 255);
    private static final Color ACCENT_PURPLE = new Color(138, 75, 255);
    private static final Color DIFF_ADD_BG = new Color(16, 56, 32);
    private static final Color DIFF_DEL_BG = new Color(64, 20, 20);

    private final Repository repository;
    private final CodeCleaner cleaner;
    private final CodeFixDAO fixDAO;
    private final IssueDAO issueDAO;

    private DefaultTableModel fixesTableModel;
    private JTable fixesTable;
    private List<CodeFix> currentFixes = new ArrayList<>();

    private JTextArea diffTextArea;
    private JTextArea originalCodeArea;
    private JTextArea proposedCodeArea;
    private JLabel statusLabel;
    private JProgressBar progressBar;

    private JLabel totalFixesVal;
    private JLabel approvedVal;
    private JLabel validatedVal;

    public CleanerFrame(Repository repository) {
        this.repository = repository;
        this.cleaner = new CodeCleaner();
        this.fixDAO = cleaner.getFixDAO();
        this.issueDAO = new IssueDAO();

        setTitle("CodeGuard — Automated Code Cleaning & Refactoring [" + (repository != null ? repository.getName() : "Workspace") + "]");
        setSize(1240, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();
        loadExistingFixes();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top Panel: Header and KPI Summary
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(BG_DARK);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_DARK);

        JLabel titleLabel = new JLabel("Code Cleaning & Fix Validation Studio");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Review proposed refactoring, unified diffs, and safely validate code changes in .codeguard_sandbox/");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(TEXT_MUTED);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(BG_DARK);
        titleBox.add(titleLabel);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(subtitleLabel);

        // Control Buttons
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionsPanel.setBackground(BG_DARK);

        JButton generateProposalsBtn = createStyledButton("Propose Fixes", ACCENT_BLUE);
        JButton formatCodeBtn = createStyledButton("Format Code", ACCENT_PURPLE);
        JButton validateBtn = createStyledButton("Validate in Sandbox", ACCENT_GREEN);
        JButton refreshBtn = createStyledButton("Refresh", CARD_BG);

        generateProposalsBtn.addActionListener(e -> generateFixProposals());
        formatCodeBtn.addActionListener(e -> showFormatDialog());
        validateBtn.addActionListener(e -> validateSelectedFix());
        refreshBtn.addActionListener(e -> loadExistingFixes());

        actionsPanel.add(generateProposalsBtn);
        actionsPanel.add(formatCodeBtn);
        actionsPanel.add(validateBtn);
        actionsPanel.add(refreshBtn);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(actionsPanel, BorderLayout.EAST);

        // KPI Summary Cards
        JPanel kpiPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        kpiPanel.setBackground(BG_DARK);

        totalFixesVal = new JLabel("0");
        approvedVal = new JLabel("0");
        validatedVal = new JLabel("0");

        kpiPanel.add(createKpiCard("Total Proposed Fixes", totalFixesVal, ACCENT_BLUE));
        kpiPanel.add(createKpiCard("Approved Changes", approvedVal, ACCENT_GREEN));
        kpiPanel.add(createKpiCard("Sandbox Validated", validatedVal, ACCENT_PURPLE));

        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(kpiPanel, BorderLayout.SOUTH);

        root.add(topPanel, BorderLayout.NORTH);

        // Center SplitPane: Left Table, Right Diff/Code Viewers
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setBackground(BG_DARK);
        splitPane.setDividerLocation(520);
        splitPane.setContinuousLayout(true);
        splitPane.setBorder(null);

        // Left: Fixes Table Panel
        JPanel leftPanel = new JPanel(new BorderLayout(0, 8));
        leftPanel.setBackground(CARD_BG);
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        String[] cols = {"ID", "File", "Status", "Validation"};
        fixesTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        fixesTable = new JTable(fixesTableModel);
        fixesTable.setBackground(CARD_BG);
        fixesTable.setForeground(TEXT_PRIMARY);
        fixesTable.setGridColor(BORDER_COLOR);
        fixesTable.setRowHeight(28);
        fixesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fixesTable.getTableHeader().setBackground(BG_DARK);
        fixesTable.getTableHeader().setForeground(TEXT_MUTED);

        fixesTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        fixesTable.getColumnModel().getColumn(1).setPreferredWidth(230);
        fixesTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        fixesTable.getColumnModel().getColumn(3).setPreferredWidth(110);

        fixesTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(CARD_BG);
                    if (column == 2) {
                        String st = String.valueOf(value);
                        if ("APPROVED".equalsIgnoreCase(st)) c.setForeground(ACCENT_GREEN);
                        else if ("REJECTED".equalsIgnoreCase(st)) c.setForeground(ACCENT_RED);
                        else c.setForeground(TEXT_MUTED);
                    } else if (column == 3) {
                        String st = String.valueOf(value);
                        if ("VALIDATED".equalsIgnoreCase(st)) c.setForeground(ACCENT_GREEN);
                        else if ("FAILED_VALIDATION".equalsIgnoreCase(st)) c.setForeground(ACCENT_RED);
                        else c.setForeground(TEXT_MUTED);
                    } else {
                        c.setForeground(TEXT_PRIMARY);
                    }
                } else {
                    c.setBackground(new Color(30, 41, 59));
                    c.setForeground(Color.WHITE);
                }
                return c;
            }
        });

        fixesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = fixesTable.getSelectedRow();
                if (row >= 0 && row < currentFixes.size()) {
                    displayFixDetails(currentFixes.get(row));
                }
            }
        });

        JPanel tableActionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tableActionsPanel.setBackground(CARD_BG);

        JButton approveBtn = createStyledButton("Approve", ACCENT_GREEN);
        JButton rejectBtn = createStyledButton("Reject", ACCENT_RED);
        JButton aiSuggestBtn = createStyledButton("Ask AI to Refine", ACCENT_PURPLE);

        approveBtn.addActionListener(e -> updateStatusOfSelected("APPROVED"));
        rejectBtn.addActionListener(e -> updateStatusOfSelected("REJECTED"));
        aiSuggestBtn.addActionListener(e -> askAIToRefineSelected());

        tableActionsPanel.add(approveBtn);
        tableActionsPanel.add(rejectBtn);
        tableActionsPanel.add(aiSuggestBtn);

        leftPanel.add(new JScrollPane(fixesTable), BorderLayout.CENTER);
        leftPanel.add(tableActionsPanel, BorderLayout.SOUTH);

        // Right: Tabbed Diff and Code Viewer
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(CARD_BG);
        tabbedPane.setForeground(TEXT_PRIMARY);

        diffTextArea = createCodeArea();
        originalCodeArea = createCodeArea();
        proposedCodeArea = createCodeArea();

        tabbedPane.addTab("Unified Diff (+/-)", new JScrollPane(diffTextArea));

        JPanel sideBySidePanel = new JPanel(new GridLayout(1, 2, 8, 0));
        sideBySidePanel.setBackground(BG_DARK);

        JPanel origBox = new JPanel(new BorderLayout());
        origBox.setBackground(CARD_BG);
        JLabel origLbl = new JLabel(" Original Code");
        origLbl.setForeground(ACCENT_RED);
        origBox.add(origLbl, BorderLayout.NORTH);
        origBox.add(new JScrollPane(originalCodeArea), BorderLayout.CENTER);

        JPanel propBox = new JPanel(new BorderLayout());
        propBox.setBackground(CARD_BG);
        JLabel propLbl = new JLabel(" Proposed Refactored Code");
        propLbl.setForeground(ACCENT_GREEN);
        propBox.add(propLbl, BorderLayout.NORTH);
        propBox.add(new JScrollPane(proposedCodeArea), BorderLayout.CENTER);

        sideBySidePanel.add(origBox);
        sideBySidePanel.add(propBox);

        tabbedPane.addTab("Side-by-Side Comparison", sideBySidePanel);

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(tabbedPane);

        root.add(splitPane, BorderLayout.CENTER);

        // Bottom: Status and Progress Bar
        JPanel bottomBar = new JPanel(new BorderLayout(8, 0));
        bottomBar.setBackground(BG_DARK);

        statusLabel = new JLabel("Ready. All fix validations are safely executed in sandbox isolation.");
        statusLabel.setForeground(TEXT_MUTED);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        progressBar = new JProgressBar();
        progressBar.setPreferredSize(new Dimension(220, 16));
        progressBar.setVisible(false);

        bottomBar.add(statusLabel, BorderLayout.WEST);
        bottomBar.add(progressBar, BorderLayout.EAST);

        root.add(bottomBar, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JTextArea createCodeArea() {
        JTextArea area = new JTextArea();
        area.setBackground(CARD_BG);
        area.setForeground(TEXT_PRIMARY);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setCaretColor(TEXT_PRIMARY);
        area.setEditable(false);
        area.setTabSize(4);
        return area;
    }

    private JPanel createKpiCard(String label, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JLabel title = new JLabel(label);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        title.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(TEXT_PRIMARY);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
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

    private void displayFixDetails(CodeFix fix) {
        if (fix == null) return;
        diffTextArea.setText(fix.getDiffPatch() != null && !fix.getDiffPatch().isBlank() ?
                fix.getDiffPatch() : "// No diff generated yet");
        diffTextArea.setCaretPosition(0);

        originalCodeArea.setText(fix.getOriginalCode() != null ? fix.getOriginalCode() : "");
        originalCodeArea.setCaretPosition(0);

        proposedCodeArea.setText(fix.getProposedCode() != null ? fix.getProposedCode() : "");
        proposedCodeArea.setCaretPosition(0);
    }

    private void updateKPIs() {
        int total = currentFixes.size();
        long approved = currentFixes.stream().filter(f -> "APPROVED".equalsIgnoreCase(f.getStatus())).count();
        long validated = currentFixes.stream().filter(f -> "VALIDATED".equalsIgnoreCase(f.getValidationStatus())).count();

        totalFixesVal.setText(String.valueOf(total));
        approvedVal.setText(String.valueOf(approved));
        validatedVal.setText(String.valueOf(validated));
    }

    private void loadExistingFixes() {
        if (repository == null) return;
        int repoId = repository.getRepositoryId();

        SwingWorker<List<CodeFix>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<CodeFix> doInBackground() {
                return cleaner.getFixesForRepository(repoId);
            }

            @Override
            protected void done() {
                try {
                    currentFixes = get();
                    fixesTableModel.setRowCount(0);
                    for (CodeFix f : currentFixes) {
                        String shortFile = f.getFilePath() != null ? new File(f.getFilePath()).getName() : "Unknown.java";
                        fixesTableModel.addRow(new Object[]{
                                f.getFixId(),
                                shortFile,
                                f.getStatus() != null ? f.getStatus() : "PENDING",
                                f.getValidationStatus() != null ? f.getValidationStatus() : "NOT_VALIDATED"
                        });
                    }
                    updateKPIs();
                    if (!currentFixes.isEmpty()) {
                        fixesTable.setRowSelectionInterval(0, 0);
                    }
                } catch (Exception e) {
                    statusLabel.setText("Error loading fixes: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void generateFixProposals() {
        if (repository == null) return;

        progressBar.setVisible(true);
        progressBar.setIndeterminate(true);
        statusLabel.setText("Scanning repository issues and synthesizing refactoring proposals...");

        SwingWorker<List<CodeFix>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<CodeFix> doInBackground() {
                try {
                    List<CodeIssue> issues = issueDAO.findByRepositoryId(repository.getRepositoryId());
                    return cleaner.generateProposals(repository, issues);
                } catch (Exception e) {
                    return new ArrayList<>();
                }
            }

            @Override
            protected void done() {
                progressBar.setVisible(false);
                statusLabel.setText("Generated fix proposals for detected repository issues.");
                loadExistingFixes();
            }
        };
        worker.execute();
    }

    private void validateSelectedFix() {
        int row = fixesTable.getSelectedRow();
        if (row < 0 || row >= currentFixes.size()) {
            JOptionPane.showMessageDialog(this, "Please select a fix to validate in sandbox.", "No Fix Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        CodeFix fix = currentFixes.get(row);
        progressBar.setVisible(true);
        progressBar.setIndeterminate(true);
        statusLabel.setText("Copying to .codeguard_sandbox/ and verifying syntax with JavaParser...");

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return cleaner.validateFix(repository, fix);
            }

            @Override
            protected void done() {
                progressBar.setVisible(false);
                try {
                    boolean success = get();
                    if (success) {
                        statusLabel.setText("Fix validated successfully! Verified clean Java syntax and issue resolution.");
                        JOptionPane.showMessageDialog(CleanerFrame.this,
                                "Fix successfully validated in sandbox!\nSyntax and structure verified with 0 compilation errors.",
                                "Sandbox Validation Succeeded", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        statusLabel.setText("Sandbox validation failed. Please check proposed syntax.");
                        JOptionPane.showMessageDialog(CleanerFrame.this,
                                "Sandbox validation failed.\nThe proposed code snippet caused syntax or parsing errors.",
                                "Validation Failed", JOptionPane.ERROR_MESSAGE);
                    }
                    loadExistingFixes();
                } catch (Exception e) {
                    statusLabel.setText("Validation error: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void updateStatusOfSelected(String newStatus) {
        int row = fixesTable.getSelectedRow();
        if (row < 0 || row >= currentFixes.size()) return;
        CodeFix fix = currentFixes.get(row);
        try {
            fixDAO.updateStatus(fix.getFixId(), newStatus);
            fix.setStatus(newStatus);
            fixesTableModel.setValueAt(newStatus, row, 2);
            updateKPIs();
            statusLabel.setText("Marked fix #" + fix.getFixId() + " as " + newStatus);
        } catch (Exception e) {
            statusLabel.setText("Failed to update status: " + e.getMessage());
        }
    }

    private void askAIToRefineSelected() {
        int row = fixesTable.getSelectedRow();
        if (row < 0 || row >= currentFixes.size()) {
            JOptionPane.showMessageDialog(this, "Select a fix to refine with AI.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        CodeFix fix = currentFixes.get(row);
        progressBar.setVisible(true);
        progressBar.setIndeterminate(true);
        statusLabel.setText("Requesting AI-optimized clean refactoring...");

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() {
                AIService ai = new AIService();
                String prompt = "Review this original code and refactor it to follow clean Core Java idioms:\n\n" +
                        fix.getOriginalCode();
                var resp = ai.generateContent(prompt);
                return resp.isSuccess() ? resp.getContent() : "AI suggestion unavailable: " + resp.getErrorMessage();
            }

            @Override
            protected void done() {
                progressBar.setVisible(false);
                try {
                    String suggestion = get();
                    proposedCodeArea.setText(suggestion);
                    CodeDiffViewer viewer = new CodeDiffViewer();
                    String newDiff = viewer.computeUnifiedDiff(fix.getOriginalCode(), suggestion, fix.getFilePath());
                    diffTextArea.setText(newDiff);

                    fix.setProposedCode(suggestion);
                    fix.setDiffPatch(newDiff);
                    fixDAO.updateProposedCode(fix.getFixId(), suggestion, newDiff);
                    statusLabel.setText("AI Refactoring suggestion applied to proposed code.");
                } catch (Exception e) {
                    statusLabel.setText("AI Error: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void showFormatDialog() {
        int row = fixesTable.getSelectedRow();
        String initialCode = (row >= 0 && row < currentFixes.size()) ?
                currentFixes.get(row).getOriginalCode() : "// Paste Java code to format...";

        JTextArea area = new JTextArea(initialCode, 15, 50);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        int res = JOptionPane.showConfirmDialog(this, new JScrollPane(area),
                "Format Java Code (Normalizes Indentation & Imports)", JOptionPane.OK_CANCEL_OPTION);

        if (res == JOptionPane.OK_OPTION) {
            String cleaned = cleaner.cleanSource(area.getText());
            proposedCodeArea.setText(cleaned);
            diffTextArea.setText(cleaner.getDiffViewer().computeUnifiedDiff(area.getText(), cleaned, "Formatted.java"));
            statusLabel.setText("Source code formatted and loaded into preview.");
        }
    }
}
