package net.epiclanka.apiautomation.dataproviders;

import net.epiclanka.apiautomation.models.Booking;
import net.epiclanka.apiautomation.utils.JsonUtils;
import org.testng.annotations.DataProvider;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Supplies bookings loaded from {@code testdata/bookings.json} for data-driven tests,
 * keeping test logic and test data cleanly separated.
 */
public class BookingDataProvider {

    @DataProvider(name = "bookings")
    public static Object[][] bookings() throws Exception {
        try (InputStream in = BookingDataProvider.class.getClassLoader()
                .getResourceAsStream("testdata/bookings.json")) {
            if (in == null) {
                throw new IllegalStateException("testdata/bookings.json not found on classpath");
            }
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            Booking[] bookings = JsonUtils.fromJson(json, Booking[].class);

            Object[][] data = new Object[bookings.length][2];
            for (int i = 0; i < bookings.length; i++) {
                String scenario = bookings[i].getFirstname() + " " + bookings[i].getLastname();
                data[i][0] = scenario;
                data[i][1] = bookings[i];
            }
            return data;
        }
    }
}
