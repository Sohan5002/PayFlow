package com.payflow.auth.job;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.payflow.auth.client.WalletClient;
import com.payflow.auth.entity.User;
import com.payflow.auth.entity.UserStatus;
import com.payflow.auth.repository.UserRepository;

@Component
public class RegistrationReconciliationJob {

    private static final Logger log =
            LoggerFactory.getLogger(RegistrationReconciliationJob.class);

    private final UserRepository userRepository;
    private final WalletClient walletClient;

    public RegistrationReconciliationJob(
            UserRepository userRepository,
            WalletClient walletClient) {
        this.userRepository = userRepository;
        this.walletClient = walletClient;
    }

    @Scheduled(cron = "0 0 * * * *")
    public void reconcileRegistrations() {

        Instant oneHourAgo = Instant.now().minusSeconds(3600);

        List<User> pendingUsers =
                userRepository.findByStatusAndCreatedAtBefore(
                        UserStatus.PENDING_WALLET,
                        oneHourAgo
                );

        for (User user : pendingUsers) {
            log.warn(
                    "Registration still pending after one hour. userId={}, createdAt={}",
                    user.getId(),
                    user.getCreatedAt()
            );
        }

        List<User> activeUsers =
                userRepository.findByStatus(UserStatus.ACTIVE);

        for (User user : activeUsers) {
            var walletExists = walletClient.hasWallet(user.getId());

            if (walletExists.isEmpty()) {
                log.warn(
                        "Could not verify wallet for active user. userId={}",
                        user.getId()
                );
            } else if (!walletExists.get()) {
                log.error(
                        "ACTIVE user has no wallet. userId={}",
                        user.getId()
                );
            }
        }

        log.info(
                "Registration reconciliation completed. pendingUsers={}, activeUsers={}",
                pendingUsers.size(),
                activeUsers.size()
        );
    }
}