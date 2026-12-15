package com.payflow.auth.dto;

public record LogoutRequest(
        String refreshToken
) {
}