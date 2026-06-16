package com.alikhaled.qaframework.core;

import com.alikhaled.qaframework.models.PlaceCreationPayload;
import io.restassured.response.Response;

/**
 * PlaceApiGateway
 * ----------------
 * Thin wrapper around the four operations the Place mock API exposes:
 * add, get, update, delete. Test classes call methods on this class
 * instead of building raw RestAssured calls inline - that keeps the
 * actual test files focused on "what are we asserting", while this class
 * owns "how exactly do we talk to this API".
 *
 * Every method here returns the raw Response object rather than asserting
 * anything itself - assertions belong in the test classes, not buried
 * inside a helper, so failures are reported against the actual @Test
 * method that triggered them.
 */
public class PlaceApiGateway {

    /**
     * Creates a new place. The request body is a strongly-typed POJO
     * (PlaceCreationPayload) rather than a hand-built JSON string, which
     * means a typo in a field name would be caught by the compiler instead
     * of surfacing as a confusing runtime API error.
     */
    public Response addPlace(PlaceCreationPayload requestBody) {
        return RequestBuilderFactory.placeRequest()
                .body(requestBody)
                .when()
                .post("/maps/api/place/add/json");
    }

    /** Fetches the details of a previously-created place by its place_id. */
    public Response getPlace(String placeId) {
        return RequestBuilderFactory.placeRequest()
                .queryParam("place_id", placeId)
                .when()
                .get("/maps/api/place/get/json");
    }

    /**
     * Updates the address of an existing place. Built as a hand-written
     * JSON string rather than a POJO here because the update payload is a
     * small, fixed shape (place_id + address + key) that doesn't warrant
     * its own dedicated class the way the larger "add" payload does.
     */
    public Response updatePlace(String placeId, String newAddress) {
        String requestBodyJson = "{\n" +
                "  \"place_id\": \"" + placeId + "\",\n" +
                "  \"address\": \"" + newAddress + "\",\n" +
                "  \"key\": \"" + FrameworkConfig.getInstance().getPlaceApiKey() + "\"\n" +
                "}";

        return RequestBuilderFactory.placeRequest()
                .body(requestBodyJson)
                .when()
                .put("/maps/api/place/update/json");
    }

    /** Deletes a place by its place_id - used both as its own test and as cleanup after other tests. */
    public Response deletePlace(String placeId) {
        String requestBodyJson = "{\n" +
                "  \"place_id\": \"" + placeId + "\"\n" +
                "}";

        return RequestBuilderFactory.placeRequest()
                .body(requestBodyJson)
                .when()
                .delete("/maps/api/place/delete/json");
    }
}
