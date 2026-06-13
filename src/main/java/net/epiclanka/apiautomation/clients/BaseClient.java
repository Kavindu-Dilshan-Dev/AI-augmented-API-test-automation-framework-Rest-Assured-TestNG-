package net.epiclanka.apiautomation.clients;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import net.epiclanka.apiautomation.config.ConfigManager;
import net.epiclanka.apiautomation.constants.StatusCodes;
import net.epiclanka.apiautomation.reporting.RestAssuredReportFilter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.function.Function;

/**
 * Base for all API clients. Builds one reusable {@link RequestSpecification} (base URI,
 * JSON content negotiation, connect/read timeouts, and the reporting filter) and hands a
 * fresh request out of it for every call - the canonical, thread-safe Rest-Assured pattern.
 */
public abstract class BaseClient {

    private static final Logger log = LogManager.getLogger(BaseClient.class);

    /** Shared, lazily-fetched token cache backing the self-healing write operations. */
    private static final TokenManager TOKENS = new TokenManager();

    private static final RequestSpecification BASE_SPEC = buildBaseSpec();

    private static RequestSpecification buildBaseSpec() {
        RestAssuredConfig config = RestAssured.config().httpClient(
                HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", ConfigManager.timeoutMs())
                        .setParam("http.socket.timeout", ConfigManager.timeoutMs()));

        return new RequestSpecBuilder()
                .setBaseUri(ConfigManager.baseUri())
                .setContentType(ContentType.JSON)
                // Send EXACTLY "application/json". Rest-Assured's ContentType.JSON expands the
                // Accept header to a multi-value list, which restful-booker rejects with 418.
                .setAccept("application/json")
                .setConfig(config)
                .addFilter(new RestAssuredReportFilter())
                .build();
    }

    /** A fresh request pre-loaded with the shared base specification. */
    protected RequestSpecification request() {
        return RestAssured.given().spec(BASE_SPEC);
    }

    /** The shared token cache, so callers can obtain a managed token without re-authenticating. */
    protected TokenManager tokens() {
        return TOKENS;
    }

    /**
     * Run a token-bearing write and self-heal an expired/revoked credential: if the API rejects the
     * call with {@code 401}/{@code 403}, refresh the token once and retry. Keeps a CRUD chain alive
     * across a token that expired mid-test instead of failing the whole test on a stale credential.
     *
     * @param token the caller-supplied token to try first
     * @param call  the write to perform, parameterised by token (so the retry uses a fresh one)
     */
    protected Response withTokenHealing(String token, Function<String, Response> call) {
        Response response = call.apply(token);
        int status = response.statusCode();
        if (status == StatusCodes.UNAUTHORIZED || status == StatusCodes.FORBIDDEN) {
            log.warn("Write rejected with {} - refreshing token and retrying once", status);
            response = call.apply(TOKENS.refresh());
        }
        return response;
    }
}
