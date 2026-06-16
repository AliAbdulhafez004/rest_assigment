package com.alikhaled.qaframework.core;

import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

/**
 * RequestBuilderFactory
 * -----------------------
 * Every HTTP request this framework sends is built starting from one of
 * the methods in this class. Centralising request construction here means
 * the "how do we authenticate" decision is made in exactly one place per
 * API, instead of being repeated (and potentially getting out of sync)
 * inside every individual test method.
 *
 * Two different APIs, two different auth styles:
 *   - The Place mock API authenticates with a static API key passed as a
 *     query parameter (see placeRequest()).
 *   - The course-details API authenticates with a real OAuth2 bearer-style
 *     access_token query parameter, sourced from OAuthTokenManager
 *     (see authorizedCourseRequest()).
 *
 * The two "broken auth on purpose" methods at the bottom
 * (unauthorizedCourseRequest, invalidTokenCourseRequest) exist purely to
 * support negative tests that prove the secured endpoint actually rejects
 * requests without valid credentials.
 */
public final class RequestBuilderFactory {

    /** Private constructor: this class is a pure namespace for static factory methods. */
    private RequestBuilderFactory() {
    }

    /**
     * Request spec for the Place mock API. Adds the API key (read centrally
     * from FrameworkConfig, never hardcoded here) and logs the full
     * outgoing request, which makes diagnosing a failing assertion much
     * faster - you see exactly what was sent, not just what came back.
     */
    public static RequestSpecification placeRequest() {
        return given()
                .queryParam("key", FrameworkConfig.getInstance().getPlaceApiKey())
                .header("Content-Type", "application/json")
                .log().all();
    }

    /**
     * Request spec for the course-details endpoint, authenticated with a
     * real centrally-managed OAuth2 token. This is the method every
     * "happy path" test against that endpoint should use.
     */
    public static RequestSpecification authorizedCourseRequest() {
        return given()
                .baseUri(FrameworkConfig.getInstance().getBaseUrl())
                .queryParam("access_token", OAuthTokenManager.getAccessToken())
                .log().all();
    }

    /**
     * Deliberately omits any access_token at all. Used only by the negative
     * test that proves the endpoint rejects unauthenticated requests.
     */
    public static RequestSpecification unauthorizedCourseRequest() {
        return given()
                .baseUri(FrameworkConfig.getInstance().getBaseUrl())
                .log().all();
    }

    /**
     * Sends a syntactically-token-shaped but semantically meaningless value.
     * Used only by the negative test that proves the endpoint rejects a
     * garbage/invalid token rather than treating any non-empty string as valid.
     */
    public static RequestSpecification invalidTokenCourseRequest() {
        return given()
                .baseUri(FrameworkConfig.getInstance().getBaseUrl())
                .queryParam("access_token", "this-is-not-a-real-token")
                .log().all();
    }
}
