package net.epiclanka.apiautomation.models;

/**
 * Credentials payload for {@code POST /auth}.
 */
public class AuthCredentials {

    private String username;
    private String password;

    public AuthCredentials() {
    }

    public AuthCredentials(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
