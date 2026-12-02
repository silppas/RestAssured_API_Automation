package com.qa.framework.tests;

import com.qa.framework.client.BookingApi;
import com.qa.framework.spec.ResponseSpecifications;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.testng.AllureTestNg;
import io.restassured.response.Response;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;

@Listeners(AllureTestNg.class)
@Epic("Booking API")
@Feature("Read bookings")
public class BookingApiTest {

    private final BookingApi bookingApi = new BookingApi();

    @Test(groups = {"smoke", "booking"})
    @Story("List bookings")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldReturnAListOfBookingIds() {
        Response response = bookingApi.getBookings();
        response.then()
                .log().ifValidationFails()
                .spec(ResponseSpecifications.json())
                .statusCode(200);

        List<Integer> bookingIds = response.jsonPath().getList("bookingid");
        assertNotNull(bookingIds, "Response should contain bookingid values");
        assertFalse(bookingIds.isEmpty(), "Booking list should not be empty");
        assertTrue(bookingIds.stream().allMatch(id -> id != null && id > 0),
                "Booking IDs should be positive integers");
    }

    @Test(groups = {"smoke", "booking"})
    @Story("Retrieve a listed booking")
    @Severity(SeverityLevel.NORMAL)
    public void shouldReturnBookingDetailsForAnExistingBooking() {
        Response listResponse = bookingApi.getBookings();
        listResponse.then()
                .log().ifValidationFails()
                .spec(ResponseSpecifications.json())
                .statusCode(200);

        List<Integer> bookingIds = listResponse.jsonPath().getList("bookingid");
        assertNotNull(bookingIds, "Response should contain bookingid values");
        assertFalse(bookingIds.isEmpty(), "At least one booking is required for this check");

        Response bookingResponse = bookingApi.getBookingById(bookingIds.get(0));
        bookingResponse.then()
                .log().ifValidationFails()
                .spec(ResponseSpecifications.json())
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/booking-response.schema.json"));
    }

    @Test(groups = {"booking"})
    @Story("Reject invalid booking identifiers")
    @Severity(SeverityLevel.NORMAL)
    public void shouldRejectNonPositiveBookingIdBeforeSendingARequest() {
        assertThrows(IllegalArgumentException.class, () -> bookingApi.getBookingById(0));
    }

    @Test(groups = {"smoke", "booking"})
    @Story("Return not found for an unknown booking")
    @Severity(SeverityLevel.NORMAL)
    public void shouldReturnNotFoundForAnUnknownBookingId() {
        Response response = bookingApi.getBookingById(Integer.MAX_VALUE);
        response.then()
                .log().ifValidationFails()
                .statusCode(404);
    }
}
