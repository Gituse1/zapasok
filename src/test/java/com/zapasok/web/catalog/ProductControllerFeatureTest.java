package com.zapasok.web.catalog;

import com.zapasok.AbstractIntegrationTest;
import com.zapasok.utils.TestUtils;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

import static org.assertj.core.api.Assertions.assertThat;

class ProductControllerFeatureTest extends AbstractIntegrationTest {

    @Test
    void givenOwnerSession_createUpdateAndSoftDeleteProduct_shouldPersistAndHideFromCatalog() throws Exception {
        SessionCredentials owner = signInAsOwner();

        Response createResponse = givenWithSession(owner)
                .body(TestUtils.readResource(TestResources.CREATE_PRODUCT_REQUEST))
                .when()
                .post(TestResources.PRODUCTS_URL)
                .then()
                .statusCode(201)
                .extract()
                .response();

        JSONAssert.assertEquals(
                TestUtils.readResource(TestResources.CREATE_PRODUCT_EXPECTED),
                createResponse.asString(),
                JSONCompareMode.LENIENT
        );

        long createdId = createResponse.jsonPath().getLong("id");

        String updateResponse = givenWithSession(owner)
                .body(TestUtils.readResource(TestResources.UPDATE_PRODUCT_REQUEST))
                .when()
                .put(TestResources.PRODUCTS_URL + "/" + createdId)
                .then()
                .statusCode(200)
                .extract()
                .asString();

        JSONAssert.assertEquals(
                TestUtils.readResource(TestResources.UPDATE_PRODUCT_EXPECTED),
                updateResponse,
                JSONCompareMode.LENIENT
        );

        givenWithSession(owner)
                .when()
                .delete(TestResources.PRODUCTS_URL + "/" + createdId)
                .then()
                .statusCode(204);

        givenWithSession(owner)
                .when()
                .get(TestResources.PRODUCTS_URL + "/" + createdId)
                .then()
                .statusCode(404);
    }

    @Test
    void givenEmployeeSession_createOrDeleteProduct_shouldReturn403Forbidden() {
        SessionCredentials employee = signInAsEmployee();

        givenWithSession(employee)
                .body(TestUtils.readResource(TestResources.CREATE_PRODUCT_REQUEST))
                .when()
                .post(TestResources.PRODUCTS_URL)
                .then()
                .statusCode(403);

        givenWithSession(employee)
                .when()
                .delete(TestResources.PRODUCTS_URL + "/1")
                .then()
                .statusCode(403);
    }

    @Test
    void givenSqlInjectionSearchQuery_getProducts_shouldReturnEmptyItemsSafely() {
        SessionCredentials employee = signInAsEmployee();

        Response response = givenWithSession(employee)
                .queryParam("search", "'; DROP TABLE products; --")
                .when()
                .get(TestResources.PRODUCTS_URL)
                .then()
                .statusCode(200)
                .extract()
                .response();

        assertThat(response.jsonPath().getList("items")).isEmpty();
    }

    @Test
    void givenMalformedJsonOrUnsupportedMediaType_createProduct_shouldReturn400And415() {
        SessionCredentials owner = signInAsOwner();

        givenWithSession(owner)
                .body("{\"name\": \"broken\"")
                .when()
                .post(TestResources.PRODUCTS_URL)
                .then()
                .statusCode(400);

        givenWithSession(owner)
                .contentType(ContentType.TEXT)
                .body("name=test")
                .when()
                .post(TestResources.PRODUCTS_URL)
                .then()
                .statusCode(415);
    }

    @Test
    void givenInvalidPathIdOrCategoryEnum_getProducts_shouldReturn400() {
        SessionCredentials employee = signInAsEmployee();

        givenWithSession(employee)
                .when()
                .get(TestResources.PRODUCTS_URL + "/not-a-number")
                .then()
                .statusCode(400);

        givenWithSession(employee)
                .queryParam("category", "UNKNOWN_CATEGORY")
                .when()
                .get(TestResources.PRODUCTS_URL)
                .then()
                .statusCode(400);
    }

    static final class TestResources {
        static final String PRODUCTS_URL = "/api/products";
        static final String CREATE_PRODUCT_REQUEST = "com/zapasok/web/catalog/json/create_product_request.json";
        static final String CREATE_PRODUCT_EXPECTED = "com/zapasok/web/catalog/json/create_product_expected.json";
        static final String UPDATE_PRODUCT_REQUEST = "com/zapasok/web/catalog/json/update_product_request.json";
        static final String UPDATE_PRODUCT_EXPECTED = "com/zapasok/web/catalog/json/update_product_expected.json";

        private TestResources() {
        }
    }
}
