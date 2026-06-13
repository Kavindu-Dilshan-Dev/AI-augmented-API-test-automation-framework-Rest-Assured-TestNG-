package net.epiclanka.apiautomation.clients;

import io.restassured.response.Response;
import net.epiclanka.apiautomation.config.ConfigManager;
import net.epiclanka.apiautomation.constants.ApiPaths;
import net.epiclanka.apiautomation.models.AuthCredentials;
import net.epiclanka.apiautomation.models.AuthResponse;

/**
 * Authentication client for {@code POST /auth}.
 */
public class AuthClient extends BaseClient {

    public Response authenticate(AuthCredentials credentials) {
        return request().body(credentials).when().post(ApiPaths.AUTH);
    }

    public Response authenticate(String username, String password) {
        return authenticate(new AuthCredentials(username, password));
    }

    /**
     * Authenticate with the configured admin credentials and return the token.
     *
     * @throws IllegalStateException if authentication did not yield a token (fail fast in setup)
     */
    public String token() {
        AuthResponse response = authenticate(ConfigManager.username(), ConfigManager.password())
                .then().extract().as(AuthResponse.class);
        if (!response.isSuccessful()) {
            throw new IllegalStateException("Authentication failed - no token returned. reason=" + response.getReason());
        }
        return response.getToken();
    }
}
