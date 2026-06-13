package net.epiclanka.apiautomation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Response of {@code POST /auth}.
 * On success: {@code { "token": "abc123" }}.
 * On failure: {@code { "reason": "Bad credentials" }}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthResponse {

    private String token;
    private String reason;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public boolean isSuccessful() {
        return token != null && !token.isBlank();
    }

    @Override
    public String toString() {
        return "AuthResponse{token='" + (token == null ? null : "***") + "', reason='" + reason + "'}";
    }
}
