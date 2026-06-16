package com.automation.api.base;

import com.automation.api.client.ApiClient;
import com.automation.api.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeSuite;

import static io.restassured.RestAssured.given;

public abstract class BaseTest {

    protected static final String ADD_TO_CART_ENDPOINT = "/order/add-to-cart";
    protected static final String CREATE_ORDER_ENDPOINT = "/order/create-order";
    protected static final String GET_ORDERS_ENDPOINT = "/order/get-orders-detail";
    protected static final String DELETE_ORDER_ENDPOINT = "/order/delete-order";
    protected static final String PRODUCT_SEARCH_ENDPOINT = "/productsearch";

    @BeforeSuite(alwaysRun = true)
    public void globalSetup() {
        RestAssured.baseURI = ConfigManager.getInstance().getBaseUrl();
        RestAssured.useRelaxedHTTPSValidation();
    }

    protected RequestSpecification authSpec() {
        return ApiClient.authenticatedRequest();
    }

    protected RequestSpecification noAuthSpec() {
        return ApiClient.unauthenticatedRequest();
    }

    protected RequestSpecification invalidAuthSpec() {
        return ApiClient.invalidTokenRequest();
    }

    /** Searches for a product and returns the first matching product's ID. */
    protected String searchFirstProductId(String key) {
        return given()
                .spec(authSpec())
                .queryParam("key", key)
                .when()
                .get(PRODUCT_SEARCH_ENDPOINT)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getString("results[0].id");
    }

    /** Adds one unit of the given product to the cart. */
    protected void addProductToCart(String productId) {
        given()
                .spec(authSpec())
                .body("{\"orders\":[{\"productId\":\"" + productId + "\",\"quantity\":1}]}")
                .when()
                .post(ADD_TO_CART_ENDPOINT)
                .then()
                .statusCode(200);
    }

    /**
     * Places an order for the given product (search -> add to cart -> create order)
     * and returns the resulting order ID.
     *
     * NOTE: this asserts 201 Created. If your account/run gets a 200 instead,
     * change the statusCode() call below - the response body printed in the
     * failure message will show you which one it actually returned.
     */
    protected String createOrderForProduct(String productId) {
        addProductToCart(productId);

        String country = ConfigManager.getInstance().getOrderCountry();

        return given()
                .spec(authSpec())
                .body("{\"orders\":[{\"productId\":\"" + productId + "\",\"quantity\":1}],\"country\":\"" + country + "\"}")
                .when()
                .post(CREATE_ORDER_ENDPOINT)
                .then()
                .statusCode(201)
                .extract()
                .jsonPath()
                .getString("orders[0]");
    }

    /** Deletes an order by ID. */
    protected void deleteOrder(String orderId) {
        given()
                .spec(authSpec())
                .body("{\"orderId\":\"" + orderId + "\"}")
                .when()
                .delete(DELETE_ORDER_ENDPOINT);
    }
}