package com.codeguard.report;

/**
 * Calculates a standardized 0-100 Quality Health Score for a repository:
 * - Bug Analysis: 30% weight
 * - Code Quality & Smells: 25% weight
 * - Security & Dependencies: 25% weight
 * - Test Coverage: 20% weight
 */
public class QualityScoreCalculator {

    public static class ScoreBreakdown {
        private final double bugScore;       // 0 - 30
        private final double qualityScore;   // 0 - 25
        private final double securityScore;  // 0 - 25
        private final double testScore;      // 0 - 20
        private final double totalScore;     // 0 - 100
        private final String grade;          // A, B, C, D, F

        public ScoreBreakdown(double bugScore, double qualityScore, double securityScore, double testScore) {
            this.bugScore = Math.max(0, Math.min(30, bugScore));
            this.qualityScore = Math.max(0, Math.min(25, qualityScore));
            this.securityScore = Math.max(0, Math.min(25, securityScore));
            this.testScore = Math.max(0, Math.min(20, testScore));
            this.totalScore = Math.max(0, Math.min(100, this.bugScore + this.qualityScore + this.securityScore + this.testScore));

            if (this.totalScore >= 90) this.grade = "A";
            else if (this.totalScore >= 80) this.grade = "B";
            else if (this.totalScore >= 70) this.grade = "C";
            else if (this.totalScore >= 60) this.grade = "D";
            else this.grade = "F";
        }

        public double getBugScore() { return bugScore; }
        public double getQualityScore() { return qualityScore; }
        public double getSecurityScore() { return securityScore; }
        public double getTestScore() { return testScore; }
        public double getTotalScore() { return totalScore; }
        public String getGrade() { return grade; }
    }

    public ScoreBreakdown calculate(int highBugs, int mediumBugs, int codeSmells,
                                   int criticalSec, int highSec, double coveragePercent) {
        // 1. Bug score (max 30): Deduct 5 pts per high bug, 2 pts per medium bug
        double bugDeduction = (highBugs * 5.0) + (mediumBugs * 2.0);
        double bugScore = Math.max(0, 30.0 - bugDeduction);

        // 2. Code Quality score (max 25): Deduct 1 pt per 2 code smells
        double qualityDeduction = codeSmells * 0.5;
        double qualityScore = Math.max(0, 25.0 - qualityDeduction);

        // 3. Security score (max 25): Deduct 10 pts per critical sec issue, 5 pts per high sec
        double secDeduction = (criticalSec * 10.0) + (highSec * 5.0);
        double securityScore = Math.max(0, 25.0 - secDeduction);

        // 4. Test score (max 20): proportional to coverage percentage (0-100%)
        double normalizedCoverage = Math.max(0, Math.min(100, coveragePercent));
        double testScore = (normalizedCoverage / 100.0) * 20.0;

        return new ScoreBreakdown(bugScore, qualityScore, securityScore, testScore);
    }
}
