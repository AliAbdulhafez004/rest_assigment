package com.alikhaled.qaframework.suites;

import com.alikhaled.qaframework.core.ApiTestBase;
import com.alikhaled.qaframework.core.OAuthTokenManager;
import com.alikhaled.qaframework.core.RequestBuilderFactory;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.notNullValue;

/**
 * SecuredCourseEndpointTest
 * ----------------------------
 * Demonstrates and verifies the centralised OAuth2 handling end to end
 * against a real OAuth2-secured endpoint (as opposed to the Place API's
 * simple static-key auth):
 *
 *   - accessTokenShouldBeRetrievedCentrally proves OAuthTokenManager can
 *     successfully perform the client_credentials login and hand back a
 *     usable token.
 *   - getCourseDetailsUsingCentralTokenTest proves that token is actually
 *     accepted by the protected resource, with full status/body/schema
 *     assertions.
 *   - The two "...ShouldBeRejected" tests are the negative-case coverage
 *     for this endpoint: they prove a request with no token, or with an
 *     obviously invalid token, is correctly rejected with 401, rather than
 *     the API treating any non-empty value as good enough.
 *
 * The first two tests require a real, per-student OAuth2 client_id/
 * client_secret pair (see framework.properties) and will SKIP - not fail -
 * if that hasn't been configured, since that credential is something only
 * the person running this suite can obtain. The two rejection tests need
 * no credentials at all and will always run.
 */
public class SecuredCourseEndpointTest extends ApiTestBase {

    @Test
    public void accessTokenShouldBeRetrievedCentrally() {
        skipIfCredentialsAreMissing();

        String token = OAuthTokenManager.getAccessToken();

        Assert.assertNotNull(token, "Access token should not be null");
        Assert.assertFalse(token.isBlank(), "Access token should not be blank");
    }

    @Test(dependsOnMethods = "accessTokenShouldBeRetrievedCentrally")
    public void getCourseDetailsUsingCentralTokenTest() {
        skipIfCredentialsAreMissing();

        Response response = RequestBuilderFactory.authorizedCourseRequest()
                .when()
                .get("/oauthapi/getCourseDetails");

        response.then()
                .log().all()
                .statusCode(200)
                .body("instructor", notNullValue())
                .body(matchesJsonSchemaInClasspath("schemas/course-details-response-schema.json"));
    }

    /** Negative case: no access_token at all should be rejected, not treated as anonymous-allowed. */
    @Test
    public void getCourseDetailsWithoutTokenShouldBeRejected() {
        Response response = RequestBuilderFactory.unauthorizedCourseRequest()
                .when()
                .get("/oauthapi/getCourseDetails");

        response.then()
                .log().all()
                .statusCode(401);
    }

    /** Negative case: a syntactically-present but garbage token should be rejected, not silently accepted. */
    @Test
    public void getCourseDetailsWithInvalidTokenShouldBeRejected() {
        Response response = RequestBuilderFactory.invalidTokenCourseRequest()
                .when()
                .get("/oauthapi/getCourseDetails");

        response.then()
                .log().all()
                .statusCode(401);
    }

    /**
     * Shared guard used by both happy-path tests above. Throwing
     * SkipException (rather than failing, or silently doing nothing)
     * means the TestNG report clearly shows these tests as "skipped -
     * needs configuration" instead of looking like an unexplained pass
     * or a confusing failure.
     */
    private void skipIfCredentialsAreMissing() {
        if (!OAuthTokenManager.areCredentialsConfigured()) {
            throw new SkipException(
                    "OAuth2 credentials are not configured. Set oauth.client.id / oauth.client.secret " +
                    "in framework.properties, or pass -Doauth.client.id=... -Doauth.client.secret=... " +
                    "to run this test.");
        }
    }
}
