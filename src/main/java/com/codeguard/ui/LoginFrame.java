package com.codeguard.ui;

import com.codeguard.controller.AuthController;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Modern Swing Login Frame for CodeGuard.
 * Features clean card-based layout, professional red accenting, and clear error reporting.
 */
public class LoginFrame extends JFrame {

    private static final Color BG_COLOR = new Color(248, 249, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_MUTED = new Color(107, 114, 128);
    private static final Color ACCENT_RED = new Color(220, 38, 38);
    private static final Color ACCENT_RED_HOVER = new Color(185, 28, 28);
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color ERROR_COLOR = new Color(220, 38, 38);

    private final AuthController controller;

    private JTextField identifierField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerLinkButton;
    private JLabel errorLabel;

    public LoginFrame(AuthController controller) {
        this.controller = controller;
        initUI();
    }

    private void initUI() {
        setTitle("CodeGuard — Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout());

        // Center Wrapper
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 30));
        centerPanel.setBackground(BG_COLOR);

        // White Card
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(380, 470));
        card.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Brand Logo / Header
        JLabel logoLabel = new JLabel("🛡️ CodeGuard", SwingConstants.CENTER);
        logoLabel.setAlignmentX(CENTER_ALIGNMENT);
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        logoLabel.setForeground(ACCENT_RED);

        JLabel subtitleLabel = new JLabel("Automated Source Code Quality & Security", SwingConstants.CENTER);
        subtitleLabel.setAlignmentX(CENTER_ALIGNMENT);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(TEXT_MUTED);

        JLabel signInHeader = new JLabel("Sign In to Your Account", SwingConstants.CENTER);
        signInHeader.setAlignmentX(CENTER_ALIGNMENT);
        signInHeader.setFont(new Font("Segoe UI", Font.BOLD, 15));
        signInHeader.setForeground(TEXT_PRIMARY);

        // Form Fields
        JLabel identifierLabel = new JLabel("Email or Username");
        identifierLabel.setAlignmentX(LEFT_ALIGNMENT);
        identifierLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        identifierLabel.setForeground(TEXT_PRIMARY);

        identifierField = createStyledTextField();

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setAlignmentX(LEFT_ALIGNMENT);
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passwordLabel.setForeground(TEXT_PRIMARY);

        passwordField = createStyledPasswordField();

        // Error message label
        errorLabel = new JLabel(" ", SwingConstants.CENTER);
        errorLabel.setAlignmentX(CENTER_ALIGNMENT);
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(ERROR_COLOR);

        // Login Action Button
        loginButton = createPrimaryButton("Sign In");
        loginButton.addActionListener(e -> triggerLogin());

        // Keyboard Enter key triggers login
        KeyAdapter enterKeyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    triggerLogin();
                }
            }
        };
        identifierField.addKeyListener(enterKeyListener);
        passwordField.addKeyListener(enterKeyListener);

        // Register Navigation Link
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        footerPanel.setBackground(CARD_BG);
        footerPanel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel noAccountLabel = new JLabel("Don't have an account?");
        noAccountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        noAccountLabel.setForeground(TEXT_MUTED);

        registerLinkButton = new JButton("Create an account");
        registerLinkButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        registerLinkButton.setForeground(ACCENT_RED);
        registerLinkButton.setBorderPainted(false);
        registerLinkButton.setContentAreaFilled(false);
        registerLinkButton.setFocusPainted(false);
        registerLinkButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLinkButton.addActionListener(e -> controller.openRegistration(this));

        footerPanel.add(noAccountLabel);
        footerPanel.add(registerLinkButton);

        // Assemble Card
        card.add(logoLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitleLabel);
        card.add(Box.createVerticalStrut(20));
        card.add(signInHeader);
        card.add(Box.createVerticalStrut(15));
        card.add(identifierLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(identifierField);
        card.add(Box.createVerticalStrut(12));
        card.add(passwordLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(10));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(16));
        card.add(footerPanel);

        centerPanel.add(card);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void triggerLogin() {
        String identifier = identifierField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (identifier.isEmpty() || password.isEmpty()) {
            showErrorMessage("Please enter both username/email and password.");
            return;
        }

        controller.processLogin(identifier, password, this);
    }

    public void showErrorMessage(String message) {
        errorLabel.setText(message);
    }

    public void clearErrorMessage() {
        errorLabel.setText(" ");
    }

    public void setLoading(boolean loading) {
        loginButton.setEnabled(!loading);
        registerLinkButton.setEnabled(!loading);
        identifierField.setEnabled(!loading);
        passwordField.setEnabled(!loading);
        loginButton.setText(loading ? "Signing in..." : "Sign In");
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(320, 38));
        field.setMaximumSize(new Dimension(320, 38));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setPreferredSize(new Dimension(320, 38));
        field.setMaximumSize(new Dimension(320, 38));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(ACCENT_RED_HOVER);
                } else if (getModel().isRollover()) {
                    g2.setColor(ACCENT_RED_HOVER);
                } else {
                    g2.setColor(ACCENT_RED);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setPreferredSize(new Dimension(320, 42));
        button.setMaximumSize(new Dimension(320, 42));
        button.setAlignmentX(CENTER_ALIGNMENT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
}
