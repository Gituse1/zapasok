package com.zapasok.web.auth;

import com.zapasok.AbstractIntegrationTest;
import com.zapasok.domain.PasswordResetToken;
import com.zapasok.repository.PasswordResetTokenRepository;
import com.zapasok.utils.TestUtils;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AuthControllerFeatureTest extends AbstractIntegrationTest {

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Test
    void givenValidOwnerCredentials_loginAndMeAndLogout_shouldManageSessionAndCsrf() throws Exception {
        SessionCredentials session = signInAsOwner();

        String meResponse = givenWithSession(session)
                .when()
                .get(TestResources.ME_URL)
                .then()
                .statusCode(200)
                .extract()
                .asString();

        JSONAssert.assertEquals(
                TestUtils.readResource(TestResources.LOGIN_OWNER_EXPECTED),
                meResponse,
                JSONCompareMode.LENIENT
        );

        givenWithSession(session)
                .when()
                .post(TestResources.LOGOUT_URL)
                .then()
                .statusCode(204);

        String afterLogout = RestAssured.given()
                .cookies(session.cookies())
                .when()
                .get(TestResources.ME_URL)
                .then()
                .statusCode(401)
                .extract()
                .asString();

        JSONAssert.assertEquals(
                TestUtils.readResource(TestResources.ME_UNAUTHENTICATED_EXPECTED),
                afterLogout,
                JSONCompareMode.LENIENT
        );
    }

    @Test
    void givenInvalidPassword_login_shouldReturn401InvalidCredentials() throws Exception {
        SessionCredentials csrf = acquireCsrf();

        String response = givenWithSession(csrf)
                .body(TestUtils.toJson(Map.of("username", "olena", "password", "wrong-password")))
                .when()
                .post(TestResources.LOGIN_URL)
                .then()
                .statusCode(401)
                .extract()
                .asString();

        JSONAssert.assertEquals(
                TestUtils.readResource(TestResources.LOGIN_INVALID_EXPECTED),
                response,
                JSONCompareMode.LENIENT
        );
    }

    @Test
    void givenMissingSession_getMe_shouldReturn401SessionRequired() throws Exception {
        String response = RestAssured.given()
                .when()
                .get(TestResources.ME_URL)
                .then()
                .statusCode(401)
                .extract()
                .asString();

        JSONAssert.assertEquals(
                TestUtils.readResource(TestResources.ME_UNAUTHENTICATED_EXPECTED),
                response,
                JSONCompareMode.LENIENT
        );
    }

    @Test
    void givenMissingCsrfToken_login_shouldReturn403() {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(TestUtils.toJson(Map.of("username", "olena", "password", "owner12345")))
                .when()
                .post(TestResources.LOGIN_URL)
                .then()
                .statusCode(403);
    }

    @Test
    void givenSqlInjectionPayload_login_shouldReturn401WithoutLeak() throws Exception {
        SessionCredentials csrf = acquireCsrf();

        String response = givenWithSession(csrf)
                .body(TestUtils.toJson(Map.of("username", "olena' OR '1'='1", "password", "' OR '1'='1")))
                .when()
                .post(TestResources.LOGIN_URL)
                .then()
                .statusCode(401)
                .extract()
                .asString();

        JSONAssert.assertEquals(
                TestUtils.readResource(TestResources.LOGIN_INVALID_EXPECTED),
                response,
                JSONCompareMode.LENIENT
        );
    }

    @Test
    void givenValidRecoveryFlow_requestVerifyAndReset_shouldRotatePasswordAndInvalidateTokenOnReuse() throws Exception {
        Response spaResponse = RestAssured.given()
                .when()
                .get("/reset-password")
                .then()
                .statusCode(200)
                .extract()
                .response();
        assertThat(spaResponse.getHeader("Referrer-Policy")).isEqualTo("no-referrer");

        SessionCredentials csrf = acquireCsrf();
        String requestResponse = givenWithSession(csrf)
                .body(TestUtils.toJson(Map.of("email", TestResources.EMPLOYEE_EMAIL)))
                .when()
                .post(TestResources.RECOVERY_REQUEST_URL)
                .then()
                .statusCode(202)
                .extract()
                .asString();

        JSONAssert.assertEquals(
                TestUtils.readResource(TestResources.RECOVERY_REQUEST_EXPECTED),
                requestResponse,
                JSONCompareMode.STRICT
        );

        PasswordResetToken issued = passwordResetTokenRepository.findAll().stream()
                .filter(t -> !t.isUsed() && !t.isSuperseded())
                .findFirst()
                .orElseThrow();

        String verifyResponse = givenWithSession(csrf)
                .body(TestUtils.toJson(Map.of("token", issued.getTokenValue())))
                .when()
                .post(TestResources.RECOVERY_VERIFY_URL)
                .then()
                .statusCode(200)
                .extract()
                .asString();
        assertThat(verifyResponse).contains("accountHint");

        givenWithSession(csrf)
                .body(TestUtils.toJson(Map.of(
                        "token", issued.getTokenValue(),
                        "password", TestResources.STRONG_NEW_PASSWORD,
                        "passwordConfirmation", TestResources.STRONG_NEW_PASSWORD
                )))
                .when()
                .post(TestResources.RECOVERY_RESET_URL)
                .then()
                .statusCode(204);

        SessionCredentials freshCsrf = acquireCsrf();
        String reuseResponse = givenWithSession(freshCsrf)
                .body(TestUtils.toJson(Map.of("token", issued.getTokenValue())))
                .when()
                .post(TestResources.RECOVERY_VERIFY_URL)
                .then()
                .statusCode(410)
                .extract()
                .asString();

        JSONAssert.assertEquals(
                TestUtils.readResource(TestResources.RECOVERY_UNUSABLE_EXPECTED),
                reuseResponse,
                JSONCompareMode.LENIENT
        );

        SessionCredentials newSession = signIn("irina", TestResources.STRONG_NEW_PASSWORD);
        assertThat(newSession.csrfToken()).isNotBlank();
    }

    @Test
    void givenRepeatedRecoveryRequestWithinCooldown_requestRecovery_shouldReturn429WithRetryAfter() {
        SessionCredentials csrf = acquireCsrf();

        givenWithSession(csrf)
                .body(TestUtils.toJson(Map.of("email", TestResources.OWNER_EMAIL_COOLDOWN)))
                .when()
                .post(TestResources.RECOVERY_REQUEST_URL)
                .then()
                .statusCode(202);

        Response rateLimited = givenWithSession(csrf)
                .body(TestUtils.toJson(Map.of("email", TestResources.OWNER_EMAIL_COOLDOWN)))
                .when()
                .post(TestResources.RECOVERY_REQUEST_URL)
                .then()
                .statusCode(429)
                .extract()
                .response();

        assertThat(rateLimited.getHeader("Retry-After")).isNotBlank();
        assertThat(rateLimited.jsonPath().getString("code")).isEqualTo("RATE_LIMITED");
    }

    @Test
    void givenShortUnicodePassword_resetPassword_shouldReturn422ValidationFailed() throws Exception {
        PasswordResetToken validToken = passwordResetTokenRepository.saveAndFlush(new PasswordResetToken(
                null,
                1L,
                "unicode-policy-test-token",
                java.time.Instant.now(),
                java.time.Instant.now().plusSeconds(3600),
                false,
                false
        ));
        SessionCredentials csrf = acquireCsrf();

        String response = givenWithSession(csrf)
                .body(TestUtils.toJson(Map.of(
                        "token", validToken.getTokenValue(),
                        "password", "пароль1",
                        "passwordConfirmation", "пароль1"
                )))
                .when()
                .post(TestResources.RECOVERY_RESET_URL)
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
        static final String LOGIN_URL = "/api/auth/login";
        static final String LOGOUT_URL = "/api/auth/logout";
        static final String ME_URL = "/api/auth/me";
        static final String RECOVERY_REQUEST_URL = "/api/auth/recovery/requests";
        static final String RECOVERY_VERIFY_URL = "/api/auth/recovery/verify";
        static final String RECOVERY_RESET_URL = "/api/auth/recovery/reset";

        static final String EMPLOYEE_EMAIL = "irina.bondar@gmail.com";
        static final String OWNER_EMAIL_COOLDOWN = "olena.kovalenko@zapasok.ua";
        static final String STRONG_NEW_PASSWORD = "НовийПароль#2026!";

        static final String LOGIN_OWNER_EXPECTED = "com/zapasok/web/auth/json/login_owner_expected.json";
        static final String LOGIN_INVALID_EXPECTED = "com/zapasok/web/auth/json/login_invalid_credentials_expected.json";
        static final String ME_UNAUTHENTICATED_EXPECTED = "com/zapasok/web/auth/json/me_unauthenticated_expected.json";
        static final String RECOVERY_REQUEST_EXPECTED = "com/zapasok/web/auth/json/recovery_request_expected.json";
        static final String RECOVERY_UNUSABLE_EXPECTED = "com/zapasok/web/auth/json/recovery_unusable_expected.json";
        static final String VALIDATION_FAILED_EXPECTED = "com/zapasok/web/auth/json/validation_failed_expected.json";

        private TestResources() {
        }
    }
}
