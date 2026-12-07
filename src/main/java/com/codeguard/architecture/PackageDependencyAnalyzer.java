package com.codeguard.architecture;

import com.codeguard.architecture.ArchitectureReport.PackageCycle;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Stream;

/**
 * Builds package dependency graphs and detects architectural circular package dependencies.
 */
public class PackageDependencyAnalyzer {

    public static class DependencyResult {
        private final Map<String, Set<String>> packageDependencies;
        private final List<PackageCycle> cycles;

        public DependencyResult(Map<String, Set<String>> packageDependencies, List<PackageCycle> cycles) {
            this.packageDependencies = packageDependencies;
            this.cycles = cycles;
        }

        public Map<String, Set<String>> getPackageDependencies() { return packageDependencies; }
        public List<PackageCycle> getCycles() { return cycles; }
    }

    public DependencyResult analyze(String repoRootPath) {
        Map<String, Set<String>> dependencies = new HashMap<>();
        Set<String> knownPackages = new HashSet<>();
        List<Path> javaFiles = findJavaFiles(repoRootPath);

        // Pass 1: Identify all project packages
        Map<Path, String> fileToPackage = new HashMap<>();
        for (Path file : javaFiles) {
            try {
                CompilationUnit cu = StaticJavaParser.parse(file);
                cu.getPackageDeclaration().ifPresent(pkg -> {
                    String pkgName = pkg.getNameAsString();
                    knownPackages.add(pkgName);
                    fileToPackage.put(file, pkgName);
                });
            } catch (Exception ignored) {
            }
        }

        for (String pkg : knownPackages) {
            dependencies.put(pkg, new HashSet<>());
        }

        // Pass 2: Extract inter-package dependencies
        for (Path file : javaFiles) {
            String currentPkg = fileToPackage.get(file);
            if (currentPkg == null) continue;

            try {
                CompilationUnit cu = StaticJavaParser.parse(file);
                for (ImportDeclaration imp : cu.getImports()) {
                    String impName = imp.getNameAsString();
                    // Extract package part from import
                    int lastDot = impName.lastIndexOf('.');
                    if (lastDot > 0) {
                        String targetPkg = impName.substring(0, lastDot);
                        // Check if target is a known internal package and distinct from current
                        if (knownPackages.contains(targetPkg) && !targetPkg.equals(currentPkg)) {
                            dependencies.get(currentPkg).add(targetPkg);
                        } else {
                            // Check prefix match for wildcards / subpackages
                            for (String kp : knownPackages) {
                                if (!kp.equals(currentPkg) && (impName.startsWith(kp + ".") || targetPkg.equals(kp))) {
                                    dependencies.get(currentPkg).add(kp);
                                }
                            }
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }

        // Pass 3: Cycle detection using DFS
        List<PackageCycle> cycles = detectCycles(dependencies);

        return new DependencyResult(dependencies, cycles);
    }

    private List<PackageCycle> detectCycles(Map<String, Set<String>> graph) {
        List<PackageCycle> cycles = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Set<String> recStack = new HashSet<>();
        List<String> currentPath = new ArrayList<>();

        for (String node : graph.keySet()) {
            if (!visited.contains(node)) {
                findCyclesDfs(node, graph, visited, recStack, currentPath, cycles);
            }
        }

        return cycles;
    }

    private void findCyclesDfs(String node, Map<String, Set<String>> graph,
                               Set<String> visited, Set<String> recStack,
                               List<String> currentPath, List<PackageCycle> cycles) {
        visited.add(node);
        recStack.add(node);
        currentPath.add(node);

        Set<String> neighbors = graph.getOrDefault(node, Collections.emptySet());
        for (String neighbor : neighbors) {
            if (!visited.contains(neighbor)) {
                findCyclesDfs(neighbor, graph, visited, recStack, currentPath, cycles);
            } else if (recStack.contains(neighbor)) {
                // Found cycle
                int cycleStartIdx = currentPath.indexOf(neighbor);
                if (cycleStartIdx >= 0) {
                    List<String> cycle = new ArrayList<>(currentPath.subList(cycleStartIdx, currentPath.size()));
                    cycle.add(neighbor); // Close cycle
                    cycles.add(new PackageCycle(cycle));
                }
            }
        }

        recStack.remove(node);
        currentPath.remove(currentPath.size() - 1);
    }

    private List<Path> findJavaFiles(String rootPath) {
        List<Path> files = new ArrayList<>();
        if (rootPath == null) return files;
        Path root = Paths.get(rootPath);
        if (!Files.exists(root)) return files;

        try (Stream<Path> stream = Files.walk(root)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.toString().endsWith(".java"))
                  .forEach(files::add);
        } catch (IOException ignored) {
        }
        return files;
    }
}
