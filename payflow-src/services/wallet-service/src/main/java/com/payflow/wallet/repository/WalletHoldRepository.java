
package com.payflow.wallet.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.payflow.wallet.entity.HoldStatus;
import com.payflow.wallet.entity.WalletHold;

import jakarta.persistence.LockModeType;

public interface WalletHoldRepository
        extends JpaRepository<WalletHold, UUID> {

    Optional<WalletHold> findByTransferId(UUID transferId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT h FROM WalletHold h WHERE h.transferId = :transferId")
    Optional<WalletHold> findByTransferIdForUpdate(
            @Param("transferId") UUID transferId);

    @Query("""
            SELECT h FROM WalletHold h
            WHERE h.status = :status
            AND h.createdAt < :cutoff
            ORDER BY h.createdAt ASC
            """)
    List<WalletHold> findOldHolds(
            @Param("status") HoldStatus status,
            @Param("cutoff") Instant cutoff);
}
