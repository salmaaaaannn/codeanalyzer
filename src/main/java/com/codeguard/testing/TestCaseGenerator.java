package com.codeguard.testing;

import com.codeguard.model.TestCase;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates automated Black Box candidate test cases from method signatures.
 */
public class TestCaseGenerator {

    private final BoundaryValueAnalyzer boundaryAnalyzer;
    private final EquivalencePartitionAnalyzer partitionAnalyzer;

    public TestCaseGenerator() {
        this.boundaryAnalyzer = new BoundaryValueAnalyzer();
        this.partitionAnalyzer = new EquivalencePartitionAnalyzer();
    }

    /**
     * Generates a suite of Black Box test cases for a specific method.
     */
    public List<TestCase> generateTestScenarios(int repositoryId, String className, MethodDeclaration method) {
        List<TestCase> cases = new ArrayList<>();
        if (method == null) return cases;

        String methodName = method.getNameAsString();
        List<Parameter> params = method.getParameters();

        if (params.isEmpty()) {
            TestCase noArgTest = new TestCase(
                    repositoryId,
                    "BLACK_BOX",
                    className,
                    methodName,
                    "test" + capitalize(methodName) + "_NoArgs",
                    "()",
                    "Success / Not Null"
            );
            noArgTest.setTestCode(buildTestCode(className, methodName, "", method.getTypeAsString()));
            cases.add(noArgTest);
            return cases;
        }

        // Generate combinations for the first 1-2 parameters
        Parameter firstParam = params.get(0);
        String paramType = firstParam.getTypeAsString();
        List<String> values = getCandidateValues(paramType);

        for (int i = 0; i < values.size(); i++) {
            String val = values.get(i);
            String testCategory = (i == 0 || val.equals("null")) ? "Negative" : "Positive";
            String testName = "test" + capitalize(methodName) + "_" + sanitizeParamName(val) + "_" + (i + 1);

            TestCase tc = new TestCase(
                    repositoryId,
                    "BLACK_BOX",
                    className,
                    methodName,
                    testName,
                    val,
                    determineExpectedResult(val, method.getTypeAsString())
            );
            tc.setTestCode(buildTestCode(className, methodName, val, method.getTypeAsString()));
            cases.add(tc);
        }

        return cases;
    }

    private List<String> getCandidateValues(String type) {
        String t = type.toLowerCase();
        if (t.equals("int") || t.equals("long") || t.equals("double") || t.equals("float") || t.equals("short")) {
            return boundaryAnalyzer.getBoundariesForType(type);
        } else if (t.equals("string") || t.equals("boolean") || t.contains("list")) {
            return partitionAnalyzer.getPartitionsForType(type);
        }
        return List.of("null", "new " + type + "()");
    }

    private String determineExpectedResult(String inputVal, String returnType) {
        if ("null".equals(inputVal)) {
            return "Throws IllegalArgumentException or returns default/null";
        }
        if ("void".equalsIgnoreCase(returnType)) {
            return "Executes without exception";
        }
        return "Returns non-null " + returnType;
    }

    private String buildTestCode(String className, String methodName, String paramValue, String returnType) {
        return "@Test\n" +
                "void test" + capitalize(methodName) + "() {\n" +
                "    // Arrange & Act\n" +
                "    " + className + " instance = new " + className + "();\n" +
                ("void".equalsIgnoreCase(returnType) ?
                        "    instance." + methodName + "(" + paramValue + ");\n" :
                        "    " + returnType + " result = instance." + methodName + "(" + paramValue + ");\n" +
                                "    org.junit.jupiter.api.Assertions.assertNotNull(result);\n") +
                "}";
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return "";
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }

    private String sanitizeParamName(String val) {
        return val.replaceAll("[^a-zA-Z0-9]", "");
    }
}
