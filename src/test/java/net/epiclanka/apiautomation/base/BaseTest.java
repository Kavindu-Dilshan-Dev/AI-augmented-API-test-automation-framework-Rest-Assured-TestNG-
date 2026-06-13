package net.epiclanka.apiautomation.base;

import io.restassured.response.Response;
import net.epiclanka.apiautomation.clients.AuthClient;
import net.epiclanka.apiautomation.clients.BookingClient;
import net.epiclanka.apiautomation.clients.PingClient;
import net.epiclanka.apiautomation.config.ConfigManager;
import net.epiclanka.apiautomation.constants.StatusCodes;
import net.epiclanka.apiautomation.listeners.RetryTransformer;
import net.epiclanka.apiautomation.models.Booking;
import net.epiclanka.apiautomation.reporting.InteractionRecorder;
import net.epiclanka.apiautomation.reporting.TestListener;
import net.epiclanka.apiautomation.utils.TestDataFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

/**
 * Common base for all test classes: shares ready-to-use API clients, resets the per-test
 * HTTP evidence buffer before each test, and offers small helpers used across suites.
 *
 * <p>The reporting and retry listeners are attached here (not only in {@code testng.xml}) so the
 * Extent HTML + PDF report is built no matter how the run is launched — full suite, {@code -Dtest=},
 * or directly from the IDE. Surefire ignores {@code <suiteXmlFiles>} when {@code -Dtest=} is used,
 * which would otherwise skip {@link TestListener#onFinish} and produce no report.
 */
@Listeners({TestListener.class, RetryTransformer.class})
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());

    protected final PingClient pingClient = new PingClient();
    protected final AuthClient authClient = new AuthClient();
    protected final BookingClient bookingClient = new BookingClient();

    /** Runs before every test method (base config runs before subclass config in TestNG). */
    @BeforeMethod(alwaysRun = true)
    public void resetEvidence() {
        InteractionRecorder.reset();
    }

    /**
     * Create a booking and return its id, asserting the happy path. No auth required to create.
     *
     * <p>This is the precondition for most CRUD chains, so it self-heals: if creation flakes with a
     * transient non-200 (the public Heroku API throws the occasional 5xx), the booking is re-created
     * up to {@code retry.count} extra times before the test is allowed to fail. A clean 200 returns
     * immediately, so the happy path pays nothing.
     */
    protected int createBooking(Booking booking) {
        int attempts = Math.max(1, ConfigManager.retryCount() + 1);
        Response response = null;
        for (int attempt = 1; attempt <= attempts; attempt++) {
            response = bookingClient.create(booking);
            if (response.statusCode() == StatusCodes.OK) {
                return response.path("bookingid");
            }
            log.warn("Booking precondition create failed (attempt {}/{}) with status {} - re-establishing",
                    attempt, attempts, response.statusCode());
        }
        // Retries exhausted: assert to fail the test with the standard, informative Rest-Assured message.
        return response.then().statusCode(StatusCodes.OK).extract().path("bookingid");
    }

    protected int createRandomBooking() {
        return createBooking(TestDataFactory.randomBooking());
    }
}
