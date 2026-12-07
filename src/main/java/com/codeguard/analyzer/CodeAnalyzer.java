package com.codeguard.analyzer;

import com.codeguard.model.CodeIssue;
import com.github.javaparser.ast.CompilationUnit;

import java.nio.file.Path;
import java.util.List;

/**
 * Base contract for static analysis rules and detector components.
 */
public interface CodeAnalyzer {

    /**
     * Analyzes a parsed Java compilation unit and returns detected findings.
     *
     * @param cu       JavaParser CompilationUnit
     * @param filePath relative or absolute path of the Java source file
     * @return List of CodeIssue findings
     */
    List<CodeIssue> analyze(CompilationUnit cu, Path filePath);
}
