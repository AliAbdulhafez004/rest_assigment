package com.automation.api.tests.chain;

import com.automation.api.base.BaseTest;
import com.automation.api.config.ConfigManager;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;

/**
 * End-to-end chain: search a product -> create an order -> reuse the
 * returned order ID across subsequent calls -> assert state at each step
 * -> clean up. Cleanup is alwaysRun=true so it still executes even if an
 * earlier assertion in the chain fails.
 */
public class OrderChainTest extends BaseTest {

    private String productId;
    private String chainOrderId;

    @Test(priority = 1, groups = "chain",
            description = "Step 1: search for a product to order")
    public void step1_searchProduct() {
        productId = searchFirstProductId(ConfigManager.getInstance().getProductSearchKey());
        Assert.assertNotNull(productId, "Product search must return at least one product ID");
    }

    @Test(priority = 2, groups = "chain", dependsOnMethods = "step1_searchProduct",
            description = "Step 2: add to cart and create the order, capturing its ID")
    public void step2_createOrder() {
        chainOrderId = createOrderForProduct(productId);
        Assert.assertNotNull(chainOrderId, "Created order must return an ID to reuse");
    }

    @Test(priority = 3, groups = "chain", dependsOnMethods = "step2_createOrder",
            description = "Step 3: reuse the captured order ID to find it in get-orders-detail and assert it matches")
    public void step3_reuseIdToFetchOrder() {
        given()
                .spec(authSpec())
                .when()
                .get(GET_ORDERS_ENDPOINT)
                .then()
                .statusCode(200)
                .body("orderId", hasItem(chainOrderId));
    }

    @Test(priority = 4, groups = "chain", dependsOnMethods = "step3_reuseIdToFetchOrder",
            alwaysRun = true,
            description = "Step 4: cleanup - delete the order regardless of prior step outcome")
    public void step4_cleanupDeletesOrder() {
        Assert.assertNotNull(chainOrderId, "No order ID was captured in step 2, nothing to clean up");

        given()
                .spec(authSpec())
                .body("{\"orderId\":\"" + chainOrderId + "\"}")
                .when()
                .delete(DELETE_ORDER_ENDPOINT)
                .then()
                .statusCode(200);
    }

    @Test(priority = 5, groups = "chain", dependsOnMethods = "step4_cleanupDeletesOrder",
            description = "Step 5: verify the cleanup actually removed the order")
    public void step5_verifyCleanupTookEffect() {
        given()
                .spec(authSpec())
                .when()
                .get(GET_ORDERS_ENDPOINT)
                .then()
                .statusCode(200)
                .body("orderId", not(hasItem(chainOrderId)));
    }
}