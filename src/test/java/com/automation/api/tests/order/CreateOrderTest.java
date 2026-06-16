package com.automation.api.tests.order;

import com.automation.api.base.BaseTest;
import com.automation.api.config.ConfigManager;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.notNullValue;

public class CreateOrderTest extends BaseTest {

    private String createdOrderId;

    @Test(groups = {"crud", "smoke"},
            description = "Search a product, add it to cart, create an order: 201 + schema-valid body + a returned order ID")
    public void createOrder_returnsCreatedOrderWithValidSchema() {
        String productId = searchFirstProductId(ConfigManager.getInstance().getProductSearchKey());
        addProductToCart(productId);

        Response response = given()
                .spec(authSpec())
                .body("{\"orders\":[{\"productId\":\"" + productId + "\",\"quantity\":1}],\"country\":\""
                        + ConfigManager.getInstance().getOrderCountry() + "\"}")
                .when()
                .post(CREATE_ORDER_ENDPOINT)
                .then()
                .statusCode(201)
                .body(matchesJsonSchemaInClasspath("schemas/order-schema.json"))
                .body("orders[0]", notNullValue())
                .extract()
                .response();

        createdOrderId = response.jsonPath().getString("orders[0]");
    }

    @AfterMethod(alwaysRun = true)
    public void cleanup() {
        if (createdOrderId != null) {
            deleteOrder(createdOrderId);
            createdOrderId = null;
        }
    }
}