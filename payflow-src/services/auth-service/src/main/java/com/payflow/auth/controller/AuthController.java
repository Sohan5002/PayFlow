
package com.payflow.auth.controller;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.payflow.auth.config.AuthProperties;
import com.payflow.auth.dto.LoginRequest;
import com.payflow.auth.dto.LogoutRequest;
import com.payflow.auth.dto.RefreshRequest;
import com.payflow.auth.dto.RegisterRequest;
import com.payflow.auth.dto.RegisterResponse;
import com.payflow.auth.dto.TokenResponse;
import com.payflow.auth.entity.User;
import com.payflow.auth.service.LoginService;
import com.payflow.auth.service.RegistrationService;
import com.payflow.auth.service.RefreshTokenService;
import com.payflow.auth.service.TokenService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RegistrationService registrationService;
    private final LoginService loginService;
    private final RefreshTokenService refreshTokenService;
    private final TokenService tokenService;
    private final AuthProperties authProperties;

    public AuthController(
            RegistrationService registrationService,
            LoginService loginService,
            RefreshTokenService refreshTokenService,
            TokenService tokenService,
            AuthProperties authProperties) {

        this.registrationService = registrationService;
        this.loginService = loginService;
        this.refreshTokenService = refreshTokenService;
        this.tokenService = tokenService;
        this.authProperties = authProperties;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        RegisterResponse response = registrationService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(
            @Valid @RequestBody LoginRequest request) {

        TokenResponse response = loginService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(
            @Valid @RequestBody RefreshRequest request) {

        Optional<User> optionalUser =
                refreshTokenService.validateAndRotate(request.refreshToken());

        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = optionalUser.get();

        String accessToken = tokenService.generateAccessToken(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);

        TokenResponse response = new TokenResponse(
                accessToken,
                refreshToken,
                "Bearer",
                authProperties.getAccessTokenExpirySeconds()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestBody(required = false) LogoutRequest request) {

        if (request != null) {
            refreshTokenService.revokeRefreshToken(request.refreshToken());
        }

        return ResponseEntity.noContent().build();
    }
}
