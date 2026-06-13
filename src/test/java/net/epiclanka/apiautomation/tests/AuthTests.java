package net.epiclanka.apiautomation.tests;

import io.restassured.response.Response;
import net.epiclanka.apiautomation.base.BaseTest;
import net.epiclanka.apiautomation.config.ConfigManager;
import net.epiclanka.apiautomation.constants.StatusCodes;
import net.epiclanka.apiautomation.models.AuthResponse;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Authentication contract: token issuance and rejection of bad credentials.
 */
public class AuthTests extends BaseTest {

    @Test(groups = {"smoke", "auth"}, description = "Valid credentials issue a token")
    public void validCredentialsReturnToken() {
        authClient.authenticate(ConfigManager.username(), ConfigManager.password())
                .then()
                .statusCode(StatusCodes.OK)
                .body("token", notNullValue());
    }

    @Test(groups = {"auth", "negative"}, description = "Invalid credentials are rejected with 'Bad credentials'")
    public void invalidCredentialsRejected() {
        Response response = authClient.authenticate("intruder", "wrong-password");

        // restful-booker answers 200 with a reason (and no token) for bad credentials.
        response.then().statusCode(StatusCodes.OK).body("reason", equalTo("Bad credentials"));
        Assert.assertNull(response.as(AuthResponse.class).getToken(), "No token expected for bad credentials");
    }

    @Test(groups = {"auth", "schema"}, description = "Auth response conforms to the token JSON schema")
    public void authResponseMatchesSchema() {
        authClient.authenticate(ConfigManager.username(), ConfigManager.password())
                .then()
                .statusCode(StatusCodes.OK)
                .body(matchesJsonSchemaInClasspath("schemas/auth-token-schema.json"));
    }
}
