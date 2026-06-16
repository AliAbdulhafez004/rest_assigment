package com.automation.api.tests.order;

import com.automation.api.base.BaseTest;
import com.automation.api.config.ConfigManager;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class ReadOrderTest extends BaseTest {

    private String orderId;

    @BeforeClass(alwaysRun = true)
    public void seedOrder() {
        String productId = searchFirstProductId(ConfigManager.getInstance().getProductSearchKey());
        orderId = createOrderForProduct(productId);
    }

    @Test(groups = {"crud", "smoke"},
            description = "GET /order/get-orders-detail returns 200, and the seeded order is present with a schema-valid shape")
    public void getOrders_includesSeededOrderWithValidSchema() {
        given()
                .spec(authSpec())
                .when()
                .get(GET_ORDERS_ENDPOINT)
                .then()
                .statusCode(200)
                .body("find { it.orderId == '" + orderId + "' }", matchesJsonSchemaInClasspath("schemas/order-detail-schema.json"));
    }

    @AfterClass(alwaysRun = true)
    public void cleanup() {
        deleteOrder(orderId);
    }
}