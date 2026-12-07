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
 * Modern Swing Registration Frame for CodeGuard.
 * Validates user input and facilitates new account creation.
 */
public class RegisterFrame extends JFrame {

    private static final Color BG_COLOR = new Color(248, 249, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_MUTED = new Color(107, 114, 128);
    private static final Color ACCENT_RED = new Color(220, 38, 38);
    private static final Color ACCENT_RED_HOVER = new Color(185, 28, 28);
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color ERROR_COLOR = new Color(220, 38, 38);

    private final AuthController controller;

    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton createAccountButton;
    private JButton loginLinkButton;
    private JLabel errorLabel;

    public RegisterFrame(AuthController controller) {
        this.controller = controller;
        initUI();
    }

    private void initUI() {
        setTitle("CodeGuard — Create Account");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 680);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout());

        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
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
        card.setPreferredSize(new Dimension(400, 600));
        card.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Brand Logo / Header
        JLabel logoLabel = new JLabel("🛡️ CodeGuard", SwingConstants.CENTER);
        logoLabel.setAlignmentX(CENTER_ALIGNMENT);
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logoLabel.setForeground(ACCENT_RED);

        JLabel createHeader = new JLabel("Create New Account", SwingConstants.CENTER);
        createHeader.setAlignmentX(CENTER_ALIGNMENT);
        createHeader.setFont(new Font("Segoe UI", Font.BOLD, 15));
        createHeader.setForeground(TEXT_PRIMARY);

        // Form Fields
        JLabel usernameLabel = new JLabel("Username (3-50 chars)");
        usernameLabel.setAlignmentX(LEFT_ALIGNMENT);
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        usernameLabel.setForeground(TEXT_PRIMARY);
        usernameField = createStyledTextField();

        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setAlignmentX(LEFT_ALIGNMENT);
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        emailLabel.setForeground(TEXT_PRIMARY);
        emailField = createStyledTextField();

        JLabel passwordLabel = new JLabel("Password (min 8 chars)");
        passwordLabel.setAlignmentX(LEFT_ALIGNMENT);
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passwordLabel.setForeground(TEXT_PRIMARY);
        passwordField = createStyledPasswordField();

        JLabel confirmPasswordLabel = new JLabel("Confirm Password");
        confirmPasswordLabel.setAlignmentX(LEFT_ALIGNMENT);
        confirmPasswordLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        confirmPasswordLabel.setForeground(TEXT_PRIMARY);
        confirmPasswordField = createStyledPasswordField();

        // Error message label
        errorLabel = new JLabel(" ", SwingConstants.CENTER);
        errorLabel.setAlignmentX(CENTER_ALIGNMENT);
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(ERROR_COLOR);

        // Submit Button
        createAccountButton = createPrimaryButton("Create Account");
        createAccountButton.addActionListener(e -> triggerRegistration());

        KeyAdapter enterKeyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    triggerRegistration();
                }
            }
        };
        usernameField.addKeyListener(enterKeyListener);
        emailField.addKeyListener(enterKeyListener);
        passwordField.addKeyListener(enterKeyListener);
        confirmPasswordField.addKeyListener(enterKeyListener);

        // Back to Login Link
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        footerPanel.setBackground(CARD_BG);
        footerPanel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel haveAccountLabel = new JLabel("Already have an account?");
        haveAccountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        haveAccountLabel.setForeground(TEXT_MUTED);

        loginLinkButton = new JButton("Sign In");
        loginLinkButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        loginLinkButton.setForeground(ACCENT_RED);
        loginLinkButton.setBorderPainted(false);
        loginLinkButton.setContentAreaFilled(false);
        loginLinkButton.setFocusPainted(false);
        loginLinkButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLinkButton.addActionListener(e -> controller.openLogin(this));

        footerPanel.add(haveAccountLabel);
        footerPanel.add(loginLinkButton);

        // Assemble Card
        card.add(logoLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(createHeader);
        card.add(Box.createVerticalStrut(14));
        card.add(usernameLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(10));
        card.add(emailLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(emailField);
        card.add(Box.createVerticalStrut(10));
        card.add(passwordLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(10));
        card.add(confirmPasswordLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(confirmPasswordField);
        card.add(Box.createVerticalStrut(8));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(createAccountButton);
        card.add(Box.createVerticalStrut(12));
        card.add(footerPanel);

        centerPanel.add(card);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void triggerRegistration() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showErrorMessage("All registration fields are required.");
            return;
        }

        controller.processRegistration(username, email, password, confirmPassword, this);
    }

    public void showErrorMessage(String message) {
        errorLabel.setText(message);
    }

    public void clearErrorMessage() {
        errorLabel.setText(" ");
    }

    public void setLoading(boolean loading) {
        createAccountButton.setEnabled(!loading);
        loginLinkButton.setEnabled(!loading);
        usernameField.setEnabled(!loading);
        emailField.setEnabled(!loading);
        passwordField.setEnabled(!loading);
        confirmPasswordField.setEnabled(!loading);
        createAccountButton.setText(loading ? "Creating Account..." : "Create Account");
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(340, 36));
        field.setMaximumSize(new Dimension(340, 36));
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
        field.setPreferredSize(new Dimension(340, 36));
        field.setMaximumSize(new Dimension(340, 36));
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
        button.setPreferredSize(new Dimension(340, 40));
        button.setMaximumSize(new Dimension(340, 40));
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
