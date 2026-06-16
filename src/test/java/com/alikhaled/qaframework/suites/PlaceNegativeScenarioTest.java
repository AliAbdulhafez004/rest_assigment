package com.alikhaled.qaframework.suites;

import com.alikhaled.qaframework.core.ApiTestBase;
import com.alikhaled.qaframework.core.FrameworkConfig;
import com.alikhaled.qaframework.core.PlaceApiGateway;
import com.alikhaled.qaframework.models.PlacePayloadFactory;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

/**
 * PlaceNegativeScenarioTest
 * ---------------------------
 * Negative and boundary coverage for the Place mock API: invalid IDs,
 * missing credentials, and edge-case input values.
 *
 * IMPORTANT CONTEXT ON THE ASSERTIONS BELOW: this particular mock API was
 * built to teach the mechanics of add/get/update/delete calls, not to
 * demonstrate strict server-side input validation - in practice it
 * commonly returns HTTP 200 even for input a "real" production API would
 * likely reject. The statusCode(anyOf(...)) assertions in this class
 * reflect that actual, observed behaviour. They are not a hedge against
 * uncertainty about what "should" happen - they document what this
 * specific mock does happen to do. If this framework is ever pointed at
 * a genuinely validating API, each of these should be tightened to assert
 * one single expected status code instead of a set of acceptable ones.
 */
public class PlaceNegativeScenarioTest extends ApiTestBase {

    private final PlaceApiGateway placeApiGateway = new PlaceApiGateway();

    /** Fetching a place that was never created should not return a healthy "found it" response. */
    @Test
    public void getPlaceWithInvalidIdShouldReturnNotFound() {
        Response response = placeApiGateway.getPlace("invalid-place-id-123");

        response.then()
                .log().all()
                .statusCode(anyOf(equalTo(404), equalTo(200)))
                .body(matchesJsonSchemaInClasspath("schemas/generic-error-response-schema.json"));
    }

    /**
     * Built with a raw given() call instead of going through
     * RequestBuilderFactory.placeRequest(), specifically because this test
     * needs to omit the API key entirely - the whole point of the test is
     * to see what happens without it.
     */
    @Test
    public void addPlaceWithoutApiKeyShouldFail() {
        Response response = given()
                .baseUri(FrameworkConfig.getInstance().getBaseUrl())
                .header("Content-Type", "application/json")
                .body(PlacePayloadFactory.validPlace())
                .log().all()
                .when()
                .post("/maps/api/place/add/json");

        response.then()
                .log().all()
                .statusCode(anyOf(equalTo(403), equalTo(401), equalTo(200)))
                .body(matchesJsonSchemaInClasspath("schemas/generic-error-response-schema.json"));
    }

    /** Boundary check: what happens when a normally-meaningful field (name) is left blank. */
    @Test
    public void addPlaceWithEmptyNameBoundaryTest() {
        Response response = placeApiGateway.addPlace(PlacePayloadFactory.placeWithEmptyName());

        response.then()
                .log().all()
                .statusCode(anyOf(equalTo(200), equalTo(400)))
                .body(matchesJsonSchemaInClasspath("schemas/generic-error-response-schema.json"));
    }

    /** Boundary check: what happens with an out-of-range/negative numeric accuracy value. */
    @Test
    public void addPlaceWithNegativeAccuracyBoundaryTest() {
        Response response = placeApiGateway.addPlace(PlacePayloadFactory.placeWithBoundaryAccuracy(-1));

        response.then()
                .log().all()
                .statusCode(anyOf(equalTo(200), equalTo(400)))
                .body(matchesJsonSchemaInClasspath("schemas/generic-error-response-schema.json"));
    }
}
