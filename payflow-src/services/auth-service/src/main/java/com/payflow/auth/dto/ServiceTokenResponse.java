package com.payflow.auth.dto;

public record ServiceTokenResponse(
        String accessToken,
        long expiresInSeconds
) {
}