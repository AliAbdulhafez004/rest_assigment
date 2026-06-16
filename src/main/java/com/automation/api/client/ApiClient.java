package com.automation.api.client;

import com.automation.api.auth.SessionTokenManager;
import com.automation.api.config.ConfigManager;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Builds RestAssured request specifications for the suite.
 * authenticatedRequest() pulls its token from SessionTokenManager - no test
 * ever logs in itself. Note: this API expects the raw token in the
 * Authorization header, with NO "Bearer " prefix.
 */
public final class ApiClient {

    private ApiClient() {
    }

    public static RequestSpecification authenticatedRequest() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigManager.getInstance().getBaseUrl())
                .setContentType(ContentType.JSON)
                .addHeader("Authorization", SessionTokenManager.getInstance().getToken())
                .build();
    }

    /** Used only by negative tests that need to prove unauthenticated calls are rejected. */
    public static RequestSpecification unauthenticatedRequest() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigManager.getInstance().getBaseUrl())
                .setContentType(ContentType.JSON)
                .build();
    }

    /** Used only by negative tests that need to prove a malformed/invalid token is rejected. */
    public static RequestSpecification invalidTokenRequest() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigManager.getInstance().getBaseUrl())
                .setContentType(ContentType.JSON)
                .addHeader("Authorization", "invalid.token.value")
                .build();
    }
}