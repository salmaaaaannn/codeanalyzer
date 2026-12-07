package com.codeguard.ui;

import com.codeguard.model.CodeIssue;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Filterable table panel displaying static analysis findings.
 */
public class AnalysisResultsPanel extends JPanel {

    private static final Color BG_DARK = new Color(13, 17, 23);
    private static final Color CARD_BG = new Color(22, 27, 34);
    private static final Color TEXT_PRIMARY = new Color(201, 209, 217);
    private static final Color TEXT_MUTED = new Color(139, 148, 158);
    private static final Color BORDER_COLOR = new Color(48, 54, 61);

    private static final Color SEV_CRITICAL = new Color(248, 81, 73);
    private static final Color SEV_HIGH = new Color(240, 136, 62);
    private static final Color SEV_MEDIUM = new Color(210, 153, 34);
    private static final Color SEV_LOW = new Color(88, 166, 255);
    private static final Color SEV_INFO = new Color(139, 148, 158);

    private final JTable table;
    private final DefaultTableModel tableModel;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JComboBox<String> severityFilter;
    private final JComboBox<String> typeFilter;
    private final JTextField searchField;

    private List<CodeIssue> issueList = new ArrayList<>();
    private Consumer<CodeIssue> onIssueSelected;
    private Consumer<CodeIssue> onIssueDoubleClicked;

    public AnalysisResultsPanel() {
        setLayout(new BorderLayout());
        setBackground(CARD_BG);
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        // Filter Bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterBar.setOpaque(false);

        JLabel filterLabel = new JLabel("Filter:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterLabel.setForeground(TEXT_PRIMARY);

        severityFilter = new JComboBox<>(new String[]{"All Severities", "CRITICAL", "HIGH", "MEDIUM", "LOW", "INFO"});
        severityFilter.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        severityFilter.setPreferredSize(new Dimension(130, 28));

        typeFilter = new JComboBox<>(new String[]{"All Types", "BUG", "CODE_SMELL", "DUPLICATION"});
        typeFilter.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        typeFilter.setPreferredSize(new Dimension(120, 28));

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchLabel.setForeground(TEXT_PRIMARY);

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchField.setPreferredSize(new Dimension(160, 28));

        filterBar.add(filterLabel);
        filterBar.add(severityFilter);
        filterBar.add(typeFilter);
        filterBar.add(searchLabel);
        filterBar.add(searchField);

        add(filterBar, BorderLayout.NORTH);

        // Table Model & JTable
        String[] columns = {"Severity", "Rule ID", "Title", "File", "Line", "Type"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setBackground(BG_DARK);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_COLOR);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(CARD_BG);
        table.getTableHeader().setForeground(TEXT_PRIMARY);

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // Custom Cell Renderers
        table.getColumnModel().getColumn(0).setCellRenderer(new SeverityCellRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(260);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(50);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);

        // Selection Listener
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int viewRow = table.getSelectedRow();
                if (viewRow != -1 && onIssueSelected != null) {
                    int modelRow = table.convertRowIndexToModel(viewRow);
                    if (modelRow >= 0 && modelRow < issueList.size()) {
                        onIssueSelected.accept(issueList.get(modelRow));
                    }
                }
            }
        });

        // Double Click Listener
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int viewRow = table.getSelectedRow();
                    if (viewRow != -1 && onIssueDoubleClicked != null) {
                        int modelRow = table.convertRowIndexToModel(viewRow);
                        if (modelRow >= 0 && modelRow < issueList.size()) {
                            onIssueDoubleClicked.accept(issueList.get(modelRow));
                        }
                    }
                }
            }
        });

        // Dynamic Filtering
        severityFilter.addActionListener(e -> applyFilters());
        typeFilter.addActionListener(e -> applyFilters());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { applyFilters(); }
            @Override
            public void removeUpdate(DocumentEvent e) { applyFilters(); }
            @Override
            public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(BG_DARK);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void setIssues(List<CodeIssue> issues) {
        this.issueList = issues != null ? issues : new ArrayList<>();
        tableModel.setRowCount(0);

        for (CodeIssue issue : issueList) {
            String shortFile = issue.getFilePath();
            if (shortFile != null && shortFile.contains("/")) {
                shortFile = shortFile.substring(shortFile.lastIndexOf('/') + 1);
            } else if (shortFile != null && shortFile.contains("\\")) {
                shortFile = shortFile.substring(shortFile.lastIndexOf('\\') + 1);
            }

            tableModel.addRow(new Object[]{
                    issue.getSeverity(),
                    issue.getRuleId(),
                    issue.getTitle(),
                    shortFile,
                    issue.getLineNumber(),
                    issue.getIssueType()
            });
        }

        if (!issueList.isEmpty()) {
            table.setRowSelectionInterval(0, 0);
        }
    }

    public void setOnIssueSelected(Consumer<CodeIssue> listener) {
        this.onIssueSelected = listener;
    }

    public void setOnIssueDoubleClicked(Consumer<CodeIssue> listener) {
        this.onIssueDoubleClicked = listener;
    }

    private void applyFilters() {
        String selSev = (String) severityFilter.getSelectedItem();
        String selType = (String) typeFilter.getSelectedItem();
        String searchText = searchField.getText().trim().toLowerCase();

        List<RowFilter<Object, Object>> filters = new ArrayList<>();

        if (selSev != null && !selSev.startsWith("All")) {
            filters.add(RowFilter.regexFilter("(?i)^" + selSev + "$", 0));
        }

        if (selType != null && !selType.startsWith("All")) {
            filters.add(RowFilter.regexFilter("(?i)^" + selType + "$", 5));
        }

        if (!searchText.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + searchText, 1, 2, 3));
        }

        if (filters.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.andFilter(filters));
        }
    }

    private static class SeverityCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value != null) {
                String sev = value.toString().toUpperCase();
                setFont(getFont().deriveFont(Font.BOLD));
                switch (sev) {
                    case "CRITICAL" -> setForeground(SEV_CRITICAL);
                    case "HIGH" -> setForeground(SEV_HIGH);
                    case "MEDIUM" -> setForeground(SEV_MEDIUM);
                    case "LOW" -> setForeground(SEV_LOW);
                    default -> setForeground(SEV_INFO);
                }
            }
            return c;
        }
    }
}
