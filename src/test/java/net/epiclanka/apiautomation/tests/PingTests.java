package net.epiclanka.apiautomation.tests;

import net.epiclanka.apiautomation.base.BaseTest;
import net.epiclanka.apiautomation.constants.StatusCodes;
import org.testng.annotations.Test;

/**
 * Health-check smoke test - the cheapest signal that the API is reachable before the suite runs.
 */
public class PingTests extends BaseTest {

    @Test(groups = {"smoke", "health"}, description = "GET /ping returns 201 Created (service is up)")
    public void pingReturnsCreated() {
        pingClient.ping()
                .then()
                .statusCode(StatusCodes.CREATED);
    }
}
