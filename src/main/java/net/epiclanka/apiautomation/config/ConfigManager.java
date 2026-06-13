package net.epiclanka.apiautomation.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;
import java.util.Properties;

/**
 * Centralised, immutable access to configuration.
 *
 * <p>Resolution order for any key (highest priority first):
 * <ol>
 *     <li>JVM system property &nbsp;{@code -Dbase.uri=...}</li>
 *     <li>Environment variable &nbsp;{@code BASE_URI} (dots &rarr; underscores, upper-cased)</li>
 *     <li>{@code config/config-<env>.properties} when {@code -Denv=<env>} is supplied</li>
 *     <li>{@code config/config.properties} (committed defaults)</li>
 * </ol>
 * This lets the same build run unchanged locally, in CI, and against any environment.
 */
public final class ConfigManager {

    private static final Logger log = LogManager.getLogger(ConfigManager.class);
    private static final Properties PROPS = new Properties();
    private static final String DEFAULT_FILE = "config/config.properties";

    static {
        load(DEFAULT_FILE);
        String env = System.getProperty("env", System.getenv("ENV"));
        if (env != null && !env.isBlank()) {
            load("config/config-" + env.trim() + ".properties");
            log.info("Loaded environment overrides for env='{}'", env.trim());
        }
        log.info("Configuration ready. Target base URI = {}", baseUri());
    }

    private ConfigManager() {
    }

    private static void load(String resource) {
        try (InputStream in = ConfigManager.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                log.warn("Config resource '{}' not found on classpath - skipping", resource);
                return;
            }
            PROPS.load(in);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load config resource: " + resource, e);
        }
    }

    /** Generic accessor honouring the system-property / env-var / file precedence. */
    public static String get(String key) {
        String sys = System.getProperty(key);
        if (sys != null && !sys.isBlank()) {
            return sys.trim();
        }
        String env = System.getenv(key.toUpperCase().replace('.', '_'));
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return PROPS.getProperty(key);
    }

    public static String get(String key, String fallback) {
        String v = get(key);
        return (v == null || v.isBlank()) ? fallback : v;
    }

    public static int getInt(String key, int fallback) {
        String v = get(key);
        try {
            return (v == null || v.isBlank()) ? fallback : Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            log.warn("Property '{}'='{}' is not an int - using fallback {}", key, v, fallback);
            return fallback;
        }
    }

    public static boolean getBoolean(String key, boolean fallback) {
        String v = get(key);
        return (v == null || v.isBlank()) ? fallback : Boolean.parseBoolean(v.trim());
    }

    // ----- Typed convenience accessors (the contract the rest of the code uses) -----

    public static String baseUri()        { return get("base.uri", "https://restful-booker.herokuapp.com"); }
    public static String basePath()       { return get("base.path", ""); }
    public static String username()       { return get("auth.username", "admin"); }
    public static String password()       { return get("auth.password", "password123"); }
    public static int    timeoutMs()      { return getInt("request.timeout.ms", 30000); }
    public static boolean logAllRequests(){ return getBoolean("log.all.requests", true); }
    public static int    retryCount()     { return getInt("retry.count", 2); }
    /** When true, only transient failures (5xx / network timeouts) are retried; deterministic failures fail fast. */
    public static boolean retryTransientOnly() { return getBoolean("retry.transient.only", true); }

    public static String reportTitle()    { return get("report.title", "API Automation Report"); }
    public static String reportAuthor()   { return get("report.author", "QA Automation"); }
    public static String htmlReportPath() { return get("report.html.path", "target/reports/extent/index.html"); }
    public static String pdfReportPath()  { return get("report.pdf.path", "target/reports/pdf/api-automation-report.pdf"); }
}
