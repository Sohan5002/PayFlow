
package com.payflow.wallet.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.payflow.wallet.entity.WalletCredit;

public interface WalletCreditRepository
        extends JpaRepository<WalletCredit, UUID> {

    Optional<WalletCredit> findByTransferId(UUID transferId);
}
