package com.codeguard.github;

import com.codeguard.model.Repository;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Traverses a cloned repository's filesystem and computes comprehensive structural statistics.
 */
public class RepositoryMetadataExtractor {

    private static final Logger LOGGER = Logger.getLogger(RepositoryMetadataExtractor.class.getName());

    /**
     * Inspects the directory structure and populates the Repository model's structural statistics.
     *
     * @param repository the Repository entity to inspect and populate
     * @return the populated Repository
     */
    public Repository extractMetadata(Repository repository) {
        if (repository == null || repository.getLocalPath() == null) {
            throw new IllegalArgumentException("Repository and local path must not be null.");
        }

        Path rootPath = Path.of(repository.getLocalPath());
        if (!Files.exists(rootPath) || !Files.isDirectory(rootPath)) {
            LOGGER.warning("Repository local directory does not exist: " + rootPath);
            return repository;
        }

        // Detect Build System
        repository.setBuildSystem(RepositoryScanner.detectBuildSystem(rootPath));

        // Traverse files
        final int[] totalFiles = {0};
        final int[] javaFiles = {0};
        final int[] testFiles = {0};
        final int[] totalDirs = {0};
        final long[] totalBytes = {0};

        try {
            Files.walkFileTree(rootPath, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    if (Files.isSymbolicLink(dir)) {
                        return FileVisitResult.SKIP_SUBTREE;
                    }
                    String dirName = dir.getFileName().toString();
                    if (!dir.equals(rootPath) && RepositoryScanner.isIgnoredDirectory(dirName)) {
                        return FileVisitResult.SKIP_SUBTREE;
                    }
                    totalDirs[0]++;
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (Files.isSymbolicLink(file)) {
                        return FileVisitResult.CONTINUE;
                    }

                    totalFiles[0]++;
                    totalBytes[0] += attrs.size();

                    if (RepositoryScanner.isTestFile(file)) {
                        testFiles[0]++;
                    } else if (file.getFileName().toString().endsWith(".java")) {
                        javaFiles[0]++;
                    }

                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exc) {
                    LOGGER.log(Level.FINE, "Failed visiting file during scan: " + file, exc);
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Error scanning repository directory: " + rootPath, e);
        }

        repository.setTotalFiles(totalFiles[0]);
        repository.setJavaFiles(javaFiles[0]);
        repository.setTestFiles(testFiles[0]);
        repository.setTotalDirectories(totalDirs[0]);
        repository.setSizeBytes(totalBytes[0]);

        return repository;
    }
}
