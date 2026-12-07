package com.codeguard.testing;

import com.codeguard.model.TestCase;

import java.util.List;

/**
 * Analyzes batches of test case execution outcomes and calculates statistics.
 */
public class TestResultAnalyzer {

    public static class TestExecutionSummary {
        private final int total;
        private final int passed;
        private final int failed;
        private final int errors;
        private final double passRate;
        private final long totalDurationMs;

        public TestExecutionSummary(int total, int passed, int failed, int errors, double passRate, long totalDurationMs) {
            this.total = total;
            this.passed = passed;
            this.failed = failed;
            this.errors = errors;
            this.passRate = passRate;
            this.totalDurationMs = totalDurationMs;
        }

        public int getTotal() { return total; }
        public int getPassed() { return passed; }
        public int getFailed() { return failed; }
        public int getErrors() { return errors; }
        public double getPassRate() { return passRate; }
        public long getTotalDurationMs() { return totalDurationMs; }
    }

    public TestExecutionSummary analyzeResults(List<TestCase> cases) {
        if (cases == null || cases.isEmpty()) {
            return new TestExecutionSummary(0, 0, 0, 0, 0.0, 0);
        }

        int total = cases.size();
        int passed = 0, failed = 0, errors = 0;
        long duration = 0;

        for (TestCase tc : cases) {
            duration += tc.getExecutionTimeMs();
            String status = tc.getTestStatus() != null ? tc.getTestStatus().toUpperCase() : "PENDING";
            switch (status) {
                case "PASS" -> passed++;
                case "FAIL" -> failed++;
                case "ERROR" -> errors++;
            }
        }

        double rate = total > 0 ? (passed * 100.0 / total) : 0.0;
        return new TestExecutionSummary(total, passed, failed, errors, Math.round(rate * 10.0) / 10.0, duration);
    }
}
