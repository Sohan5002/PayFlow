
package com.payflow.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.payflow.auth.config.AuthProperties;
import com.payflow.auth.dto.ServiceTokenRequest;

@Service
public class ServiceTokenService {

    private final TokenService tokenService;
    private final String expectedClientId;
    private final String expectedClientSecret;

    public ServiceTokenService(
            TokenService tokenService,
            @Value("${PAYFLOW_SERVICE_CLIENT_ID:}") String expectedClientId,
            @Value("${PAYFLOW_SERVICE_CLIENT_SECRET:}") String expectedClientSecret) {

        this.tokenService = tokenService;
        this.expectedClientId = expectedClientId;
        this.expectedClientSecret = expectedClientSecret;
    }

    public com.payflow.auth.dto.ServiceTokenResponse generateToken(
            ServiceTokenRequest request) {

        if (expectedClientId.isBlank() || expectedClientSecret.isBlank()) {
            throw new IllegalStateException(
                    "Service client credentials are not configured");
        }

        boolean clientIdMatches = MessageDigest.isEqual(
                expectedClientId.getBytes(StandardCharsets.UTF_8),
                request.clientId().getBytes(StandardCharsets.UTF_8));

        boolean clientSecretMatches = MessageDigest.isEqual(
                expectedClientSecret.getBytes(StandardCharsets.UTF_8),
                request.clientSecret().getBytes(StandardCharsets.UTF_8));

        if (!clientIdMatches || !clientSecretMatches) {
            throw new IllegalArgumentException("Invalid service credentials");
        }

        String accessToken = tokenService.generateServiceToken(
                request.clientId());

        return new com.payflow.auth.dto.ServiceTokenResponse(
                accessToken, 300);
    }
}
