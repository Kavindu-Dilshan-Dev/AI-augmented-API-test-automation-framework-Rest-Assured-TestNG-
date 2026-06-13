package net.epiclanka.apiautomation.tests;

import net.epiclanka.apiautomation.base.BaseTest;
import net.epiclanka.apiautomation.constants.StatusCodes;
import net.epiclanka.apiautomation.utils.TestDataFactory;
import org.testng.annotations.Test;

/**
 * Negative-path coverage: unknown resources and unauthorised mutations must be rejected.
 * These are the tests that protect against silent authorisation regressions.
 */
public class BookingNegativeTests extends BaseTest {

    @Test(groups = {"booking", "negative"}, description = "GET an unknown booking id returns 404")
    public void getUnknownBookingReturns404() {
        bookingClient.getById(99_999_999)
                .then()
                .statusCode(StatusCodes.NOT_FOUND);
    }

    @Test(groups = {"booking", "negative", "security"},
            description = "PUT without a token is forbidden (403)")
    public void updateWithoutTokenIsForbidden() {
        int id = createRandomBooking();

        bookingClient.updateWithoutAuth(id, TestDataFactory.randomBooking())
                .then()
                .statusCode(StatusCodes.FORBIDDEN);
    }

    @Test(groups = {"booking", "negative", "security"},
            description = "DELETE without a token is forbidden (403)")
    public void deleteWithoutTokenIsForbidden() {
        int id = createRandomBooking();

        bookingClient.deleteWithoutAuth(id)
                .then()
                .statusCode(StatusCodes.FORBIDDEN);
    }
}
