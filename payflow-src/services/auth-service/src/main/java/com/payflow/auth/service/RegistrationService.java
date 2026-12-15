
package com.payflow.auth.service;

import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;

import com.payflow.common.error.ApiException;
import com.payflow.common.error.ErrorCode;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.payflow.auth.client.WalletClient;
import com.payflow.auth.dto.RegisterRequest;
import com.payflow.auth.dto.RegisterResponse;
import com.payflow.auth.entity.User;
import com.payflow.auth.entity.UserStatus;
import com.payflow.auth.repository.UserRepository;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final WalletClient walletClient;
    private final TransactionTemplate transactionTemplate;

    public RegistrationService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            WalletClient walletClient,
            PlatformTransactionManager transactionManager) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.walletClient = walletClient;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public RegisterResponse register(RegisterRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);

//        if (userRepository.existsByEmail(email)) {
//            throw new IllegalArgumentException("Email is already registered");
//        }
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(
                    ErrorCode.CONFLICT,
                    "Email is already registered",
                    HttpStatus.CONFLICT,
                    false
            );
        }

        UUID userId = UUID.randomUUID();

        String passwordHash = passwordEncoder.encode(request.password());

        User user = new User(userId, email, passwordHash);

        // Transaction 1: Save user as PENDING_WALLET
        transactionTemplate.execute(status ->
                userRepository.saveAndFlush(user)
        );

        // Remote wallet call happens outside the database transaction
        boolean walletCreated = walletClient.createWallet(userId);

        if (!walletCreated) {
            return new RegisterResponse(
                    userId,
                    null,
                    UserStatus.PENDING_WALLET.name()
            );
        }

        // Transaction 2: Activate user after wallet confirmation
        transactionTemplate.execute(status -> {

            User savedUser = userRepository.findById(userId)
                    .orElseThrow(() ->
                            new IllegalStateException("Registered user not found"));

            savedUser.markActive();

            userRepository.save(savedUser);

            return null;
        });

        return new RegisterResponse(
                userId,
                null,
                UserStatus.ACTIVE.name()
        );
    }
}
