
package com.payflow.auth.service;

import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.payflow.auth.config.AuthProperties;
import com.payflow.auth.dto.LoginRequest;
import com.payflow.auth.dto.TokenResponse;
import com.payflow.auth.entity.User;
import com.payflow.auth.entity.UserStatus;
import com.payflow.auth.repository.UserRepository;
import com.payflow.common.error.ApiException;
import com.payflow.common.error.ErrorCode;

@Service
public class LoginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final RefreshTokenService refreshTokenService;
    private final AuthProperties authProperties;
    private final String dummyPasswordHash;

    public LoginService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            TokenService tokenService,
            RefreshTokenService refreshTokenService,
            AuthProperties authProperties) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.refreshTokenService = refreshTokenService;
        this.authProperties = authProperties;

        this.dummyPasswordHash =
                passwordEncoder.encode("dummy-password-value");
    }

    public TokenResponse login(LoginRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .orElse(null);

        // Perform password comparison even if email does not exist.
        if (user == null) {
            passwordEncoder.matches(
                    request.password(),
                    dummyPasswordHash
            );

            throw new ApiException(
                    ErrorCode.UNAUTHORIZED,
                    "Invalid email or password",
                    HttpStatus.UNAUTHORIZED,
                    false
            );
        }

        boolean passwordMatches = passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        );

        if (!passwordMatches) {
            throw new ApiException(
                    ErrorCode.UNAUTHORIZED,
                    "Invalid email or password",
                    HttpStatus.UNAUTHORIZED,
                    false
            );
        }

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ApiException(
                    ErrorCode.ACCOUNT_NOT_ACTIVE,
                    "User account is not active",
                    HttpStatus.FORBIDDEN,
                    false
            );
        }

        String accessToken =
                tokenService.generateAccessToken(user);

        String refreshToken =
                refreshTokenService.createRefreshToken(user);

        return new TokenResponse(
                accessToken,
                refreshToken,
                "Bearer",
                authProperties.getAccessTokenExpirySeconds()
        );
    }
}
