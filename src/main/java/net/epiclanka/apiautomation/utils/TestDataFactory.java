package net.epiclanka.apiautomation.utils;

import net.datafaker.Faker;
import net.epiclanka.apiautomation.models.Booking;
import net.epiclanka.apiautomation.models.BookingDates;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Produces realistic, randomised {@link Booking} test data using DataFaker.
 * Randomisation keeps tests independent and surfaces edge cases over many runs,
 * while the builders keep each object readable.
 */
public final class TestDataFactory {

    private static final Faker FAKER = new Faker();
    private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private TestDataFactory() {
    }

    public static Booking randomBooking() {
        LocalDate checkin = LocalDate.now().plusDays(FAKER.number().numberBetween(1, 30));
        LocalDate checkout = checkin.plusDays(FAKER.number().numberBetween(1, 14));

        return Booking.builder()
                .firstname(FAKER.name().firstName())
                .lastname(FAKER.name().lastName())
                .totalprice(FAKER.number().numberBetween(50, 5000))
                .depositpaid(FAKER.bool().bool())
                .bookingdates(new BookingDates(checkin.format(ISO), checkout.format(ISO)))
                .additionalneeds(FAKER.options().option("Breakfast", "Lunch", "Dinner", "Late checkout", "Extra towels"))
                .build();
    }

    /** A fresh random booking with a caller-controlled name (handy for name-filter tests). */
    public static Booking randomBookingNamed(String firstname, String lastname) {
        Booking b = randomBooking();
        b.setFirstname(firstname);
        b.setLastname(lastname);
        return b;
    }
}
