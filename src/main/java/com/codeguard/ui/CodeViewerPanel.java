package com.codeguard.ui;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Rectangle;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Source code viewer panel with line numbers and active issue line highlighting.
 */
public class CodeViewerPanel extends JPanel {

    private static final Color BG_DARK = new Color(13, 17, 23);
    private static final Color LINE_NUM_COLOR = new Color(110, 118, 129);
    private static final Color CODE_TEXT_COLOR = new Color(201, 209, 217);
    private static final Color HIGHLIGHT_BG = new Color(73, 29, 36);
    private static final Color BORDER_COLOR = new Color(48, 54, 61);

    private final JTextPane textPane;
    private final JScrollPane scrollPane;

    public CodeViewerPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);

        textPane = new JTextPane();
        textPane.setEditable(false);
        textPane.setBackground(BG_DARK);
        textPane.setForeground(CODE_TEXT_COLOR);
        textPane.setFont(new Font("JetBrains Mono", Font.PLAIN, 12));
        if (textPane.getFont().getFamily().equals("Dialog")) {
            textPane.setFont(new Font("Consolas", Font.PLAIN, 12));
        }
        textPane.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        scrollPane = new JScrollPane(textPane);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(BG_DARK);

        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Loads a file from disk and highlights the target line.
     */
    public void loadSourceFile(String filePath, int highlightLine) {
        if (filePath == null || filePath.isBlank()) {
            displayMessage("No file selected.");
            return;
        }

        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path)) {
                displayMessage("File not found: " + filePath);
                return;
            }

            List<String> lines = Files.readAllLines(path);
            renderSourceLines(lines, highlightLine);
        } catch (IOException e) {
            displayMessage("Error reading file: " + e.getMessage());
        }
    }

    /**
     * Displays a source code snippet string and highlights the target line offset.
     */
    public void loadSourceCode(String codeSnippet, int highlightLine) {
        if (codeSnippet == null || codeSnippet.isBlank()) {
            displayMessage("No source code available.");
            return;
        }

        List<String> lines = List.of(codeSnippet.split("\r?\n"));
        renderSourceLines(lines, highlightLine);
    }

    private void renderSourceLines(List<String> lines, int highlightLine) {
        textPane.setText("");
        StyledDocument doc = textPane.getStyledDocument();

        SimpleAttributeSet numAttr = new SimpleAttributeSet();
        StyleConstants.setForeground(numAttr, LINE_NUM_COLOR);
        StyleConstants.setFontFamily(numAttr, textPane.getFont().getFamily());
        StyleConstants.setFontSize(numAttr, 12);

        SimpleAttributeSet codeAttr = new SimpleAttributeSet();
        StyleConstants.setForeground(codeAttr, CODE_TEXT_COLOR);
        StyleConstants.setFontFamily(codeAttr, textPane.getFont().getFamily());
        StyleConstants.setFontSize(codeAttr, 12);

        int targetOffset = -1;
        int targetLength = 0;

        try {
            int currentOffset = 0;
            int totalLines = lines.size();
            int padWidth = String.valueOf(totalLines).length();

            for (int i = 0; i < totalLines; i++) {
                int lineNum = i + 1;
                String numStr = String.format("%" + padWidth + "d | ", lineNum);
                String lineContent = lines.get(i) + "\n";

                if (lineNum == highlightLine) {
                    targetOffset = currentOffset;
                    targetLength = numStr.length() + lineContent.length();
                }

                doc.insertString(doc.getLength(), numStr, numAttr);
                doc.insertString(doc.getLength(), lineContent, codeAttr);
                currentOffset = doc.getLength();
            }

            // Apply highlight to target line
            if (targetOffset >= 0) {
                Highlighter highlighter = textPane.getHighlighter();
                highlighter.removeAllHighlights();
                highlighter.addHighlight(
                        targetOffset,
                        targetOffset + targetLength - 1,
                        new DefaultHighlighter.DefaultHighlightPainter(HIGHLIGHT_BG)
                );

                final int finalOffset = targetOffset;
                SwingUtilities.invokeLater(() -> {
                    try {
                        Rectangle rect = textPane.modelToView2D(finalOffset).getBounds();
                        if (rect != null) {
                            rect.y = Math.max(0, rect.y - 60);
                            rect.height = 160;
                            textPane.scrollRectToVisible(rect);
                        }
                    } catch (BadLocationException ignored) {
                    }
                });
            }
        } catch (BadLocationException e) {
            displayMessage("Error formatting source code: " + e.getMessage());
        }
    }

    public void displayMessage(String message) {
        textPane.setText("\n   " + message + "\n");
    }
}
