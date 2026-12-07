package com.codeguard.ui;

import com.codeguard.github.RepositoryScanner;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.io.File;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.function.Consumer;

/**
 * Swing JTree Component displaying the repository directory structure.
 * Automatically filters out build and generated directories (.git, target, build).
 * Provides file selection callback hooks for downstream analysis modules.
 */
public class RepositoryTreePanel extends JPanel {

    private final JTree tree;
    private final DefaultTreeModel treeModel;
    private File selectedFile;
    private Consumer<File> fileSelectionListener;

    public RepositoryTreePanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode("No repository loaded");
        treeModel = new DefaultTreeModel(rootNode);
        tree = new JTree(treeModel);

        tree.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
        tree.setCellRenderer(new RepositoryTreeCellRenderer());
        tree.setRowHeight(22);

        tree.addTreeSelectionListener(e -> {
            TreePath path = e.getPath();
            if (path != null) {
                DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
                Object userObj = node.getUserObject();
                if (userObj instanceof FileNode fileNode) {
                    selectedFile = fileNode.getFile();
                    if (fileSelectionListener != null) {
                        fileSelectionListener.accept(selectedFile);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tree);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235), 1));
        scrollPane.setPreferredSize(new Dimension(300, 400));
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Loads and renders the directory hierarchy of a local repository.
     *
     * @param repoRoot root directory of the cloned repository
     */
    public void loadRepository(File repoRoot) {
        if (repoRoot == null || !repoRoot.exists() || !repoRoot.isDirectory()) {
            DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode("Invalid repository path");
            treeModel.setRoot(rootNode);
            return;
        }

        DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode(new FileNode(repoRoot, repoRoot.getName()));
        populateTree(repoRoot, rootNode);
        treeModel.setRoot(rootNode);

        // Expand root by default
        tree.expandRow(0);
    }

    private void populateTree(File dir, DefaultMutableTreeNode parentNode) {
        File[] files = dir.listFiles();
        if (files == null) return;

        // Sort directories first, then alphabetically
        Arrays.sort(files, Comparator.comparing((File f) -> !f.isDirectory()).thenComparing(File::getName));

        for (File file : files) {
            String name = file.getName();
            if (file.isDirectory()) {
                if (RepositoryScanner.isIgnoredDirectory(name)) {
                    continue; // Skip .git, target, build, etc.
                }
                DefaultMutableTreeNode subDirNode = new DefaultMutableTreeNode(new FileNode(file, name));
                populateTree(file, subDirNode);
                parentNode.add(subDirNode);
            } else {
                parentNode.add(new DefaultMutableTreeNode(new FileNode(file, name)));
            }
        }
    }

    public File getSelectedFile() {
        return selectedFile;
    }

    public void setOnFileSelected(Consumer<File> listener) {
        this.fileSelectionListener = listener;
    }

    /**
     * Wrapper for files rendered inside TreeNodes.
     */
    public static class FileNode {
        private final File file;
        private final String displayName;

        public FileNode(File file, String displayName) {
            this.file = file;
            this.displayName = displayName;
        }

        public File getFile() {
            return file;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    /**
     * Custom Cell Renderer displaying context-aware icons and formatting.
     */
    private static class RepositoryTreeCellRenderer extends DefaultTreeCellRenderer {

        @Override
        public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel,
                                                      boolean expanded, boolean leaf, int row, boolean hasFocus) {
            JLabel label = (JLabel) super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            if (value instanceof DefaultMutableTreeNode node) {
                Object userObj = node.getUserObject();
                if (userObj instanceof FileNode fileNode) {
                    File file = fileNode.getFile();
                    String name = file.getName();
                    Path path = file.toPath();

                    if (file.isDirectory()) {
                        label.setText(name + "/");
                        label.setIcon(null);
                        label.setForeground(new Color(31, 41, 55));
                    } else if (RepositoryScanner.isTestFile(path)) {
                        label.setText("🧪 " + name);
                        label.setIcon(null);
                        label.setForeground(new Color(16, 185, 129)); // Green for test files
                    } else if (RepositoryScanner.isJavaSourceFile(path)) {
                        label.setText("☕ " + name);
                        label.setIcon(null);
                        label.setForeground(new Color(30, 64, 175)); // Blue for Java classes
                    } else if (name.equals("pom.xml") || name.endsWith(".gradle") || name.endsWith(".gradle.kts")) {
                        label.setText("⚙️ " + name);
                        label.setIcon(null);
                        label.setForeground(new Color(220, 38, 38)); // Red for build files
                    } else {
                        label.setText("📄 " + name);
                        label.setIcon(null);
                        label.setForeground(new Color(107, 114, 128)); // Muted for configs
                    }
                }
            }
            return label;
        }
    }
}
