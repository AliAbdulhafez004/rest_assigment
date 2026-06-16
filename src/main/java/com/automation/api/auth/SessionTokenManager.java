package com.automation.api.auth;

import com.automation.api.config.ConfigManager;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

/**
 * Centralised login/token retrieval and reuse.
 *
 * Note on naming: this training API is NOT real OAuth2 - there's no
 * client_credentials grant and the login response doesn't return an
 * expiry, so this is a session-token login, not an OAuth2 token endpoint.
 * It's named accordingly. The architectural goal you asked for - log in
 * once, cache the token, reuse it everywhere, never duplicate auth logic
 * per test - is preserved exactly the same way it would be for true OAuth2.
 *
 * Because the API gives no expiry, the token is fetched once per JVM run
 * and reused for the whole suite. invalidateToken() is available for
 * negative tests that need to force a fresh login.
 */
public final class SessionTokenManager {

    private static volatile SessionTokenManager instance;

    private final ConfigManager config = ConfigManager.getInstance();

    private volatile String token;

    private SessionTokenManager() {
    }

    public static SessionTokenManager getInstance() {
        if (instance == null) {
            synchronized (SessionTokenManager.class) {
                if (instance == null) {
                    instance = new SessionTokenManager();
                }
            }
        }
        return instance;
    }

    /** Returns a valid token, logging in on first use and reusing it afterwards. */
    public synchronized String getToken() {
        if (token == null) {
            login();
        }
        return token;
    }

    /** Forces the next call to getToken() to log in again. */
    public synchronized void invalidateToken() {
        token = null;
    }

    private void login() {
        Response response = io.restassured.RestAssured.given()
                .baseUri(config.getBaseUrl())
                .contentType(ContentType.JSON)
                .body("{"
                        + "\"userEmail\":\"" + config.getUserEmail() + "\","
                        + "\"userPassword\":\"" + config.getUserPassword() + "\""
                        + "}")
                .when()
                .post("/auth/login")
                .then()
                .extract()
                .response();

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Login failed: " + response.statusCode() + " - " + response.asString());
        }

        token = response.jsonPath().getString("token");

        if (token == null || token.isEmpty()) {
            throw new IllegalStateException("Login response did not contain a token: " + response.asString());
        }
    }
}