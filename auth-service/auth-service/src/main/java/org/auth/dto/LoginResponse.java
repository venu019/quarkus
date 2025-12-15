package org.auth.dto;

import org.auth.entity.User;

public class LoginResponse {

    private String accessToken;
    private String tokenType = "Bearer";
    private User user;

    public LoginResponse(String accessToken, User user) {
        this.accessToken = accessToken;
        this.user = user;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public User getUser() {
        return user;
    }
}
