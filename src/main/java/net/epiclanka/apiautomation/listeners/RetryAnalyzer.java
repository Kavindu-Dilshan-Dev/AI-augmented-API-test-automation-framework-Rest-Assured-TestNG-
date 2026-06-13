package net.epiclanka.apiautomation.listeners;

import net.epiclanka.apiautomation.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.regex.Pattern;

/**
 * Retries a failed test up to {@code retry.count} times. Public demo APIs (Heroku) occasionally
 * return transient 5xx/timeouts; a small retry budget keeps the suite honest about real defects
 * without flaking on infrastructure blips. Set {@code retry.count=0} to disable.
 *
 * <p>By default only <em>transient</em> failures are retried (network timeout/connection errors or
 * a 5xx response). A deterministic failure - a wrong status code (e.g. 404), a body mismatch, a
 * schema violation - fails fast on the first attempt, since re-running it would only waste time and
 * mask a real defect. Set {@code retry.transient.only=false} to retry on any failure.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(RetryAnalyzer.class);

    /** Matches a Rest-Assured/Hamcrest status-code assertion failure on a 5xx response, e.g. "but was <503>". */
    private static final Pattern SERVER_ERROR = Pattern.compile("but was <5\\d{2}>");

    private final int maxRetries = ConfigManager.retryCount();
    private final boolean transientOnly = ConfigManager.retryTransientOnly();
    private int attempt = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (attempt >= maxRetries) {
            return false;
        }
        Throwable error = result.getThrowable();
        if (transientOnly && !isTransient(error)) {
            log.info("Not retrying '{}' - failure looks deterministic, not transient: {}",
                    result.getName(), error == null ? "n/a" : error.getMessage());
            return false;
        }
        attempt++;
        log.warn("Retrying '{}' (attempt {}/{}) - previous failure: {}",
                result.getName(), attempt, maxRetries,
                error == null ? "n/a" : error.getMessage());
        return true;
    }

    /** A failure is transient if it stems from a network timeout/connection error or a 5xx response. */
    private boolean isTransient(Throwable error) {
        for (Throwable t = error; t != null && t != t.getCause(); t = t.getCause()) {
            if (t instanceof SocketTimeoutException
                    || t instanceof ConnectException
                    || t instanceof UnknownHostException) {
                return true;
            }
            // Apache HttpClient transient signals, matched by name to avoid a hard import dependency.
            String type = t.getClass().getName();
            if (type.contains("ConnectTimeout")
                    || type.contains("NoHttpResponse")
                    || type.contains("ConnectionPoolTimeout")) {
                return true;
            }
            String message = t.getMessage();
            if (message != null && SERVER_ERROR.matcher(message).find()) {
                return true;
            }
        }
        return false;
    }
}
