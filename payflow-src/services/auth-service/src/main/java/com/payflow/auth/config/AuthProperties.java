
package com.payflow.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "payflow.auth")
public class AuthProperties {

    private String issuer;
    private String audience;
    private long accessTokenExpirySeconds;
    private long refreshTokenExpirySeconds;

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public String getAudience() {
        return audience;
    }

    public void setAudience(String audience) {
        this.audience = audience;
    }

    public long getAccessTokenExpirySeconds() {
        return accessTokenExpirySeconds;
    }

    public void setAccessTokenExpirySeconds(long accessTokenExpirySeconds) {
        this.accessTokenExpirySeconds = accessTokenExpirySeconds;
    }

    public long getRefreshTokenExpirySeconds() {
        return refreshTokenExpirySeconds;
    }

    public void setRefreshTokenExpirySeconds(long refreshTokenExpirySeconds) {
        this.refreshTokenExpirySeconds = refreshTokenExpirySeconds;
    }
}
