package com.zapasok.web.catalog;

import com.zapasok.AbstractIntegrationTest;
import com.zapasok.utils.TestUtils;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

import static org.assertj.core.api.Assertions.assertThat;

class SupplierControllerFeatureTest extends AbstractIntegrationTest {

    @Test
    void givenOwnerSession_createAndDeleteUnusedSupplier_shouldPersistAndHideFromList() throws Exception {
        SessionCredentials owner = signInAsOwner();

        Response createResponse = givenWithSession(owner)
                .body(TestUtils.readResource(TestResources.CREATE_SUPPLIER_REQUEST))
                .when()
                .post(TestResources.SUPPLIERS_URL)
                .then()
                .statusCode(201)
                .extract()
                .response();

        JSONAssert.assertEquals(
                TestUtils.readResource(TestResources.CREATE_SUPPLIER_EXPECTED),
                createResponse.asString(),
                JSONCompareMode.LENIENT
        );

        long createdId = createResponse.jsonPath().getLong("id");

        givenWithSession(owner)
                .when()
                .delete(TestResources.SUPPLIERS_URL + "/" + createdId)
                .then()
                .statusCode(204);

        Response listResponse = givenWithSession(owner)
                .when()
                .get(TestResources.SUPPLIERS_URL)
                .then()
                .statusCode(200)
                .extract()
                .response();

        assertThat(listResponse.jsonPath().getList("items.id", Long.class)).doesNotContain(createdId);
    }

    @Test
    void givenSupplierWithActiveProducts_deleteSupplier_shouldReturn409Conflict() throws Exception {
        SessionCredentials owner = signInAsOwner();

        String response = givenWithSession(owner)
                .when()
                .delete(TestResources.SUPPLIERS_URL + "/1")
                .then()
                .statusCode(409)
                .extract()
                .asString();

        JSONAssert.assertEquals(
                TestUtils.readResource(TestResources.SUPPLIER_CONFLICT_EXPECTED),
                response,
                JSONCompareMode.LENIENT
        );
    }

    @Test
    void givenEmployeeSession_getSuppliers_shouldReturn403Forbidden() {
        SessionCredentials employee = signInAsEmployee();

        givenWithSession(employee)
                .when()
                .get(TestResources.SUPPLIERS_URL)
                .then()
                .statusCode(403);
    }

    static final class TestResources {
        static final String SUPPLIERS_URL = "/api/suppliers";
        static final String CREATE_SUPPLIER_REQUEST = "com/zapasok/web/catalog/json/create_supplier_request.json";
        static final String CREATE_SUPPLIER_EXPECTED = "com/zapasok/web/catalog/json/create_supplier_expected.json";
        static final String SUPPLIER_CONFLICT_EXPECTED = "com/zapasok/web/catalog/json/supplier_conflict_expected.json";

        private TestResources() {
        }
    }
}
