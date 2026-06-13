package net.epiclanka.apiautomation.clients;

import io.restassured.response.Response;
import net.epiclanka.apiautomation.constants.ApiPaths;
import net.epiclanka.apiautomation.models.Booking;

/**
 * Client for the {@code /booking} resource: list, read, create, update, partial-update, delete.
 *
 * <p>Write operations (PUT/PATCH/DELETE) require a token, supplied as a {@code token} cookie.
 * Dedicated {@code *WithoutAuth} helpers exist so negative tests can assert the 403 path.
 */
public class BookingClient extends BaseClient {

    public Response getAll() {
        return request().when().get(ApiPaths.BOOKING);
    }

    public Response getByName(String firstname, String lastname) {
        return request()
                .queryParam("firstname", firstname)
                .queryParam("lastname", lastname)
                .when().get(ApiPaths.BOOKING);
    }

    public Response getById(int id) {
        return request().when().get(ApiPaths.BOOKING_BY_ID, id);
    }

    public Response create(Booking booking) {
        return request().body(booking).when().post(ApiPaths.BOOKING);
    }

    public Response update(int id, Booking booking, String token) {
        return withTokenHealing(token, t ->
                request().cookie("token", t).body(booking).when().put(ApiPaths.BOOKING_BY_ID, id));
    }

    public Response updateWithoutAuth(int id, Booking booking) {
        return request().body(booking).when().put(ApiPaths.BOOKING_BY_ID, id);
    }

    public Response partialUpdate(int id, Booking partialBooking, String token) {
        return withTokenHealing(token, t ->
                request().cookie("token", t).body(partialBooking).when().patch(ApiPaths.BOOKING_BY_ID, id));
    }

    public Response delete(int id, String token) {
        return withTokenHealing(token, t ->
                request().cookie("token", t).when().delete(ApiPaths.BOOKING_BY_ID, id));
    }

    public Response deleteWithoutAuth(int id) {
        return request().when().delete(ApiPaths.BOOKING_BY_ID, id);
    }
}
