package com.alikhaled.qaframework.core;

import io.restassured.path.json.JsonPath;

import static io.restassured.RestAssured.given;

/**
 * OAuthTokenManager
 * ------------------
 * This is the ONE and ONLY place in the entire framework that calls the
 * OAuth2 token endpoint. Every test or helper that needs an authenticated
 * call to the secured course-details endpoint goes through
 * getAccessToken() here rather than performing its own login - that's
 * what "centralising OAuth2 token retrieval and reusing it across tests"
 * actually means in practice: one method owns the login call, and its
 * result is cached and handed out to anyone who asks.
 *
 * Token lifecycle in this implementation:
 *   - The first call to getAccessToken() performs the real login request
 *     and stores the resulting token in a static field.
 *   - Every subsequent call within the same JVM run returns that cached
 *     token immediately, with no further network call.
 *   - invalidateToken() exists for the rare case a test deliberately
 *     wants to force a fresh login (for example, after testing what
 *     happens when a token is revoked).
 *
 * This class deliberately does NOT try to parse or honour a token expiry
 * value, because the underlying training API's login response doesn't
 * return one - there's nothing to schedule a refresh against. If you point
 * this at a real OAuth2 provider that does return "expires_in", that's the
 * one piece of logic you'd want to add back in.
 */
public class OAuthTokenManager {

    /**
     * Cached access token, shared by every test in the JVM. Static and
     * synchronized-access (see getAccessToken()/invalidateToken() below)
     * so this behaves correctly even if TestNG ever runs tests in parallel.
     */
    private static String cachedAccessToken;

    /**
     * Tests should call this before attempting anything that needs OAuth2,
     * so that a missing credential produces a clean, intentional skip
     * rather than a confusing failure deep inside an HTTP call.
     */
    public static boolean areCredentialsConfigured() {
        FrameworkConfig config = FrameworkConfig.getInstance();
        String clientId = config.getOAuthClientId();
        String clientSecret = config.getOAuthClientSecret();
        return clientId != null && !clientId.isEmpty()
                && clientSecret != null && !clientSecret.isEmpty();
    }

    /**
     * Returns a valid OAuth2 access token, performing the actual
     * client_credentials login request only on the very first call.
     * synchronized so two threads can never both attempt a login at once
     * and end up making two redundant token requests.
     */
    public static synchronized String getAccessToken() {
        if (cachedAccessToken == null) {
            cachedAccessToken = performLoginAndExtractToken();
        }
        return cachedAccessToken;
    }

    /** Forces the next getAccessToken() call to log in again from scratch. */
    public static synchronized void invalidateToken() {
        cachedAccessToken = null;
    }

    /**
     * Performs the actual OAuth2 client_credentials grant request and
     * pulls the access_token field out of the JSON response. Kept as a
     * private helper so getAccessToken() stays easy to read - the caching
     * logic and the "how do we actually log in" logic are separated.
     */
    private static String performLoginAndExtractToken() {
        FrameworkConfig config = FrameworkConfig.getInstance();
        String clientId = config.getOAuthClientId();
        String clientSecret = config.getOAuthClientSecret();

        if (clientId == null || clientId.isEmpty() || clientSecret == null || clientSecret.isEmpty()) {
            throw new IllegalStateException(
                    "OAuth2 credentials are missing. Set oauth.client.id / oauth.client.secret in " +
                    "framework.properties, pass -Doauth.client.id=... -Doauth.client.secret=... on the " +
                    "command line, or set CLIENT_ID / CLIENT_SECRET environment variables.");
        }

        String rawJsonResponse = given()
                .baseUri(config.getBaseUrl())
                .formParam("client_id", clientId)
                .formParam("client_secret", clientSecret)
                .formParam("grant_type", "client_credentials")
                .formParam("scope", "trust")
                .log().all()
                .when()
                .post("/oauthapi/oauth2/resourceOwner/token")
                .then()
                .log().all()
                .statusCode(200)
                .extract()
                .asString();

        String extractedToken = new JsonPath(rawJsonResponse).getString("access_token");

        if (extractedToken == null || extractedToken.isEmpty()) {
            throw new IllegalStateException(
                    "Login succeeded with HTTP 200 but the response did not contain an access_token field. " +
                    "Raw response was: " + rawJsonResponse);
        }

        return extractedToken;
    }
}
