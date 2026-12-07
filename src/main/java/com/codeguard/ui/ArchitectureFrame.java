package com.codeguard.ui;

import com.codeguard.architecture.ArchitectureAnalyzer;
import com.codeguard.architecture.ArchitectureReport;
import com.codeguard.architecture.ArchitectureReport.EntityRelation;
import com.codeguard.architecture.ArchitectureReport.ModuleInfo;
import com.codeguard.architecture.ArchitectureReport.PackageCoupling;
import com.codeguard.architecture.ArchitectureReport.PackageCycle;
import com.codeguard.architecture.ArchitectureReport.RestEndpoint;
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
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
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
import java.util.List;

/**
 * Modern Swing Dashboard for Architecture, Cross-Module Hierarchy,
 * Package Coupling & Cycles, REST Endpoints, and JPA Entity Relations.
 */
public class ArchitectureFrame extends JFrame {

    private static final Color BG_DARK = new Color(13, 17, 23);
    private static final Color CARD_BG = new Color(22, 27, 34);
    private static final Color TEXT_PRIMARY = new Color(201, 209, 217);
    private static final Color TEXT_MUTED = new Color(139, 148, 158);
    private static final Color BORDER_COLOR = new Color(48, 54, 61);
    private static final Color ACCENT_GREEN = new Color(46, 160, 67);
    private static final Color ACCENT_RED = new Color(248, 81, 73);
    private static final Color ACCENT_BLUE = new Color(88, 166, 255);
    private static final Color ACCENT_YELLOW = new Color(210, 153, 34);
    private static final Color ACCENT_PURPLE = new Color(138, 75, 255);

    private final Repository repository;
    private final ArchitectureAnalyzer analyzer;

    private JLabel totalModulesVal;
    private JLabel totalCyclesVal;
    private JLabel totalEndpointsVal;
    private JLabel totalEntitiesVal;

    private DefaultTableModel modulesModel;
    private DefaultTableModel couplingModel;
    private DefaultTableModel endpointsModel;
    private DefaultTableModel entitiesModel;

    private JTextArea cyclesAlertArea;
    private JTextArea erDiagramArea;
    private JLabel statusLabel;
    private JProgressBar progressBar;

    private ArchitectureReport currentReport;

    public ArchitectureFrame(Repository repository) {
        this.repository = repository;
        this.analyzer = new ArchitectureAnalyzer();

        setTitle("CodeGuard — Architecture & Module Intelligence [" + (repository != null ? repository.getName() : "Workspace") + "]");
        setSize(1260, 820);
        setMinimumSize(new Dimension(1020, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();
        runAnalysis();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top Panel: Header & KPIs
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(BG_DARK);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_DARK);

        JLabel titleLabel = new JLabel("System Architecture & Dependency Intelligence");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Inspect Maven/Gradle modules, package coupling (Ca/Ce/Instability), circular cycles, REST APIs & JPA entities");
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

        JButton reanalyzeBtn = createStyledButton("Run Architecture Scan", ACCENT_BLUE);
        JButton exportSummaryBtn = createStyledButton("Export Summary", CARD_BG);

        reanalyzeBtn.addActionListener(e -> runAnalysis());
        exportSummaryBtn.addActionListener(e -> exportSummaryDialog());

        actionsPanel.add(reanalyzeBtn);
        actionsPanel.add(exportSummaryBtn);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(actionsPanel, BorderLayout.EAST);

        // KPI Summary Cards
        JPanel kpiPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiPanel.setBackground(BG_DARK);

        totalModulesVal = new JLabel("0");
        totalCyclesVal = new JLabel("0");
        totalEndpointsVal = new JLabel("0");
        totalEntitiesVal = new JLabel("0");

        kpiPanel.add(createKpiCard("Modules Detected", totalModulesVal, ACCENT_BLUE));
        kpiPanel.add(createKpiCard("Circular Package Cycles", totalCyclesVal, ACCENT_RED));
        kpiPanel.add(createKpiCard("REST Endpoints", totalEndpointsVal, ACCENT_GREEN));
        kpiPanel.add(createKpiCard("JPA Entity Relations", totalEntitiesVal, ACCENT_PURPLE));

        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(kpiPanel, BorderLayout.SOUTH);

        root.add(topPanel, BorderLayout.NORTH);

        // Center: Tabbed views
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(CARD_BG);
        tabbedPane.setForeground(TEXT_PRIMARY);

        tabbedPane.addTab("Modules & Build Structure", createModulesPanel());
        tabbedPane.addTab("Package Coupling & Cycles", createCouplingPanel());
        tabbedPane.addTab("REST Endpoints", createEndpointsPanel());
        tabbedPane.addTab("JPA Entity Relationships", createEntitiesPanel());

        root.add(tabbedPane, BorderLayout.CENTER);

        // Bottom status bar
        JPanel bottomBar = new JPanel(new BorderLayout(8, 0));
        bottomBar.setBackground(BG_DARK);

        statusLabel = new JLabel("Ready.");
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

    private JPanel createModulesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Module Name", "Build System", "Path", "Submodules Count"};
        modulesModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = createStandardTable(modulesModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCouplingPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Circular cycles alert box
        JPanel alertPanel = new JPanel(new BorderLayout(0, 4));
        alertPanel.setBackground(CARD_BG);
        JLabel alertTitle = new JLabel("Circular Package Cycles:");
        alertTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        alertTitle.setForeground(ACCENT_RED);

        cyclesAlertArea = new JTextArea(3, 80);
        cyclesAlertArea.setEditable(false);
        cyclesAlertArea.setBackground(new Color(30, 20, 20));
        cyclesAlertArea.setForeground(new Color(255, 120, 120));
        cyclesAlertArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        cyclesAlertArea.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        alertPanel.add(alertTitle, BorderLayout.NORTH);
        alertPanel.add(new JScrollPane(cyclesAlertArea), BorderLayout.CENTER);

        panel.add(alertPanel, BorderLayout.NORTH);

        // Coupling Table
        String[] cols = {"Package Name", "Afferent Coupling (Ca)", "Efferent Coupling (Ce)", "Instability (I = Ce/(Ca+Ce))", "Classification"};
        couplingModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = createStandardTable(couplingModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(320);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);
        table.getColumnModel().getColumn(4).setPreferredWidth(140);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createEndpointsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Search bar
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterPanel.setBackground(CARD_BG);
        JLabel filterLbl = new JLabel("Filter Pattern:");
        filterLbl.setForeground(TEXT_MUTED);
        JTextField searchField = new JTextField(25);
        searchField.setBackground(BG_DARK);
        searchField.setForeground(TEXT_PRIMARY);
        searchField.setCaretColor(TEXT_PRIMARY);

        searchField.addActionListener(e -> filterEndpoints(searchField.getText().trim()));
        filterPanel.add(filterLbl);
        filterPanel.add(searchField);

        panel.add(filterPanel, BorderLayout.NORTH);

        String[] cols = {"HTTP Method", "URL Pattern", "Controller Class", "Handler Method"};
        endpointsModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = createStandardTable(endpointsModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(280);
        table.getColumnModel().getColumn(2).setPreferredWidth(240);
        table.getColumnModel().getColumn(3).setPreferredWidth(200);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected && column == 0) {
                    String m = String.valueOf(value);
                    switch (m) {
                        case "GET" -> c.setForeground(ACCENT_GREEN);
                        case "POST" -> c.setForeground(ACCENT_BLUE);
                        case "PUT" -> c.setForeground(ACCENT_YELLOW);
                        case "DELETE" -> c.setForeground(ACCENT_RED);
                        default -> c.setForeground(ACCENT_PURPLE);
                    }
                } else if (!isSelected) {
                    c.setForeground(TEXT_PRIMARY);
                }
                return c;
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createEntitiesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Source Entity", "Relationship", "Target Entity", "Mapped Field"};
        entitiesModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = createStandardTable(entitiesModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(200);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);

        erDiagramArea = new JTextArea(8, 80);
        erDiagramArea.setEditable(false);
        erDiagramArea.setBackground(BG_DARK);
        erDiagramArea.setForeground(ACCENT_GREEN);
        erDiagramArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        erDiagramArea.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COLOR), "Entity Relationship Schema Map",
                0, 0, new Font("Segoe UI", Font.BOLD, 12), TEXT_MUTED
        ));

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(new JScrollPane(erDiagramArea), BorderLayout.SOUTH);
        return panel;
    }

    private JTable createStandardTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(CARD_BG);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_COLOR);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setBackground(BG_DARK);
        table.getTableHeader().setForeground(TEXT_MUTED);
        return table;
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

    private void runAnalysis() {
        if (repository == null) return;

        progressBar.setVisible(true);
        progressBar.setIndeterminate(true);
        statusLabel.setText("Analyzing project hierarchy, package cycles, coupling, REST endpoints and JPA entities...");

        SwingWorker<ArchitectureReport, Void> worker = new SwingWorker<>() {
            @Override
            protected ArchitectureReport doInBackground() {
                return analyzer.analyzeRepository(repository);
            }

            @Override
            protected void done() {
                progressBar.setVisible(false);
                try {
                    currentReport = get();
                    populateViews(currentReport);
                    statusLabel.setText("Architecture scan completed successfully.");
                } catch (Exception e) {
                    statusLabel.setText("Error during architecture analysis: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void populateViews(ArchitectureReport report) {
        if (report == null) return;

        // KPIs
        totalModulesVal.setText(String.valueOf(report.getModules().size()));
        totalCyclesVal.setText(String.valueOf(report.getPackageCycles().size()));
        totalEndpointsVal.setText(String.valueOf(report.getRestEndpoints().size()));
        totalEntitiesVal.setText(String.valueOf(report.getEntityRelations().size()));

        if (!report.getPackageCycles().isEmpty()) {
            totalCyclesVal.setForeground(ACCENT_RED);
        } else {
            totalCyclesVal.setForeground(ACCENT_GREEN);
        }

        // Modules Table
        modulesModel.setRowCount(0);
        for (ModuleInfo m : report.getModules()) {
            modulesModel.addRow(new Object[]{
                    m.getName(),
                    m.getBuildType(),
                    m.getPath(),
                    m.getChildModules().size()
            });
        }

        // Package Cycles Alert
        if (report.getPackageCycles().isEmpty()) {
            cyclesAlertArea.setText("Clean architecture: Zero circular package dependencies detected.");
            cyclesAlertArea.setForeground(ACCENT_GREEN);
            cyclesAlertArea.setBackground(new Color(20, 35, 20));
        } else {
            StringBuilder sb = new StringBuilder("WARNING: Circular package dependency cycles detected:\n");
            for (PackageCycle cycle : report.getPackageCycles()) {
                sb.append("  [CYCLE] ").append(cycle.getCycleDescription()).append("\n");
            }
            cyclesAlertArea.setText(sb.toString());
            cyclesAlertArea.setForeground(new Color(255, 120, 120));
            cyclesAlertArea.setBackground(new Color(40, 20, 20));
        }

        // Coupling Table
        couplingModel.setRowCount(0);
        for (PackageCoupling pc : report.getCouplingMetrics()) {
            String classif;
            if (pc.getInstability() <= 0.3) {
                classif = "Stable (Core / Base)";
            } else if (pc.getInstability() >= 0.7) {
                classif = "Unstable (Leaves / UI)";
            } else {
                classif = "Balanced";
            }

            couplingModel.addRow(new Object[]{
                    pc.getPackageName(),
                    pc.getAfferentCoupling(),
                    pc.getEfferentCoupling(),
                    String.format("%.2f", pc.getInstability()),
                    classif
            });
        }

        // REST Endpoints
        endpointsModel.setRowCount(0);
        for (RestEndpoint ep : report.getRestEndpoints()) {
            endpointsModel.addRow(new Object[]{
                    ep.getHttpMethod(),
                    ep.getUrlPattern(),
                    ep.getControllerClass(),
                    ep.getHandlerMethod()
            });
        }

        // Entities Table & Diagram
        entitiesModel.setRowCount(0);
        StringBuilder diag = new StringBuilder();
        diag.append("JPA / HIBERNATE ENTITY RELATIONSHIP GRAPH:\n");
        diag.append("========================================================\n");
        for (EntityRelation er : report.getEntityRelations()) {
            entitiesModel.addRow(new Object[]{
                    er.getSourceEntity(),
                    er.getRelationType(),
                    er.getTargetEntity(),
                    er.getFieldName()
            });
            diag.append(String.format("  [%s] --(%s: %s)--> [%s]\n",
                    er.getSourceEntity(), er.getRelationType(), er.getFieldName(), er.getTargetEntity()));
        }
        if (report.getEntityRelations().isEmpty()) {
            diag.append("  No JPA @Entity relationships found in this repository.\n");
        }
        erDiagramArea.setText(diag.toString());
    }

    private void filterEndpoints(String query) {
        if (currentReport == null) return;
        endpointsModel.setRowCount(0);
        for (RestEndpoint ep : currentReport.getRestEndpoints()) {
            if (query.isEmpty() ||
                ep.getUrlPattern().toLowerCase().contains(query.toLowerCase()) ||
                ep.getControllerClass().toLowerCase().contains(query.toLowerCase())) {
                endpointsModel.addRow(new Object[]{
                        ep.getHttpMethod(),
                        ep.getUrlPattern(),
                        ep.getControllerClass(),
                        ep.getHandlerMethod()
                });
            }
        }
    }

    private void exportSummaryDialog() {
        if (currentReport == null) {
            JOptionPane.showMessageDialog(this, "Please run an architecture scan first.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== CodeGuard Architecture Summary ===\n");
        sb.append("Repository: ").append(repository != null ? repository.getName() : "Unknown").append("\n");
        sb.append("Modules Count: ").append(currentReport.getModules().size()).append("\n");
        sb.append("Circular Cycles: ").append(currentReport.getPackageCycles().size()).append("\n");
        sb.append("REST Endpoints: ").append(currentReport.getRestEndpoints().size()).append("\n");
        sb.append("JPA Relations: ").append(currentReport.getEntityRelations().size()).append("\n\n");
        sb.append("Coupling Metrics:\n");
        for (PackageCoupling c : currentReport.getCouplingMetrics()) {
            sb.append(String.format("  * %s -> Ca=%d, Ce=%d, I=%.2f\n", c.getPackageName(), c.getAfferentCoupling(), c.getEfferentCoupling(), c.getInstability()));
        }

        JTextArea area = new JTextArea(sb.toString(), 20, 60);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Architecture Summary Export", JOptionPane.INFORMATION_MESSAGE);
    }
}
