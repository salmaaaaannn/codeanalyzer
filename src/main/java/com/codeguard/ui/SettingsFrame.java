package com.codeguard.ui;

import com.codeguard.ai.AIConfig;
import com.codeguard.ai.AIConfig.AIProviderType;
import com.codeguard.ai.AIService;
import com.codeguard.config.DBConnection;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.Properties;

/**
 * Modern Swing Settings Dialog for Database and Centralized AI Configuration.
 */
public class SettingsFrame extends JFrame {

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

    // Database Fields
    private JTextField dbUrlField;
    private JTextField dbUserField;
    private JPasswordField dbPasswordField;
    private JLabel dbStatusLabel;

    // AI Fields
    private JComboBox<String> providerCombo;
    private JPasswordField apiKeyField;
    private JTextField modelField;
    private JLabel aiStatusLabel;

    private JProgressBar progressBar;

    public SettingsFrame() {
        setTitle("CodeGuard — System Settings & Connectivity");
        setSize(780, 680);
        setMinimumSize(new Dimension(680, 580));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();
        loadCurrentSettings();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 15));
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(BG_DARK);

        JLabel titleLabel = new JLabel("System Settings & Connections");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Manage MySQL 8+ JDBC connectivity and Google Gemini / OpenAI integration parameters");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(TEXT_MUTED);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(subtitleLabel);

        root.add(headerPanel, BorderLayout.NORTH);

        // Center: Settings Cards
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(BG_DARK);

        centerPanel.add(createDatabaseSection());
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(createAISection());

        root.add(new JScrollPane(centerPanel), BorderLayout.CENTER);

        // Bottom Actions & Progress
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        bottomPanel.setBackground(BG_DARK);

        progressBar = new JProgressBar();
        progressBar.setPreferredSize(new Dimension(180, 14));
        progressBar.setVisible(false);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setBackground(BG_DARK);

        JButton saveBtn = createStyledButton("Save All Settings", ACCENT_GREEN);
        JButton closeBtn = createStyledButton("Close", CARD_BG);

        saveBtn.addActionListener(e -> saveSettings());
        closeBtn.addActionListener(e -> dispose());

        btnPanel.add(saveBtn);
        btnPanel.add(closeBtn);

        bottomPanel.add(progressBar, BorderLayout.WEST);
        bottomPanel.add(btnPanel, BorderLayout.EAST);

        root.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel createDatabaseSection() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR), "MySQL 8+ Database Connection (JDBC)",
                        0, 0, new Font("Segoe UI", Font.BOLD, 14), TEXT_PRIMARY
                ),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // DB URL
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.2;
        JLabel urlLbl = new JLabel("JDBC URL:");
        urlLbl.setForeground(TEXT_MUTED);
        panel.add(urlLbl, gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.8;
        dbUrlField = createStyledTextField();
        panel.add(dbUrlField, gbc);

        // DB Username
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.2;
        JLabel userLbl = new JLabel("Username:");
        userLbl.setForeground(TEXT_MUTED);
        panel.add(userLbl, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.8;
        dbUserField = createStyledTextField();
        panel.add(dbUserField, gbc);

        // DB Password
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.2;
        JLabel passLbl = new JLabel("Password:");
        passLbl.setForeground(TEXT_MUTED);
        panel.add(passLbl, gbc);

        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.8;
        dbPasswordField = new JPasswordField();
        styleInputField(dbPasswordField);
        panel.add(dbPasswordField, gbc);

        // Action row
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JPanel actionRow = new JPanel(new BorderLayout(8, 0));
        actionRow.setBackground(CARD_BG);

        JButton testDbBtn = createStyledButton("Test MySQL Connection", ACCENT_BLUE);
        testDbBtn.addActionListener(e -> testDatabaseConnection());

        dbStatusLabel = new JLabel("Status: Unknown");
        dbStatusLabel.setForeground(TEXT_MUTED);
        dbStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        actionRow.add(testDbBtn, BorderLayout.WEST);
        actionRow.add(dbStatusLabel, BorderLayout.CENTER);
        panel.add(actionRow, gbc);

        return panel;
    }

    private JPanel createAISection() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR), "Centralized AI Intelligence (Gemini & OpenAI)",
                        0, 0, new Font("Segoe UI", Font.BOLD, 14), TEXT_PRIMARY
                ),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Provider
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.2;
        JLabel provLbl = new JLabel("AI Provider:");
        provLbl.setForeground(TEXT_MUTED);
        panel.add(provLbl, gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.8;
        providerCombo = new JComboBox<>(new String[]{"GEMINI", "OPENAI", "NONE"});
        providerCombo.setBackground(BG_DARK);
        providerCombo.setForeground(TEXT_PRIMARY);
        panel.add(providerCombo, gbc);

        // API Key
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.2;
        JLabel keyLbl = new JLabel("API Key:");
        keyLbl.setForeground(TEXT_MUTED);
        panel.add(keyLbl, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.8;
        apiKeyField = new JPasswordField();
        styleInputField(apiKeyField);
        panel.add(apiKeyField, gbc);

        // Model
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.2;
        JLabel modelLbl = new JLabel("Model Name:");
        modelLbl.setForeground(TEXT_MUTED);
        panel.add(modelLbl, gbc);

        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.8;
        modelField = createStyledTextField();
        panel.add(modelField, gbc);

        // Action row
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JPanel actionRow = new JPanel(new BorderLayout(8, 0));
        actionRow.setBackground(CARD_BG);

        JButton testAiBtn = createStyledButton("Test AI Connection", ACCENT_PURPLE);
        testAiBtn.addActionListener(e -> testAIConnection());

        aiStatusLabel = new JLabel("Status: Offline mode supported");
        aiStatusLabel.setForeground(TEXT_MUTED);
        aiStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        actionRow.add(testAiBtn, BorderLayout.WEST);
        actionRow.add(aiStatusLabel, BorderLayout.CENTER);
        panel.add(actionRow, gbc);

        return panel;
    }

    private JTextField createStyledTextField() {
        JTextField tf = new JTextField();
        styleInputField(tf);
        return tf;
    }

    private void styleInputField(JTextField tf) {
        tf.setBackground(BG_DARK);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(TEXT_PRIMARY);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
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

    private void loadCurrentSettings() {
        dbUrlField.setText(DBConnection.getDbUrl());
        dbUserField.setText(DBConnection.getDbUser());
        dbPasswordField.setText("");

        AIProviderType currentType = AIConfig.getProvider();
        providerCombo.setSelectedItem(currentType.name());

        if (currentType == AIProviderType.OPENAI) {
            apiKeyField.setText(AIConfig.getOpenaiApiKey());
            modelField.setText(AIConfig.getOpenaiModel());
        } else {
            apiKeyField.setText(AIConfig.getGeminiApiKey());
            modelField.setText(AIConfig.getGeminiModel());
        }
    }

    private void testDatabaseConnection() {
        progressBar.setVisible(true);
        progressBar.setIndeterminate(true);
        dbStatusLabel.setText("Connecting to MySQL...");
        dbStatusLabel.setForeground(TEXT_MUTED);

        String url = dbUrlField.getText().trim();
        String user = dbUserField.getText().trim();
        String pass = new String(dbPasswordField.getPassword());

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                DBConnection.setCustomConfig(url, user, pass);
                return DBConnection.isAvailable();
            }

            @Override
            protected void done() {
                progressBar.setVisible(false);
                try {
                    boolean ok = get();
                    if (ok) {
                        dbStatusLabel.setText("Success: Connected to MySQL database!");
                        dbStatusLabel.setForeground(ACCENT_GREEN);
                    } else {
                        dbStatusLabel.setText("Failed: Could not reach MySQL server.");
                        dbStatusLabel.setForeground(ACCENT_RED);
                    }
                } catch (Exception e) {
                    dbStatusLabel.setText("Error: " + e.getMessage());
                    dbStatusLabel.setForeground(ACCENT_RED);
                }
            }
        };
        worker.execute();
    }

    private void testAIConnection() {
        progressBar.setVisible(true);
        progressBar.setIndeterminate(true);
        aiStatusLabel.setText("Querying AI endpoint...");
        aiStatusLabel.setForeground(TEXT_MUTED);

        String provStr = (String) providerCombo.getSelectedItem();
        AIProviderType pType = AIProviderType.valueOf(provStr);
        String key = new String(apiKeyField.getPassword()).trim();
        String model = modelField.getText().trim();

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                AIConfig.setConfig(pType, key, model);
                AIService.getInstance().refreshProvider();
                return AIService.getInstance().testConnection();
            }

            @Override
            protected void done() {
                progressBar.setVisible(false);
                try {
                    boolean ok = get();
                    if (ok) {
                        aiStatusLabel.setText("Success: Connected to " + provStr + " API!");
                        aiStatusLabel.setForeground(ACCENT_GREEN);
                    } else {
                        aiStatusLabel.setText("Failed: Invalid key or network timeout. (Offline mode active)");
                        aiStatusLabel.setForeground(ACCENT_YELLOW);
                    }
                } catch (Exception e) {
                    aiStatusLabel.setText("Error: " + e.getMessage());
                    aiStatusLabel.setForeground(ACCENT_RED);
                }
            }
        };
        worker.execute();
    }

    private void saveSettings() {
        String url = dbUrlField.getText().trim();
        String user = dbUserField.getText().trim();
        String pass = new String(dbPasswordField.getPassword());

        String provStr = (String) providerCombo.getSelectedItem();
        AIProviderType pType = AIProviderType.valueOf(provStr);
        String key = new String(apiKeyField.getPassword()).trim();
        String model = modelField.getText().trim();

        DBConnection.setCustomConfig(url, user, pass);
        AIConfig.setConfig(pType, key, model);
        AIService.getInstance().refreshProvider();

        // Optionally persist to local application.properties
        try (OutputStream os = new FileOutputStream("application.properties")) {
            Properties p = new Properties();
            p.setProperty("db.url", url);
            p.setProperty("db.username", user);
            p.setProperty("db.password", pass);
            p.setProperty("ai.provider", provStr);
            if (pType == AIProviderType.GEMINI) {
                p.setProperty("ai.gemini.key", key);
                p.setProperty("ai.gemini.model", model);
            } else if (pType == AIProviderType.OPENAI) {
                p.setProperty("ai.openai.key", key);
                p.setProperty("ai.openai.model", model);
            }
            p.store(os, "CodeGuard Application Configuration");
        } catch (Exception ignored) {
        }

        JOptionPane.showMessageDialog(this, "Configuration saved and applied successfully!", "Settings Saved", JOptionPane.INFORMATION_MESSAGE);
    }
}
