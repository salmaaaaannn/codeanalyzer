package com.codeguard;

import com.codeguard.model.DependencyVulnerability;
import com.codeguard.model.SecurityIssue;
import com.codeguard.security.*;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SecurityAnalyzerTest {

    @Test
    @DisplayName("SecretDetector detects hardcoded passwords, tokens, and private keys")
    void testSecretDetector() {
        SecretDetector detector = new SecretDetector();

        String codeWithAws = "class Aws { String awsKey = \"AKIAIOSFODNN7EXAMPLE\"; }";
        CompilationUnit cu1 = StaticJavaParser.parse(codeWithAws);
        List<SecurityIssue> issues1 = detector.analyze(cu1, Path.of("AwsConfig.java"), 1);
        assertFalse(issues1.isEmpty());
        assertTrue(issues1.get(0).getTitle().contains("AWS") || issues1.get(0).getTitle().contains("Credential"));

        String codeWithPass = "class DB { private String dbPass = \"mySecretP@ssword123!\"; }";
        CompilationUnit cu2 = StaticJavaParser.parse(codeWithPass);
        List<SecurityIssue> issues2 = detector.analyze(cu2, Path.of("DB.java"), 1);
        assertFalse(issues2.isEmpty());

        String cleanCode = "class Clean { void m() { String userName = \"admin\"; } }";
        CompilationUnit cuClean = StaticJavaParser.parse(cleanCode);
        List<SecurityIssue> issuesClean = detector.analyze(cuClean, Path.of("Clean.java"), 1);
        assertTrue(issuesClean.isEmpty());
    }

    @Test
    @DisplayName("SQLInjectionDetector detects raw string concatenation in queries")
    void testSQLInjectionDetector() {
        SQLInjectionDetector detector = new SQLInjectionDetector();

        String vulnCode = """
            import java.sql.Statement;
            public class UserRepo {
                public void findUser(Statement stmt, String username) throws Exception {
                    String sql = "SELECT * FROM users WHERE name = '" + username + "'";
                    stmt.executeQuery(sql);
                }
            }
        """;
        CompilationUnit cu = StaticJavaParser.parse(vulnCode);
        List<SecurityIssue> issues = detector.analyze(cu, Path.of("UserRepo.java"), 1);
        assertFalse(issues.isEmpty());
        assertEquals("SQL_INJECTION", issues.get(0).getCategory());

        String safeCode = """
            import java.sql.Connection;
            import java.sql.PreparedStatement;
            public class UserRepo {
                public void findUser(Connection conn, String username) throws Exception {
                    PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE name = ?");
                    stmt.setString(1, username);
                    stmt.executeQuery();
                }
            }
        """;
        CompilationUnit safeCu = StaticJavaParser.parse(safeCode);
        List<SecurityIssue> safeIssues = detector.analyze(safeCu, Path.of("SafeUserRepo.java"), 1);
        assertTrue(safeIssues.isEmpty());
    }

    @Test
    @DisplayName("PathTraversalDetector detects unvalidated file path operations")
    void testPathTraversalDetector() {
        PathTraversalDetector detector = new PathTraversalDetector();

        String vulnPathCode = """
            import java.io.File;
            public class FileService {
                public File getFile(String userFilename) {
                    return new File("/uploads/" + userFilename);
                }
            }
        """;
        CompilationUnit cu = StaticJavaParser.parse(vulnPathCode);
        List<SecurityIssue> issues = detector.analyze(cu, Path.of("FileService.java"), 1);
        assertFalse(issues.isEmpty());
        assertEquals("PATH_TRAVERSAL", issues.get(0).getCategory());
    }

    @Test
    @DisplayName("WeakCryptoDetector identifies MD5, SHA-1, DES, and insecure Random")
    void testWeakCryptoDetector() {
        WeakCryptoDetector detector = new WeakCryptoDetector();

        String weakCode = """
            import java.security.MessageDigest;
            import javax.crypto.Cipher;
            import java.util.Random;
            public class CryptoUtil {
                public void hash() throws Exception {
                    MessageDigest md = MessageDigest.getInstance("MD5");
                    Cipher des = Cipher.getInstance("DES");
                    Random rand = new Random();
                }
            }
        """;
        CompilationUnit cu = StaticJavaParser.parse(weakCode);
        List<SecurityIssue> issues = detector.analyze(cu, Path.of("CryptoUtil.java"), 1);
        assertTrue(issues.size() >= 2);
    }

    @Test
    @DisplayName("OSVClient checks dependencies against offline CVE database")
    void testOSVClientOfflineAdvisories() {
        OSVClient client = new OSVClient();

        // Known Log4Shell
        DependencyScanner.DependencyItem item = new DependencyScanner.DependencyItem(
                "org.apache.logging.log4j", "log4j-core", "2.14.1");
        List<DependencyVulnerability> log4jVulns = client.queryVulnerabilities(1, item);
        assertFalse(log4jVulns.isEmpty());
        assertEquals("CRITICAL", log4jVulns.get(0).getSeverity());
        assertTrue(log4jVulns.get(0).getDescription().contains("Log4Shell") || log4jVulns.get(0).getVulnerabilityId().contains("CVE"));

        // Known Safe version
        DependencyScanner.DependencyItem safeItem = new DependencyScanner.DependencyItem(
                "org.apache.logging.log4j", "log4j-core", "2.17.1");
        List<DependencyVulnerability> safeLog4j = client.queryVulnerabilities(1, safeItem);
        assertNotNull(safeLog4j);

        // Known Spring4Shell
        DependencyScanner.DependencyItem springItem = new DependencyScanner.DependencyItem(
                "org.springframework", "spring-beans", "5.3.17");
        List<DependencyVulnerability> springVulns = client.queryVulnerabilities(1, springItem);
        assertFalse(springVulns.isEmpty());
    }

    @Test
    @DisplayName("DependencyScanner extracts dependencies from pom.xml")
    void testDependencyScanner(@TempDir Path tempDir) throws IOException {
        String pomContent = """
            <project>
                <modelVersion>4.0.0</modelVersion>
                <groupId>com.test</groupId>
                <artifactId>test-app</artifactId>
                <version>1.0</version>
                <dependencies>
                    <dependency>
                        <groupId>org.apache.logging.log4j</groupId>
                        <artifactId>log4j-core</artifactId>
                        <version>2.14.1</version>
                    </dependency>
                </dependencies>
            </project>
        """;
        Path pomPath = tempDir.resolve("pom.xml");
        Files.writeString(pomPath, pomContent);

        DependencyScanner scanner = new DependencyScanner();
        var deps = scanner.scanDependencies(tempDir);
        assertFalse(deps.isEmpty());
        assertEquals("log4j-core", deps.get(0).getArtifactId());
    }
}
