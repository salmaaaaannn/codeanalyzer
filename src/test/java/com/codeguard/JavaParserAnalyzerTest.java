package com.codeguard;

import com.codeguard.analyzer.ArrayIndexDetector;
import com.codeguard.analyzer.CodeSmellDetector;
import com.codeguard.analyzer.ComplexityAnalyzer;
import com.codeguard.analyzer.DivisionByZeroDetector;
import com.codeguard.analyzer.DuplicateDetector;
import com.codeguard.analyzer.ExceptionHandlingDetector;
import com.codeguard.analyzer.JavaParserAnalyzer;
import com.codeguard.analyzer.NullPointerDetector;
import com.codeguard.analyzer.ResourceLeakDetector;
import com.codeguard.analyzer.UnusedImportDetector;
import com.codeguard.model.CodeIssue;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JavaParserAnalyzerTest {

    private final Path dummyPath = Path.of("TestSample.java");

    @Test
    @DisplayName("NullPointerDetector flags dereference inside null check")
    void testNullDereferenceInsideIf() {
        String code = """
            class Sample {
                void test(String s) {
                    if (s == null) {
                        System.out.println(s.trim());
                    }
                }
            }
        """;
        CompilationUnit cu = StaticJavaParser.parse(code);
        NullPointerDetector detector = new NullPointerDetector();
        List<CodeIssue> issues = detector.analyze(cu, dummyPath);

        assertFalse(issues.isEmpty());
        assertTrue(issues.stream().anyMatch(i -> "NP_DEREFERENCE_OF_NULL".equals(i.getRuleId())));
    }

    @Test
    @DisplayName("NullPointerDetector flags chained call on getProperty")
    void testNullReturnDereference() {
        String code = """
            class Sample {
                void test() {
                    String val = System.getProperty("user.name").trim();
                }
            }
        """;
        CompilationUnit cu = StaticJavaParser.parse(code);
        NullPointerDetector detector = new NullPointerDetector();
        List<CodeIssue> issues = detector.analyze(cu, dummyPath);

        assertFalse(issues.isEmpty());
        assertTrue(issues.stream().anyMatch(i -> "NP_NULL_RETURN_DEREFERENCE".equals(i.getRuleId())));
    }

    @Test
    @DisplayName("DivisionByZeroDetector flags literal zero division and modulo")
    void testDivisionByZero() {
        String code = """
            class Sample {
                int div(int x) {
                    int a = x / 0;
                    int b = x % 0;
                    int c = x / 5;
                    return a + b + c;
                }
            }
        """;
        CompilationUnit cu = StaticJavaParser.parse(code);
        DivisionByZeroDetector detector = new DivisionByZeroDetector();
        List<CodeIssue> issues = detector.analyze(cu, dummyPath);

        assertEquals(2, issues.size());
        assertTrue(issues.stream().allMatch(i -> "ARITH_DIVIDE_BY_ZERO".equals(i.getRuleId())));
    }

    @Test
    @DisplayName("ArrayIndexDetector flags negative array index access")
    void testNegativeArrayIndex() {
        String code = """
            class Sample {
                void test(int[] arr) {
                    int x = arr[-1];
                    int y = arr[0];
                }
            }
        """;
        CompilationUnit cu = StaticJavaParser.parse(code);
        ArrayIndexDetector detector = new ArrayIndexDetector();
        List<CodeIssue> issues = detector.analyze(cu, dummyPath);

        assertEquals(1, issues.size());
        assertEquals("ARR_NEGATIVE_INDEX", issues.get(0).getRuleId());
    }

    @Test
    @DisplayName("ExceptionHandlingDetector flags empty catch, printStackTrace, and Throwable")
    void testExceptionHandlingRules() {
        String code = """
            class Sample {
                void test() {
                    try {
                        int x = 1;
                    } catch (Exception e) {
                    }

                    try {
                        int y = 2;
                    } catch (RuntimeException re) {
                        re.printStackTrace();
                    }

                    try {
                        int z = 3;
                    } catch (Throwable t) {
                        System.out.println("Handled");
                    }
                }
            }
        """;
        CompilationUnit cu = StaticJavaParser.parse(code);
        ExceptionHandlingDetector detector = new ExceptionHandlingDetector();
        List<CodeIssue> issues = detector.analyze(cu, dummyPath);

        assertTrue(issues.stream().anyMatch(i -> "EXC_EMPTY_CATCH_BLOCK".equals(i.getRuleId())));
        assertTrue(issues.stream().anyMatch(i -> "EXC_PRINT_STACK_TRACE".equals(i.getRuleId())));
        assertTrue(issues.stream().anyMatch(i -> "EXC_CATCH_THROWABLE".equals(i.getRuleId())));
    }

    @Test
    @DisplayName("ResourceLeakDetector flags unclosed AutoCloseable resources")
    void testResourceLeaks() {
        String code = """
            import java.io.FileInputStream;
            import java.io.IOException;

            class Sample {
                void test() throws IOException {
                    FileInputStream fis = new FileInputStream("test.txt");
                    int data = fis.read();
                }

                void safeTest() throws IOException {
                    try (FileInputStream fis2 = new FileInputStream("test.txt")) {
                        int data = fis2.read();
                    }
                }
            }
        """;
        CompilationUnit cu = StaticJavaParser.parse(code);
        ResourceLeakDetector detector = new ResourceLeakDetector();
        List<CodeIssue> issues = detector.analyze(cu, dummyPath);

        assertEquals(1, issues.size());
        assertEquals("RES_UNCLOSED_RESOURCE", issues.get(0).getRuleId());
    }

    @Test
    @DisplayName("ComplexityAnalyzer calculates McCabe cyclomatic complexity accurately")
    void testComplexityCalculation() {
        String code = """
            class Sample {
                void complexMethod(int a, int b, int c) {
                    if (a > 0 && b > 0) {
                        for (int i = 0; i < 10; i++) {
                            while (c > 0) {
                                c--;
                            }
                        }
                    } else if (b < 0 || c < 0) {
                        int x = (a == 0) ? 1 : 2;
                    }
                }
            }
        """;
        CompilationUnit cu = StaticJavaParser.parse(code);
        ComplexityAnalyzer analyzer = new ComplexityAnalyzer();
        var method = cu.findFirst(com.github.javaparser.ast.body.MethodDeclaration.class).get();
        int complexity = analyzer.calculateComplexity(method);

        // 1 (base) + 2 (ifs) + 1 (for) + 1 (while) + 1 (ternary) + 1 (&&) + 1 (||) = 8
        assertEquals(8, complexity);
    }

    @Test
    @DisplayName("CodeSmellDetector flags excessive parameters and assignment in if")
    void testCodeSmellDetector() {
        String code = """
            class Sample {
                void excessive(int p1, int p2, int p3, int p4, int p5, int p6) {
                    boolean flag = false;
                    if (flag = true) {
                        System.out.println("Oops");
                    }
                }
            }
        """;
        CompilationUnit cu = StaticJavaParser.parse(code);
        CodeSmellDetector detector = new CodeSmellDetector();
        List<CodeIssue> issues = detector.analyze(cu, dummyPath);

        assertTrue(issues.stream().anyMatch(i -> "SMELL_EXCESSIVE_PARAMETERS".equals(i.getRuleId())));
        assertTrue(issues.stream().anyMatch(i -> "BUG_ASSIGNMENT_IN_CONDITION".equals(i.getRuleId())));
    }

    @Test
    @DisplayName("UnusedImportDetector flags unreferenced single-type imports")
    void testUnusedImportDetector() {
        String code = """
            import java.util.List;
            import java.util.ArrayList;
            import java.util.HashMap;

            class Sample {
                List<String> list = new ArrayList<>();
            }
        """;
        CompilationUnit cu = StaticJavaParser.parse(code);
        UnusedImportDetector detector = new UnusedImportDetector();
        List<CodeIssue> issues = detector.analyze(cu, dummyPath);

        assertEquals(1, issues.size());
        assertEquals("UNUSED_IMPORT", issues.get(0).getRuleId());
        assertTrue(issues.get(0).getTitle().contains("HashMap"));
    }

    @Test
    @DisplayName("DuplicateDetector flags duplicate method implementations")
    void testDuplicateDetector() {
        String code = """
            class Sample {
                void methodOne() {
                    int a = 1;
                    int b = 2;
                    int c = a + b;
                    System.out.println(c);
                    System.out.println("Done");
                }

                void methodTwo() {
                    int a = 1;
                    int b = 2;
                    int c = a + b;
                    System.out.println(c);
                    System.out.println("Done");
                }
            }
        """;
        CompilationUnit cu = StaticJavaParser.parse(code);
        DuplicateDetector detector = new DuplicateDetector();
        List<CodeIssue> issues = detector.analyze(cu, dummyPath);

        assertFalse(issues.isEmpty());
        assertTrue(issues.stream().anyMatch(i -> "DUPLICATION_EXACT_METHOD".equals(i.getRuleId())));
    }

    @Test
    @DisplayName("JavaParserAnalyzer handles syntax errors gracefully without crashing")
    void testJavaParserAnalyzerSyntaxErrorHandling() {
        String malformedCode = "public class BadClass { void broken( {";
        JavaParserAnalyzer analyzer = new JavaParserAnalyzer();
        List<CodeIssue> issues = analyzer.analyzeSource(malformedCode, "BadClass.java");

        assertFalse(issues.isEmpty());
        assertEquals("SYNTAX_PARSE_ERROR", issues.get(0).getRuleId());
    }
}
