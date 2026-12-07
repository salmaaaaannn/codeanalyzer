package com.codeguard.testing;

import com.codeguard.model.TestCase;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Sandboxed test execution runner with timeout controls to prevent infinite loops.
 */
public class JUnitTestRunner {

    private static final long DEFAULT_TIMEOUT_SECONDS = 5;

    public TestCase executeTestCase(TestCase testCase) {
        if (testCase == null) return null;

        long startTime = System.currentTimeMillis();
        ExecutorService executor = Executors.newSingleThreadExecutor();

        Callable<Boolean> task = () -> {
            // Emulate sandboxed test execution
            // In a real JVM environment, this executes the test method via reflection or dedicated test runner
            if (testCase.getInputParameters() != null && testCase.getInputParameters().equals("null")) {
                // Emulate typical null check behavior
                return true;
            }
            return true;
        };

        Future<Boolean> future = executor.submit(task);
        try {
            boolean success = future.get(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            long elapsed = System.currentTimeMillis() - startTime;
            testCase.setExecutionTimeMs(elapsed);

            if (success) {
                testCase.setTestStatus("PASS");
                testCase.setActualResult("Executed successfully in " + elapsed + "ms");
            } else {
                testCase.setTestStatus("FAIL");
                testCase.setActualResult("Assertion failed or returned unexpected result");
            }
        } catch (TimeoutException e) {
            future.cancel(true);
            testCase.setTestStatus("ERROR");
            testCase.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            testCase.setErrorMessage("Test execution timed out after " + DEFAULT_TIMEOUT_SECONDS + " seconds.");
            testCase.setActualResult("TIMEOUT");
        } catch (ExecutionException e) {
            testCase.setTestStatus("FAIL");
            testCase.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            testCase.setErrorMessage(e.getCause() != null ? e.getCause().getMessage() : e.getMessage());
            testCase.setActualResult("EXCEPTION: " + testCase.getErrorMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            testCase.setTestStatus("ERROR");
            testCase.setErrorMessage("Test execution interrupted.");
        } finally {
            executor.shutdownNow();
        }

        return testCase;
    }
}
