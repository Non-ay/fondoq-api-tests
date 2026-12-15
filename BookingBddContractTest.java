package com.fondoq.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class BookingBddContractTest {

    private static String authToken;

    @BeforeAll
    static void setupBaseAndAuth() {
        String envBaseUrl = System.getProperty("baseUrl");
        RestAssured.baseURI = (envBaseUrl != null && !envBaseUrl.isBlank())
                ? envBaseUrl
                : "https://restful-booker.herokuapp.com";

        Response authResponse = given()
                .contentType(ContentType.JSON)
                .body("{\"username\": \"admin\", \"password\": \"password123\"}")
        .when()
                .post("/auth")
        .then()
                .statusCode(200)
                .extract().response();

        authToken = authResponse.jsonPath().getString("token");
    }

    @Test
    void createGetUpdatePatchDeleteLifecycleBdd() {
        String createPayload = "{\"firstname\": \"Nada\", \"lastname\": \"Ramadan\", \"totalprice\": 1850, \"depositpaid\": true, \"bookingdates\": {\"checkin\": \"2026-12-10\", \"checkout\": \"2026-12-14\"}, \"additionalneeds\": \"Cairo view\"}";

        int bookingId = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(createPayload)
        .when()
                .post("/booking")
        .then()
                .statusCode(200)
                .time(lessThan(2000L))
                .body("bookingid", notNullValue())
                .body("booking.firstname", equalTo("Nada"))
                .body("booking.totalprice", equalTo(1850))
                .extract().path("bookingid");

        given()
                .accept(ContentType.JSON)
        .when()
                .get("/booking/{id}", bookingId)
        .then()
                .statusCode(200)
                .time(lessThan(2000L))
                .body("firstname", equalTo("Nada"))
                .body("lastname", equalTo("Ramadan"));

        String fullUpdatePayload = "{\"firstname\": \"Nada\", \"lastname\": \"Ramadan\", \"totalprice\": 2100, \"depositpaid\": true, \"bookingdates\": {\"checkin\": \"2026-12-10\", \"checkout\": \"2026-12-15\"}, \"additionalneeds\": \"Sharm resort\"}";

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Cookie", "token=" + authToken)
                .body(fullUpdatePayload)
        .when()
                .put("/booking/{id}", bookingId)
        .then()
                .statusCode(200)
                .body("totalprice", equalTo(2100));

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Cookie", "token=" + authToken)
                .body("{\"additionalneeds\": \"North Coast suite\"}")
        .when()
                .patch("/booking/{id}", bookingId)
        .then()
                .statusCode(200)
                .body("additionalneeds", equalTo("North Coast suite"));

        given()
                .header("Cookie", "token=" + authToken)
        .when()
                .delete("/booking/{id}", bookingId)
        .then()
                .statusCode(anyOf(equalTo(204), equalTo(201)));

        given()
                .accept(ContentType.JSON)
        .when()
                .get("/booking/{id}", bookingId)
        .then()
                .statusCode(404);
    }

    @Test
    void negativeCheckoutBeforeCheckinShouldReturn400Bdd() {
        String invalidDatesPayload = "{\"firstname\": \"Aya\", \"lastname\": \"Samy\", \"totalprice\": 1100, \"depositpaid\": true, \"bookingdates\": {\"checkin\": \"2026-11-25\", \"checkout\": \"2026-11-23\"}}";

        given()
                .contentType(ContentType.JSON)
                .body(invalidDatesPayload)
        .when()
                .post("/booking")
        .then()
                .statusCode(400);
    }
}
