package net.epiclanka.apiautomation.constants;

/**
 * Single source of truth for restful-booker endpoint paths.
 * Centralising routes here keeps tests readable and makes API changes a one-line edit.
 *
 * @see <a href="https://restful-booker.herokuapp.com/apidoc/index.html">restful-booker API docs</a>
 */
public final class ApiPaths {

    private ApiPaths() {
    }

    /** Health check. Returns 201 + "Created". */
    public static final String PING = "/ping";

    /** Authentication. POST credentials -> { "token": "..." }. */
    public static final String AUTH = "/auth";

    /** Collection of bookings (GET list / POST create). */
    public static final String BOOKING = "/booking";

    /** Single booking resource. Use with a path param, e.g. {@code /booking/{id}}. */
    public static final String BOOKING_BY_ID = "/booking/{id}";
}
