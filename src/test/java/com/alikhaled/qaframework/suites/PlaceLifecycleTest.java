package com.alikhaled.qaframework.suites;

import com.alikhaled.qaframework.core.ApiTestBase;
import com.alikhaled.qaframework.core.PlaceApiGateway;
import com.alikhaled.qaframework.models.PlaceCreationPayload;
import com.alikhaled.qaframework.models.PlacePayloadFactory;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

/**
 * PlaceLifecycleTest
 * --------------------
 * Covers the full CRUD lifecycle of a single Place resource, end to end,
 * as one connected chain rather than five independent tests:
 *
 *   1. createPlaceTest        - creates a place, captures its place_id
 *   2. getCreatedPlaceTest     - reuses that place_id to fetch it back
 *   3. updatePlaceTest         - reuses the same place_id to change its address
 *   4. verifyUpdatedPlaceTest  - reuses the place_id again to confirm the change stuck
 *   5. deletePlaceTest         - reuses the place_id one last time to clean it up
 *
 * Every step asserts three things on the response: the HTTP status code,
 * specific fields in the response body, and that the whole body matches a
 * JSON schema file under src/test/resources/schemas. The dependsOnMethods
 * chain means TestNG runs these in the declared order and will skip (not
 * silently pass) any later step if an earlier one fails - if create fails,
 * there's no place_id to chase down, so the rest of the chain correctly
 * never runs.
 */
public class PlaceLifecycleTest extends ApiTestBase {

    private final PlaceApiGateway placeApiGateway = new PlaceApiGateway();

    /** Carries the place_id created in step 1 forward to every later step in this chain. */
    private String placeId;

    /** Carries the new address set in step 3 forward so step 4 can verify it actually persisted. */
    private String updatedAddress;

    @Test(priority = 1)
    public void createPlaceTest() {
        PlaceCreationPayload requestBody = PlacePayloadFactory.validPlace();

        Response response = placeApiGateway.addPlace(requestBody);

        response.then()
                .log().all()
                .statusCode(200)
                .body("status", equalTo("OK"))
                .body(matchesJsonSchemaInClasspath("schemas/place-created-response-schema.json"));

        // Capture the ID the API generated so every later step in this
        // chain can act on the exact same resource we just created.
        placeId = response.jsonPath().getString("place_id");
        Assert.assertNotNull(placeId, "place_id should not be null after creating a place");
    }

    @Test(priority = 2, dependsOnMethods = "createPlaceTest")
    public void getCreatedPlaceTest() {
        Response response = placeApiGateway.getPlace(placeId);

        response.then()
                .log().all()
                .statusCode(200)
                .body("name", equalTo("Mazen API Test House"))
                .body("address", equalTo("29, side layout, cohen 09"))
                .body(matchesJsonSchemaInClasspath("schemas/place-details-response-schema.json"));
    }

    @Test(priority = 3, dependsOnMethods = "createPlaceTest")
    public void updatePlaceTest() {
        updatedAddress = "New API Test Address";

        Response response = placeApiGateway.updatePlace(placeId, updatedAddress);

        response.then()
                .log().all()
                .statusCode(200)
                .body("msg", equalTo("Address successfully updated"))
                .body(matchesJsonSchemaInClasspath("schemas/place-updated-response-schema.json"));
    }

    @Test(priority = 4, dependsOnMethods = "updatePlaceTest")
    public void verifyUpdatedPlaceTest() {
        // Re-fetch the same place_id to prove the update from the
        // previous step actually persisted server-side, rather than just
        // trusting the update call's own response.
        Response response = placeApiGateway.getPlace(placeId);

        response.then()
                .log().all()
                .statusCode(200)
                .body("address", equalTo(updatedAddress))
                .body(matchesJsonSchemaInClasspath("schemas/place-details-response-schema.json"));
    }

    @Test(priority = 5, dependsOnMethods = "createPlaceTest")
    public void deletePlaceTest() {
        // Depends only on createPlaceTest (not on updatePlaceTest/
        // verifyUpdatedPlaceTest), so this cleanup step still runs and
        // removes the resource even if the update steps failed -
        // we never want to leak a created place just because a later
        // assertion in the chain didn't pass.
        Response response = placeApiGateway.deletePlace(placeId);

        response.then()
                .log().all()
                .statusCode(200)
                .body("status", equalTo("OK"))
                .body(matchesJsonSchemaInClasspath("schemas/place-deleted-response-schema.json"));
    }
}
