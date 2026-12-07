package com.codeguard;

import com.codeguard.model.CoverageReport;
import com.codeguard.model.TestCase;
import com.codeguard.testing.*;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestingModulesTest {

    @Test
    @DisplayName("BoundaryValueAnalyzer produces appropriate boundary tests for int and double")
    void testBoundaryValueAnalyzer() {
        BoundaryValueAnalyzer bva = new BoundaryValueAnalyzer();

        List<String> intBoundaries = bva.getBoundariesForType("int");
        assertFalse(intBoundaries.isEmpty());
        assertTrue(intBoundaries.contains("0"));
        assertTrue(intBoundaries.contains(String.valueOf(Integer.MAX_VALUE)));
        assertTrue(intBoundaries.contains(String.valueOf(Integer.MIN_VALUE)));

        List<String> doubleBoundaries = bva.getBoundariesForType("double");
        assertFalse(doubleBoundaries.isEmpty());
        assertTrue(doubleBoundaries.contains("0.0"));
    }

    @Test
    @DisplayName("EquivalencePartitionAnalyzer partitions valid, null, empty and boundary inputs")
    void testEquivalencePartitionAnalyzer() {
        EquivalencePartitionAnalyzer epa = new EquivalencePartitionAnalyzer();

        List<String> stringPartitions = epa.getPartitionsForType("String");
        assertFalse(stringPartitions.isEmpty());
        assertTrue(stringPartitions.contains("\"\"")); // Empty
        assertTrue(stringPartitions.contains("null")); // Null

        List<String> boolPartitions = epa.getPartitionsForType("boolean");
        assertEquals(2, boolPartitions.size());
        assertTrue(boolPartitions.contains("true"));
        assertTrue(boolPartitions.contains("false"));
    }

    @Test
    @DisplayName("TestCaseGenerator generates test candidates from Java source methods")
    void testTestCaseGenerator() {
        TestCaseGenerator generator = new TestCaseGenerator();

        String javaCode = """
            package com.test;
            public class MathService {
                public int calculateBonus(int salary) {
                    return salary * 2;
                }
            }
        """;

        CompilationUnit cu = StaticJavaParser.parse(javaCode);
        MethodDeclaration method = cu.findFirst(MethodDeclaration.class).orElseThrow();

        List<TestCase> tests = generator.generateTestScenarios(1, "MathService", method);
        assertFalse(tests.isEmpty());
        TestCase first = tests.get(0);
        assertEquals("MathService", first.getTargetClass());
        assertEquals("calculateBonus", first.getTargetMethod());
    }

    @Test
    @DisplayName("TestResultAnalyzer computes pass rates and latency statistics accurately")
    void testTestResultAnalyzer() {
        List<TestCase> tests = new ArrayList<>();

        TestCase t1 = new TestCase();
        t1.setTestStatus("PASS");
        t1.setExecutionTimeMs(15);
        tests.add(t1);

        TestCase t2 = new TestCase();
        t2.setTestStatus("FAIL");
        t2.setExecutionTimeMs(25);
        tests.add(t2);

        TestResultAnalyzer analyzer = new TestResultAnalyzer();
        var summary = analyzer.analyzeResults(tests);

        assertEquals(2, summary.getTotal());
        assertEquals(1, summary.getPassed());
        assertEquals(1, summary.getFailed());
        assertEquals(50.0, summary.getPassRate(), 0.01);
        assertEquals(40, summary.getTotalDurationMs());
    }

    @Test
    @DisplayName("BranchCoverageAnalyzer calculates branch decision points in methods")
    void testBranchCoverageAnalyzer() {
        BranchCoverageAnalyzer bca = new BranchCoverageAnalyzer();

        String code = """
            public class Logic {
                public String evaluate(int val) {
                    if (val > 100) {
                        return "HIGH";
                    } else if (val > 50) {
                        return "MED";
                    } else {
                        return "LOW";
                    }
                }
            }
        """;

        CompilationUnit cu = StaticJavaParser.parse(code);
        var stats = bca.analyzeBranches(cu, 1);
        assertTrue(stats.getTotalBranches() >= 2);
    }

    @Test
    @DisplayName("CoverageAnalyzer generates a valid CoverageReport model")
    void testCoverageAnalyzer(@TempDir Path tempDir) throws IOException {
        Path javaFile = tempDir.resolve("Sample.java");
        Files.writeString(javaFile, "public class Sample { public void test() { if (true) {} } }");

        CoverageAnalyzer ca = new CoverageAnalyzer();
        CoverageReport report = ca.analyzeCoverage(tempDir, 1, 5);

        assertNotNull(report);
        assertTrue(report.getTotalLines() > 0);
        assertNotNull(report.getAiRecommendations());
    }
}
