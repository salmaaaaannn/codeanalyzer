package com.codeguard.testing;

import com.codeguard.dao.CoverageDAO;
import com.codeguard.dao.TestCaseDAO;
import com.codeguard.exception.DatabaseException;
import com.codeguard.model.CoverageReport;
import com.codeguard.model.Repository;
import com.codeguard.model.TestCase;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service orchestrating Black Box test execution, White Box coverage analysis,
 * and database persistence.
 */
public class TestValidationService {

    private static final Logger LOGGER = Logger.getLogger(TestValidationService.class.getName());

    private final BlackBoxTester blackBoxTester;
    private final WhiteBoxTester whiteBoxTester;
    private final TestCaseDAO testCaseDAO;
    private final CoverageDAO coverageDAO;

    public TestValidationService() {
        this(new BlackBoxTester(), new WhiteBoxTester(), new TestCaseDAO(), new CoverageDAO());
    }

    public TestValidationService(BlackBoxTester blackBoxTester, WhiteBoxTester whiteBoxTester,
                                 TestCaseDAO testCaseDAO, CoverageDAO coverageDAO) {
        this.blackBoxTester = blackBoxTester != null ? blackBoxTester : new BlackBoxTester();
        this.whiteBoxTester = whiteBoxTester != null ? whiteBoxTester : new WhiteBoxTester();
        this.testCaseDAO = testCaseDAO != null ? testCaseDAO : new TestCaseDAO();
        this.coverageDAO = coverageDAO != null ? coverageDAO : new CoverageDAO();
    }

    public List<TestCase> runBlackBoxSuite(Repository repo, BiConsumer<Integer, Integer> progressCallback) {
        if (repo == null || repo.getLocalPath() == null) return List.of();
        Path repoPath = Paths.get(repo.getLocalPath());

        List<TestCase> executed = blackBoxTester.runBlackBoxTests(repoPath, repo.getRepositoryId(), progressCallback);
        try {
            if (!executed.isEmpty()) {
                testCaseDAO.saveAll(executed, repo.getRepositoryId());
            }
        } catch (DatabaseException e) {
            LOGGER.log(Level.WARNING, "Failed to persist test cases to database: " + e.getMessage());
        }

        return executed;
    }

    public CoverageReport runCoverageSuite(Repository repo, int testCount) {
        if (repo == null || repo.getLocalPath() == null) return new CoverageReport();
        Path repoPath = Paths.get(repo.getLocalPath());

        CoverageReport report = whiteBoxTester.runWhiteBoxAnalysis(repoPath, repo.getRepositoryId(), testCount);
        try {
            report = coverageDAO.save(report);
        } catch (DatabaseException e) {
            LOGGER.log(Level.WARNING, "Failed to persist coverage report to database: " + e.getMessage());
        }

        return report;
    }

    public List<TestCase> getExecutedTests(int repositoryId) throws DatabaseException {
        return testCaseDAO.findByRepositoryId(repositoryId);
    }

    public Optional<CoverageReport> getLatestCoverage(int repositoryId) throws DatabaseException {
        return coverageDAO.findLatestByRepositoryId(repositoryId);
    }

    public BlackBoxTester getBlackBoxTester() {
        return blackBoxTester;
    }
}
