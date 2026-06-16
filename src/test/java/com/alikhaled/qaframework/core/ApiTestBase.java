package com.alikhaled.qaframework.core;

import io.restassured.RestAssured;
import org.testng.annotations.BeforeClass;

/**
 * ApiTestBase
 * ------------
 * Parent class for every test class in this framework. Its only job is
 * to make sure RestAssured.baseURI is pointed at the right environment
 * before a single HTTP call is made, by reading it from FrameworkConfig
 * rather than hardcoding it in each test class.
 *
 * Any test class that needs to make HTTP calls should extend this class
 * (see PlaceLifecycleTest, PlaceNegativeScenarioTest, and
 * SecuredCourseEndpointTest for examples). That way, if the target
 * environment ever changes, there is exactly one place that needs to
 * change: framework.properties, not every individual test file.
 */
public class ApiTestBase {

    /**
     * Runs once before any @Test method in the subclass, because
     * TestNG's @BeforeClass fires a single time per test class instance -
     * there's no need (and no benefit) to re-set the base URI before
     * every individual test method.
     */
    @BeforeClass(alwaysRun = true)
    public void configureBaseUriBeforeAnyTestRuns() {
        RestAssured.baseURI = FrameworkConfig.getInstance().getBaseUrl();
    }
}
