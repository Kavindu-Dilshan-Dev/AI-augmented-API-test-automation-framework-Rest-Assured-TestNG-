package net.epiclanka.apiautomation.tests;

import net.epiclanka.apiautomation.base.BaseTest;
import net.epiclanka.apiautomation.constants.StatusCodes;
import net.epiclanka.apiautomation.utils.TestDataFactory;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

/**
 * Contract tests: validate response bodies against committed JSON Schemas. These catch
 * breaking shape changes (renamed/removed/retyped fields) that field-by-field assertions miss.
 */
public class BookingSchemaTests extends BaseTest {

    @Test(groups = {"booking", "schema"},
            description = "POST /booking response matches the create-booking schema")
    public void createBookingResponseMatchesSchema() {
        bookingClient.create(TestDataFactory.randomBooking())
                .then()
                .statusCode(StatusCodes.OK)
                .body(matchesJsonSchemaInClasspath("schemas/create-booking-schema.json"));
    }

    @Test(groups = {"booking", "schema"},
            description = "GET /booking/{id} response matches the booking schema")
    public void singleBookingMatchesSchema() {
        int id = createRandomBooking();

        bookingClient.getById(id)
                .then()
                .statusCode(StatusCodes.OK)
                .body(matchesJsonSchemaInClasspath("schemas/booking-schema.json"));
    }
}
