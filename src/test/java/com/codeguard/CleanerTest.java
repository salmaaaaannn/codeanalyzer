package com.codeguard;

import com.codeguard.cleaner.*;
import com.codeguard.model.CodeFix;
import com.codeguard.model.CodeIssue;
import com.codeguard.model.Repository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CleanerTest {

    @Test
    @DisplayName("FormattingService removes unused imports and normalizes structure")
    void testFormattingService() {
        FormattingService fs = new FormattingService();

        String dirtyCode = """
            package com.test;
            import java.util.List;
            import java.util.Date;
            import java.io.File;
            
            public class Sample {
                private List<String> names;
            }
        """;

        String cleaned = fs.cleanAndFormat(dirtyCode);
        assertNotNull(cleaned);
        assertTrue(cleaned.contains("import java.util.List;"));
        // Date and File are unused, should be removed
        assertFalse(cleaned.contains("import java.util.Date;"));
        assertFalse(cleaned.contains("import java.io.File;"));
    }

    @Test
    @DisplayName("RefactoringService proposes try-with-resources for unclosed resources")
    void testRefactoringServiceTryWithResources() {
        RefactoringService rs = new RefactoringService();

        CodeIssue issue = new CodeIssue();
        issue.setRuleId("RES_UNCLOSED_RESOURCE");
        issue.setFilePath("StreamUtil.java");

        CodeFix fix = rs.proposeFix(1, issue, "FileInputStream fis = new FileInputStream(f);");
        assertNotNull(fix);
        assertTrue(fix.getProposedCode().contains("try (FileInputStream"));
        assertEquals("StreamUtil.java", fix.getFilePath());
    }

    @Test
    @DisplayName("CodeDiffViewer generates unified +/- diff patches accurately")
    void testCodeDiffViewer() {
        CodeDiffViewer viewer = new CodeDiffViewer();

        String original = "line1\nline2\nline3";
        String proposed = "line1\nline2_modified\nline3";

        List<CodeDiffViewer.DiffLine> diff = viewer.generateDiff(original, proposed);
        assertFalse(diff.isEmpty());

        String patch = viewer.computeUnifiedDiff(original, proposed, "Sample.java");
        assertTrue(patch.contains("--- a/Sample.java"));
        assertTrue(patch.contains("+++ b/Sample.java"));
        assertTrue(patch.contains("+ line2_modified"));
        assertTrue(patch.contains("- line2"));
    }

    @Test
    @DisplayName("FixValidationService safely validates syntax in sandbox without touching repo files")
    void testFixValidationServiceSandbox(@TempDir Path tempRepoDir) throws IOException {
        Path originalFile = tempRepoDir.resolve("Target.java");
        String originalCode = "public class Target { public void test() {} }";
        Files.writeString(originalFile, originalCode);

        Repository repo = new Repository();
        repo.setRepositoryId(999);
        repo.setLocalPath(tempRepoDir.toString());

        CodeFix fix = new CodeFix();
        fix.setFilePath(originalFile.toString());
        fix.setOriginalCode(originalCode);
        fix.setProposedCode("public class Target { public void test() { System.out.println(1); } }");

        FixValidationService validator = new FixValidationService();
        boolean valid = validator.validateFixInSandbox(repo, fix);

        assertTrue(valid);
        // Original repo file must strictly remain UNCHANGED
        assertEquals(originalCode, Files.readString(originalFile));
    }

    @Test
    @DisplayName("FixValidationService rejects invalid Java syntax in proposals")
    void testFixValidationServiceInvalidSyntax(@TempDir Path tempRepoDir) throws IOException {
        Path originalFile = tempRepoDir.resolve("BrokenTarget.java");
        Files.writeString(originalFile, "public class BrokenTarget {}");

        Repository repo = new Repository();
        repo.setRepositoryId(998);
        repo.setLocalPath(tempRepoDir.toString());

        CodeFix fix = new CodeFix();
        fix.setFilePath(originalFile.toString());
        fix.setOriginalCode("public class BrokenTarget {}");
        fix.setProposedCode("public class BrokenTarget { UNPARSABLE SYNTAX ERROR !!! }}}");

        FixValidationService validator = new FixValidationService();
        boolean valid = validator.validateFixInSandbox(repo, fix);

        assertFalse(valid);
    }
}
