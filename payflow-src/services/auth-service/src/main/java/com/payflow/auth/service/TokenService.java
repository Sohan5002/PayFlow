
package com.payflow.auth.service;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.payflow.auth.config.AuthProperties;
import com.payflow.auth.entity.User;
import com.payflow.auth.security.JwtKeyProvider;

import io.jsonwebtoken.Jwts;

@Service
public class TokenService {

    private final JwtKeyProvider jwtKeyProvider;
    private final AuthProperties authProperties;

    public TokenService(
            JwtKeyProvider jwtKeyProvider,
            AuthProperties authProperties) {
        this.jwtKeyProvider = jwtKeyProvider;
        this.authProperties = authProperties;
    }

    public String generateAccessToken(User user) {

        Instant now = Instant.now();

        Instant expiry = now.plusSeconds(
                authProperties.getAccessTokenExpirySeconds());

        return Jwts.builder()
                .subject(user.getId().toString())
                .id(UUID.randomUUID().toString())
                .issuer(authProperties.getIssuer())
                .audience()
                .add(authProperties.getAudience())
                .and()
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .claim("roles", user.getRole())
                .signWith(
                        jwtKeyProvider.getPrivateKey(),
                        Jwts.SIG.RS256)
                .compact();
    }

    public String generateServiceToken(String clientId) {

        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(300);

        String scope = "payflow-ops".equals(clientId)
                ? "ops:redrive"
                : "";

        var builder = Jwts.builder()
                .subject(clientId)
                .id(UUID.randomUUID().toString())
                .issuer(authProperties.getIssuer())
                .audience()
                .add("payflow-internal")
                .and()
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .claim("roles", "SERVICE");

        if (!scope.isBlank()) {
            builder.claim("scope", scope);
        }

        return builder
                .signWith(
                        jwtKeyProvider.getPrivateKey(),
                        Jwts.SIG.RS256)
                .compact();
    }
}
