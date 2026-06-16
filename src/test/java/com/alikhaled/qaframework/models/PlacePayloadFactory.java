package com.alikhaled.qaframework.models;

import java.util.Arrays;

/**
 * PlacePayloadFactory
 * ----------------------
 * Builds ready-to-send PlaceCreationPayload instances for tests. Keeping
 * test-data construction here, rather than inline inside each @Test
 * method, means a happy-path payload and a deliberately-broken payload
 * both read as a single, self-explanatory method call at the call site -
 * the test method itself stays focused on the request/assert/verify flow
 * rather than on building location coordinates and address strings.
 */
public class PlacePayloadFactory {

    /**
     * A complete, valid payload with every field populated sensibly.
     * This is what the happy-path CRUD tests use to create a place.
     */
    public static PlaceCreationPayload validPlace() {
        return new PlaceCreationPayload(
                new PlaceCreationPayload.Location(-38.383494, 33.427362),
                50,
                "Mazen API Test House",
                "(+91) 983 893 3937",
                "29, side layout, cohen 09",
                Arrays.asList("shoe park", "shop"),
                "http://google.com",
                "French-IN"
        );
    }

    /**
     * Identical to validPlace() except the name field is an empty string -
     * used by the boundary test that checks how the API responds when a
     * normally-required-looking field is left blank.
     */
    public static PlaceCreationPayload placeWithEmptyName() {
        return new PlaceCreationPayload(
                new PlaceCreationPayload.Location(-38.383494, 33.427362),
                50,
                "",
                "(+91) 983 893 3937",
                "29, side layout, cohen 09",
                Arrays.asList("shoe park", "shop"),
                "http://google.com",
                "French-IN"
        );
    }

    /**
     * Identical to validPlace() except the accuracy value is supplied by
     * the caller - used to probe boundary/invalid numeric input such as a
     * negative accuracy value.
     */
    public static PlaceCreationPayload placeWithBoundaryAccuracy(int accuracy) {
        return new PlaceCreationPayload(
                new PlaceCreationPayload.Location(-38.383494, 33.427362),
                accuracy,
                "Boundary Accuracy Place",
                "(+91) 983 893 3937",
                "29, side layout, cohen 09",
                Arrays.asList("shoe park", "shop"),
                "http://google.com",
                "French-IN"
        );
    }
}
