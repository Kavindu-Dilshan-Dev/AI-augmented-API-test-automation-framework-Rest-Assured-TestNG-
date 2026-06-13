package net.epiclanka.apiautomation.tests;

import net.epiclanka.apiautomation.base.BaseTest;
import net.epiclanka.apiautomation.constants.StatusCodes;
import net.epiclanka.apiautomation.models.Booking;
import net.epiclanka.apiautomation.utils.TestDataFactory;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Full happy-path CRUD coverage for the {@code /booking} resource.
 * Each test is self-contained: it creates its own booking, so tests stay independent and
 * parallel-safe (no ordering or shared-state coupling).
 */
public class BookingCrudTests extends BaseTest {

    private String token;

    @BeforeClass(alwaysRun = true)
    public void authenticate() {
        token = authClient.token();
    }

    @Test(groups = {"smoke", "booking", "crud"},
            description = "POST /booking returns an id and echoes the submitted payload")
    public void createBookingReturnsIdAndEcho() {
        Booking booking = TestDataFactory.randomBooking();

        bookingClient.create(booking)
                .then()
                .statusCode(StatusCodes.OK)
                .body("bookingid", notNullValue())
                .body("booking.firstname", equalTo(booking.getFirstname()))
                .body("booking.lastname", equalTo(booking.getLastname()))
                .body("booking.totalprice", equalTo(booking.getTotalprice()))
                .body("booking.depositpaid", equalTo(booking.getDepositpaid()));
    }

    @Test(groups = {"booking", "crud"},
            description = "GET /booking/{id} returns the previously created booking")
    public void getBookingByIdReturnsCreatedBooking() {
        Booking booking = TestDataFactory.randomBooking();
        int id = createBooking(booking);

        bookingClient.getById(id)
                .then()
                .statusCode(StatusCodes.OK)
                .body("firstname", equalTo(booking.getFirstname()))
                .body("totalprice", equalTo(booking.getTotalprice()))
                .body("bookingdates.checkin", equalTo(booking.getBookingdates().getCheckin()));
    }

    @Test(groups = {"booking", "crud"},
            description = "GET /booking lists the created booking id")
    public void getAllBookingsIncludesCreatedId() {
        int id = createRandomBooking();

        bookingClient.getAll()
                .then()
                .statusCode(StatusCodes.OK)
                .body("bookingid", hasItem(id));
    }

    @Test(groups = {"booking", "crud"},
            description = "PUT /booking/{id} replaces every field of the booking")
    public void updateBookingReplacesAllFields() {
        int id = createRandomBooking();
        Booking updated = TestDataFactory.randomBooking();

        bookingClient.update(id, updated, token)
                .then()
                .statusCode(StatusCodes.OK)
                .body("firstname", equalTo(updated.getFirstname()))
                .body("lastname", equalTo(updated.getLastname()))
                .body("totalprice", equalTo(updated.getTotalprice()))
                .body("additionalneeds", equalTo(updated.getAdditionalneeds()));
    }

    @Test(groups = {"booking", "crud"},
            description = "PATCH /booking/{id} updates a subset and preserves the rest")
    public void partialUpdateChangesOnlyProvidedFields() {
        Booking original = TestDataFactory.randomBooking();
        int id = createBooking(original);

        Booking patch = Booking.builder().firstname("Patched").lastname("Surname").build();

        bookingClient.partialUpdate(id, patch, token)
                .then()
                .statusCode(StatusCodes.OK)
                .body("firstname", equalTo("Patched"))
                .body("lastname", equalTo("Surname"))
                .body("totalprice", equalTo(original.getTotalprice()));
    }

    @Test(groups = {"booking", "crud"},
            description = "DELETE /booking/{id} removes the booking (subsequent GET is 404)")
    public void deleteBookingThenNotFound() {
        int id = createRandomBooking();

        bookingClient.delete(id, token)
                .then()
                .statusCode(StatusCodes.CREATED);

        bookingClient.getById(id)
                .then()
                .statusCode(StatusCodes.NOT_FOUND);
    }
}
