package com.automation.api.tests.order;

import com.automation.api.base.BaseTest;
import com.automation.api.config.ConfigManager;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasItem;

public class DeleteOrderTest extends BaseTest {

    private String orderId;

    @BeforeClass(alwaysRun = true)
    public void seedOrder() {
        String productId = searchFirstProductId(ConfigManager.getInstance().getProductSearchKey());
        orderId = createOrderForProduct(productId);
    }

    @Test(groups = {"crud", "smoke"}, priority = 1,
            description = "DELETE /order/delete-order removes the order")
    public void deleteOrder_succeeds() {
        given()
                .spec(authSpec())
                .body("{\"orderId\":\"" + orderId + "\"}")
                .when()
                .delete(DELETE_ORDER_ENDPOINT)
                .then()
                .statusCode(200);
    }

    @Test(groups = "crud", priority = 2, dependsOnMethods = "deleteOrder_succeeds",
            description = "After deletion, the order ID no longer appears in get-orders-detail")
    public void getOrders_noLongerIncludesDeletedOrder() {
        given()
                .spec(authSpec())
                .when()
                .get(GET_ORDERS_ENDPOINT)
                .then()
                .statusCode(200)
                .body("orderId", not(hasItem(orderId)));
    }
}