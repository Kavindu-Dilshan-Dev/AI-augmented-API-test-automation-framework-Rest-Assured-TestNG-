package net.epiclanka.apiautomation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Response wrapper returned by {@code POST /booking}:
 * <pre>{@code { "bookingid": 1, "booking": { ... } } }</pre>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreateBookingResponse {

    private Integer bookingid;
    private Booking booking;

    public CreateBookingResponse() {
    }

    public Integer getBookingid() {
        return bookingid;
    }

    public void setBookingid(Integer bookingid) {
        this.bookingid = bookingid;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    @Override
    public String toString() {
        return "CreateBookingResponse{bookingid=" + bookingid + ", booking=" + booking + '}';
    }
}
