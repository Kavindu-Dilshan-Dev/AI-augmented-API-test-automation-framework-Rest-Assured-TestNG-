package net.epiclanka.apiautomation.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Thin, opinionated wrapper over a shared Jackson {@link ObjectMapper}.
 * Used for POJO (de)serialization and for pretty-printing payloads in reports.
 */
public final class JsonUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .setSerializationInclusion(JsonInclude.Include.NON_NULL)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private static final ObjectMapper PRETTY = MAPPER.copy()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private JsonUtils() {
    }

    public static String toJson(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to serialise object to JSON", e);
        }
    }

    public static String toPrettyJson(Object value) {
        try {
            return PRETTY.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to serialise object to pretty JSON", e);
        }
    }

    public static <T> T fromJson(String json, Class<T> type) {
        try {
            return MAPPER.readValue(json, type);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to deserialise JSON to " + type.getSimpleName(), e);
        }
    }

    /** Re-indent a JSON string for readable report output; returns the raw text if it is not JSON. */
    public static String prettyOrRaw(String maybeJson) {
        if (maybeJson == null || maybeJson.isBlank()) {
            return "";
        }
        try {
            Object tree = MAPPER.readValue(maybeJson, Object.class);
            return PRETTY.writeValueAsString(tree);
        } catch (Exception e) {
            return maybeJson;
        }
    }
}
