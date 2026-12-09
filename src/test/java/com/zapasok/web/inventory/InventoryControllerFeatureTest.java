package com.zapasok.web.inventory;

import com.zapasok.AbstractIntegrationTest;
import com.zapasok.utils.TestUtils;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

import static org.assertj.core.api.Assertions.assertThat;

class InventoryControllerFeatureTest extends AbstractIntegrationTest {

    @Test
    void givenValidReceipt_postReceipts_shouldCreateBatchAndIncreaseTotalStock() {
        SessionCredentials employee = signInAsEmployee();

        double stockBefore = givenWithSession(employee)
                .when()
                .get(TestResources.PRODUCT_1_URL)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getDouble("currentStock");

        Response receiptResponse = givenWithSession(employee)
                .body(TestUtils.readResource(TestResources.RECEIPT_REQUEST))
                .when()
                .post(TestResources.RECEIPTS_URL)
                .then()
                .statusCode(201)
                .extract()
                .response();

        assertThat(receiptResponse.jsonPath().getLong("batchId")).isPositive();
        assertThat(receiptResponse.jsonPath().getDouble("newStock")).isEqualTo(stockBefore + 6.0);

        double stockAfter = givenWithSession(employee)
                .when()
                .get(TestResources.PRODUCT_1_URL)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getDouble("currentStock");

        assertThat(stockAfter).isEqualTo(stockBefore + 6.0);
    }

    @Test
    void givenValidShiftClose_postShiftClose_shouldDeductStockInFefoOrder() {
        SessionCredentials employee = signInAsEmployee();

        double stockBefore = givenWithSession(employee)
                .when()
                .get(TestResources.PRODUCT_1_URL)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getDouble("currentStock");

        Response shiftResponse = givenWithSession(employee)
                .body(TestUtils.readResource(TestResources.SHIFT_CLOSE_REQUEST))
                .when()
                .post(TestResources.SHIFT_CLOSE_URL)
                .then()
                .statusCode(200)
                .extract()
                .response();

        assertThat(shiftResponse.jsonPath().getInt("processedItemsCount")).isEqualTo(1);

        double stockAfter = givenWithSession(employee)
                .when()
                .get(TestResources.PRODUCT_1_URL)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getDouble("currentStock");

        assertThat(stockAfter).isEqualTo(stockBefore - 4.0);
    }

    @Test
    void givenInsufficientStock_postShiftClose_shouldReturn422ValidationFailed() throws Exception {
        SessionCredentials employee = signInAsEmployee();

        String response = givenWithSession(employee)
                .body(TestUtils.readResource(TestResources.SHIFT_CLOSE_INSUFFICIENT_REQUEST))
                .when()
                .post(TestResources.SHIFT_CLOSE_URL)
                .then()
                .statusCode(422)
                .extract()
                .asString();

        JSONAssert.assertEquals(
                TestUtils.readResource(TestResources.VALIDATION_FAILED_EXPECTED),
                response,
                JSONCompareMode.LENIENT
        );
    }

    @Test
    void givenNegativeQuantity_postReceipts_shouldReturn422ValidationFailed() throws Exception {
        SessionCredentials employee = signInAsEmployee();

        String response = givenWithSession(employee)
                .body(TestUtils.readResource(TestResources.RECEIPT_NEGATIVE_REQUEST))
                .when()
                .post(TestResources.RECEIPTS_URL)
                .then()
                .statusCode(422)
                .extract()
                .asString();

        JSONAssert.assertEquals(
                TestUtils.readResource(TestResources.VALIDATION_FAILED_EXPECTED),
                response,
                JSONCompareMode.LENIENT
        );
    }

    static final class TestResources {
        static final String RECEIPTS_URL = "/api/receipts";
        static final String SHIFT_CLOSE_URL = "/api/shift-close";
        static final String PRODUCT_1_URL = "/api/products/1";

        static final String RECEIPT_REQUEST = "com/zapasok/web/inventory/json/receipt_request.json";
        static final String RECEIPT_NEGATIVE_REQUEST = "com/zapasok/web/inventory/json/receipt_negative_request.json";
        static final String SHIFT_CLOSE_REQUEST = "com/zapasok/web/inventory/json/shift_close_request.json";
        static final String SHIFT_CLOSE_INSUFFICIENT_REQUEST = "com/zapasok/web/inventory/json/shift_close_insufficient_request.json";
        static final String VALIDATION_FAILED_EXPECTED = "com/zapasok/web/auth/json/validation_failed_expected.json";

        private TestResources() {
        }
    }
}
