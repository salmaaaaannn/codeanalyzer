package com.codeguard.cleaner;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.expr.SimpleName;

import java.util.HashSet;
import java.util.Set;

/**
 * Service for safe automated source code formatting and unused import cleanup.
 */
public class FormattingService {

    /**
     * Cleans unused single-type imports from Java source code and reformats indentation.
     */
    public String cleanAndFormat(String sourceCode) {
        if (sourceCode == null || sourceCode.isBlank()) return sourceCode;

        try {
            CompilationUnit cu = StaticJavaParser.parse(sourceCode);

            // Collect referenced simple names
            Set<String> usedNames = new HashSet<>();
            cu.findAll(SimpleName.class).forEach(sn -> {
                boolean isImport = sn.getParentNode().map(p -> p instanceof ImportDeclaration).orElse(false);
                if (!isImport) {
                    usedNames.add(sn.asString());
                }
            });

            // Remove unreferenced imports
            for (ImportDeclaration imp : new HashSet<>(cu.getImports())) {
                if (!imp.isAsterisk()) {
                    String simpleName = imp.getName().getIdentifier();
                    if (!usedNames.contains(simpleName)) {
                        imp.remove();
                    }
                }
            }

            return cu.toString();
        } catch (Exception e) {
            // If syntax parse fails, return normalized raw text
            return sourceCode.replaceAll("(?m)^\\s+$", "").trim();
        }
    }

    public String removeUnusedImports(String sourceCode) {
        return cleanAndFormat(sourceCode);
    }

    public String formatIndentation(String sourceCode) {
        if (sourceCode == null || sourceCode.isBlank()) return sourceCode;
        try {
            CompilationUnit cu = StaticJavaParser.parse(sourceCode);
            return cu.toString();
        } catch (Exception e) {
            return sourceCode;
        }
    }
}
