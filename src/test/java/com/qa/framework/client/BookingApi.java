package com.qa.framework.client;

import com.qa.framework.spec.RequestSpecifications;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static io.restassured.RestAssured.given;

public class BookingApi {

    private static final Logger LOGGER = LogManager.getLogger(BookingApi.class);

    public Response getBookings() {
        LOGGER.info("GET /booking");
        return given()
                .spec(RequestSpecifications.json())
                .log().ifValidationFails()
                .when()
                .get("/booking");
    }

    public Response getBookingById(int bookingId) {
        if (bookingId <= 0) {
            throw new IllegalArgumentException("bookingId must be greater than zero");
        }

        LOGGER.info("GET /booking/{}", bookingId);
        return given()
                .spec(RequestSpecifications.json())
                .log().ifValidationFails()
                .when()
                .get("/booking/{bookingId}", bookingId);
    }
}
