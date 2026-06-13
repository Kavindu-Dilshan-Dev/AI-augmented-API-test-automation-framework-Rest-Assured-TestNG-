package net.epiclanka.apiautomation.clients;

import io.restassured.response.Response;
import net.epiclanka.apiautomation.constants.ApiPaths;

/**
 * Health-check client for {@code GET /ping}.
 */
public class PingClient extends BaseClient {

    public Response ping() {
        return request().when().get(ApiPaths.PING);
    }
}
