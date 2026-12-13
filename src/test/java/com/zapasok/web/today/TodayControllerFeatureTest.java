package com.zapasok.web.today;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;

import com.zapasok.AbstractIntegrationTest;
import com.zapasok.utils.TestUtils;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.convention.TestBean;

import static org.assertj.core.api.Assertions.assertThat;

class TodayControllerFeatureTest extends AbstractIntegrationTest {

    @Autowired
    JdbcTemplate jdbc;

    @TestBean
    Clock inventoryClock;

    static Clock inventoryClock() {
        return Clock.fixed(Instant.parse("2026-12-12T22:15:00Z"), ZoneId.of("Europe/Kyiv"));
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void todayRespectsRoleAndCompletedHistory(boolean owner, boolean complete) {
        jdbc.update("UPDATE batches SET expiry_date = DATE '2026-12-13' WHERE id = 101");
        jdbc.update("UPDATE batches SET expiry_date = DATE '2026-12-14' WHERE id = 102");
        jdbc.update("DELETE FROM stock_movements");
        jdbc.update("""
                INSERT INTO stock_movements(product_id, type, quantity, created_at, performed_by)
                SELECT 1, 'USED', n, TIMESTAMPTZ '2026-11-29 00:00:00+02' + (n - 1) * INTERVAL '24 hours', 'test'
                FROM generate_series(?, 15) n
                """, complete ? 1 : 13);
        jdbc.update("""
                INSERT INTO stock_movements(product_id, type, quantity, created_at, performed_by)
                VALUES (1, 'USED', 7, '2026-12-12 23:59:59+02', 'test'),
                       (1, 'SPOILED', 5, '2026-12-12 23:59:59+02', 'test')
                """);

        var session = owner ? signInAsOwner() : signInAsEmployee();
        var json = givenWithSession(session).get(TestResources.TODAY_URL)
                .then().statusCode(200).extract().jsonPath();

        assertThat(json.getString("businessDate")).isEqualTo("2026-12-13");
        assertThat(json.getString("businessTimeZone")).isEqualTo("Europe/Kyiv");
        assertThat(json.getInt("alertsCount")).isEqualTo(10);
        assertThat(json.getInt("summary.totalProductsCount")).isEqualTo(10);
        assertThat(json.getInt("summary.expiringTodayCount")).isEqualTo(4);
        assertThat(json.getInt("summary.useFirstCount")).isEqualTo(1);
        assertThat(json.getInt("summary.lowStockCount")).isEqualTo(5);
        assertThat(json.getList("expiringToday")).hasSize(4);
        assertThat(json.getList("useFirst")).hasSize(1);
        assertThat(json.<Map<String, Object>>getList("lowStock")).hasSize(5)
                .allSatisfy(row -> assertThat(row.containsKey("recommendedOrderQuantity")).isEqualTo(owner));
        assertThat(json.getMap("").containsKey("purchaseBanner")).isEqualTo(owner);
        assertThat(json.getMap("").containsKey("consumptionChart")).isEqualTo(complete);
        if (complete) {
            assertThat(json.<String>getList("consumptionChart.points.date")).containsExactlyElementsOf(
                    LocalDate.parse("2026-11-29").datesUntil(LocalDate.parse("2026-12-13"))
                            .map(LocalDate::toString).toList());
            assertThat(json.getDouble("consumptionChart.points[13].usedQuantity")).isEqualTo(21);
            assertThat(json.getDouble("consumptionChart.average7Days")).isEqualTo(12);
        }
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
