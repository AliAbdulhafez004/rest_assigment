package com.automation.api.tests.negative;

import com.automation.api.base.BaseTest;
import com.automation.api.config.ConfigManager;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class NegativeCasesTest extends BaseTest {

    @Test(groups = "negative",
            description = "Login with the wrong password returns 400 with a schema-valid error body")
    public void login_withWrongPassword_returns400() {
        given()
                .baseUri(ConfigManager.getInstance().getBaseUrl())
                .contentType("application/json")
                .body("{\"userEmail\":\"" + ConfigManager.getInstance().getUserEmail()
                        + "\",\"userPassword\":\"definitely-the-wrong-password\"}")
                .when()
                .post("/auth/login")
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath("schemas/error-schema.json"));
    }

    @Test(groups = "negative",
            description = "A request with no Authorization header is rejected")
    public void getOrders_withoutToken_isRejected() {
        given()
                .spec(noAuthSpec())
                .when()
                .get(GET_ORDERS_ENDPOINT)
                .then()
                .statusCode(401);
    }

    @Test(groups = "negative",
            description = "A request with a malformed/invalid token is rejected")
    public void getOrders_withInvalidToken_isRejected() {
        given()
                .spec(invalidAuthSpec())
                .when()
                .get(GET_ORDERS_ENDPOINT)
                .then()
                .statusCode(401);
    }

    @Test(groups = "negative",
            description = "Searching for a product that doesn't exist returns an empty result set, not an error")
    public void productSearch_withNoMatches_returnsEmptyResults() {
        given()
                .spec(authSpec())
                .queryParam("key", "zzz-no-such-product-zzz")
                .when()
                .get(PRODUCT_SEARCH_ENDPOINT)
                .then()
                .statusCode(200)
                .body("results.size()", org.hamcrest.Matchers.equalTo(0));
    }

    @Test(groups = "negative",
            description = "Deleting a non-existent order ID returns a 4xx error")
    public void deleteOrder_withNonExistentId_returnsError() {
        given()
                .spec(authSpec())
                .body("{\"orderId\":\"non-existent-order-id-123\"}")
                .when()
                .delete(DELETE_ORDER_ENDPOINT)
                .then()
                .statusCode(org.hamcrest.Matchers.greaterThanOrEqualTo(400));
    }
}