package com.zapasok.web.today;

import com.zapasok.AbstractIntegrationTest;
import com.zapasok.utils.TestUtils;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

import static org.assertj.core.api.Assertions.assertThat;

class TodayControllerFeatureTest extends AbstractIntegrationTest {

    @Test
    void givenAuthenticatedEmployee_getToday_shouldReturnAlertsAndTopProducts() {
        SessionCredentials session = signInAsEmployee();

        Response response = givenWithSession(session)
                .when()
                .get(TestResources.TODAY_URL)
                .then()
                .statusCode(200)
                .extract()
                .response();

        assertThat(response.jsonPath().getInt("summary.totalProductsCount")).isPositive();
        assertThat(response.jsonPath().getList("expiringToday")).isNotNull();
        assertThat(response.jsonPath().getList("useFirst")).isNotNull();
        assertThat(response.jsonPath().getList("lowStock")).isNotNull();
    }

    @Test
    void givenUnauthenticatedRequest_getToday_shouldReturn401SessionRequired() throws Exception {
        String response = RestAssured.given()
                .when()
                .get(TestResources.TODAY_URL)
                .then()
                .statusCode(401)
                .extract()
                .asString();

        JSONAssert.assertEquals(
                TestUtils.readResource(TestResources.UNAUTHENTICATED_EXPECTED),
                response,
                JSONCompareMode.LENIENT
        );
    }

    static final class TestResources {
        static final String TODAY_URL = "/api/today";
        static final String UNAUTHENTICATED_EXPECTED = "com/zapasok/web/auth/json/me_unauthenticated_expected.json";

        private TestResources() {
        }
    }
}
