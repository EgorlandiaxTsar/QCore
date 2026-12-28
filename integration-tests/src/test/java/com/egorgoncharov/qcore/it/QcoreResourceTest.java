package com.egorgoncharov.qcore.it;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
public class QcoreResourceTest {

    @Test
    public void testHelloEndpoint() {
        given()
                .when().get("/qcore")
                .then()
                .statusCode(200)
                .body(is("Hello qcore"));
    }
}
