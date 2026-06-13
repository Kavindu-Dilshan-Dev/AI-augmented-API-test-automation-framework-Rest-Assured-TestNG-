package net.epiclanka.apiautomation.constants;

/**
 * Named HTTP status codes used by assertions.
 * Reads far better than magic numbers in test code: {@code .statusCode(StatusCodes.OK)}.
 */
public final class StatusCodes {

    private StatusCodes() {
    }

    public static final int OK = 200;
    public static final int CREATED = 201;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    public static final int METHOD_NOT_ALLOWED = 405;
    public static final int INTERNAL_SERVER_ERROR = 500;
}
