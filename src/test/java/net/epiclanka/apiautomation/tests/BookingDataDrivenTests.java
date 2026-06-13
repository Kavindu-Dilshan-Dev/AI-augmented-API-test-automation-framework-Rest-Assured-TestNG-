package net.epiclanka.apiautomation.tests;

import io.restassured.response.Response;
import net.epiclanka.apiautomation.base.BaseTest;
import net.epiclanka.apiautomation.constants.StatusCodes;
import net.epiclanka.apiautomation.dataproviders.BookingDataProvider;
import net.epiclanka.apiautomation.models.Booking;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Data-driven creation: the same assertions run across a dataset of bookings
 * (including edge cases such as a zero price and unicode names) sourced from JSON.
 */
public class BookingDataDrivenTests extends BaseTest {

    @Test(dataProvider = "bookings", dataProviderClass = BookingDataProvider.class,
            groups = {"booking", "data-driven"},
            description = "Create booking from dataset")
    public void createBookingFromDataset(String scenario, Booking booking) {
        Response response = bookingClient.create(booking);

        response.then()
                .statusCode(StatusCodes.OK)
                .body("bookingid", notNullValue())
                .body("booking.firstname", equalTo(booking.getFirstname()))
                .body("booking.totalprice", equalTo(booking.getTotalprice()));

        log.info("Scenario '{}' created booking id {}", scenario, response.path("bookingid").toString());
    }
}
