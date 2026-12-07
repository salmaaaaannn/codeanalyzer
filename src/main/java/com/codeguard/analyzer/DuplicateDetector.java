package com.codeguard.analyzer;

import com.codeguard.model.CodeIssue;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.Statement;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Detects duplicate code and copy-paste programming patterns within Java compilation units.
 */
public class DuplicateDetector implements CodeAnalyzer {

    public static final int MIN_DUPLICATE_LINES = 5;

    @Override
    public List<CodeIssue> analyze(CompilationUnit cu, Path filePath) {
        List<CodeIssue> issues = new ArrayList<>();
        String pathStr = filePath != null ? filePath.toString() : "Unknown.java";

        List<MethodDeclaration> methods = cu.findAll(MethodDeclaration.class);
        Set<String> reportedPairs = new HashSet<>();

        for (int i = 0; i < methods.size(); i++) {
            MethodDeclaration m1 = methods.get(i);
            if (m1.getBody().isEmpty()) continue;

            BlockStmt body1 = m1.getBody().get();
            int lines1 = body1.getRange().map(r -> r.end.line - r.begin.line + 1).orElse(0);
            if (lines1 < MIN_DUPLICATE_LINES) continue;

            String norm1 = normalizeBody(body1);
            if (norm1.isBlank()) continue;

            for (int j = i + 1; j < methods.size(); j++) {
                MethodDeclaration m2 = methods.get(j);
                if (m2.getBody().isEmpty()) continue;

                BlockStmt body2 = m2.getBody().get();
                int lines2 = body2.getRange().map(r -> r.end.line - r.begin.line + 1).orElse(0);
                if (lines2 < MIN_DUPLICATE_LINES) continue;

                String norm2 = normalizeBody(body2);

                if (norm1.equals(norm2)) {
                    String pairKey = m1.getNameAsString() + "<->" + m2.getNameAsString();
                    if (!reportedPairs.contains(pairKey)) {
                        reportedPairs.add(pairKey);
                        int line2 = m2.getRange().map(r -> r.begin.line).orElse(0);
                        issues.add(new CodeIssue(
                                "DUPLICATION_EXACT_METHOD",
                                "DUPLICATION",
                                "MEDIUM",
                                "Duplicate Method Implementation",
                                "Method '" + m2.getNameAsString() + "' has an identical implementation to method '" +
                                        m1.getNameAsString() + "' (line " + m1.getRange().map(r -> r.begin.line).orElse(0) + ").",
                                pathStr,
                                line2,
                                "Extract the shared logic into a common reusable method or utility class."
                        ));
                    }
                }
            }
        }

        return issues;
    }

    /**
     * Normalizes a block statement by removing comments, formatting, and whitespace.
     */
    public String normalizeBody(BlockStmt block) {
        StringBuilder sb = new StringBuilder();
        for (Statement stmt : block.getStatements()) {
            // Remove line comments and block comments
            String stmtStr = stmt.toString()
                    .replaceAll("//.*", "")
                    .replaceAll("/\\*.*?\\*/", "")
                    .replaceAll("\\s+", " ")
                    .trim();
            if (!stmtStr.isBlank()) {
                sb.append(stmtStr).append(";");
            }
        }
        return sb.toString();
    }
}
