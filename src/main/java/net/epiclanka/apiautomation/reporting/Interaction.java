package net.epiclanka.apiautomation.reporting;

/**
 * One captured HTTP request/response exchange.
 * Collected by {@link RestAssuredReportFilter} and rendered into both the Extent HTML
 * report and the PDF report so every test carries full evidence of what it sent and received.
 */
public class Interaction {

    private String method;
    private String uri;
    private String requestHeaders;
    private String requestBody;
    private int statusCode;
    private String statusLine;
    private String responseHeaders;
    private String responseBody;
    private long durationMs;

    public String getMethod()                 { return method; }
    public void setMethod(String v)           { this.method = v; }

    public String getUri()                    { return uri; }
    public void setUri(String v)              { this.uri = v; }

    public String getRequestHeaders()         { return requestHeaders; }
    public void setRequestHeaders(String v)   { this.requestHeaders = v; }

    public String getRequestBody()            { return requestBody; }
    public void setRequestBody(String v)      { this.requestBody = v; }

    public int getStatusCode()                { return statusCode; }
    public void setStatusCode(int v)          { this.statusCode = v; }

    public String getStatusLine()             { return statusLine; }
    public void setStatusLine(String v)       { this.statusLine = v; }

    public String getResponseHeaders()        { return responseHeaders; }
    public void setResponseHeaders(String v)  { this.responseHeaders = v; }

    public String getResponseBody()           { return responseBody; }
    public void setResponseBody(String v)     { this.responseBody = v; }

    public long getDurationMs()               { return durationMs; }
    public void setDurationMs(long v)         { this.durationMs = v; }

    /** Short one-line summary, e.g. {@code POST /booking -> 200 (412 ms)}. */
    public String summary() {
        String path = uri;
        return method + " " + path + " -> " + statusCode + " (" + durationMs + " ms)";
    }
}
