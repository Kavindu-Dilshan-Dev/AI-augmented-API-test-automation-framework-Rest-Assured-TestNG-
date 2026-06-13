package net.epiclanka.apiautomation.clients;

/**
 * Caches a single auth token and re-issues it on demand. Used by self-healing write operations:
 * when the API rejects a token mid-test (expired or revoked), {@link #refresh()} mints a fresh one
 * so the in-flight CRUD chain can continue instead of failing on a stale credential.
 *
 * <p>Thread-safe: the suite runs {@code parallel="classes"}, so the cached token is shared and
 * guarded. A single shared instance lives on {@link BaseClient}.
 */
public final class TokenManager {

    private final AuthClient authClient = new AuthClient();
    private volatile String token;

    /** The cached token, fetching one on first use. */
    public synchronized String get() {
        if (token == null) {
            token = authClient.token();
        }
        return token;
    }

    /** Force a brand-new token, replacing any cached value. Returns the fresh token. */
    public synchronized String refresh() {
        token = authClient.token();
        return token;
    }
}
