package com.exchange.dto;

import com.exchange.domain.User;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 登录响应
 */
public class LoginResponse {

    /**
     * 用户信息
     */
    private User user;

    /**
     * Access Token
     */
    @JsonProperty("access_token")
    private String accessToken;

    /**
     * Refresh Token
     */
    @JsonProperty("refresh_token")
    private String refreshToken;

    /**
     * Token 过期时间（毫秒）
     */
    @JsonProperty("expires_in")
    private Long expiresIn;

    // Constructors
    public LoginResponse() {}

    public LoginResponse(User user, String accessToken, String refreshToken, Long expiresIn) {
        this.user = user;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
    }

    // Getters
    public User getUser() {
        return user;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    // Setters
    public void setUser(User user) {
        this.user = user;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }

    // Builder
    public static LoginResponseBuilder builder() {
        return new LoginResponseBuilder();
    }

    public static class LoginResponseBuilder {
        private User user;
        private String accessToken;
        private String refreshToken;
        private Long expiresIn;

        public LoginResponseBuilder user(User user) {
            this.user = user;
            return this;
        }

        public LoginResponseBuilder accessToken(String accessToken) {
            this.accessToken = accessToken;
            return this;
        }

        public LoginResponseBuilder refreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
            return this;
        }

        public LoginResponseBuilder expiresIn(Long expiresIn) {
            this.expiresIn = expiresIn;
            return this;
        }

        public LoginResponse build() {
            return new LoginResponse(user, accessToken, refreshToken, expiresIn);
        }
    }
}
