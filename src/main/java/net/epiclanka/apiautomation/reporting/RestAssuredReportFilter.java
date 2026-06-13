package net.epiclanka.apiautomation.reporting;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import net.epiclanka.apiautomation.utils.JsonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.charset.StandardCharsets;

/**
 * A Rest-Assured {@link Filter} that times every call, logs a concise summary,
 * and records the full exchange into the {@link InteractionRecorder} for the reports.
 *
 * <p>Attached once in {@code BaseClient}, so every request made through the framework
 * is automatically captured - no per-test wiring required.
 */
public class RestAssuredReportFilter implements Filter {

    private static final Logger log = LogManager.getLogger(RestAssuredReportFilter.class);

    @Override
    public Response filter(FilterableRequestSpecification req,
                           FilterableResponseSpecification res,
                           FilterContext ctx) {

        long start = System.currentTimeMillis();
        Response response = ctx.next(req, res);
        long elapsed = System.currentTimeMillis() - start;

        Interaction interaction = new Interaction();
        interaction.setMethod(req.getMethod());
        interaction.setUri(req.getURI());
        interaction.setRequestHeaders(req.getHeaders() == null ? "" : req.getHeaders().toString());
        interaction.setRequestBody(extractRequestBody(req));
        interaction.setStatusCode(response.getStatusCode());
        interaction.setStatusLine(response.getStatusLine());
        interaction.setResponseHeaders(response.getHeaders() == null ? "" : response.getHeaders().toString());
        interaction.setResponseBody(JsonUtils.prettyOrRaw(safeBody(response)));
        interaction.setDurationMs(elapsed);

        InteractionRecorder.add(interaction);

        log.info("{} {} -> {} ({} ms)", req.getMethod(), req.getURI(), response.getStatusCode(), elapsed);
        if (log.isDebugEnabled()) {
            if (!interaction.getRequestBody().isBlank()) {
                log.debug("Request body:\n{}", interaction.getRequestBody());
            }
            log.debug("Response body:\n{}", interaction.getResponseBody());
        }
        return response;
    }

    private String extractRequestBody(FilterableRequestSpecification req) {
        Object body = req.getBody();
        if (body == null) {
            return "";
        }
        if (body instanceof String s) {
            return JsonUtils.prettyOrRaw(s);
        }
        if (body instanceof byte[] bytes) {
            return JsonUtils.prettyOrRaw(new String(bytes, StandardCharsets.UTF_8));
        }
        // POJO supplied via .body(obj) - serialise it the same way the client will send it.
        try {
            return JsonUtils.toPrettyJson(body);
        } catch (RuntimeException e) {
            return String.valueOf(body);
        }
    }

    private String safeBody(Response response) {
        try {
            return response.getBody().asString();
        } catch (Exception e) {
            return "<unreadable response body: " + e.getMessage() + ">";
        }
    }
}
