package com.codeguard.ui;

import com.codeguard.ai.AIService;
import com.codeguard.model.CoverageReport;
import com.codeguard.model.Repository;
import com.codeguard.model.TestCase;
import com.codeguard.testing.TestResultAnalyzer;
import com.codeguard.testing.TestValidationService;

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
import javax.swing.JTextField;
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
 * Modern Swing Dashboard for Black Box Testing, AI Test Generation, and JaCoCo Coverage.
 */
public class TestingFrame extends JFrame {

    private static final Color BG_DARK = new Color(13, 17, 23);
    private static final Color CARD_BG = new Color(22, 27, 34);
    private static final Color TEXT_PRIMARY = new Color(201, 209, 217);
    private static final Color TEXT_MUTED = new Color(139, 148, 158);
    private static final Color BORDER_COLOR = new Color(48, 54, 61);
    private static final Color ACCENT_GREEN = new Color(46, 160, 67);
    private static final Color ACCENT_RED = new Color(248, 81, 73);
    private static final Color ACCENT_BLUE = new Color(88, 166, 255);
    private static final Color ACCENT_PURPLE = new Color(138, 75, 255);

    private final Repository repository;
    private final TestValidationService testService;

    private JLabel totalTestsVal;
    private JLabel passRateVal;
    private JLabel lineCovVal;
    private JLabel branchCovVal;

    private JButton runTestsBtn;
    private JButton measureCovBtn;
    private JProgressBar progressBar;
    private JLabel statusLabel;

    private DefaultTableModel testTableModel;
    private List<TestCase> currentTests = new ArrayList<>();
    private JTextArea testDetailArea;

    // AI Generation Fields
    private JTextField targetClassField;
    private JTextField targetMethodField;
    private JTextArea aiGeneratedCodeArea;

    // Coverage Fields
    private JProgressBar lineCovBar;
    private JProgressBar branchCovBar;
    private JProgressBar methodCovBar;
    private JTextArea uncoveredMethodsArea;
    private JTextArea aiCovRecArea;

    public TestingFrame(Repository repository) {
        this.repository = repository;
        this.testService = new TestValidationService();

        setTitle("CodeGuard – Automated Testing & JaCoCo Coverage [" + repository.getRepositoryName() + "]");
        setSize(1180, 800);
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 10));
        mainPanel.setBackground(BG_DARK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        // Top Section: Nav + KPI + Controls
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setOpaque(false);

        topContainer.add(createNavBar());
        topContainer.add(Box.createVerticalStrut(10));
        topContainer.add(createKpiCards());
        topContainer.add(Box.createVerticalStrut(10));
        topContainer.add(createControlBar());

        mainPanel.add(topContainer, BorderLayout.NORTH);

        // Center: Tabbed Pane
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(CARD_BG);
        tabs.setForeground(TEXT_PRIMARY);

        tabs.addTab("🧪 Black Box Test Execution", createBlackBoxTab());
        tabs.addTab("🤖 AI Test Case Generator", createAITestGenTab());
        tabs.addTab("📊 White Box & JaCoCo Coverage", createCoverageTab());

        mainPanel.add(tabs, BorderLayout.CENTER);
        setContentPane(mainPanel);

        loadPersistedState();
    }

    private JPanel createNavBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);

        JButton backBtn = new JButton("← Back");
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        backBtn.addActionListener(e -> dispose());

        JLabel title = new JLabel("Testing & Coverage Engine: " + repository.getRepositoryName());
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

        totalTestsVal = new JLabel("0");
        passRateVal = new JLabel("0.0%");
        lineCovVal = new JLabel("0.0%");
        branchCovVal = new JLabel("0.0%");

        grid.add(createCard("Tests Executed", totalTestsVal, TEXT_PRIMARY));
        grid.add(createCard("Pass Rate", passRateVal, ACCENT_GREEN));
        grid.add(createCard("Line Coverage", lineCovVal, ACCENT_BLUE));
        grid.add(createCard("Branch Coverage", branchCovVal, ACCENT_PURPLE));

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

        runTestsBtn = new JButton("▶ Run Black Box Tests");
        runTestsBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        runTestsBtn.setForeground(Color.WHITE);
        runTestsBtn.setBackground(ACCENT_GREEN);
        runTestsBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        runTestsBtn.addActionListener(e -> executeBlackBoxTests());

        measureCovBtn = new JButton("📊 Measure Coverage");
        measureCovBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        measureCovBtn.setForeground(Color.WHITE);
        measureCovBtn.setBackground(ACCENT_BLUE);
        measureCovBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        measureCovBtn.addActionListener(e -> executeCoverageAnalysis());

        left.add(runTestsBtn);
        left.add(measureCovBtn);

        JPanel center = new JPanel(new BorderLayout(8, 0));
        center.setOpaque(false);

        statusLabel = new JLabel("Ready to generate and execute boundary / equivalence tests.");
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

    private JPanel createBlackBoxTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);

        String[] cols = {"Status", "Class", "Method", "Test Name", "Execution Time (ms)", "Input"};
        testTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(testTableModel);
        table.setBackground(BG_DARK);
        table.setForeground(TEXT_PRIMARY);
        table.setRowHeight(26);
        table.getColumnModel().getColumn(0).setCellRenderer(new TestStatusRenderer());

        testDetailArea = new JTextArea("Select a test case to view execution details, assertion comparison, and code.");
        testDetailArea.setEditable(false);
        testDetailArea.setLineWrap(true);
        testDetailArea.setWrapStyleWord(true);
        testDetailArea.setBackground(CARD_BG);
        testDetailArea.setForeground(TEXT_PRIMARY);
        testDetailArea.setFont(new Font("JetBrains Mono", Font.PLAIN, 12));
        testDetailArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < currentTests.size()) {
                    TestCase tc = currentTests.get(row);
                    testDetailArea.setText(
                            "Test Name: " + tc.getTestName() + "\n" +
                            "Target: " + tc.getTargetClass() + "." + tc.getTargetMethod() + "()\n" +
                            "Status: " + tc.getTestStatus() + " (" + tc.getExecutionTimeMs() + "ms)\n" +
                            "Inputs: " + tc.getInputParameters() + "\n" +
                            "Expected: " + tc.getExpectedResult() + "\n" +
                            "Actual: " + tc.getActualResult() + "\n\n" +
                            "Generated Test Code:\n" + tc.getTestCode()
                    );
                }
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(table), new JScrollPane(testDetailArea));
        split.setResizeWeight(0.65);

        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAITestGenTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel topInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topInput.setOpaque(false);

        JLabel classLbl = new JLabel("Target Class:");
        classLbl.setForeground(TEXT_PRIMARY);
        targetClassField = new JTextField("UserService", 14);

        JLabel methodLbl = new JLabel("Target Method:");
        methodLbl.setForeground(TEXT_PRIMARY);
        targetMethodField = new JTextField("authenticateUser", 14);

        JButton generateBtn = new JButton("🤖 Generate JUnit 5 Test with AI");
        generateBtn.setBackground(ACCENT_PURPLE);
        generateBtn.setForeground(Color.WHITE);
        generateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        generateBtn.addActionListener(e -> generateAITest());

        topInput.add(classLbl);
        topInput.add(targetClassField);
        topInput.add(methodLbl);
        topInput.add(targetMethodField);
        topInput.add(generateBtn);

        panel.add(topInput, BorderLayout.NORTH);

        aiGeneratedCodeArea = new JTextArea();
        aiGeneratedCodeArea.setEditable(false);
        aiGeneratedCodeArea.setBackground(BG_DARK);
        aiGeneratedCodeArea.setForeground(TEXT_PRIMARY);
        aiGeneratedCodeArea.setFont(new Font("JetBrains Mono", Font.PLAIN, 12));
        aiGeneratedCodeArea.setText("// Enter class and method name above, then click 'Generate JUnit 5 Test with AI'.\n" +
                "// The AI assistant will understand method signatures and provide positive, negative, and edge-case unit tests.");

        JScrollPane scroll = new JScrollPane(aiGeneratedCodeArea);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCoverageTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setOpaque(false);

        JPanel metricsCard = new JPanel(new GridLayout(3, 2, 12, 8));
        metricsCard.setBackground(CARD_BG);
        metricsCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        lineCovBar = createMetricProgressBar(ACCENT_BLUE);
        branchCovBar = createMetricProgressBar(ACCENT_PURPLE);
        methodCovBar = createMetricProgressBar(ACCENT_GREEN);

        metricsCard.add(createBarRow("Line Coverage:", lineCovBar));
        metricsCard.add(createBarRow("Branch Coverage:", branchCovBar));
        metricsCard.add(createBarRow("Method Coverage:", methodCovBar));

        panel.add(metricsCard, BorderLayout.NORTH);

        JPanel bottomArea = new JPanel(new GridLayout(1, 2, 12, 0));
        bottomArea.setOpaque(false);

        uncoveredMethodsArea = new JTextArea("Uncovered Methods:\n(Run coverage analysis to discover uncovered code paths)");
        uncoveredMethodsArea.setEditable(false);
        uncoveredMethodsArea.setLineWrap(true);
        uncoveredMethodsArea.setWrapStyleWord(true);
        uncoveredMethodsArea.setBackground(CARD_BG);
        uncoveredMethodsArea.setForeground(TEXT_PRIMARY);
        uncoveredMethodsArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        uncoveredMethodsArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        aiCovRecArea = new JTextArea("AI Recommendations to Improve Coverage:\n(Suggestions will populate after coverage evaluation)");
        aiCovRecArea.setEditable(false);
        aiCovRecArea.setLineWrap(true);
        aiCovRecArea.setWrapStyleWord(true);
        aiCovRecArea.setBackground(CARD_BG);
        aiCovRecArea.setForeground(TEXT_PRIMARY);
        aiCovRecArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        aiCovRecArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        bottomArea.add(new JScrollPane(uncoveredMethodsArea));
        bottomArea.add(new JScrollPane(aiCovRecArea));

        panel.add(bottomArea, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBarRow(String label, JProgressBar bar) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(TEXT_PRIMARY);
        row.add(lbl, BorderLayout.WEST);
        row.add(bar, BorderLayout.CENTER);
        return row;
    }

    private JProgressBar createMetricProgressBar(Color fg) {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        bar.setValue(0);
        bar.setForeground(fg);
        bar.setBackground(BG_DARK);
        return bar;
    }

    private void executeBlackBoxTests() {
        runTestsBtn.setEnabled(false);
        progressBar.setValue(0);
        statusLabel.setText("Executing Black Box boundary & equivalence tests...");

        SwingWorker<List<TestCase>, Integer> worker = new SwingWorker<>() {
            @Override
            protected List<TestCase> doInBackground() {
                return testService.runBlackBoxSuite(repository, (done, total) -> {
                    int p = total > 0 ? (done * 100 / total) : 0;
                    publish(p);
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
                runTestsBtn.setEnabled(true);
                progressBar.setValue(100);
                progressBar.setString("100%");
                try {
                    List<TestCase> cases = get();
                    displayTestResults(cases);
                    statusLabel.setText("Completed " + cases.size() + " test scenarios successfully.");
                } catch (Exception e) {
                    statusLabel.setText("Testing failed: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void executeCoverageAnalysis() {
        measureCovBtn.setEnabled(false);
        statusLabel.setText("Evaluating White Box & JaCoCo coverage...");

        SwingWorker<CoverageReport, Void> worker = new SwingWorker<>() {
            @Override
            protected CoverageReport doInBackground() {
                return testService.runCoverageSuite(repository, currentTests.size());
            }

            @Override
            protected void done() {
                measureCovBtn.setEnabled(true);
                try {
                    CoverageReport cr = get();
                    displayCoverageResults(cr);
                    statusLabel.setText("Coverage analysis complete. Line Coverage: " + cr.getLineCoverage() + "%");
                } catch (Exception e) {
                    statusLabel.setText("Coverage analysis failed: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void generateAITest() {
        String clazz = targetClassField.getText().trim();
        String method = targetMethodField.getText().trim();
        if (clazz.isEmpty() || method.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both class and method names.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        aiGeneratedCodeArea.setText("Generating candidate JUnit 5 test suite for " + clazz + "." + method + "()...");
        AIService ai = AIService.getInstance();

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() {
                if (!ai.isConfigured()) {
                    return "// [Offline Mode] Candidate JUnit 5 Test Suite for " + clazz + "." + method + "\n\n" +
                            "import org.junit.jupiter.api.Test;\n" +
                            "import org.junit.jupiter.api.DisplayName;\n" +
                            "import static org.junit.jupiter.api.Assertions.*;\n\n" +
                            "class " + clazz + "Test {\n\n" +
                            "    @Test\n" +
                            "    @DisplayName(\"Should succeed on valid boundary input\")\n" +
                            "    void test" + method + "_PositiveScenario() {\n" +
                            "        " + clazz + " service = new " + clazz + "();\n" +
                            "        assertDoesNotThrow(() -> service." + method + "());\n" +
                            "    }\n\n" +
                            "    @Test\n" +
                            "    @DisplayName(\"Should throw IllegalArgumentException on null input\")\n" +
                            "    void test" + method + "_NegativeNullInput() {\n" +
                            "        " + clazz + " service = new " + clazz + "();\n" +
                            "        // assertThrows(IllegalArgumentException.class, () -> service." + method + "(null));\n" +
                            "    }\n" +
                            "}";
                }
                var res = ai.explainBug(new com.codeguard.model.CodeIssue("TEST_GEN", "TEST", "INFO", "Test Generation", "Generate tests", clazz, 1, ""),
                        "public void " + method + "()");
                return res.getContent();
            }

            @Override
            protected void done() {
                try {
                    aiGeneratedCodeArea.setText(get());
                } catch (Exception e) {
                    aiGeneratedCodeArea.setText("// Error generating tests: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void loadPersistedState() {
        try {
            List<TestCase> list = testService.getExecutedTests(repository.getRepositoryId());
            if (!list.isEmpty()) {
                displayTestResults(list);
            }
            testService.getLatestCoverage(repository.getRepositoryId()).ifPresent(this::displayCoverageResults);
        } catch (Exception ignored) {
        }
    }

    private void displayTestResults(List<TestCase> cases) {
        this.currentTests = cases != null ? cases : new ArrayList<>();
        testTableModel.setRowCount(0);

        for (TestCase tc : currentTests) {
            testTableModel.addRow(new Object[]{
                    tc.getTestStatus(),
                    tc.getTargetClass(),
                    tc.getTargetMethod(),
                    tc.getTestName(),
                    tc.getExecutionTimeMs(),
                    tc.getInputParameters()
            });
        }

        TestResultAnalyzer.TestExecutionSummary summary = testService.getBlackBoxTester().summarize(currentTests);
        totalTestsVal.setText(String.valueOf(summary.getTotal()));
        passRateVal.setText(summary.getPassRate() + "%");
    }

    private void displayCoverageResults(CoverageReport cr) {
        if (cr == null) return;
        lineCovVal.setText(cr.getLineCoverage() + "%");
        branchCovVal.setText(cr.getBranchCoverage() + "%");

        lineCovBar.setValue((int) cr.getLineCoverage());
        lineCovBar.setString(cr.getLineCoverage() + "%");

        branchCovBar.setValue((int) cr.getBranchCoverage());
        branchCovBar.setString(cr.getBranchCoverage() + "%");

        methodCovBar.setValue((int) cr.getMethodCoverage());
        methodCovBar.setString(cr.getMethodCoverage() + "%");

        uncoveredMethodsArea.setText("Uncovered Methods:\n" +
                (cr.getUncoveredMethods() != null ? cr.getUncoveredMethods() : "All methods covered."));
        aiCovRecArea.setText("AI Coverage Recommendations:\n" +
                (cr.getAiRecommendations() != null ? cr.getAiRecommendations() : "No recommendations."));
    }

    private static class TestStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object val, boolean isSel, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, val, isSel, hasFocus, row, col);
            if (val != null) {
                setFont(getFont().deriveFont(Font.BOLD));
                String s = val.toString().toUpperCase();
                switch (s) {
                    case "PASS" -> setForeground(ACCENT_GREEN);
                    case "FAIL" -> setForeground(ACCENT_RED);
                    case "ERROR" -> setForeground(new Color(240, 136, 62));
                    default -> setForeground(TEXT_MUTED);
                }
            }
            return c;
        }
    }
}
