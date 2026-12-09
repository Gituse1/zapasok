package com.zapasok;

import com.zapasok.utils.TestUtils;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.HashMap;
import java.util.Map;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class AbstractIntegrationTest {

    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16-alpine");

    static {
        POSTGRES.start();
    }

    @LocalServerPort
    protected int port;

    @Autowired
    protected Flyway flyway;

    @DynamicPropertySource
    static void configureDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @BeforeEach
    void setUpBase() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
        flyway.clean();
        flyway.migrate();
    }

    protected SessionCredentials acquireCsrf() {
        Response response = RestAssured.given()
                .when()
                .get("/api/auth/csrf")
                .then()
                .statusCode(200)
                .extract()
                .response();

        Map<String, String> cookies = new HashMap<>(response.getCookies());
        String token = response.jsonPath().getString("token");
        return new SessionCredentials(cookies, token);
    }

    protected SessionCredentials signIn(String username, String password) {
        SessionCredentials initial = acquireCsrf();
        Response loginResponse = RestAssured.given()
                .cookies(initial.cookies())
                .header("X-XSRF-TOKEN", initial.csrfToken())
                .contentType(ContentType.JSON)
                .body(TestUtils.toJson(Map.of("username", username, "password", password)))
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .response();

        Map<String, String> mergedCookies = new HashMap<>(initial.cookies());
        mergedCookies.putAll(loginResponse.getCookies());

        Response csrfResponse = RestAssured.given()
                .cookies(mergedCookies)
                .when()
                .get("/api/auth/csrf")
                .then()
                .statusCode(200)
                .extract()
                .response();

        mergedCookies.putAll(csrfResponse.getCookies());
        String refreshedToken = csrfResponse.jsonPath().getString("token");
        return new SessionCredentials(mergedCookies, refreshedToken);
    }

    protected SessionCredentials signInAsEmployee() {
        return signIn("irina", "employee123");
    }

    protected SessionCredentials signInAsOwner() {
        return signIn("olena", "owner12345");
    }

    protected RequestSpecification givenWithSession(SessionCredentials session) {
        return RestAssured.given()
                .cookies(session.cookies())
                .header("X-XSRF-TOKEN", session.csrfToken())
                .contentType(ContentType.JSON);
    }

    public record SessionCredentials(Map<String, String> cookies, String csrfToken) {
    }
}
