package com.codeguard.analyzer;

import com.codeguard.model.CodeIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.SimpleName;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Detects unused single-type import statements in Java source files.
 */
public class UnusedImportDetector implements CodeAnalyzer {

    @Override
    public List<CodeIssue> analyze(CompilationUnit cu, Path filePath) {
        List<CodeIssue> issues = new ArrayList<>();
        String pathStr = filePath != null ? filePath.toString() : "Unknown.java";

        // Collect all simple names used in the AST outside import statements
        Set<String> referencedIdentifiers = new HashSet<>();
        cu.findAll(SimpleName.class).forEach(simpleName -> {
            boolean isInsideImport = false;
            Node current = simpleName.getParentNode().orElse(null);
            while (current != null) {
                if (current instanceof ImportDeclaration) {
                    isInsideImport = true;
                    break;
                }
                current = current.getParentNode().orElse(null);
            }

            if (!isInsideImport) {
                referencedIdentifiers.add(simpleName.asString());
            }
        });

        // Inspect each import declaration
        for (ImportDeclaration importDecl : cu.getImports()) {
            if (importDecl.isAsterisk()) {
                // Wildcard import (e.g. import java.util.*;)
                continue;
            }

            String importedName = importDecl.getNameAsString();
            String simpleName = importDecl.getName().getIdentifier();

            if (!referencedIdentifiers.contains(simpleName)) {
                int line = importDecl.getRange().map(r -> r.begin.line).orElse(0);
                issues.add(new CodeIssue(
                        "UNUSED_IMPORT",
                        "CODE_SMELL",
                        "LOW",
                        "Unused Import: " + importedName,
                        "Import statement '" + importedName + "' is never referenced in this compilation unit.",
                        pathStr,
                        line,
                        "Remove the unused import statement to keep the source file clean."
                ));
            }
        }

        return issues;
    }
}
