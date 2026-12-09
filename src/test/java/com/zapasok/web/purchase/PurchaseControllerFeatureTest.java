package com.zapasok.web.purchase;

import com.zapasok.AbstractIntegrationTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PurchaseControllerFeatureTest extends AbstractIntegrationTest {

    @Test
    void givenOwnerSession_getPurchasePlanAndCsv_shouldReturnPlanAndCsvAttachment() {
        SessionCredentials owner = signInAsOwner();

        Response planResponse = givenWithSession(owner)
                .when()
                .get(TestResources.PURCHASE_URL)
                .then()
                .statusCode(200)
                .extract()
                .response();

        assertThat(planResponse.jsonPath().getList("suppliers")).isNotEmpty();

        Response csvResponse = givenWithSession(owner)
                .when()
                .get(TestResources.PURCHASE_CSV_URL)
                .then()
                .statusCode(200)
                .extract()
                .response();

        assertThat(csvResponse.getContentType()).contains("text/csv");
        assertThat(csvResponse.getHeader("Content-Disposition")).contains("attachment");
        assertThat(csvResponse.asString()).isNotBlank();
    }

    @Test
    void givenEmployeeSession_getPurchasePlanOrCsv_shouldReturn403Forbidden() {
        SessionCredentials employee = signInAsEmployee();

        givenWithSession(employee)
                .when()
                .get(TestResources.PURCHASE_URL)
                .then()
                .statusCode(403);

        givenWithSession(employee)
                .when()
                .get(TestResources.PURCHASE_CSV_URL)
                .then()
                .statusCode(403);
    }

    static final class TestResources {
        static final String PURCHASE_URL = "/api/purchase";
        static final String PURCHASE_CSV_URL = "/api/purchase/csv";

        private TestResources() {
        }
    }
}
