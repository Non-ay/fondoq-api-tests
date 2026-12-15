package com.fondoq.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BookingNonBddAuthAndNegativeTest {

    private static String baseUrl;

    @BeforeAll
    static void initConfig() {
        String prop = System.getProperty("baseUrl");
        baseUrl = (prop != null && !prop.isBlank())
                ? prop
                : "https://restful-booker.herokuapp.com";
        RestAssured.baseURI = baseUrl;
    }

    @Test
    void authenticateAndVerifyTokenNonBdd() {
        RequestSpecification spec = RestAssured.given()
                .contentType(ContentType.JSON)
                .body("{\"username\": \"admin\", \"password\": \"password123\"}");

        Response response = spec.post("/auth");

        assertEquals(200, response.getStatusCode());
        assertTrue(response.getTime() < 2000L);
        String token = response.jsonPath().getString("token");
        assertNotNull(token);
        assertTrue(!token.isBlank());
    }

    @Test
    void negativeDeleteWithoutAuthShouldReturn403NonBdd() {
        RequestSpecification spec = RestAssured.given();

        Response response = spec.delete("/booking/1");

        assertEquals(403, response.getStatusCode());
        assertTrue(response.getTime() < 2000L);
    }

    @Test
    void negativeZeroTotalPriceShouldReturn400NonBdd() {
        RequestSpecification spec = RestAssured.given()
                .contentType(ContentType.JSON)
                .body("{\"firstname\": \"Sherif\", \"lastname\": \"Adel\", \"totalprice\": 0, \"depositpaid\": true, \"bookingdates\": {\"checkin\": \"2026-11-20\", \"checkout\": \"2026-11-22\"}}");

        Response response = spec.post("/booking");

        assertEquals(400, response.getStatusCode());
        assertTrue(response.getTime() < 2000L);
    }
}
