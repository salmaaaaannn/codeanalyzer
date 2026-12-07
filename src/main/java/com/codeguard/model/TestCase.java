package com.codeguard.model;

import java.sql.Timestamp;

/**
 * Domain model representing an automated Black Box or AI-generated test case execution.
 */
public class TestCase {

    private int testId;
    private int repositoryId;
    private int scanId;
    private String testType; // BLACK_BOX, BOUNDARY, EQUIVALENCE, UNIT, AI_GENERATED
    private String targetClass;
    private String targetMethod;
    private String testName;
    private String inputParameters;
    private String expectedResult;
    private String actualResult;
    private String testStatus; // PASS, FAIL, SKIPPED, ERROR, PENDING
    private long executionTimeMs;
    private String errorMessage;
    private String testCode;
    private Timestamp createdAt;

    public TestCase() {
        this.testStatus = "PENDING";
    }

    public TestCase(int repositoryId, String testType, String targetClass, String targetMethod,
                    String testName, String inputParameters, String expectedResult) {
        this();
        this.repositoryId = repositoryId;
        this.testType = testType;
        this.targetClass = targetClass;
        this.targetMethod = targetMethod;
        this.testName = testName;
        this.inputParameters = inputParameters;
        this.expectedResult = expectedResult;
    }

    public int getTestId() {
        return testId;
    }

    public void setTestId(int testId) {
        this.testId = testId;
    }

    public int getRepositoryId() {
        return repositoryId;
    }

    public void setRepositoryId(int repositoryId) {
        this.repositoryId = repositoryId;
    }

    public int getScanId() {
        return scanId;
    }

    public void setScanId(int scanId) {
        this.scanId = scanId;
    }

    public String getTestType() {
        return testType;
    }

    public void setTestType(String testType) {
        this.testType = testType;
    }

    public String getTargetClass() {
        return targetClass;
    }

    public void setTargetClass(String targetClass) {
        this.targetClass = targetClass;
    }

    public String getTargetMethod() {
        return targetMethod;
    }

    public void setTargetMethod(String targetMethod) {
        this.targetMethod = targetMethod;
    }

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public String getInputParameters() {
        return inputParameters;
    }

    public void setInputParameters(String inputParameters) {
        this.inputParameters = inputParameters;
    }

    public String getExpectedResult() {
        return expectedResult;
    }

    public void setExpectedResult(String expectedResult) {
        this.expectedResult = expectedResult;
    }

    public String getActualResult() {
        return actualResult;
    }

    public void setActualResult(String actualResult) {
        this.actualResult = actualResult;
    }

    public String getTestStatus() {
        return testStatus;
    }

    public void setTestStatus(String testStatus) {
        this.testStatus = testStatus;
    }

    public long getExecutionTimeMs() {
        return executionTimeMs;
    }

    public void setExecutionTimeMs(long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getTestCode() {
        return testCode;
    }

    public void setTestCode(String testCode) {
        this.testCode = testCode;
    }

    public int getTestCaseId() {
        return testId;
    }

    public String getClassName() {
        return targetClass;
    }

    public String getMethodName() {
        return targetMethod;
    }

    public String getExecutionStatus() {
        return testStatus;
    }

    public String getExpectedOutput() {
        return expectedResult;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "[" + testStatus + "] " + targetClass + "." + targetMethod + ": " + testName;
    }
}
