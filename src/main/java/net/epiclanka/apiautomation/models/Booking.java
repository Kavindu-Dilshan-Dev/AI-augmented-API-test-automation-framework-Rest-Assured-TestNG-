package net.epiclanka.apiautomation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Objects;

/**
 * A restful-booker booking payload.
 *
 * <p>Field names intentionally match the JSON contract (all lower-case) so Jackson
 * maps them with zero annotations. Use the fluent {@link Builder} for readable test data:
 * <pre>{@code
 *   Booking b = Booking.builder()
 *           .firstname("Jim").lastname("Brown")
 *           .totalprice(111).depositpaid(true)
 *           .bookingdates(new BookingDates("2024-01-01", "2024-01-05"))
 *           .additionalneeds("Breakfast")
 *           .build();
 * }</pre>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Booking {

    private String firstname;
    private String lastname;
    private Integer totalprice;
    private Boolean depositpaid;
    private BookingDates bookingdates;
    private String additionalneeds;

    public Booking() {
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public Integer getTotalprice() {
        return totalprice;
    }

    public void setTotalprice(Integer totalprice) {
        this.totalprice = totalprice;
    }

    public Boolean getDepositpaid() {
        return depositpaid;
    }

    public void setDepositpaid(Boolean depositpaid) {
        this.depositpaid = depositpaid;
    }

    public BookingDates getBookingdates() {
        return bookingdates;
    }

    public void setBookingdates(BookingDates bookingdates) {
        this.bookingdates = bookingdates;
    }

    public String getAdditionalneeds() {
        return additionalneeds;
    }

    public void setAdditionalneeds(String additionalneeds) {
        this.additionalneeds = additionalneeds;
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking booking)) return false;
        return Objects.equals(firstname, booking.firstname)
                && Objects.equals(lastname, booking.lastname)
                && Objects.equals(totalprice, booking.totalprice)
                && Objects.equals(depositpaid, booking.depositpaid)
                && Objects.equals(bookingdates, booking.bookingdates)
                && Objects.equals(additionalneeds, booking.additionalneeds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstname, lastname, totalprice, depositpaid, bookingdates, additionalneeds);
    }

    @Override
    public String toString() {
        return "Booking{firstname='" + firstname + "', lastname='" + lastname
                + "', totalprice=" + totalprice + ", depositpaid=" + depositpaid
                + ", bookingdates=" + bookingdates + ", additionalneeds='" + additionalneeds + "'}";
    }

    /** Fluent builder for assembling bookings in tests. */
    public static final class Builder {
        private final Booking b = new Booking();

        public Builder firstname(String v)            { b.firstname = v; return this; }
        public Builder lastname(String v)             { b.lastname = v; return this; }
        public Builder totalprice(Integer v)          { b.totalprice = v; return this; }
        public Builder depositpaid(Boolean v)         { b.depositpaid = v; return this; }
        public Builder bookingdates(BookingDates v)   { b.bookingdates = v; return this; }
        public Builder additionalneeds(String v)      { b.additionalneeds = v; return this; }

        public Booking build() {
            return b;
        }
    }
}
