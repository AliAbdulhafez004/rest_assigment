package com.automation.api.listeners;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestExecutionListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        log("STARTED", result);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log("PASSED", result);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log("FAILED", result);
        if (result.getThrowable() != null) {
            System.out.println("    Reason: " + result.getThrowable().getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log("SKIPPED", result);
    }

    @Override
    public void onStart(ITestContext context) {
        System.out.println("=== Suite started: " + context.getName() + " ===");
    }

    @Override
    public void onFinish(ITestContext context) {
        System.out.println("=== Suite finished: " + context.getName()
                + " | Passed=" + context.getPassedTests().size()
                + " Failed=" + context.getFailedTests().size()
                + " Skipped=" + context.getSkippedTests().size() + " ===");
    }

    private void log(String status, ITestResult result) {
        System.out.println("[" + status + "] " + result.getTestClass().getName()
                + "." + result.getMethod().getMethodName());
    }
}